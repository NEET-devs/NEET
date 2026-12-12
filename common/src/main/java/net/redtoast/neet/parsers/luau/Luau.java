package net.redtoast.neet.parsers.luau;

import net.redtoast.neet.NativeLoader;
import net.redtoast.neet.simulation.computer.Computer;
import net.redtoast.neet.simulation.computer.ComputerConfig;
import net.redtoast.neet.simulation.language.LangThread;
import net.redtoast.neet.simulation.language.LanguageGeneric;
import net.redtoast.neetapi.values.*;
import net.redtoast.neetapi.values.types.NeetType;
import net.redtoast.neetapi.values.types.NeetTypeFilter;

import java.lang.annotation.Annotation;
import java.nio.charset.StandardCharsets;
import java.util.Hashtable;
import java.util.Map;

public class Luau implements LanguageGeneric {
    public static final Luau INSTANCE = new Luau();
    private static final int VERSION = 1;

    @Override
    public String getName() {
        return "luau";
    }

    @Override
    public LangThread createThread(String script, Computer parentComputer, ComputerConfig specifications) {
        return new LuauThread(script, parentComputer, specifications, this);
    }

    @Override
    public boolean canCast(NeetValue value, NeetTypeFilter castTo, Annotation[] annotations) {
        NeetTypeFilter type = NeetTypeFilter.fromType(value.getType());
        if (type!=NeetTypeFilter.NULL && castTo==NeetTypeFilter.ANY) return true;
        if (castTo==NeetTypeFilter.PRIMITIVE) return value.getType().isPrimitive();
        if (castTo.isNumber() && value.getType().isNumber()){
//            if (Parameters.getAnnotation(annotations, RangeFilter.class) instanceof RangeFilter range) { TODO range annotation
//                boolean indexed = castTo==NeetTypeFilter.INT && Parameters.hasAnnotation(annotations, Index.class);
//                int min = indexed ? range.min()+1 : range.min();
//                int max = indexed ? range.max()+1 : range.max();
//                double number = value.toDouble();
//                if (min > number || number > max) throw new RangeArgumentError(-1, min, max, number);
//            }
            return true;
        }
        if (type==castTo) return true;
        if (castTo==NeetTypeFilter.STRING && type== NeetTypeFilter.BYTES) return true;
        if (castTo==NeetTypeFilter.BYTES && type==NeetTypeFilter.STRING) return true;
        if (castTo==NeetTypeFilter.LIST && type==NeetTypeFilter.TUPLE) return true;
        if (castTo==NeetTypeFilter.TUPLE && type==NeetTypeFilter.LIST) return true;
        if (castTo==NeetTypeFilter.TABLE && type==NeetTypeFilter.LIST) return value.toList().isEmpty();
        return false;
    }

    @Override
    public NeetValue castValue(NeetValue value, NeetType castTo, Annotation[] annotations) {
        if (castTo==NeetType.INT) {
            //if (Parameters.hasAnnotation(annotations, Index.class)) return Value.of(value.toInt()-1); TODO index annotiation
            return NeetValue.of(value.toInt());
        }
        if (value.getType()==castTo) {
            return value;
        }
        if (castTo==NeetType.BYTES) return NeetValue.of(new NeetBytes(value.toStringValue().getBytes(StandardCharsets.ISO_8859_1)));
        if (castTo==NeetType.STRING) return NeetValue.of(new String(value.toBytes(), StandardCharsets.UTF_8));
        if (castTo==NeetType.LIST) return NeetValue.of(value.toList());
        if (castTo==NeetType.TUPLE) return NeetValue.of(value.toTuple());
        if (castTo==NeetType.TABLE) return new NeetTable();
        return null;
    }

    @Override
    public Boolean testLoaded() {
        LuauBridge testInstance = new LuauBridge() {
            @Override
            public void print(String text) {
                NativeLoader.logger.info(text);
            }

            @Override
            public void error(String error) {

            }

            @Override
            public void shutDown() {

            }

            @Override
            public void log(String message) {

            }

            @Override
            public boolean isAlive() {
                return true;
            }
        };
        if (testInstance.getVersion() != VERSION){
            testInstance.close();
            throw new IllegalStateException("Version mismatch between binary and java");
        }
        testInstance.init("print('Luau loaded')", 5, 1);
        testInstance.tick();
        testInstance.close();
        return true;
    }

    @Override
    public String[] getNatives() {
        return new String[]{"luaubridged"};
    }

