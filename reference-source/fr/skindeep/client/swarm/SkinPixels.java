/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_2960
 *  org.jetbrains.annotations.Nullable
 */
package fr.skindeep.client.swarm;

import fr.skindeep.client.swarm.mc26.TextureReader;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.class_2960;
import org.jetbrains.annotations.Nullable;

public final class SkinPixels {
    private static final int RETRY_FRAMES = 30;
    private static final Map<class_2960, Image> CACHE = new HashMap<class_2960, Image>();
    private static final Map<class_2960, Integer> COOLDOWN = new HashMap<class_2960, Integer>();

    private SkinPixels() {
    }

    @Nullable
    public static Image get(class_2960 location) {
        Image image = CACHE.get(location);
        if (image != null) {
            return image;
        }
        int wait = COOLDOWN.getOrDefault(location, 0);
        if (wait > 0) {
            COOLDOWN.put(location, wait - 1);
            return null;
        }
        image = TextureReader.read(location);
        if (image != null) {
            CACHE.put(location, image);
            COOLDOWN.remove(location);
        } else {
            COOLDOWN.put(location, 30);
        }
        return image;
    }

    @Nullable
    public static Image getNow(class_2960 location) {
        Image image = CACHE.get(location);
        if (image != null) {
            return image;
        }
        image = TextureReader.read(location);
        if (image != null) {
            CACHE.put(location, image);
            COOLDOWN.remove(location);
        }
        return image;
    }

    public static void clear() {
        CACHE.clear();
        COOLDOWN.clear();
        TextureReader.clear();
    }

    public record Image(int width, int height, int[] argb) {
        public int at(float u, float v) {
            int x = Math.min(this.width - 1, Math.max(0, (int)(u * (float)this.width)));
            int y = Math.min(this.height - 1, Math.max(0, (int)(v * (float)this.height)));
            return this.argb[y * this.width + x];
        }

        @Nullable
        public static Image ifDrawn(int width, int height, int[] argb) {
            if (width <= 0 || height <= 0) {
                return null;
            }
            for (int pixel : argb) {
                if (pixel >>> 24 <= 0) continue;
                return new Image(width, height, argb);
            }
            return null;
        }
    }
}

