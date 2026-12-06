package net.redtoast.neet.simulation.computer;

public class Computer {
    private StateManager stateManager = new StateManager(this);



    public ComputerState getState() {
        return stateManager.getState();
    }

    public boolean isOn() {
        return stateManager.isOn();
    }

    public boolean isOff() {
        return stateManager.isOff();
    }

    public boolean isCrashed() {
        return stateManager.isCrashed();
    }

    public String getCrashMessage() {
        return stateManager.getCrashMessage();
    }

    public void maintenance(boolean changes) {

    }
}
