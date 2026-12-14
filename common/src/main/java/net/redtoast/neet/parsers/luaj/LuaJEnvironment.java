package net.redtoast.neet.parsers.luaj;

import net.redtoast.neetapi.values.NeetFunction;
import net.redtoast.neetapi.values.NeetValue;
import org.luaj.vm2.*;
import org.luaj.vm2.compiler.LuaC;
import org.luaj.vm2.lib.*;
import org.luaj.vm2.lib.jse.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.InputStream;

public class LuaJEnvironment extends Globals {
    public LuaValue LuaDebug;

    private static class NeoFinder implements ResourceFinder{
        public NeoFinder(){

        }
        @Override
        public InputStream findResource(String s) {
            try{
                return null;//TODO implement file system
            }catch (Throwable ignored){
                return null;
            }
        }
    }

    private static class LuaPrint extends NeetFunction {
        private final LuaJEnvironment globals;
        private final Logger logger;
        public LuaPrint(LuaJEnvironment globals, Logger logger) {
            this.globals = globals;
            this.logger = logger;
        }

        @Override
        public NeetValue call(NeetValue[] parameters) {
            //if (!(boolean) ConfigLoader.getServerConfig("print-to-console")) return null; TODO implement configs
            LuaValue toStringFunc = globals.get("tostring");
            int iterator = 1;

            StringBuilder buffer = new StringBuilder();

            for(int i = parameters.length; iterator <= i; ++iterator) {
                if (iterator > 1) {
                    buffer.append('\t');
                }

                LuaString output = toStringFunc.call((LuaValue) LuaJ.fromValue(parameters[iterator-1])).strvalue();
                buffer.append(output.tojstring());
            }

            logger.info(buffer.toString());
            return null;
        }
    }

    public LuaJEnvironment(){
        super();
        super.load(new JseBaseLib());
        super.load(new PackageLib());
        super.load(new Bit32Lib());
        super.load(new TableLib());
        super.load(new StringLib());
        super.load(new CoroutineLib());
        super.load(new JseMathLib());
        LoadState.install(this);
        LuaC.install(this);
        super.load(new DebugLib());
        Logger logger = LoggerFactory.getLogger("Lua Runtime [<UUID GOES HERE>]");//" + runtime.getParent().getUuid() + ']'); TODO give computers a sense of identity

        LuaDebug = super.get("debug");

        super.set("require", LuaValue.NIL);
        super.set("package", LuaValue.NIL);
        super.set("file",LuaValue.NIL);
        super.set("collectgarbage", LuaValue.NIL);
        super.set("_VERSION", LuaValue.NIL);

        super.finder = new NeoFinder();
        super.set("print", (LuaValue) LuaJ.fromValue(new LuaPrint(this, logger)));
    }
}
