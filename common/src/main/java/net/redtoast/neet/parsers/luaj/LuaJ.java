package net.redtoast.neet.parsers.luaj;

import net.redtoast.neet.NativeLoader;
import net.redtoast.neet.parsers.luau.LuauThread;
import net.redtoast.neet.simulation.computer.Computer;
import net.redtoast.neet.simulation.computer.ComputerConfig;
import net.redtoast.neet.simulation.language.LangThread;
import net.redtoast.neet.simulation.language.LanguageGeneric;
import net.redtoast.neetapi.values.*;
import net.redtoast.neetapi.values.types.NeetType;
import net.redtoast.neetapi.values.types.NeetTypeFilter;
import org.luaj.vm2.*;
import org.luaj.vm2.lib.VarArgFunction;

import java.lang.annotation.Annotation;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;

public class LuaJ implements LanguageGeneric {
    public static final LuaJ INSTANCE = new LuaJ();

    @Override
    public String getName() {
        return "luaj";
    }

    @Override
    public LangThread createThread(String script, Computer parentComputer, ComputerConfig specifications) {
        return new LuaJThread(script, parentComputer, specifications);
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
        NativeLoader.logger.info("LuaJ is always loaded");
        return true;
    }

    @Override
    public String[] getNatives() {
        return new String[]{};
    }

    @Override
    public String getBiosFile() {
        return "luaj.lua";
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

    public static Varargs fromValue(NeetValue fromValue) {
        if (fromValue==null) return LuaValue.NIL;
        switch (fromValue.getType()){
            case INT:
                return LuaValue.valueOf(fromValue.toInt());
            case DOUBLE:
                return LuaValue.valueOf(fromValue.toDouble());
            case FLOAT:
                return LuaValue.valueOf(fromValue.toFloat());
            case BOOLEAN:
                return LuaValue.valueOf(fromValue.toBoolean());
            case STRING:
                return LuaValue.valueOf(fromValue.toString());
            case BYTES:
                return LuaValue.valueOf(fromValue.toBytes());
            case TABLE:
                LuaTable table = new LuaTable();
                fromValue.toTable().forEach((key, value) -> table.set((LuaValue) fromValue(key), (LuaValue) fromValue(value)));
                return table;
            case LIST, TUPLE:
                int size = fromValue instanceof NeetSet set ? set.size() : 0;
                LuaValue[] values = new LuaValue[size];
                for (int i = 0; i < size; i++){
                    values[i] = (LuaValue) fromValue(fromValue.toList().get(i));
                }
                LuaTable luaArray = LuaValue.listOf(values);
                if (fromValue.getType()==NeetType.TUPLE){
                    return luaArray.unpack();
                }else{
                    return luaArray;
                }
            case FUNCTION:
                if (fromValue.getValue() instanceof NeetFunction neetFunction) {
                    return new VarArgFunction() {
                        @Override
                        public Varargs invoke(Varargs args) {
                            NeetValue[] parameterArray = new NeetValue[args.narg()];
                            for (int i = 0; i < args.narg(); i++) {
                                parameterArray[i] = toValue(args.arg(i + 1));
                            }
                            return fromValue(neetFunction.invoke(parameterArray));
                        }
                    };
                }
            case EXCEPTION:
                return LuaValue.error(fromValue.toException().getMessage());
            case NULL:
                return LuaValue.NIL;
            default:
                return LuaValue.error("INVALID TYPE");
        }
    }

    public static NeetValue toValue(Varargs fromValueArgs) {
        if (fromValueArgs==null) return NeetValue.NULL();
        if (fromValueArgs instanceof LuaValue fromValue) {
            if (fromValue.isnil()) return NeetValue.NULL();
            switch (fromValue) {
                case LuaInteger ignored -> {
                    return NeetValue.of(fromValue.toint());
                }
                case LuaDouble ignored -> {
                    return NeetValue.of(fromValue.todouble());
                }
                case LuaBoolean ignored -> {
                    return NeetValue.of(fromValue.toboolean());
                }
                case LuaString luaString -> {
                    byte[] exactBytes = Arrays.copyOfRange(
                            luaString.m_bytes,
                            luaString.m_offset,
                            luaString.m_offset + luaString.m_length
                    );
                    return NeetValue.of(exactBytes);
                }
                case LuaTable table -> {
                    NeetTable outputTable = new NeetTable();
                    NeetValue[] outputList = new NeetValue[table.rawlen()];
                    boolean isList = true;
                    LuaValue currentKey = LuaValue.NIL;
                    while (true) {
                        Varargs nextSet = table.next(currentKey);
                        if (nextSet == LuaValue.NIL) break;
                        currentKey = nextSet.arg1();
                        LuaValue currentValue = nextSet.arg(2);
                        if (isList && currentKey.isint()) {
                            if (currentKey.toint() > outputList.length || currentKey.toint() < 1) {
                                isList = false;
                            } else {
                                outputList[currentKey.toint() - 1] = toValue(currentValue);
                            }
                        } else {
                            isList = false;
                        }
                        outputTable.put(toValue(currentKey), toValue(currentValue));
                    }
                    return isList ? NeetValue.of(outputList) : outputTable;
                }
                default -> {
                    return NeetValue.INVALID();
                }
            }
        } else {
            NeetValue[] values = new NeetValue[fromValueArgs.narg()];
            for (int i = 0; i < fromValueArgs.narg(); i++) {
                values[i] = toValue(fromValueArgs.arg(i + 1));
            }
            return new NeetTuple(values);
        }
    }
}
