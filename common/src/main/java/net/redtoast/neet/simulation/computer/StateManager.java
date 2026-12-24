package net.redtoast.neet.simulation.computer;

public class StateManager {
    private final Computer computer;
    private ComputerState state = ComputerState.OFF;
    private String crashMessage = null;
    private boolean loaded = false;
    private boolean shouldStart = false;
    private volatile boolean inTick = false;
    private short clock = 0;
    private int timeExecuted = 0;
    private boolean graphicsDirty = false;
    private long tickTime;

    public StateManager(Computer computer) {
        this.computer = computer;
    }

    public boolean canStop() {
        return loaded && state != ComputerState.OFF;
    }

    public void softStop() {
        state = ComputerState.OFF;
        maintenance();
    }

    public boolean canStart() {
        return loaded && computer.getFileManager().isLoaded()  && state == ComputerState.OFF;
    }

    public void softStart() {
        state = ComputerState.ON;
        shouldStart = false;
        maintenance();
    }

    public boolean canCrash(){
        return loaded && state != ComputerState.CRASHED;
    }

    public void softCrash(String message) {
        state = ComputerState.CRASHED;
        crashMessage = message;
    }

    public boolean canReboot() {
        return loaded && computer.getFileManager().isLoaded();
    }

    public void softReboot() {
        softStop();
        shouldStart = true;
    }

    public ComputerState getState() {
        return state;
    }

    public boolean isOn() {
        return state == ComputerState.ON;
    }

    public boolean isOff() {
        return state == ComputerState.OFF;
    }

    public boolean isCrashed() {
        return state == ComputerState.CRASHED;
    }

    public String getCrashMessage() {
        return isCrashed() ? crashMessage : null;
    }

    public int getTimeExecuted() {
        return timeExecuted;
    }

    public boolean isLoaded() {
        computer.queueSave();
        return loaded;
    }

    public boolean canTick() {
        return loaded && isOn() && computer.getFileManager().isLoaded() && computer.hasHealthyThread() && !inTick;
    }

    public int tick() {
        int delta = (int) (System.currentTimeMillis() - tickTime);
        tickTime = System.currentTimeMillis();
        if (loaded) {
            if (canTick()) timeExecuted += delta;
            //if (clock%10==0 && doesBinaryGraphics) refreshBinaryGraphics(); TODO heads up display
            if (clock%30==0) computer.queueSave();
            clock += 1;
            clock %= 100;
        }
        maintenance();
        return delta;
    }
    
    public void maintenance() {
        boolean changes = false;
        if (shouldStart) {
            computer.start();
            changes = true;
        }
        if (state != ComputerState.ON) {
            graphicsDirty = false;
            timeExecuted = 0;
        }
        if (state != ComputerState.CRASHED && crashMessage != null) {
            crashMessage = null;
            changes = true;
        }
        if (loaded) computer.maintenance(changes);
        if (graphicsDirty) {
            computer.getScreenManager().redrawAllScreens();
            graphicsDirty = false;
        }
    }

    public void markLoaded() {
        loaded = true;
    }

    public void markGraphicsDirty() {
        graphicsDirty = true;
    }

    public void isInTick(boolean inTick) {
        this.inTick = inTick;
    }
}
