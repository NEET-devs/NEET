package net.redtoast.neet.simulation.graphics.apis;

import net.redtoast.neet.simulation.computer.Computer;
import net.redtoast.neetapi.annotations.Neet;
import net.redtoast.neetapi.interfaces.NeetAPI;

public class ScreenAPI extends DrawableGraphicalAPI implements NeetAPI {
    Computer computer;

    public ScreenAPI(Computer computer) {
        super(computer.getScreenManager()::setData, computer.getConfig().ColorGraphicsSize(), computer);
        this.computer = computer;
    }

    @Override
    public String getLabel() {
        return "screen";
    }

    @Neet
    @Override
    public void draw(){
        super.draw();
        computer.getStateManager().markGraphicsDirty();
    }
}
