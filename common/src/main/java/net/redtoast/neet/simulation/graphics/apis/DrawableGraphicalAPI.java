package net.redtoast.neet.simulation.graphics.apis;

import net.redtoast.neet.simulation.computer.Computer;
import net.redtoast.neet.simulation.graphics.ScreenData;
import net.redtoast.neetapi.annotations.Neet;
import org.joml.Vector2i;

import java.util.function.Consumer;

public class DrawableGraphicalAPI extends GraphicalAPI {
    private final Consumer<ScreenData> drawer;

    public DrawableGraphicalAPI(Consumer<ScreenData> drawer, Vector2i size, Computer computer) {
        super(size.x, size.y, computer);
        this.drawer = drawer;
    }

    @Neet
    public void draw()
    {
        drawer.accept(copy());
    }
}
