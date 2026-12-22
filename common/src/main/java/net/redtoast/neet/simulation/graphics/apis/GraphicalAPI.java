package net.redtoast.neet.simulation.graphics.apis;

import net.redtoast.neet.simulation.reflection.APIParser;
import net.redtoast.neet.simulation.computer.Computer;
import net.redtoast.neet.simulation.graphics.ScreenData;
import net.redtoast.neetapi.annotations.Neet;
import net.redtoast.neetapi.annotations.NeetNullable;
import net.redtoast.neetapi.interfaces.Neetable;
import net.redtoast.neetapi.parameterErrors.RangeArgumentError;
import net.redtoast.neetapi.values.NeetBytes;
import net.redtoast.neetapi.values.NeetException;
import net.redtoast.neetapi.values.NeetTable;
import net.redtoast.neetapi.values.NeetTuple;
import org.apache.commons.lang3.ArrayUtils;
import org.joml.Vector2i;

import java.util.Arrays;
import java.util.stream.IntStream;

import static java.lang.Math.round;

public class GraphicalAPI implements Neetable {
    private final Computer computer;
    private final int height;
    private final int width;
    /* Packed RGB color buffer */
    private int[] buffer;

    public GraphicalAPI(int sizeX, int sizeY, Computer computer) {
        this.width = sizeX;
        this.height = sizeY;
        this.computer = computer;
        buffer = new int[sizeX * sizeY];
    }

    public ScreenData copy() {
        return new ScreenData(Arrays.copyOf(buffer, buffer.length), new Vector2i(width, height));
    }

    public static int blend(int RGB, int RGBA) {
        int A = RGBA & 0xFF;
        RGBA >>= 8;
        int output = (int) (((RGBA & 0xFF0000L) * A + (RGB & 0xFF0000L) * (255-A)) / 255) & 0xFF0000;
        output |= ((RGBA & 0xFF00) * A + (RGB & 0xFF00) * (255-A)) / 255 & 0xFF00;
        return output | ((RGBA & 0xFF) * A + (RGB & 0xFF) * (255-A)) / 255 & 0xFF;
    }

    public static int pack(int red, int green, int blue, int alpha) {
        return (red << 24 & 0xFF000000) | (green << 16 & 0xFF0000) | (blue << 8 & 0xFF00) | (alpha & 0xFF);
    }

    @Neet
    public NeetTuple getSize() {
        return new NeetTuple(width, height);
    }

    @Neet
    public void writePixel(int x, int y, int red, int green, int blue, @NeetNullable Integer alpha) {
        if (0 > x || x >= width || 0 > y || y >= height) return;
        int RGBA = pack(red, green, blue, alpha == null ? 255 : alpha);
        if ((RGBA & 0x000000FF) == 255) buffer[x + y * width] = RGBA >> 8;
        buffer[x + y * width] = blend(buffer[x + y * width], RGBA);
    }

    @Neet
    public NeetTuple readPixel(int x, int y) {
        if (0 > x || x >= width) throw new RangeArgumentError(0, 0, width-1, x);
        if (0 > y || y >= height) throw new RangeArgumentError(1, 0, height-1, y);
        int RGB = buffer[x + y * width];
        return new NeetTuple(RGB & 0xFF0000 >> 16, RGB & 0xFF00 >> 8, RGB & 0xFF);
    }

    @Neet
    public void writeLine(int x1, int y1, int x2, int y2, int red, int green, int blue, @NeetNullable Integer alpha) {
        int dx = x2 - x1;
        int dy = y2 - y1;

        int step;
        if (Math.abs(dx) > Math.abs(dy))
            step = Math.abs(dx);
        else
            step = Math.abs(dy);

        float x_incr = (float) dx / step;
        float y_incr = (float) dy / step;

        float x = x1;
        float y = y1;

        for (int i = 0; i <= step; i++) {
            writePixel(round(x), round(y), red, green, blue, alpha);
            x += x_incr;
            y += y_incr;
        }
    }

    @Neet
    public void substitute(int red1, int green1, int blue1, int red2, int green2, int blue2) {
        int src = pack(red1, green1, blue1, 0) >> 8;
        int dest = pack(red2, green2, blue2, 0) >> 8;
        buffer = Arrays.stream(buffer).map((check) -> check == src ? dest : check).toArray();
    }

    public int[] readSector(int x1, int y1, int x2, int y2) {
        int width = x2 - x1 + 1;
        int height = y2 - y1 + 1;
        int[] scan = new int[width * height];
        int stop = y2 * this.width + x1;
        int y = 0;
        for (int i = y1 * this.width + x1; i <= stop; i += this.width) {
            System.arraycopy(buffer, i, scan, y, width);
            y += width;
        }
        return scan;
    }

    @Neet
    public NeetTable clone(int x1, int y1, int x2, int y2) {
        /* clean params*/
        if (x1 > x2) throw new NeetException("x2 must be larger then x1");
        if (y1 > y2) throw new NeetException("y2 must be larger then y1");
        if (x1 < 0) throw new RangeArgumentError(0, 0, width-1, x1);
        if (y1 < 0) throw new RangeArgumentError(1, 0, height-1, y1);
        if (x2 >= width) throw new RangeArgumentError(2, 0, width-1, x2);
        if (y2 >= height) throw new RangeArgumentError(3, 0, height-1, y2);
        /*copy area into new layer*/
        GraphicalAPI layer = new GraphicalAPI(x2 - x1 + 1, y2 - y1 + 1, computer);
        layer.buffer = readSector(x1, y1, x2, y2);
        return APIParser.TableizeAPI(layer, computer);
    }