    @Override
    public String getBiosFile() {
        return "luau.lua";
    }

//    @Override TODO readd parameter errors
//    public String generateError(ParameterException rule) {
//        if (rule instanceof ArgumentOverflowError error) return "#"+(rule.getPosition()+1)+" Expected nil, got "+getName(error.getUser());
//        if (rule instanceof MissingArgumentError error) return "#"+(rule.getPosition()+1)+" Expected "+getName(error.getType())+", got nil";
//        if (rule instanceof MismatchedArgumentError error) return "#"+(rule.getPosition()+1)+" Expected "+getName(error.getType())+", got "+getName(error.getUser());
//        if (rule instanceof MismatchedVarargsError error) return "#"+(rule.getPosition()+1)+" Expected "+getName(error.getType()).replaceFirst("\\[]$", "")+", got "+getName(error.getUser());
//        if (rule instanceof RangeArgumentError error) return "#"+(rule.getPosition()+1)+" Number "+Double.toString(error.getValue()).replaceFirst("\\.0$","")+" not in range of "+error.getMin()+'-'+error.getMax();
//        return "Unknown Parameter Error #" +(rule.getPosition()+1);
//    }

    private String getName(Object obj) {
        return obj.toString()
                .replaceFirst("null", "nil")
                .replaceFirst("int", "number")
                .replaceFirst("float", "number")
                .replaceFirst("double", "number")
                .replaceFirst("any\\[]", "list");
    }

    public NeetValue toValue(LuaValue var) {
        if (var==null) return NeetValue.NULL();
        NeetValue output = switch (var.getType()){
            case NIL -> NeetValue.NULL();
            case BOOLEAN -> NeetValue.of((boolean) var.getValue());
            case NUMINT -> NeetValue.of((int) var.getValue());
            case NUMFLOAT -> NeetValue.of((double) var.getValue());
            case STRING -> NeetValue.of((String) var.getValue());
            case FUNCTION -> var.getValue() instanceof LuaFunction function ? NeetValue.of(function.function) : NeetValue.NULL();
            case LIST -> {
                NeetList list = new NeetList();
                for (LuaValue value : (LuaValue[]) var.getValue()) list.add(toValue(value));
                yield list;
            }
            case TABLE -> {
                NeetTable table = new NeetTable();
                ((Map<LuaValue, LuaValue>) var.getValue()).forEach((key, value) -> table.put(toValue(key), toValue(value)));
                yield table;
            }
            case ERROR -> NeetValue.error((String) var.getValue());
            default -> NeetValue.INVALID();
        };
        output.tagLanguage(this);
        return output;
    }

    public LuaValue fromValue(NeetValue var) {
        if (var==null) return LuaValue.from();
        switch (var.getType()){
            case INT -> {
                return LuaValue.from(var.toInt());
            }
            case DOUBLE, FLOAT -> {
                return LuaValue.from(var.toFloat());
            }
            case BOOLEAN -> {
                return LuaValue.from(var.toBoolean());
            }
            case STRING -> {
                return LuaValue.from(var.toString());
            }
            case BYTES -> {
                return LuaValue.from(new String(var.toBytes()));
            }
            case NULL -> {
                return LuaValue.from();
            }
            case EXCEPTION -> {
                return LuaValue.error(var.getValue().toString());
            }
            case FUNCTION -> {
                return LuaValue.from(new LuaFunction(var.toFunction()));
            }
            case TABLE -> {
                NeetTable table = var.toTable();
                Map<LuaValue, LuaValue> map = new Hashtable<>();
                table.forEach((key, value) -> map.put(fromValue(key), fromValue(value)));
                return LuaValue.from(map);
            }
            case LIST,TUPLE -> {
                NeetList list = var.toList();
                LuaValue[] array = new LuaValue[list.size()];
                for (int i = 0; i < array.length; i++) array[i] = fromValue(list.get(i));
                return LuaValue.from(array);
            }
            default -> {
                return LuaValue.invalid();
            }
        }
    }

    private class LuaFunction implements LuaValue.Function {
        private final NeetFunction function;

        public LuaFunction(NeetFunction function) {
            this.function = function;
        }

        @Override
        public LuaValue[] call(LuaValue[] parameters) {
            NeetValue[] args = new NeetValue[parameters.length];
            for (int i = 0; i < parameters.length; i++) args[i] = toValue(parameters[i]);
            NeetValue retrn = function.invoke(args);
            if (retrn.isNull()) return new LuaValue[0];
            if (retrn.getType() == NeetType.TUPLE) {
                NeetTuple tuple = retrn.toTuple();
                LuaValue[] returns = new LuaValue[tuple.size()];
                for (int i = 0; i < tuple.size(); i++)
                    returns[i] = fromValue(tuple.get(i));
                return returns;
            }
            return new LuaValue[]{fromValue(retrn)};
        }

        public NeetFunction getFunction() {return function;}
    }
}
