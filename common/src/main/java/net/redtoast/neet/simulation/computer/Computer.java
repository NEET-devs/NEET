package net.redtoast.neet.simulation.computer;

import net.redtoast.neet.NativeLoader;
import net.redtoast.neet.registry.APIRegistry;
import net.redtoast.neet.registry.LanguageRegistry;
import net.redtoast.neet.simulation.apis.APIParser;
import net.redtoast.neet.simulation.language.NeetThread;
import net.redtoast.neet.simulation.language.NeetLanguage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.UUID;

public abstract class Computer {
    public static final Logger logger = LoggerFactory.getLogger("NEET Computers");
    private NeetThread thread = null;

    private final ComputerConfig config;
    private final StateManager stateManager = new StateManager(this);

    private UUID uuid;
    private String language;

    public Computer(ComputerConfig config) {
        this.config = config;
    }

    public abstract void queueSave();

    public abstract Object getParent();

    public ComputerData getData() {
        return new ComputerData(uuid, language, getState(), isCrashed() ? stateManager.getCrashMessage() : "");
    }

    public void loadFrom(ComputerData data) {
        uuid = data.uuid();
        language = data.language();
        stateManager.markLoaded();
        switch (data.state()) {
            case ON -> start();
            case CRASHED -> crash(data.crashMessage());
        }
    }

    public void loadNew() {
        if (stateManager.isLoaded()) return;
        uuid = UUID.randomUUID();
        language = "luaj";
        stateManager.markLoaded();
    }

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

    public NeetLanguage getLanguage() {
        return LanguageRegistry.getLanguage(language);
    }

    public NeetThread getThread() {return thread;}

    public UUID getUuid() {
        return uuid;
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
            NeetLanguage languageInst = LanguageRegistry.getLanguage(language);
            if (languageInst==null) {
                crash("Failed to find language \""+language+'\"');
                return;
            }
            try {
                thread = languageInst.createThread(NativeLoader.getBios(languageInst), this, config);
                if (!thread.isAlive()) {
                    if (thread.getErrorMessage()==null) {
                        stop();
                    }else{
                        crash(thread.getErrorMessage());
                    }
                    return;
                }
                APIRegistry.load(this);
            }catch (Throwable e) {
                logger.error("Computer {} experienced a java error, see error:\n{}", uuid, APIParser.generateJavaErrorLog(e));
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
        if (changes) queueSave();
    }
}
