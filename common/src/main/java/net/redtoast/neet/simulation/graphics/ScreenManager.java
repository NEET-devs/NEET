package net.redtoast.neet.simulation.graphics;

import net.redtoast.neet.simulation.computer.Computer;

public class ScreenManager {
    private final Computer computer;
    private ScreenData data;

    public ScreenManager(Computer computer) {
        this.computer = computer;
        this.data = new ScreenData(new int[computer.getConfig().ColorGraphicsSize().x * computer.getConfig().ColorGraphicsSize().y], computer.getConfig().ColorGraphicsSize());
    }

    public void setData(ScreenData data) {
        this.data = data;
    }

    public ScreenData getData() {
        return data;
    }

    public void updateDisplays() {

    }
}
