package net.redtoast.neet.registry;

import net.minecraft.server.MinecraftServer;
import net.redtoast.neet.NativeLoader;
import net.redtoast.neet.simulation.language.LanguageGeneric;
import org.jetbrains.annotations.ApiStatus;

import java.util.ArrayList;

public class LanguageRegistry {
    private final static ArrayList<LanguageGeneric> registeredLanguages = new ArrayList<>();
    private static LanguageGeneric[] loadedLanguages = new LanguageGeneric[0];

    public static boolean registerLanguage(LanguageGeneric language) {
        if (NativeLoader.isUnloaded()) {
            if (registeredLanguages.stream().noneMatch((lang) -> lang.getName().equals(language.getName()))) {
                registeredLanguages.add(language);
            }
        }
        return false;
    }

    @ApiStatus.Internal
    public static void load(MinecraftServer server) {
        if (!registeredLanguages.isEmpty()) loadedLanguages = registeredLanguages.toArray(new LanguageGeneric[0]);
        loadedLanguages = NativeLoader.load(server.getResourceManager(), server.getFile("neet-binaries"), loadedLanguages);
        registeredLanguages.clear();
    }

    public static LanguageGeneric getLanguage(String language) {
        for (LanguageGeneric lang : loadedLanguages) {
            if (lang.getName().equalsIgnoreCase(language)) return lang;
        }
        return null;
    }
}
