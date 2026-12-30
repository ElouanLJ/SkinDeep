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

    /**
     * Builds a 64x64 skin from EaglerXServer's ABGR8 pixel buffer.
     * Each pixel is stored as alpha, blue, green, red.
     */
    public static SkinTexture fromAbgr(byte[] pixels) {
        if (pixels == null || pixels.length != 64 * 64 * 4) {
            throw new IllegalArgumentException("La texture Eaglercraft doit contenir 64x64 pixels ABGR.");
        }
        BufferedImage image = new BufferedImage(64, 64, BufferedImage.TYPE_INT_ARGB);
        int[] colors = new int[64 * 64];
        for (int i = 0, offset = 0; i < colors.length; i++, offset += 4) {
            int alpha = pixels[offset] & 0xFF;
            int blue = pixels[offset + 1] & 0xFF;
            int green = pixels[offset + 2] & 0xFF;
            int red = pixels[offset + 3] & 0xFF;
            colors[i] = (alpha << 24) | (red << 16) | (green << 8) | blue;
        }
        image.setRGB(0, 0, 64, 64, colors, 0, 64);
        return new SkinTexture(image);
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