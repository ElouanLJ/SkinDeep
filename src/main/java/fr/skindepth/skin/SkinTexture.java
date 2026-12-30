package fr.skindepth.skin;

import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;

/** Immutable pixel data for a classic 64x64 or legacy 64x32 Minecraft skin. */
public final class SkinTexture {
    private final int width;
    private final int height;
    private final int[] argb;

    SkinTexture(BufferedImage image) {
        this.width = image.getWidth();
        this.height = image.getHeight();
        this.argb = image.getRGB(0, 0, width, height, null, 0, width);
    }

    public int width() { return width; }
    public int height() { return height; }

    public int argbAt(int x, int y) {
        if (x < 0 || x >= width || y < 0 || y >= height) {
            throw new IndexOutOfBoundsException("Pixel hors texture : " + x + "," + y);
        }
        return argb[y * width + x];
    }

    public boolean isOpaque(int x, int y) {
        return ((argbAt(x, y) >>> 24) & 0xFF) != 0;
    }

    public int opaquePixelCount() {
        int count = 0;
        for (int pixel : argb) if (((pixel >>> 24) & 0xFF) != 0) count++;
        return count;
    }

    public List<SkinPixel> opaquePixels() {
        List<SkinPixel> pixels = new ArrayList<>();
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int color = argb[y * width + x];
                if (((color >>> 24) & 0xFF) != 0) pixels.add(new SkinPixel(x, y, color));
            }
        }
        return List.copyOf(pixels);
    }
}
