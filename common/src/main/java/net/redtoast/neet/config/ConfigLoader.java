package net.redtoast.neet.config;

import net.minecraft.server.MinecraftServer;

import java.io.File;
import java.io.FileWriter;
import java.util.Scanner;

public class ConfigLoader {
    private static final ConfigurationTable serverConfigurationTable = new ConfigurationTable(new ConfigOption[]{
            new BooleanConfigOption(false, "print-to-console"),
            new BooleanConfigOption(false, "log-system-notifications")
    });

    public static Object getServerConfig(String key) {
        return serverConfigurationTable.getSetting(key);
    }

    public static void loadServerConfig(MinecraftServer server) {
        server.getFile("config").toFile().mkdir();
        File config = server.getFile("config").resolve("NEET-server.properties").toFile();
        serverConfigurationTable.reset();
        if (config.exists()){
            try {
                Scanner scanner = new Scanner(config);
                while (scanner.hasNextLine()) {
                    String line = scanner.nextLine();
                    if (!line.isEmpty() && line.charAt(0) != '#') {
                        String[] parts = line.split("=");
                        if (parts.length == 2) {
                            serverConfigurationTable.attemptPush(parts[0], parts[1]);
                        }
                    }
                }
                scanner.close();
            }catch (Exception ignored){}
        }else{
            try {
                config.createNewFile();
                FileWriter writer = new FileWriter(config, false);
                writer.write("""
                        #allows the default core print function to echo to the game console, meant for debugging
                        print-to-console = false
                        #allows NEET error / utility messages to print to console
                        log-system-notifications = false
                        """);
                writer.close();
            }catch (Exception ignored){}
        }
    }

    public static boolean doPrintToConsole() {
        return (boolean) getServerConfig("print-to-console");
    }

    public static boolean doLogging() {
        return (boolean) getServerConfig("print-to-console");
    }
}
