package net.redtoast.neet.parsers.luau;

import net.redtoast.neet.NativeLoader;
import net.redtoast.neet.simulation.computer.Computer;
import net.redtoast.neet.simulation.computer.ComputerConfig;
import net.redtoast.neet.simulation.language.NeetThread;
import net.redtoast.neet.simulation.language.LuaLanguage;
import net.redtoast.neetapi.values.*;
import net.redtoast.neetapi.values.types.NeetType;

import java.util.Hashtable;
import java.util.Map;

public class Luau extends LuaLanguage {
    public static final Luau INSTANCE = new Luau();
    private static final int VERSION = 1;

    @Override
    public String getName() {
        return "luau";
    }

    @Override
    public NeetThread createThread(String script, Computer parentComputer, ComputerConfig specifications) {
        return new LuauThread(script, parentComputer, specifications, this);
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
