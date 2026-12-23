package net.redtoast.neet.simulation.computer;

import net.redtoast.neet.registry.LanguageRegistry;
import net.redtoast.neet.simulation.files.NeetFileSystem;
import net.redtoast.neet.simulation.language.NeetLanguage;
import net.redtoast.neetapi.annotations.Neet;
import net.redtoast.neetapi.interfaces.NeetAPI;
import net.redtoast.neetapi.values.NeetException;

public class ComputerAPI implements NeetAPI {
    private final Computer computer;

    public ComputerAPI(Computer computer) {
        this.computer = computer;
    }

    @Neet
    public String getMachineType() {
        return computer.getConfig().modelName();
    }

    @Neet
    public String getMachineUUID() {
        return computer.getUuid().toString();
    }

    @Neet
    public double getUnixTime() {
        return System.currentTimeMillis() / 1000d;
    }

    @Neet
    public double getTimeExecuted() {
        return computer.getStateManager().getTimeExecuted() / 1000d;
    }

    @Neet
    public void shutdown() {
        computer.stop();
    }

    @Neet
    public void crash(String message) {
        computer.crash(message);
    }

    @Neet
    public void reboot() {
        computer.reboot();
    }

    @Neet
    public void setBootPath(String bootPath) {
        computer.getFileManager().setBootPath(NeetFileSystem.decodePath(NeetFileSystem.resolve(bootPath)));
    }

    @Neet
    public String getBootPath() {
        return computer.getFileManager().getBootPath();
    }

    @Neet
    public String getLanguage() {
        return computer.getThread().getLang().getName();
    }

    @Neet
    public void setLanguage(String language) {
        NeetLanguage languageInst = LanguageRegistry.getLanguage(language);
        if (languageInst == null) throw new NeetException("Language \""+language+"\" not found");
        computer.getFileManager().setLanguage(languageInst);
    }

    @Neet
    public String[] getLoadedLanguages() {
        return LanguageRegistry.getLanguages();
    }

    @Override
    public String getLabel() {
        return "computer";
    }
}
