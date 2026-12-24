package net.redtoast.neet;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.packs.resources.ResourceManager;
import net.redtoast.neet.config.ConfigLoader;
import net.redtoast.neet.game.screens.ComputerMenu;
import net.redtoast.neet.networking.NetworkHandler;
import net.redtoast.neet.parsers.luaj.LuaJ;
import net.redtoast.neet.parsers.luau.Luau;
import net.redtoast.neet.registry.APIRegistry;
import net.redtoast.neet.registry.LanguageRegistry;
import net.redtoast.neet.simulation.computer.ComputerAPI;
import net.redtoast.neet.simulation.files.FilesAPI;
import net.redtoast.neet.simulation.graphics.SectoredGraphics;
import net.redtoast.neet.simulation.graphics.apis.ScreenAPI;

public final class NeetCore {
    public static ResourceManager resourceManager = null;
    public static MinecraftServer server = null;
    public static NetworkHandler networkHandler;

    public static void init() {
        LanguageRegistry.registerLanguage(LuaJ.INSTANCE);
        LanguageRegistry.registerLanguage(Luau.INSTANCE);

        APIRegistry.register(FilesAPI::new);
        APIRegistry.register(ScreenAPI::new);
        APIRegistry.register(ComputerAPI::new);
    }

    public static void clientInit() {
        networkHandler.receiveOnClient("screen_update", (payload) -> {
            if (payload.client().player != null && payload.client().player.containerMenu instanceof ComputerMenu computerMenu) {
                computerMenu.setData(SectoredGraphics.decodeFromPacket(payload.buffer()));
            }
        });
    }

    public static void serverStarting(MinecraftServer server) {
        NeetCore.server = server;
        ConfigLoader.loadServerConfig(server);
        LanguageRegistry.load(server);
    }

    public static void resourcesLoaded(ResourceManager resourceManager) {
        NeetCore.resourceManager = resourceManager;
    }

    public static ResourceLocation neetNamespace(String str) {
        return ResourceLocation.fromNamespaceAndPath("neet", str);
    }
}
