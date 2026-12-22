package net.redtoast.neet;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.redtoast.neet.simulation.language.NeetLanguage;
import org.apache.commons.io.FileUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.LinkedList;
import java.util.Map;

import static net.redtoast.neet.simulation.reflection.APIParser.generateJavaErrorLog;

public class NativeLoader {
    public static final Logger logger = LoggerFactory.getLogger("NEET Native Loader");
    public static final String os = System.getProperty("os.name").toLowerCase().replaceAll(" ", "_");
    public static final String arch = System.getProperty("os.arch").toLowerCase().replaceAll(" ", "_");
    public static boolean caseInsensitive = isCaseInsensitive();
    private static final String extension = getExtension();
    private static boolean unloaded = true;

    public static NeetLanguage[] load(ResourceManager resourceManager, Path binaries, NeetLanguage[] languages) {
        if (unloaded) {
            FileUtils.deleteQuietly(binaries.toFile());
            binaries.toFile().mkdir();
            LinkedList<String> claimedFiles = new LinkedList<>();
            LinkedList<NeetLanguage> loadedLanguages = new LinkedList<>();
            logger.info("Started loading languages:");
            for (NeetLanguage language : languages) {
                if (loadLanguage(language, resourceManager, binaries)) {
                    for (String path : language.getNatives()) claimedFiles.add(path+extension);
                    loadedLanguages.add(language);
                }
            }
            for (File file : binaries.toFile().listFiles()) {
                if (!claimedFiles.contains(file.getName())) {
                    logger.info("Found unclaimed file \"{}\" in working directory, destroying", file.getName());
                    FileUtils.deleteQuietly(file);
                }
            }
            logger.info("Loading finished with {} languages successfully loaded", loadedLanguages.size());
            unloaded = false;
            return loadedLanguages.toArray(new NeetLanguage[]{});
        }
        return languages;
    }

    public static boolean isUnloaded() {
        return unloaded;
    }

    private static void clearBinaries(NeetLanguage language, Path binaries) {
        for (String path : language.getNatives()) FileUtils.deleteQuietly(binaries.resolve(path+extension).toFile());
    }

    private static boolean hasBinaries(NeetLanguage language, Path binaries) {
        for (String path : language.getNatives()) if (!binaries.resolve(path+extension).toFile().isFile()) return false;
        return true;
    }

    private static boolean pullLanguage(NeetLanguage language, ResourceManager resourceManager, Path binaries) {
        if (hasBinaries(language, binaries)) {
            return true;
        } else {
            logger.info("Pulling binaries for \"{}\" into working directory", language.getName());
            clearBinaries(language, binaries);
            if (getLanguage(language, resourceManager, binaries)) {
                return true;
            }else{
                clearBinaries(language, binaries);
                return false;
            }
        }
    }

    private static boolean loadLanguage(NeetLanguage language, ResourceManager resourceManager, Path binaries) {
        if (pullLanguage(language, resourceManager, binaries)) {
            if (loadNatives(language, binaries) && testLanguage(language)){
                return true;
            }else{
//                clearBinaries(language, binaries);
//                logger.info("Failed first try to load \"{}\", reloading and trying again", language.getName());
//                if (pullLanguage(language, resourceManager, binaries)) {
//                    if (loadNatives(language, binaries) && testLanguage(language)){
//                        return true;
//                    }else{
                        logger.error("Failing to load \"{}\", skipping", language.getName());
//                    }
//                }else{
//                    logger.warn("Language \"{}\" already in working directory, but unloadable and source absent, skipping", language.getName());
//                }
            }
        }else{
            logger.warn("Failed to find version of language \"{}\" that works on machine {}-{}, skipping language", language.getName(), os, arch);
        }
        return false;
    }

    private static boolean testLanguage(NeetLanguage language) {
        try {
            return language.testLoaded();
        }catch (Throwable e) {
            logger.error("\"{}\" failed unit test, see error:\n{}", language.getName(), generateJavaErrorLog(e));
            return false;
        }
    }

    private static boolean loadNatives(NeetLanguage language, Path binaries) {
        try {
            for (String path : language.getNatives()) System.load(binaries.resolve(path+extension).toAbsolutePath().toString());
            return true;
        }catch (Throwable e) {
            logger.error("Failed to load \"{}\" natives, see error:\n{}", language.getName(), generateJavaErrorLog(e));
            return false;
        }
    }

    private static boolean getLanguage(NeetLanguage language, ResourceManager resourceManager, Path binaries) {
        if (resourceManager.getResource(ResourceLocation.fromNamespaceAndPath("neet", "biosfiles/"+language.getBiosFile())).isEmpty()) {
            logger.error("Cant find bios file for \"{}\", cant pull language", language.getName());
            return false;
        }
        boolean movedSuccessfuly = true;
        for (String path : language.getNatives()) if (!getFile(path, resourceManager, binaries)) movedSuccessfuly = false;
        return movedSuccessfuly;
    }

    private static boolean getFile(String filename, ResourceManager resourceManager, Path binaries) {
        Map<ResourceLocation, Resource> files = resourceManager.listResources("binaries", arg -> {
            if (arg.toString().matches("^neet:binaries\\/[a-z_0-1\\.]*?-[a-z0-9_\\.]*?\\/"+filename+"\\."+extension.substring(1)+'$')) {
                String[] bits = arg.toString().split("/");
                String[] candidates = bits[1].split("-");
                String[] osCandidates = candidates[0].split("\\.");
                String[] archCandidates = candidates[1].split("\\.");
                if (Arrays.stream(osCandidates).noneMatch(os::startsWith)) return false;
                return Arrays.asList(archCandidates).contains(arch);
            }
            return false;
        });
        switch (files.size()) {
            case 0 -> {
                return false;
            }
            case 1 -> {
                try {
                    FileOutputStream outputStream = new FileOutputStream(binaries.resolve(filename+extension).toFile(), false);
                    outputStream.write(files.values().iterator().next().open().readAllBytes());
                    outputStream.close();
                    return true;
                } catch (IOException e) {
                    logger.error("Failed to copy  \"{}{}\" to working directory, see error:\n{}", filename, extension, generateJavaErrorLog(e));
                    return false;
                }
            }
            default -> {
                logger.warn("Duplicate valid binary found \"{}{}\", binaries invalidated", filename, extension);
                return false;
            }
        }
    }

    public static String getBios(NeetLanguage language){
        try {
            return new String(NeetCore.resourceManager.getResource(ResourceLocation.fromNamespaceAndPath("neet", "biosfiles/"+language.getBiosFile())).get().open().readAllBytes());
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private static String getExtension() {
        if (os.startsWith("linux")) return ".so";
        if (os.startsWith("window")) return ".dll";
        if (os.startsWith("mac")) return ".dylib";
        return ".@#$%^&";
    }

    private static boolean isCaseInsensitive(){
        return !os.startsWith("linux");
    }
}
