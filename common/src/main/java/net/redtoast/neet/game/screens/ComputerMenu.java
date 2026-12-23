package net.redtoast.neet.game.screens;

import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.redtoast.neet.registry.MenuRegistry;
import net.redtoast.neet.simulation.computer.Computer;
import net.redtoast.neet.simulation.graphics.ScreenData;

import java.util.UUID;

public class ComputerMenu extends AbstractContainerMenu {
    private ScreenData screenData;
    public Computer computer;
    public ComputerMenu(int i, Inventory ignored) {
        super(MenuRegistry.COMPUTER_MENU_TYPE, i);
    }

    public ComputerMenu(int i, Computer c) {
        super(MenuRegistry.COMPUTER_MENU_TYPE, i);

        screenData = c.getScreenManager().getData();
        computer = c;
    }

    public ScreenData getData() {
        return screenData;
    }

    public void setData(ScreenData sD) {
        screenData = sD;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int i) {
        return null;
    }

    @Override
    public boolean stillValid(Player player) {
        return true;
    }
}
