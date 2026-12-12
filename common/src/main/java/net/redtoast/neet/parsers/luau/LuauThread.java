package net.redtoast.neet.parsers.luau;

import net.redtoast.neet.simulation.computer.Computer;
import net.redtoast.neet.simulation.computer.ComputerConfig;
import net.redtoast.neet.simulation.language.LangThread;
import net.redtoast.neet.simulation.language.LanguageGeneric;
import net.redtoast.neetapi.values.NeetValue;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class LuauThread extends LangThread {
    private final Logger logger;
    private final LuauBridge bridge;
    private final Luau luau;

    public LuauThread(String script, Computer computer, ComputerConfig computerConfig, Luau luau) {
        //logger = LoggerFactory.getLogger("Lua Runtime [" + computer.getUuid() + ']'); TODO readd computer sense of identity
        logger = LoggerFactory.getLogger("Lua Runtime");
        this.luau = luau;
        LuauThread self = this;
        bridge = new LuauBridge() {
            @Override
            public void print(String text) {
                //TODO fix when config loader imported
                //if (!(boolean) ConfigLoader.getServerConfig("print-to-console")) return;
                logger.info(text);
            }

            @Override
            public void error(String error) {
                LangThread.error(error);
                kill(error);
                close();
            }

            @Override
            public void shutDown() {
                kill();
                close();
            }

            @Override
            public void log(String message) {
                self.log(message);
            }

            @Override
            public boolean isAlive() {
                if (!computer.isOn()) {
                    shutDown();
                }
                return self.isAlive() && computer.isOn();
            }
        };
        //computer.loader.load(computer, this); TODO reimplement when api loader added

        bridge.init(script, computerConfig.instructionsPerBatch(), computerConfig.batchesPerTick());
    }

    @Override
    public LanguageGeneric getLang() {
        return luau;
    }

    @Override
    public String getErrorMessage() {
        if (super.getErrorMessage()==null) return super.getErrorMessage();
        return super.getErrorMessage().replaceFirst("^\\[string \"Lua\"]", "Lua");
    }

    @Override
    public void yield() {
        bridge.yield();
    }

    @Override
    public void tick() {
        bridge.tick();
    }

    @Override
    public String getSource() {
        return "[Lua]";
    }

    @Override
    public void insert(String key, NeetValue value) {
        bridge.setGlobal(key, luau.fromValue(value));
    }
}
