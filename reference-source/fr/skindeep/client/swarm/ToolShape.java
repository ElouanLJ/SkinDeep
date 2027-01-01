/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_2960
 *  org.jetbrains.annotations.Nullable
 */
package fr.skindeep.client.swarm;

import fr.skindeep.client.swarm.SkinPixels;
import fr.skindeep.power.ArmTool;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.Map;
import net.minecraft.class_2960;
import org.jetbrains.annotations.Nullable;

public final class ToolShape {
    private static final int GRID = 16;
    private static final int MIN_ALPHA = 128;
    private static final float SQRT2 = (float)Math.sqrt(2.0);
    private static final Map<ArmTool, ToolShape> CACHE = new EnumMap<ArmTool, ToolShape>(ArmTool.class);
    public final int count;
    public final float[] along;
    public final float[] across;
    public final int[] color;
    public final int[] cell;
    public final boolean[] head;
    public final float[] reach;
    public final float length;
    private final SkinPixels.Image image;

    @Nullable
    public static ToolShape of(ArmTool tool) {
        String name;
        switch (tool) {
            case PICKAXE: {
                String string = "diamond_pickaxe";
                break;
            }
            case AXE: {
                String string = "diamond_axe";
                break;
            }
            case SHOVEL: {
                String string = "diamond_shovel";
                break;
            }
            case HOE: {
                String string = "diamond_hoe";
                break;
            }
            case SWORD: {
                String string = "diamond_sword";
                break;
            }
            default: {
                String string = name = null;
            }
        }
        if (name == null) {
            return null;
        }
        SkinPixels.Image image = SkinPixels.getNow(ToolShape.texture(name));
        if (image == null) {
            return null;
        }
        ToolShape shape = CACHE.get((Object)tool);
        if (shape == null || shape.image != image) {
            shape = new ToolShape(image);
            CACHE.put(tool, shape);
        }
        return shape.count > 0 ? shape : null;
    }

    private static class_2960 texture(String name) {
        return class_2960.method_60656((String)("textures/item/" + name + ".png"));
    }

    private ToolShape(SkinPixels.Image image) {
        this.image = image;
        int[] cells = ToolShape.sample(image);
        int n = 0;
        for (int c : cells) {
            if (c == 0) continue;
            ++n;
        }
        this.count = n;
        this.along = new float[n];
        this.across = new float[n];
        this.color = new int[n];
        this.cell = new int[n];
        this.head = new boolean[n];
        this.reach = new float[n];
        float from = Float.MAX_VALUE;
        float to = -3.4028235E38f;
        int k = 0;
        for (int i = 0; i < cells.length; ++i) {
            if (cells[i] == 0) continue;
            int x = i % 16;
            int y = 15 - i / 16;
            this.cell[k] = i;
            this.color[k] = cells[i] & 0xFFFFFF;
            this.along[k] = (float)(x + y) / SQRT2;
            this.across[k] = (float)(y - x) / SQRT2;
            from = Math.min(from, this.along[k]);
            to = Math.max(to, this.along[k]);
            ++k;
        }
        this.length = Math.max(1.0f, to - from);
        float middle = 0.0f;
        int low = 0;
        for (k = 0; k < n; ++k) {
            int n2 = k;
            this.along[n2] = this.along[n2] - from;
            if (!(this.along[k] < this.length * 0.3f)) continue;
            middle += this.across[k];
            ++low;
        }
        middle = low > 0 ? middle / (float)low : 0.0f;
        int heads = 0;
        for (k = 0; k < n; ++k) {
            int n3 = k;
            this.across[n3] = this.across[n3] - middle;
            boolean bl = this.head[k] = (this.color[k] & 0xFF) >= (this.color[k] >> 16 & 0xFF) && this.along[k] > this.length * 0.2f;
            if (!this.head[k]) continue;
            ++heads;
        }
        if (heads == 0 || heads == n) {
            for (k = 0; k < n; ++k) {
                this.head[k] = this.along[k] > this.length * 0.55f;
            }
        }
        this.measureReach();
    }

    private void measureReach() {
        int k;
        float ca = 0.0f;
        float cc = 0.0f;
        float handle = 0.001f;
        int heads = 0;
        for (int k2 = 0; k2 < this.count; ++k2) {
            if (this.head[k2]) {
                ca += this.along[k2];
                cc += this.across[k2];
                ++heads;
                continue;
            }
            handle = Math.max(handle, this.along[k2]);
        }
        ca /= (float)Math.max(1, heads);
        cc /= (float)Math.max(1, heads);
        float far = 0.001f;
        for (k = 0; k < this.count; ++k) {
            if (!this.head[k]) {
                this.reach[k] = this.along[k] / handle;
                continue;
            }
            float a = this.along[k] - ca;
            float c = this.across[k] - cc;
            this.reach[k] = (float)Math.sqrt(a * a + c * c);
            far = Math.max(far, this.reach[k]);
        }
        for (k = 0; k < this.count; ++k) {
            if (!this.head[k]) continue;
            int n = k;
            this.reach[n] = this.reach[n] / far;
        }
    }

    private static int[] sample(SkinPixels.Image image) {
        int edge = Math.min(image.width(), image.height());
        int[] cells = new int[256];
        int step = Math.max(1, edge / 16);
        for (int cy = 0; cy < 16; ++cy) {
            for (int cx = 0; cx < 16; ++cx) {
                int x0 = cx * edge / 16;
                int y0 = cy * edge / 16;
                int r = 0;
                int g = 0;
                int b = 0;
                int solid = 0;
                int all = 0;
                for (int y = y0; y < Math.min(edge, y0 + step); ++y) {
                    for (int x = x0; x < Math.min(edge, x0 + step); ++x) {
                        ++all;
                        int p = image.argb()[y * image.width() + x];
                        if (p >>> 24 < 128) continue;
                        ++solid;
                        r += p >> 16 & 0xFF;
                        g += p >> 8 & 0xFF;
                        b += p & 0xFF;
                    }
                }
                if (solid * 2 < all || solid == 0) continue;
                cells[cy * 16 + cx] = 0xFF000000 | r / solid << 16 | g / solid << 8 | b / solid;
            }
        }
        return cells;
    }

    Integer[] fromHandle() {
        Integer[] order = new Integer[this.count];
        for (int k = 0; k < this.count; ++k) {
            order[k] = k;
        }
        Arrays.sort(order, (a, b) -> {
            int lb;
            if (this.head[a] != this.head[b]) {
                return this.head[a] ? 1 : -1;
            }
            int la = Math.round(this.along[a] * SQRT2);
            return la != (lb = Math.round(this.along[b] * SQRT2)) ? Integer.compare(la, lb) : Float.compare(this.across[a], this.across[b]);
        });
        return order;
    }
}

