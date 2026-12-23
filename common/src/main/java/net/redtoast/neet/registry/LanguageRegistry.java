package net.redtoast.neet.registry;

import net.minecraft.server.MinecraftServer;
import net.redtoast.neet.NativeLoader;
import net.redtoast.neet.simulation.language.NeetLanguage;
import org.jetbrains.annotations.ApiStatus;

import java.util.ArrayList;
import java.util.Arrays;

public class LanguageRegistry {
    private final static ArrayList<NeetLanguage> registeredLanguages = new ArrayList<>();
    private static NeetLanguage[] loadedLanguages = new NeetLanguage[0];

    public static boolean registerLanguage(NeetLanguage language) {
        if (NativeLoader.isUnloaded()) {
            if (registeredLanguages.stream().noneMatch((lang) -> lang.getName().equals(language.getName()))) {
                registeredLanguages.add(language);
            }
        }
        return false;
    }

    @ApiStatus.Internal
    public static void load(MinecraftServer server) {
        if (!registeredLanguages.isEmpty()) loadedLanguages = registeredLanguages.toArray(new NeetLanguage[0]);
        loadedLanguages = NativeLoader.load(server.getResourceManager(), server.getFile("neet-binaries"), loadedLanguages);
        registeredLanguages.clear();
    }

    public static NeetLanguage getLanguage(String language) {
        for (NeetLanguage lang : loadedLanguages) {
            if (lang.getName().equalsIgnoreCase(language)) return lang;
        }
        return null;
    }

    public static String[] getLanguages() {
        return Arrays.stream(loadedLanguages).map(NeetLanguage::getName).sorted().toArray(String[]::new);
    }
}