    @Neet
    public NeetBytes readData(int x1, int y1, int x2, int y2) {
        /* clean params*/
        if (x1 > x2) throw new NeetException("x2 must be larger then x1");
        if (y1 > y2) throw new NeetException("y2 must be larger then y1");
        if (x1 < 0) throw new RangeArgumentError(0, 0, width-1, x1);
        if (y1 < 0) throw new RangeArgumentError(1, 0, height-1, y1);
        if (x2 >= width) throw new RangeArgumentError(2, 0, width-1, x2);
        if (y2 >= height) throw new RangeArgumentError(3, 0, height-1, y2);
        /*get area as a buffer*/
        byte[] data = ArrayUtils.toPrimitive(Arrays.stream(readSector(x1, y1, x2, y2)).mapMulti((value, ic) -> {
            for (int i = 16; i >= 0; i -= 8) {
                ic.accept(value >> i & 0xFF);
            }
            ic.accept(0xFF);
        }).mapToObj(I -> (byte) I).toArray(Byte[]::new));
        return new NeetBytes(data);
    }

    @Neet
    public void writeData(int x, int y, byte[] buffer, int width) {
        if (buffer.length%4!=0) throw new NeetException("Length of buffer must by dividable by 4");
        if ((buffer.length / 4)%width!=0) throw new NeetException("Length of buffer must by dividable by width");
        int height = buffer.length / width / 4;
        if (x < 0) throw new RangeArgumentError(0, 0, width-1, x);
        if (y < 0) throw new RangeArgumentError(1, 0, height-1, y);
        if (y + height > this.height || x + width > this.width) throw new NeetException("Draw call extends past valid bounds");
        /*read existing data and apply opacity*/
        int[] scan = readSector(x, y, x + width - 1, y + height - 1);
        int[] mapped = IntStream.range(0, buffer.length / 4).map(index -> {
            int byteIndex = index * 4;
            int r = buffer[byteIndex] & 0xFF;
            int g = buffer[byteIndex + 1] & 0xFF;
            int b = buffer[byteIndex + 2] & 0xFF;
            int alpha = buffer[byteIndex + 3] & 0xFF;
            if (alpha == 0xFF) return r << 16 | g << 8 | b;
            if (alpha == 0) return scan[index];
            return blend(scan[index], r << 24 | g << 16 | b << 8 | alpha);
        }).toArray();
        /*draw to internal buffer*/
        for (int i = 0; i < height; i++) {
            System.arraycopy(mapped, i * width, this.buffer, (y + i) * this.width + x, width);
        }
    }

    @Neet
    public void set() {
        buffer = new int[width * height];
    }

    @Neet
    public void set(int red, int green, int blue, @NeetNullable Integer alpha) {
        int RGBA = pack(red, green, blue, alpha == null ? 255 : alpha);
        if (RGBA==0xFF) {
            buffer = new int[width * height];
            return;
        }
        int A = RGBA & 0xFF;
        if (A == 255) Arrays.fill(buffer, RGBA>>8);
        buffer = Arrays.stream(buffer).map(RGB -> blend(RGB, RGBA)).toArray();
    }

    @Neet
    public void fill(int x1, int y1, int x2, int y2, int red, int green, int blue, @NeetNullable Integer alpha) {
        /* clean params*/
        if (x1 > x2) throw new NeetException("x2 must be larger then x1");
        if (y1 > y2) throw new NeetException("y2 must be larger then y1");
        if (x1 < 0) throw new RangeArgumentError(0, 0, width - 1, x1);
        if (y1 < 0) throw new RangeArgumentError(1, 0, height - 1, y1);
        if (x2 >= width) throw new RangeArgumentError(2, 0, width - 1, x2);
        if (y2 >= height) throw new RangeArgumentError(3, 0, height - 1, y2);
        int RGBA = pack(red, green, blue, alpha == null ? 255 : alpha);
        int width = x2 - x1 + 1;
        if ((RGBA & 0xFF) == 0xFF) {
            /*Create a row and copy it into the buffer*/
            int[] row = new int[width];
            Arrays.fill(row, RGBA>>8);
            for (int i = y1; i <= y2; i++) {
                System.arraycopy(row, 0, buffer, i * this.width + x1, width);
            }
        }else{
            /*scan and apply transparency*/
            int height = y2 - y1 + 1;
            int[] scan = readSector(x1, y1, x2, y2);
            int[] mapped = Arrays.stream(scan).map(RGB -> blend(RGB, RGBA)).toArray();
            for (int i = 0; i < height; i++) {
                System.arraycopy(mapped, i * width, buffer, (y1 + i) * this.width + x1, width);
            }
        }
    }

    @Neet
    public NeetTable createLayer(int sizex, int sizey){
        if (sizex<=0 || sizey<=0) throw new NeetException("Size cant be zero or less");
        return APIParser.TableizeAPI(new GraphicalAPI(sizex, sizey, computer), computer);
    }
}
