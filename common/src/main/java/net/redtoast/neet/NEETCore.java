package net.redtoast.neet;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.packs.resources.ResourceManager;
import net.redtoast.neet.parsers.luaj.LuaJ;
import net.redtoast.neet.parsers.luau.Luau;
import net.redtoast.neet.registry.LanguageRegistry;

public final class NEETCore {
    public static ResourceManager resourceManager = null;
    public static MinecraftServer server = null;

    public static void init() {
        LanguageRegistry.registerLanguage(LuaJ.INSTANCE);
        LanguageRegistry.registerLanguage(Luau.INSTANCE);
    }

    public static void serverStarting(MinecraftServer server) {
        NEETCore.server = server;
        LanguageRegistry.load(server); //loads all registered programming languages
    }

    public static void resourcesLoaded(ResourceManager resourceManager) {
        NEETCore.resourceManager = resourceManager;
    }

    public static ResourceLocation neetNamespace(String str) {
        return ResourceLocation.fromNamespaceAndPath("neet", str);
    }
}
