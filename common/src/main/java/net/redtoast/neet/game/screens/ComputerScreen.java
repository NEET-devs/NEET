package net.redtoast.neet.game.screens;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public class ComputerScreen extends AbstractContainerScreen<ComputerMenu> {
    ComputerMenu menu;

    public ComputerScreen(ComputerMenu compMenu, Inventory inv, Component component) {
        super(compMenu, inv, component);
        this.menu = compMenu;
    }

    @Override
    protected void renderBg(GuiGraphics guiGraphics, float f, int i, int j) {

    }
}
