package net.redtoast.neet.fabric.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.minecraft.client.gui.screens.MenuScreens;
import net.redtoast.neet.NeetCore;
import net.redtoast.neet.game.screens.ComputerScreen;
import net.redtoast.neet.networking.NeetPacket;
import net.redtoast.neet.registry.MenuRegistry;

public final class NEETClientFabric implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        //register menu screens (separate from screens)
        MenuScreens.register(MenuRegistry.COMPUTER_MENU_TYPE, ComputerScreen::new);

        //setup networking client side
        PayloadTypeRegistry.playS2C().register(NeetPacket.ID, NeetPacket.FABRICCODEC);
        ClientPlayNetworking.registerGlobalReceiver(NeetPacket.ID, (packet, context) -> {
            NeetCore.networkHandler.onReceiveClient(packet.hash(), context.client(), packet.buffer());
        });

        //run client
        NeetCore.clientInit();
    }
}
