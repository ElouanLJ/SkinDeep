package fr.skindepth.skin;

import org.bukkit.Material;

/** Maps sampled skin RGB values to the closest vanilla colored block. */
public final class SkinBlockPalette {
    private SkinBlockPalette() { }

    private static final Entry[] COLORS = {
        e(Material.WHITE_CONCRETE, 207, 213, 214), e(Material.LIGHT_GRAY_CONCRETE, 125, 125, 115),
        e(Material.GRAY_CONCRETE, 55, 58, 62), e(Material.BLACK_CONCRETE, 8, 10, 15),
        e(Material.BROWN_CONCRETE, 96, 59, 31), e(Material.RED_CONCRETE, 142, 32, 32),
        e(Material.ORANGE_CONCRETE, 224, 97, 0), e(Material.YELLOW_CONCRETE, 241, 175, 21),
        e(Material.LIME_CONCRETE, 94, 168, 24), e(Material.GREEN_CONCRETE, 73, 91, 36),
        e(Material.CYAN_CONCRETE, 21, 119, 136), e(Material.LIGHT_BLUE_CONCRETE, 36, 137, 199),
        e(Material.BLUE_CONCRETE, 45, 47, 143), e(Material.PURPLE_CONCRETE, 100, 31, 156),
        e(Material.MAGENTA_CONCRETE, 169, 48, 159), e(Material.PINK_CONCRETE, 214, 101, 143),

        e(Material.WHITE_WOOL, 233, 236, 236), e(Material.LIGHT_GRAY_WOOL, 142, 142, 134),
        e(Material.GRAY_WOOL, 62, 68, 71), e(Material.BLACK_WOOL, 20, 21, 25),
        e(Material.BROWN_WOOL, 114, 71, 40), e(Material.RED_WOOL, 161, 39, 34),
        e(Material.ORANGE_WOOL, 240, 118, 19), e(Material.YELLOW_WOOL, 248, 198, 39),
        e(Material.LIME_WOOL, 112, 185, 25), e(Material.GREEN_WOOL, 84, 109, 27),
        e(Material.CYAN_WOOL, 21, 137, 145), e(Material.LIGHT_BLUE_WOOL, 58, 175, 217),
        e(Material.BLUE_WOOL, 53, 57, 157), e(Material.PURPLE_WOOL, 121, 42, 172),
        e(Material.MAGENTA_WOOL, 190, 68, 176), e(Material.PINK_WOOL, 237, 141, 172),

        e(Material.WHITE_TERRACOTTA, 209, 178, 161), e(Material.LIGHT_GRAY_TERRACOTTA, 135, 107, 98),
        e(Material.GRAY_TERRACOTTA, 57, 42, 35), e(Material.BLACK_TERRACOTTA, 37, 22, 16),
        e(Material.BROWN_TERRACOTTA, 77, 51, 36), e(Material.RED_TERRACOTTA, 143, 61, 47),
        e(Material.ORANGE_TERRACOTTA, 161, 83, 37), e(Material.YELLOW_TERRACOTTA, 186, 133, 35),
        e(Material.LIME_TERRACOTTA, 103, 117, 53), e(Material.GREEN_TERRACOTTA, 76, 83, 42),
        e(Material.CYAN_TERRACOTTA, 86, 91, 91), e(Material.LIGHT_BLUE_TERRACOTTA, 113, 108, 137),
        e(Material.BLUE_TERRACOTTA, 74, 59, 91), e(Material.PURPLE_TERRACOTTA, 118, 70, 86),
        e(Material.MAGENTA_TERRACOTTA, 149, 88, 108), e(Material.PINK_TERRACOTTA, 162, 78, 79)
    };

    public static Material closest(int argb) {
        int alpha = (argb >>> 24) & 0xFF;
        if (alpha == 0) return Material.WHITE_CONCRETE;
        int r = (argb >>> 16) & 0xFF;
        int g = (argb >>> 8) & 0xFF;
        int b = argb & 0xFF;
        Entry best = COLORS[0];
        long bestDistance = Long.MAX_VALUE;
        for (Entry entry : COLORS) {
            long dr = r - entry.red;
            long dg = g - entry.green;
            long db = b - entry.blue;
            long distance = 3 * dr * dr + 4 * dg * dg + 2 * db * db;
            if (distance < bestDistance) {
                bestDistance = distance;
                best = entry;
            }
        }
        return best.material;
    }

    private static Entry e(Material material, int red, int green, int blue) {
        return new Entry(material, red, green, blue);
    }

    private record Entry(Material material, int red, int green, int blue) { }
}
