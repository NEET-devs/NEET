package net.redtoast.neet.simulation.files;

import net.redtoast.neet.simulation.reflection.NeetParameters;
import net.redtoast.neet.simulation.reflection.ParameterBuilder;
import net.redtoast.neet.simulation.computer.Computer;
import net.redtoast.neetapi.annotations.Neet;
import net.redtoast.neetapi.annotations.NeetNullable;
import net.redtoast.neetapi.interfaces.NeetAPI;
import net.redtoast.neetapi.values.NeetException;
import net.redtoast.neetapi.values.NeetFunction;
import net.redtoast.neetapi.values.NeetValue;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.Optional;

public class FilesAPI implements NeetAPI {
    private final FileManager manager;
    private final NeetFileSystem fileSystem;

    public FilesAPI(Computer computer) {
        manager = computer.getFileManager();
        fileSystem = manager.getFileSystem();
    }

    @Neet
    public boolean exists(String path) {
        return fileSystem.exists(NeetFileSystem.resolve(path));
    }

    @Neet
    public boolean isFile(String path) {
        return fileSystem.isFile(NeetFileSystem.resolve(path));
    }

    @Neet
    public boolean isDirectory(String path) {
        return fileSystem.isDirectory(NeetFileSystem.resolve(path));
    }

    @Neet
    public void delete(String path) {
        fileSystem.delete(NeetFileSystem.resolve(path));
    }

    @Neet
    public String[] listFiles(String path) {
        return fileSystem.getChildren(NeetFileSystem.resolve(path));
    }

    @Neet
    public NeetFunction getReader(String path) {
        return new ReadFunction(fileSystem.getReadStream(NeetFileSystem.resolve(path)));
    }

    @Neet
    public NeetFunction getWriter(String path, @NeetNullable Boolean append) {
        if (append == null) append = false;
        return new WriteFunction(append ? fileSystem.getAppendStream(NeetFileSystem.resolve(path)) : fileSystem.getWriteStream(NeetFileSystem.resolve(path)));
    }

    public static class ReadFunction extends NeetFunction {
        InputStream stream;
        boolean closed = false;

        public ReadFunction(InputStream stream) {
            this.stream = stream;
        }

        @Override
        public NeetValue call(NeetValue[] parameters) {
            if (closed) return NeetValue.of(-1);
            Optional<String> error = NeetParameters.empty().canCast(parameters, null);
            if (error.isPresent()) return new NeetException(error.get());
            try {
                int i = stream.read();
                if (i == -1) {
                    closed = true;
                    stream.close();
                }
                return NeetValue.of(i);
            } catch (IOException e) {
                return new NeetException(e.getMessage());
            }
        }
    }

    public static class WriteFunction extends NeetFunction {
        private static final NeetParameters handlerParameters = new ParameterBuilder(int.class, ParameterBuilder.RANGEFILTER(-1, 255)).build();
        OutputStream stream;
        boolean closed = false;

        public WriteFunction(OutputStream stream) {
            this.stream = stream;
        }

        @Override
        public NeetValue call(NeetValue[] parameters) {
            if (closed) return new NeetException("Write header closed");
            Optional<String> error = handlerParameters.canCast(parameters, null);
            if (error.isPresent()) return new NeetException(error.get());
            try {
                int i = parameters[0].toInt();
                if (i == -1) {
                    stream.close();
                    closed = true;
                }else{
                    stream.write(i);
                }
            } catch (IOException e) {
                return new NeetException(e.getMessage());
            }
            return NeetValue.NULL();
        }
    }

    @Override
    public String getLabel() {
        return "files";
    }
}
