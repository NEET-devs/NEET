package net.redtoast.neet.simulation.computer;

public class StateManager {
    private Computer computer;
    private ComputerState state = ComputerState.OFF;
    private String crashMessage = null;
    private boolean loaded = false;
    private boolean shouldStart = false;
    private volatile boolean inTick = false;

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
        return loaded && true  && (state == ComputerState.OFF || state == ComputerState.PAUSED); //TODO filesystem check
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
        return loaded && true; //TODO filesystem check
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
    
    public void maintenance() {
        boolean changes = false;

        computer.maintenance(changes);
    }

    public void markLoaded() {
        loaded = true;
    }

    public void isInTick(boolean inTick) {
        this.inTick = inTick;
    }
}
