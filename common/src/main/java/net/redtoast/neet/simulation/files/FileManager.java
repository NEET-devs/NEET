package net.redtoast.neet.simulation.files;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.world.level.storage.LevelResource;
import net.redtoast.neet.NEETCore;
import net.redtoast.neet.config.ConfigLoader;
import net.redtoast.neet.parsers.luaj.LuaJ;
import net.redtoast.neet.registry.LanguageRegistry;
import net.redtoast.neet.simulation.computer.Computer;
import net.redtoast.neet.simulation.language.NeetLanguage;
import org.apache.commons.compress.archivers.tar.TarArchiveInputStream;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.util.Optional;
import java.util.UUID;

public class FileManager {
    private static final Logger logger = LoggerFactory.getLogger("neet:file systems");
    private final Computer computer;
    private String language = null;
    private String bootPath = null;
    private UUID uuid = null;
    private Optional<String> tarPath = Optional.empty();
    private NeetFileSystem fileSystem = null;

    public FileManager(Computer computer) {
        this.computer = computer;
    }

    public void load(ComputerFileData data) {
        language = data.language();
        bootPath = data.bootPath();
        if (fileSystem == null) {
            uuid = data.uuid();
            tarPath = data.tarPath();
            Path computerPath = NEETCore.server.getWorldPath(LevelResource.ROOT).resolve("neet").resolve(uuid.toString()).toAbsolutePath();
            computerPath.toFile().mkdirs();
            if (data.tarPath().isEmpty()){
                fileSystem = new NeetFileSystem(computerPath, null, null);
            }else{
                File systemTable = NEETCore.server.getWorldPath(LevelResource.ROOT).resolve("neet").resolve(uuid.toString()+".ignore").toAbsolutePath().toFile();
                Optional<Resource> sourceTar = NEETCore.resourceManager.getResource(ResourceLocation.fromNamespaceAndPath("neet", data.tarPath().get()));
                if (sourceTar.isEmpty()) {
                    if (ConfigLoader.doLogging()) logger.error("Cant find tar file \"{}\" for disk {}", data.tarPath().get(), uuid);
                    fileSystem = new NeetFileSystem(computerPath, null, null);
                    return;
                }
                fileSystem = new NeetFileSystem(computerPath, systemTable, () -> {
                    try {
                        return new TarArchiveInputStream(sourceTar.get().open());
                    } catch (IOException e) {
                        throw new RuntimeException(e);
                    }
                });
            }
        }
    }

    public void unload() {
        language = null;
        bootPath = null;
        uuid = null;
        tarPath = Optional.empty();
        fileSystem = null;
    }

    public Optional<ComputerFileData> getData() {
        return isLoaded() ? Optional.of(new ComputerFileData(language, bootPath, uuid, tarPath)) : Optional.empty();
    }

    public NeetLanguage getLanguage() {
        NeetLanguage languageInst = LanguageRegistry.getLanguage(language);
        if (languageInst==null) {
            if (ConfigLoader.doLogging()) logger.error("File system {} configured for language \'{}\', which isn't loaded, defaulting to LuaJ", uuid, language);
            languageInst = LuaJ.INSTANCE;
        }
        return languageInst;
    }

    public boolean isLoaded() {
        return fileSystem != null;
    }

    public NeetFileSystem getFileSystem() {
        return fileSystem;
    }

    public void setLanguage(NeetLanguage language) {
        this.language = language.getName();
        computer.queueSave();
    }

    public String getBootPath() {
        return bootPath;
    }

    public void setBootPath(String bootPath) {
        this.bootPath = bootPath;
        computer.queueSave();
    }

    public UUID getUuid() {
        return uuid;
    }
}
