package net.redtoast.neet.simulation.reflection;

import com.google.gson.internal.Primitives;
import net.redtoast.neet.simulation.computer.Computer;
import net.redtoast.neet.simulation.language.NeetLanguage;
import net.redtoast.neetapi.annotations.*;
import net.redtoast.neetapi.parameterErrors.*;
import net.redtoast.neetapi.values.*;
import net.redtoast.neetapi.values.types.NeetType;
import net.redtoast.neetapi.values.types.NeetTypeFilter;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Nullable;

import java.lang.annotation.Annotation;
import java.lang.reflect.Array;
import java.lang.reflect.Parameter;
import java.nio.ByteBuffer;
import java.util.Arrays;
import java.util.Objects;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public record NeetParameters(ParameterType[] types, Class<?>[] classes, Class<?>[] wrappers, boolean isPacked, Class<?> provideFirst) {
    private static final NeetParameters empty = new NeetParameters(new ParameterType[0], new Class[0], new Class[0], false, null);
    private static final NeetParameters any = new NeetParameters(new ParameterType[]{new ParameterType(NeetTypeFilter.TUPLE, NeetTypeFilter.ANY, 1, new Annotation[0])}, new Class[]{Object[].class}, new Class[]{null}, true, null);

    public record ParameterType(NeetTypeFilter type, NeetTypeFilter filter, int depth, Annotation[] annotations) {
        public boolean canCast(NeetValue value) {
            if (type == NeetTypeFilter.LIST || type == NeetTypeFilter.TUPLE) {
                if (!value.canCast(type, annotations)) return false;
                return iterate(1, value);
            }else{
                if (type==NeetTypeFilter.ANY) return true;
                return value.canCast(type, annotations);
            }
        }

        private boolean iterate(int i, NeetValue value) {
            if (value.getType() != NeetType.LIST && value.getType() != NeetType.TUPLE) return false;
            for (NeetValue val : value.toList()) {
                if (i < depth){
                    if (val.getType() != NeetType.LIST && val.getType() != NeetType.TUPLE) return false;
                    boolean retrn = iterate(i+1, val);
                    if (!retrn) {
                        if (type == NeetTypeFilter.TUPLE) throw new MismatchedVarargsError(i, val.getType(), null);
                        return false;
                    }
                }else{
                    if (!val.canCast(filter, annotations)) {
                        if (type == NeetTypeFilter.TUPLE) throw new MismatchedVarargsError(i, val.getType(), null);
                        return false;
                    }
                }
            }
            return true;
        }

        public boolean hasAnnotation(Class<? extends Annotation> annotation) {
            return NeetParameters.hasAnnotation(annotations, annotation);
        }

        public Annotation getAnnotation(Class<? extends Annotation> annotation) {
            return NeetParameters.getAnnotation(annotations, annotation);
        }

        @Override
        public String toString(){
            StringBuilder name;
            if (depth==0) {
                name = new StringBuilder(type.toString());
            }else{
                name = new StringBuilder(filter.toString());
                name.append("[]".repeat(depth));
            }
            if (hasAnnotation(Index.class)) name.insert(0, '#');
            if (hasAnnotation(NeetNullable.class)) name.insert(0, '~');
            if (getAnnotation(RangeFilter.class) instanceof RangeFilter range) {
                name.append(new char[]{' ', '<'});
                name.append(range.min());
                name.append('-');
                name.append(range.max());
                name.append('>');
            }
            return name.toString();
        }
    }

    public Object[] cast(NeetValue[] values, @Nullable Computer computer) {
        int special = provideFirst!=null ? 1 : 0;
        Object[] array = new Object[types.length + special];
        if (isPacked) {
            NeetTuple varargs = new NeetTuple();
            int i = 0;
            int x = size()-1;
            for (; i < x; i++) {
                array[i + special] = wrap(cast(values[i], classes[i], false, types[i].annotations()), wrappers[i]);
            }
            for (; i < values.length; i++) {
                varargs.add(values[i]);
            }
            array[x + special] = wrap(cast(varargs, classes[x], true, types[x].annotations()), wrappers[x]);
        }else{
            for (int i = 0; i < size(); i++) {
                array[i + special] = wrap(cast(i >= values.length ? NeetValue.NULL() : values[i], classes[i], false, types[i].annotations()), wrappers[i]);
            }
        }
        if (special!=0) {
            if (provideFirst.isAssignableFrom(Computer.class)) {
                array[0] = computer;
            }
//            if (provideFirst.isAssignableFrom(IComputerAccess.class)) {TODO cc integration
//                array[0] = new ComputerWrapper(runtime.getParent(), null);
//            }
//            if (provideFirst.isAssignableFrom(ILuaContext.class)) {
//                array[0] = null;
//            }
        }
        return array;
    }

    public Optional<String> canCast(NeetValue[] values, NeetLanguage language) {
        if (language == null && values.length>0) language = values[0].getTaggedLanguage();
        int i = 0;
        try {
            int size = isPacked ? size()-1 : size();
            /*check if values can be cast*/
            for (; i < Math.min(values.length, size); i++) {
                if (!types[i].canCast(values[i]) && !hasAnnotation(types[i].annotations, NeetNullable.class)) throw new MismatchedArgumentError(i, values[i].getType(),types[i]);
            }
            /*throw errors for values that are missing*/
            for (; i < size; i++) {
                if (!hasAnnotation(types[i].annotations, NeetNullable.class)) throw new MissingArgumentError(i, types[i]);
            }
            if (isPacked) {
                NeetTuple tuple = new NeetTuple();
                for (; i < values.length; i++) tuple.add(values[i]);
                try {
                    if (!types[size].canCast(tuple)) throw new ParameterException(size);
                }catch (MismatchedVarargsError error){
                    throw new MismatchedVarargsError(error.getPosition()+i-2, error.getUser(), types[size]);
                }
            }else if (values.length > size) throw new ArgumentOverflowError(i, values[size].getType());
        }catch (ParameterException parameterException){
            parameterException.setPositionIfMissing(i);
            return getError(language, parameterException);
        }
        return Optional.empty();
    }

    public int size() {return types.length;}

    public static Object wrap(Object object, Class<?> clazz) {
//        if (clazz == Coerced.class) {TODO cc integration
//            return new Coerced<>(object);
//        }
        if (clazz == Optional.class) {
            return Optional.ofNullable(object);
        }
        return object;
    }

    public static Object cast(NeetValue value, Class<?> clazz, boolean pack, Annotation[] annotations) {
        if (value.isNull()) return null;
        if (clazz.isEnum()) return castEnum(clazz, (String) checkExists(value.castTo(NeetType.STRING, annotations).getValue()));
        if (clazz == int.class) return checkExists(value.castTo(NeetType.INT, annotations).toInt());
        if (clazz == double.class) return checkExists(value.castTo(NeetType.DOUBLE, annotations).toDouble());
        if (clazz == float.class) return checkExists(value.castTo(NeetType.FLOAT, annotations).toFloat());
        if (clazz == boolean.class) return checkExists(value.castTo(NeetType.BOOLEAN, annotations).toBoolean());
        if (clazz == Integer.class) return checkExists(value.castTo(NeetType.INT, annotations).toInt());
        if (clazz == Double.class) return checkExists(value.castTo(NeetType.DOUBLE, annotations).toDouble());
        if (clazz == Float.class) return checkExists(value.castTo(NeetType.FLOAT, annotations).toFloat());
        if (clazz == Boolean.class) return checkExists(value.castTo(NeetType.BOOLEAN, annotations).toBoolean());
        if (clazz == byte[].class) return checkExists(value.castTo(NeetType.BYTES, annotations).toBytes());
        if (clazz == NeetBytes.class) return checkExists(value.castTo(NeetType.BYTES, annotations));
        if (clazz == ByteBuffer.class) return ByteBuffer.wrap((byte[]) checkExists(value.castTo(NeetType.BYTES, annotations).toBytes()));
        if (clazz == char[].class) return ((String) checkExists(value.castTo(NeetType.STRING, annotations).toStringValue())).toCharArray();
        if (clazz == String.class) return checkExists(value.castTo(NeetType.STRING, annotations).toStringValue());
        if (clazz == NeetTable.class) return checkExists(value.castTo(NeetType.TABLE, annotations));
        if (clazz == NeetFunction.class) return checkExists(value.castTo(NeetType.FUNCTION, annotations));
        if (clazz == Object.class) return checkExists(value.getValue());
        if (clazz == NeetValue.class) return value;
        if (clazz == NeetList.class) return checkExists(value.castTo(NeetType.LIST, annotations));
        if (clazz == NeetTuple.class) return checkExists(value.castTo(NeetType.TUPLE, annotations));
//        if (clazz.isAssignableFrom(IArguments.class)) return new ObjectArguments(value.castTo(NeetType.TUPLE, annotations).toTuple().stream().map(Value::getValue).toArray());
//        if (clazz.isAssignableFrom(LuaTable.class)) {TODO cc integration
//            Hashtable<Object, Object> table = new Hashtable<>();
//            value.castTo(NeetType.TABLE, annotations).toTable().foreach((key, value2) -> table.put(key.getValue(), value2.getValue()));
//            return new ObjectLuaTable(table);
//        }
        if (clazz.isArray()) {
            NeetSet list = (NeetSet) checkExists((pack ? value.castTo(NeetType.TUPLE, annotations) : value.castTo(NeetType.LIST, annotations)).getValue());
            Class<?> sub = Primitives.wrap(clazz.componentType());
            Object[] array = (Object[]) Array.newInstance(sub, list.size());
            for (int i = 0; i < list.size(); i++) {
                array[i] = cast(list.get(i), sub, false, annotations);
            }
            return array;
        }
        throw new IllegalStateException("Attempted to cast unrecognized parameterErrors type");
    }

    private static Object castEnum(Class<?> enumm, String key) {
        try {
            Enum[] enums = (Enum[]) enumm.getMethod("values").invoke(null);
            for (Enum e : enums) {
                if (e.toString().equalsIgnoreCase(key)) return e;
            }
            Pattern pattern = Pattern.compile("(?<=[a-z])(?=[A-Z])|(?<=[A-Z])(?=[A-Z][a-z])");
            String[] parts = enumm.toString().split("\\.");
            Matcher matcher = pattern.matcher(parts[parts.length-1]);
            throw new NeetException(key.toLowerCase() + " is not a valid " + matcher.replaceAll(" ").replace('_', ' ').toLowerCase());
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private Optional<String> getError(NeetLanguage language, ParameterException exception) {
        return language==null ? Optional.of("Language Missing #"+exception.getPosition()+":\n"+ this) : Optional.of(language.generateError(exception)+":\n"+ this);
    }

    private static Object checkExists(Object value) {
        if (value == null || value == NeetValue.NULL()) throw new IllegalArgumentException("Attempted to cast unrecognized parameterErrors type");
        return value;
    }

    public static NeetParameters deduceParameters(Parameter[] parameters) {
        ParameterType[] parameterTypes = new ParameterType[parameters.length];
        Class<?>[] classes = new Class[parameters.length];
        boolean varargs = false;
        for (int i = 0; i < parameters.length; i++) {
            try{
                parameterTypes[i] = configureList(inferType(parameters[i].getType(), i == parameters.length-1, 0, parameters[i].getDeclaredAnnotations()), parameters[i].isVarArgs());
                classes[i] = parameters[i].getType();
                if (i == parameters.length-1) varargs = parameters[i].isVarArgs() && parameterTypes[i].depth>0 || parameterTypes[i].type==NeetTypeFilter.TUPLE;
            } catch (IllegalStateException ignored){
                throw new IllegalArgumentException("Failed to recognize parameterErrors type "+parameters[i].getType().toString()+" at parameterErrors #"+i);
            }
        }
        return new NeetParameters(parameterTypes, classes, new Class[parameters.length], varargs, null);
    }

//    public static Parameters deduceCCTParameters(Method method) {TODO cc integration
//        Parameter[] parameters = method.getParameters();
//        int specialMode = method.getParameters().length==0 ? 0 : (method.getParameters()[0].getType().isAssignableFrom(IComputerAccess.class) || method.getParameters()[0].getType().isAssignableFrom(ILuaContext.class)) ? 1 : 0;
//        ParameterType[] parameterTypes = new ParameterType[parameters.length - specialMode];
//        Class<?>[] classes = new Class[parameters.length - specialMode];
//        Class<?>[] wrappers = new Class[parameters.length - specialMode];
//        boolean varargs = false;
//        for (int i = specialMode; i < parameters.length; i++) {
//            try{
//                Class<?> type = parameters[i].getType();
//                Annotation[] annotations = parameters[i].getDeclaredAnnotations();
//                if (type.isAssignableFrom(Optional.class)) {
//                    type = (Class<?>) ((ParameterizedType) method.getGenericParameterTypes()[i]).getActualTypeArguments()[0];
//                    Annotation[] nAnnotations = new Annotation[annotations.length+1];
//                    System.arraycopy(annotations, 0, nAnnotations, 1, annotations.length);
//                    nAnnotations[0] = ParameterBuilder.CANBENULL;
//                    annotations = nAnnotations;
//                    wrappers[i-specialMode] = Optional.class;
//                }else if (type.isAssignableFrom(Coerced.class)) {
//                    type = (Class<?>) ((ParameterizedType) method.getGenericParameterTypes()[i]).getActualTypeArguments()[0];
//                    wrappers[i-specialMode] = Coerced.class;
//                }
//                parameterTypes[i-specialMode] = configureList(inferType(type, i == parameters.length-1, 0, annotations), parameters[i].isVarArgs());
//                classes[i-specialMode] = type;
//                if (i == parameters.length-1) varargs = parameters[i].isVarArgs() && parameterTypes[i-specialMode].depth>0 || parameterTypes[i-specialMode].type==VarFilter.TUPLE;
//            } catch (IllegalStateException ignored){
//                throw new IllegalArgumentException("Failed to recognize parameterErrors type "+parameters[i].getType().toString()+" at parameter #"+i);
//            }
//        }
//        return new Parameters(parameterTypes, classes, wrappers, varargs, specialMode==1 ? method.getParameters()[0].getType() : null);
//    }

    public static APIFunction attachSelectiveErrors(java.util.List<APIFunction> unpatchedFunctions, String name, Computer computer) {
        return new APIFunction(NeetParameters.any(), name) {
            @Override
            public NeetValue call(NeetValue[] parameters) {
                StringBuilder errorBuilder = new StringBuilder();
                for (int i = 0; i < unpatchedFunctions.size(); i++){
                    Optional<String> check = unpatchedFunctions.get(i).getParameterRules().canCast(parameters, computer==null ? null : computer.getLanguage());
                    if (check.isEmpty()) {
                        return unpatchedFunctions.get(i).invoke(parameters);
                    }else{
                        if (i!=0) errorBuilder.append('\n');
                        errorBuilder.append(check.get());
                    }
                }
                return NeetValue.error(errorBuilder.toString());
            }
        };
    }

    public static APIFunction attachErrors(APIFunction function, Computer computer) {
        return new APIFunction(function.getParameterRules(), function.getName()) {
            @Override
            public NeetValue call(NeetValue[] parameters) {
                Optional<String> check = getParameterRules().canCast(parameters, computer==null ? null : computer.getLanguage());
                return check.map(string -> (NeetValue) NeetValue.error(string)).orElseGet(() -> function.invoke(parameters));
            }
        };
    }

    @ApiStatus.Internal
    static ParameterType configureList(ParameterType type, boolean tuple) {
        if (type.depth>0 && type.filter==NeetTypeFilter.NULL) {
            return new ParameterType(tuple ? NeetTypeFilter.TUPLE : NeetTypeFilter.LIST, type.type(), type.depth, type.annotations);
        }
        return type;
    }

    public static boolean hasAnnotation(Annotation[] annotations, Class<? extends Annotation> annotation) {
        for (Annotation anno : annotations) {
            if (Objects.equals(anno.toString().split("\\(")[0], annotation.toString().replaceFirst("^interface ", "@"))) {
                return true;
            }
        }
        return false;
    }

    public static Annotation getAnnotation(Annotation[] annotations, Class<? extends Annotation> annotation) {
        for (Annotation anno : annotations) {
            if (Objects.equals(anno.toString().split("\\(")[0], annotation.toString().replaceFirst("^interface ", "@"))) {
                return anno;
            }
        }
        return null;
    }

    @ApiStatus.Internal
    static ParameterType inferType(Class<?> clazz, boolean allowTuple, int entryDepth, Annotation[] annotations) {
        NeetTypeFilter type = NeetTypeFilter.NULL;
        int depth = entryDepth;
        NeetTypeFilter filter = NeetTypeFilter.NULL;
        if (entryDepth>0 && Primitives.isPrimitive(clazz)) throw new IllegalArgumentException("Parameter arrays cant be primitive I.E (int[] should be Integer[])");
        if (clazz == int.class || clazz == Integer.class) type = NeetTypeFilter.INT;
        if (clazz == double.class || clazz == Double.class) type = NeetTypeFilter.DOUBLE;
        if (clazz == float.class || clazz == Float.class) type = NeetTypeFilter.FLOAT;
        if (clazz == boolean.class || clazz == Boolean.class) type = NeetTypeFilter.BOOLEAN;
        if (clazz == byte[].class || clazz == NeetBytes.class || clazz == ByteBuffer.class) type = NeetTypeFilter.BYTES;
        if (clazz == char[].class || clazz == String.class || clazz.isEnum()) type = NeetTypeFilter.STRING;
        if (clazz == NeetList.class) {
            type = NeetTypeFilter.LIST;
            depth++;
            filter = NeetTypeFilter.ANY;
            if (hasAnnotation(annotations, PrimitiveFilter.class)) filter = NeetTypeFilter.PRIMITIVE;
            if (hasAnnotation(annotations, NumberFilter.class)) filter = NeetTypeFilter.NUMBER;
            if (getAnnotation(annotations, NeetFilter.class) instanceof NeetFilter filterAn) filter = filterAn.value();
        }
//        if (clazz == Tuple.class || clazz.isAssignableFrom(IArguments.class)) {
//            type = allowTuple ? VarFilter.TUPLE : VarFilter.LIST;
//            depth++;
//            filter = VarFilter.ANY;
//            if (hasAnnotation(annotations, Primative.class)) filter = VarFilter.PRIMITIVE;
//            if (hasAnnotation(annotations, Number.class)) filter = VarFilter.NUMBER;
//            if (getAnnotation(annotations, Filter.class) instanceof Filter filterAn) filter = filterAn.value();
//        }
//        if (clazz == Table.class || clazz.isAssignableFrom(LuaTable.class)) type = VarFilter.TABLE;
        if (clazz == NeetFunction.class) type = NeetTypeFilter.FUNCTION;
        if (clazz == Object.class || clazz == NeetValue.class) type = hasAnnotation(annotations, PrimitiveFilter.class) ? NeetTypeFilter.PRIMITIVE : hasAnnotation(annotations, NumberFilter.class) ?  NeetTypeFilter.NUMBER : getAnnotation(annotations, NeetFilter.class) instanceof NeetFilter filterAn ? filterAn.value() : NeetTypeFilter.ANY;
        if (type == NeetTypeFilter.NULL) {
            if (clazz.isArray()) {
                return inferType(clazz.componentType(), allowTuple, depth + 1, annotations);
            }
            throw new IllegalStateException("Attempted to parse unrecognized parameterErrors type");
        }
        return new ParameterType(type, filter, depth, annotations);
    }

    public static NeetParameters empty() {
        return empty;
    }

    public static NeetParameters any() {
        return any;
    }

    @Override
    public String toString() {
        return isPacked ? Arrays.toString(types).replaceFirst("\\[]]$", "...]") : Arrays.toString(types);
    }
}
