package net.redtoast.neet.parsers.luaj;

import net.redtoast.neet.NativeLoader;
import net.redtoast.neet.simulation.apis.APILoader;
import net.redtoast.neet.simulation.computer.Computer;
import net.redtoast.neet.simulation.computer.ComputerConfig;
import net.redtoast.neet.simulation.language.LangThread;
import net.redtoast.neet.simulation.language.LanguageGeneric;
import net.redtoast.neetapi.values.NeetValue;
import org.luaj.vm2.LuaError;
import org.luaj.vm2.LuaValue;
import org.luaj.vm2.Varargs;
import org.luaj.vm2.lib.ZeroArgFunction;

public class LuaJThread extends LangThread {
    private static class clockIn extends ZeroArgFunction {
        private final LuaJThread parent;
        public clockIn(LuaJThread parentThread){
            super();
            parent = parentThread;
        }

        @Override
        public LuaValue call() {
            parent.ticket--;
            parent.yield();
            return LuaValue.NIL;
        }
    }

    private ComputerConfig computerConfig;
    private org.luaj.vm2.LuaThread coroutine;
    private LuaValue chunk;
    private Computer computer;
    private LuaJEnvironment globals;
    protected short ticket = 0;

    public LuaJThread(String script, Computer computer, ComputerConfig computerConfig){
        super();
        this.computerConfig = computerConfig;
        this.computer = computer;
        try{
            globals = new LuaJEnvironment(computer.getUuid());
            chunk = globals.load(script, "LuaThread");
            coroutine = new org.luaj.vm2.LuaThread(globals, chunk);
            globals.LuaDebug.get("sethook").invoke(new LuaValue[]{coroutine,new clockIn(this),LuaValue.NIL,LuaValue.valueOf(30)});
        } catch (Exception e) {
            if (e instanceof LuaError error){
                kill(error.getMessage().replaceFirst("^load", "[Compilation Error]"));
                error(error.getMessage());
            }else{
                kill("Unexpected java issue, please check logs");
                LangThread.logger.error(APILoader.generateJavaErrorLog(e));
                error(e.getMessage());
            }
        }
    }

    @Override
    public LanguageGeneric getLang() {
        return LuaJ.INSTANCE;
    }

    @Override
    public void yield() {
        try{
            globals.yield(LuaValue.NIL);
        }catch (LuaError error){
            if (!error.getMessage().equals("cannot yield main thread")) throw error;
        }
    }

    private void step(){
        Varargs result = coroutine.resume(LuaValue.NIL);
        if (!result.arg1().toboolean()){
            if (result.arg(2).toString().equals("cannot resume dead coroutine")) {
                log("LuaThread has ran to completion!");
            } else {
                kill(result.arg(2).toString());
                error("Lua threw " + result.arg(2).toString());
            }
            kill();
        }
    }

    @Override
    public void tick(){
        if (!isAlive()) return;
        ticket += (short) 45;
        while (ticket>0) {
            if (!computer.isOn()) {
                kill();
            }
            if (!isAlive()) return;
            step();
        }
    }

    @Override
    public String getSource(){
        return "lua:"+globals.debuglib.traceback(1).split(":")[2];
    }

    @Override
    public void insert(String key, NeetValue value) {
        globals.rawset(key, (LuaValue) LuaJ.fromValue(value));
    }
}
