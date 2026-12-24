package net.redtoast.neet.simulation.graphics;

import net.minecraft.server.level.ServerPlayer;
import net.redtoast.neet.NeetCore;
import net.redtoast.neet.game.screens.ComputerMenu;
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

    public void redrawAllScreens() {
        for (ServerPlayer player : NeetCore.server.getPlayerList().getPlayers()) {
            if (player.containerMenu instanceof ComputerMenu computerMenu && computerMenu.computer.equals(computer)) {
                updatePlayersScreen(player);
            }
        }
    }

    public void updatePlayersScreen(ServerPlayer player) {
        NeetCore.networkHandler.sendBytesToClient("screen_update", (buffer) -> SectoredGraphics.encodeFromScreenData(buffer, data), player);
    }
}
