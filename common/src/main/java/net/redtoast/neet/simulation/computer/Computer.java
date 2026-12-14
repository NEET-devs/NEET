package net.redtoast.neet.simulation.computer;

import net.redtoast.neet.NativeLoader;
import net.redtoast.neet.parsers.luaj.LuaJ;
import net.redtoast.neet.parsers.luau.Luau;
import net.redtoast.neet.simulation.language.LangThread;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public abstract class Computer {
    public static final Logger logger = LoggerFactory.getLogger("NEET Computers");
    private LangThread thread = null;

    private final ComputerConfig config;
    private StateManager stateManager = new StateManager(this);

    public Computer(ComputerConfig config) {
        this.config = config;
        stateManager.markLoaded();
    }

    public abstract void queSave();

    public ComputerState getState() {
        return stateManager.getState();
    }

    public StateManager getStateManager() {return stateManager;}

    public boolean isOn() {
        return stateManager.isOn();
    }

    public boolean isOff() {
        return stateManager.isOff();
    }

    public boolean isCrashed() {
        return stateManager.isCrashed();
    }

    public void stop() {
        if (stateManager.canStop())
            stateManager.softStop();
    }

    public void start() {
        if (stateManager.canStart())
            stateManager.softStart();
    }

    public void crash(String message) {
        if (stateManager.canCrash())
            stateManager.softCrash(message);
    }

    public void reboot() {
        if (stateManager.canReboot())
            stateManager.softReboot();
    }

    protected boolean hasHealthyThread() {
        return thread!=null && thread.isAlive();
    }

    public void tick() {
        stateManager.tick();
        if (stateManager.canTick()) {
            stateManager.isInTick(true);
            thread.tick();
            stateManager.isInTick(false);
        }
    }

    protected void maintenance(boolean changes) {
        if (stateManager.isOn() && thread==null && true) {//TODO filesystem check
            try {
                thread = LuaJ.INSTANCE.createThread(NativeLoader.getBios(LuaJ.INSTANCE), this, config);
                if (!thread.isAlive()) {
                    if (thread.getErrorMessage()==null) {
                        stop();
                    }else{
                        crash(thread.getErrorMessage());
                    }
                    return;
                }
            }catch (Throwable e) {
                logger.error("Computer {} experienced a java error, see error:\n{}", "<uuid goes here>", NativeLoader.generateJavaErrorLog(e));
                crash("Unknown failure during boot (check logs)");
                return;
            }
            changes = true;
        }
        if (stateManager.isOn() && thread!=null && !thread.isAlive()) {
            if (thread.getErrorMessage()==null) {
                stop();
            }else{
                crash(thread.getErrorMessage());
            }
        }
        if ((stateManager.isOff() || stateManager.isCrashed()) && thread!=null) {
            thread.kill();
            thread = null;
        }
        if (changes) queSave();
    }
}
