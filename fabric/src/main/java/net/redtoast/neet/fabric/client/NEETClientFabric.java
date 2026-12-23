package net.redtoast.neet.fabric.client;

import net.fabricmc.api.ClientModInitializer;
import net.minecraft.client.gui.screens.MenuScreens;
import net.redtoast.neet.game.screens.ComputerScreen;
import net.redtoast.neet.registry.MenuRegistry;

public final class NEETClientFabric implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        //register menu screens (seperate from screens)
        MenuScreens.register(MenuRegistry.COMPUTER_MENU_TYPE, ComputerScreen::new);
    }
}
