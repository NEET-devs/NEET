package net.redtoast.neet.simulation.files;

import net.redtoast.neet.NativeLoader;
import net.redtoast.neetapi.values.NeetException;
import org.apache.commons.compress.archivers.tar.TarArchiveEntry;
import org.apache.commons.compress.archivers.tar.TarArchiveInputStream;
import org.apache.commons.io.FileUtils;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.io.*;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.Supplier;

public class NeetFileSystem {
    private final Path realPath;
    private final @Nullable File systemTableFile;
    private final @Nullable Supplier<TarArchiveInputStream> sourceArchiveGenerator;
    private List<String> excludedRomPaths = new ArrayList<>();

    public NeetFileSystem(@NotNull Path realPath, @Nullable File systemTableFile, @Nullable Supplier<TarArchiveInputStream> sourceArchiveGenerator) {
        this.realPath = realPath;
        this.systemTableFile = systemTableFile;
        this.sourceArchiveGenerator = sourceArchiveGenerator;

        if (systemTableFile != null && sourceArchiveGenerator != null && systemTableFile.exists()) {
            try (FileInputStream reader = new FileInputStream(systemTableFile)) {
                excludedRomPaths = new ArrayList<>(Arrays.stream(new String(reader.readAllBytes()).split("\n")).toList());
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }

        if (excludedRomPaths.size()==1 && excludedRomPaths.getFirst().equals("*")) excludedRomPaths = List.of("");
    }

    public static String resolve(String path) {
        if (path.matches("[/\\\\][/\\\\]")) throw new NeetException("Path cant have double slashes");
        int length = path.length();
        while (true) {
            path=path.replaceAll("([^/\\\\]*?[/\\\\]\\.\\.[/\\\\])|(?<=[/\\\\])\\.[/\\\\]", "");
            if (path.length() == length)
                break;
            else
                length = path.length();
        }
        StringBuilder builder = new StringBuilder();
        for (String block : path.split("[/\\\\]")) {
            if (block.isEmpty()) {
                continue;
            }
            if (block.equals("..")) throw new NeetException("Path cant contain unresolvable escape sequences");
            if (
                    !block.matches("[A-Za-z0-9!#$%&'()+,\\-.;=@_\\[\\]^`~{} ]*") ||
                            block.startsWith(" ") ||
                            block.matches(".*[. ]$")
            ) throw new NeetException("Invalid characters in path");
            builder.append('/');
            if (NativeLoader.caseInsensitive) {
                for (char character : block.toCharArray()) {
                    if (character == '^' || Character.isUpperCase(character)) {
                        builder.append('^');
                    }
                    builder.append(character);
                }
            } else {
                builder.append(block);
            }
        }
        if (builder.isEmpty()) return "/";
        return builder.toString();
    }

    private static String decodePath(String path) {
        if (NativeLoader.caseInsensitive) {
            StringBuilder builder = new StringBuilder();
            boolean keep = false;
            for (char character : path.toCharArray()) {
                if (keep) {
                    builder.append(character);
                    keep = false;
                    continue;
                }
                if (character == '^')
                    keep = true;
                else
                    builder.append(character);
            }
            return builder.toString();
        }
        return path;
    }

    public boolean exists(String path) {
        if (realPath.resolve(path).toFile().exists())
            return true;
        else
            return getArchiveEntry(path) != null;
    }

    public boolean isDirectory(String path) {
        if (realPath.resolve(path).toFile().isDirectory())
            return true;
        else
            return getArchiveEntry(path) instanceof TarArchiveEntry entry && entry.isDirectory();
    }

    public boolean isFile(String path) {
        if (realPath.resolve(path).toFile().isFile())
            return true;
        else
            return getArchiveEntry(path) instanceof TarArchiveEntry entry && entry.isFile();
    }

    public void delete(String path) {
        if (path.equals("/")) {
            try {
                FileUtils.cleanDirectory(realPath.toFile());
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
            if (excludedRomPaths != null) {
                excludedRomPaths = List.of("");
                try (FileWriter writer = new FileWriter(systemTableFile)) {
                    writer.write("*");
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }
            }
            return;
        }
        FileUtils.deleteQuietly(realPath.resolve(path).toFile());
        if (getArchiveEntry(path) != null) {
            for (int i = excludedRomPaths.size()-1; i >= 0; i--) {
                if (path.startsWith(excludedRomPaths.get(i).substring(0, excludedRomPaths.get(i).length()-1))) excludedRomPaths.remove(i);
            }
            excludedRomPaths.add(path);
            try (FileWriter writer = new FileWriter(systemTableFile)) {
                for (int i = 0; i < excludedRomPaths.size(); i++) {
                    writer.write((i==0 ? "" : "\n") + excludedRomPaths.get(i));
                }
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }
    }

    public String[] getChildren(String path) {
        List<String> children = new ArrayList<>();
        if (realPath.resolve(path).toFile().exists()) {
            if (realPath.resolve(path).toFile().isDirectory()) throw new NeetException("Path must be a directory");
            int length = realPath.resolve(path).toFile().toString().length();
            for (File file : realPath.resolve(path).toFile().listFiles()) {
                children.add(decodePath(file.toString().substring(length)));
            }
        }
        if (sourceArchiveGenerator == null || systemTableFile == null) {
//            if (path.equals("/")){
//                TarArchiveEntry entry;
//                TarArchiveInputStream archive = sourceArchiveGenerator.get();
//                try{
//                    while ((entry = archive.getNextEntry()) != null) {
//                        String filepath = entry.getName();
//                        String[] bits = filepath.split("/");
//                        if (bits.length == 1) {
//                            boolean exists = true;
//                            for (String exclusion : excludedRomPaths)
//                                if (path.startsWith(exclusion.substring(0, exclusion.length() - 1))) {
//                                    exists = false;
//                                    break;
//                                }
//                            if (exists && !children.contains("/"+bits[0])) {
//                                children.add(bits[0]);
//                            }
//                        }
//                    }
//                } catch (IOException e) {
//                    throw new RuntimeException(e);
//                }
//            }else{
//                if (getArchiveEntry(path) instanceof TarArchiveEntry entry) {
//                    if (!entry.isDirectory()) throw new NeetException("Path must be a directory");
//                    TarArchiveEntry entry;
//                    TarArchiveInputStream archive = sourceArchiveGenerator.get();
//                    try{
//                        while ((entry = archive.getNextEntry()) != null) {
//                            String filepath = entry.getName();
//                            String[] bits = filepath.split("/");
//                            if (bits.length == 1) {
//                                boolean exists = true;
//                                for (String exclusion : excludedRomPaths)
//                                    if (path.startsWith(exclusion.substring(0, exclusion.length() - 1))) {
//                                        exists = false;
//                                        break;
//                                    }
//                                if (exists && !children.contains("/"+bits[0])) {
//                                    children.add(bits[0]);
//                                }
//                            }
//                        }
//                    } catch (IOException e) {
//                        throw new RuntimeException(e);
//                    }
//                }
//            }
        }
        throw new NeetException("Path must exist");
    }

    private @Nullable TarArchiveEntry getArchiveEntry(String path) {
        if (sourceArchiveGenerator == null || systemTableFile == null) return null;
        path = decodePath(path).substring(1);
        for (String exclusion : excludedRomPaths)
            if (path.startsWith(exclusion.substring(0, exclusion.length()-1))) return null;
        TarArchiveEntry entry;
        TarArchiveInputStream archive = sourceArchiveGenerator.get();
        try{
            while ((entry = archive.getNextEntry()) != null) {
                String filepath = entry.getName();
                if (filepath.charAt(filepath.length()-1)=='/') filepath = filepath.substring(0, filepath.length()-2);
                if (filepath.equals(path))
                    return entry;
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        return null;
    }
}
