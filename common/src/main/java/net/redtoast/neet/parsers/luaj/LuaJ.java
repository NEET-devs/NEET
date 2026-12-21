package net.redtoast.neet.parsers.luaj;

import net.redtoast.neet.NativeLoader;
import net.redtoast.neet.simulation.computer.Computer;
import net.redtoast.neet.simulation.computer.ComputerConfig;
import net.redtoast.neet.simulation.language.NeetThread;
import net.redtoast.neet.simulation.language.LuaLanguage;
import net.redtoast.neetapi.values.*;
import net.redtoast.neetapi.values.types.NeetType;
import org.luaj.vm2.*;
import org.luaj.vm2.lib.VarArgFunction;

import java.util.Arrays;

public class LuaJ extends LuaLanguage {
    public static final LuaJ INSTANCE = new LuaJ();

    @Override
    public String getName() {
        return "luaj";
    }

    @Override
    public NeetThread createThread(String script, Computer parentComputer, ComputerConfig specifications) {
        return new LuaJThread(script, parentComputer, specifications);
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
                return LuaValue.valueOf(fromValue.toStringValue());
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
