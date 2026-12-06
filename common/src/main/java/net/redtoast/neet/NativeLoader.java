package net.redtoast.neet;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.redtoast.neet.simulation.language.LanguageGeneric;
import org.apache.commons.io.FileUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedList;
import java.util.Map;

public class NativeLoader {
    public static final Logger logger = LoggerFactory.getLogger("NEET Native Loader");
    public static final String os = System.getProperty("os.name").toLowerCase().replaceAll(" ", "_");
    public static final String arch = System.getProperty("os.arch").toLowerCase().replaceAll(" ", "_");
    private static final String extension = getExtension();
    private static ResourceManager resourceManager;
    private static boolean unloaded = true;

    public static LanguageGeneric[] load(ResourceManager resourceManager, Path binaries, LanguageGeneric[] languages) {
        if (unloaded) {
            NativeLoader.resourceManager = resourceManager;
            if (!binaries.toFile().isDirectory()) FileUtils.deleteQuietly(binaries.toFile());
            binaries.toFile().mkdir();
            LinkedList<String> claimedFiles = new LinkedList<>();
            LinkedList<LanguageGeneric> loadedLanguages = new LinkedList<>();
            logger.info("Started loading languages:");
            for (LanguageGeneric language : languages) {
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
            return loadedLanguages.toArray(new LanguageGeneric[]{});
        }
        return languages;
    }

    public static boolean isUnloaded() {
        return unloaded;
    }

    private static void clearBinaries(LanguageGeneric language, Path binaries) {
        for (String path : language.getNatives()) FileUtils.deleteQuietly(binaries.resolve(path+extension).toFile());
    }

    private static boolean hasBinaries(LanguageGeneric language, Path binaries) {
        for (String path : language.getNatives()) if (!binaries.resolve(path+extension).toFile().isFile()) return false;
        return true;
    }

    private static boolean pullLanguage(LanguageGeneric language, ResourceManager resourceManager, Path binaries) {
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

    private static boolean loadLanguage(LanguageGeneric language, ResourceManager resourceManager, Path binaries) {
        if (pullLanguage(language, resourceManager, binaries)) {
            if (loadNatives(language, binaries) && testLanguage(language)){
                return true;
            }else{
                clearBinaries(language, binaries);
                logger.info("Failed first try to load \"{}\", reloading and trying again", language.getName());
                if (pullLanguage(language, resourceManager, binaries)) {
                    if (loadNatives(language, binaries) && testLanguage(language)){
                        return true;
                    }else{
                        logger.error("Failing to load \"{}\", skipping", language.getName());
                    }
                }else{
                    logger.warn("Language \"{}\" already in working directory, but unloadable and source absent, skipping", language.getName());
                }
            }
        }else{
            logger.warn("Failed to find version of language \"{}\" that works on machine {}-{}, skipping language", language.getName(), os, arch);
        }
        return false;
    }

    private static boolean testLanguage(LanguageGeneric language) {
        try {
            return language.testLoaded();
        }catch (Throwable e) {
            logger.error("\"{}\" failed unit test, see error:\n{}", language.getName(), generateJavaErrorLog(e));
            return false;
        }
    }

    private static boolean loadNatives(LanguageGeneric language, Path binaries) {
        try {
            for (String path : language.getNatives()) System.load(binaries.resolve(path+extension).toAbsolutePath().toString());
            return true;
        }catch (Throwable e) {
            logger.error("Failed to load \"{}\" natives, see error:\n{}", language.getName(), generateJavaErrorLog(e));
            return false;
        }
    }

    private static boolean getLanguage(LanguageGeneric language, ResourceManager resourceManager, Path binaries) {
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

    public static String getBios(LanguageGeneric language){
        try {
            return new String(resourceManager.getResource(ResourceLocation.fromNamespaceAndPath("neet", "biosfiles/"+language.getBiosFile())).get().open().readAllBytes());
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

    //TODO move somewhere more appropriate
    public static String generateJavaErrorLog(Throwable error){
        StringBuilder builder = new StringBuilder();
        int interations = 0;
        ArrayList<String> glossary = new ArrayList<>();
        Throwable buffer = error;
        while (buffer!=null) {
            /*write individual error and message*/
            builder.append(interations==0 ? '-' : '>');
            builder.append(':');
            builder.append(buffer.getClass().getName());
            if (buffer.getMessage()!=null){
                builder.append("\n  [ ");
                builder.append(buffer.getMessage());
                builder.append(" ]");
            }

            /*appends stack trace*/
            int stackNumber = 0;
            for (StackTraceElement trace : buffer.getStackTrace()){
                stackNumber++;
                builder.append("\n    ");
                builder.append(stackNumber);
                builder.append(": [");
                builder.append(trace.getLineNumber());
                builder.append("] ");
                builder.append(trace.getClassName());
                builder.append('.');
                builder.append(trace.getMethodName());
                if (trace.getFileName()!=null){
                    builder.append(" [");
                    builder.append(trace.getFileName());
                    if (trace.getLineNumber()>0){
                        builder.append(':');
                        builder.append(trace.getLineNumber());
                    }
                    builder.append(']');
                }
            }
            if (stackNumber==0) builder.append("\n    0: No Valid Stack Trace Available!");
            builder.append('\n');

            /*add class to glossary in reverse order to simplify printing later*/
            glossary.add(0,"  " + (interations + 1) + ':' + buffer.getClass().getName() + '\n');

            /*shift through the error stack*/
            interations++;
            buffer = buffer.getCause();
        }

        /*prepend glossary to string builder*/
        if (glossary.size()>1){
            String title = "Glossary:\n";
            builder.insert(0, new char[]{'\n','\n'}, 0 , 2);
            for (String entry : glossary){
                builder.insert(0, entry.toCharArray(), 0, entry.length());
            }
            builder.insert(0, title.toCharArray(), 0, title.length());
        }

        return "Stack Trace:\n" + builder;
    }
}
