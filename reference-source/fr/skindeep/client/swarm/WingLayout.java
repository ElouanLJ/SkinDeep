/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  it.unimi.dsi.fastutil.ints.Int2ObjectMap
 *  it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap
 *  net.minecraft.class_3532
 */
package fr.skindeep.client.swarm;

import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import java.util.Arrays;
import net.minecraft.class_3532;

public final class WingLayout {
    public static final byte PRIMARY = 0;
    public static final byte SECONDARY = 1;
    public static final byte COVERT = 2;
    public static final byte EDGE = 3;
    public static final float HUMERUS = 0.4f;
    public static final float FOREARM = 0.48f;
    public static final float HAND = 0.52f;
    public static final float BONE = 1.4f;
    public static final float PIXEL = 0.05859375f;
    private static final Int2ObjectMap<WingLayout> BY_COUNT = new Int2ObjectOpenHashMap();
    public final float spacing;
    public int count;
    public float[] u = new float[0];
    public float[] along = new float[0];
    public float[] length = new float[0];
    public float[] across = new float[0];
    public float[] depth = new float[0];
    public float[] fan = new float[0];
    public float[] fold = new float[0];
    public float[] bend = new float[0];
    public float[] reach = new float[0];
    public byte[] layer = new byte[0];
    public int[] color = new int[0];

    public static WingLayout forVoxels(int voxels) {
        WingLayout cached = (WingLayout)BY_COUNT.get(voxels);
        if (cached != null) {
            return cached;
        }
        WingLayout layout = new WingLayout(0.05859375f);
        for (float d = 0.05859375f; layout.count < voxels && d > 0.01f; d *= 0.97f) {
            layout = new WingLayout(d);
        }
        BY_COUNT.put(voxels, (Object)layout);
        return layout;
    }

    private WingLayout(float d) {
        float len;
        float at;
        int i;
        this.spacing = d;
        int edgeSteps = Math.max(2, Math.round(1.4f / d));
        for (i = 0; i < edgeSteps; ++i) {
            at = ((float)i + 0.5f) / (float)edgeSteps;
            this.addFeather((byte)3, at, 2.0f * d, 1, 1.5708f, -1.5708f + 0.1f * at, 0.0f, 1.4f * d, 16768140, 16774361, at);
        }
        for (i = 0; i < 16; ++i) {
            at = 0.02f + 0.9f * (float)i / 15.0f;
            len = 0.2f + 0.13f * class_3532.method_15374((double)((float)Math.PI * at));
            this.addFeather((byte)2, at, len, 2, WingLayout.fanAt(at) - 0.12f, WingLayout.foldAt(at) + 0.05f, -0.05f, 0.95f * d, 0xFFFFFF, 0xFFF8EE, at);
        }
        for (i = 0; i < 11; ++i) {
            at = 0.04f + 0.46f * (float)i / 10.0f;
            len = 0.6f - 0.04f * (float)i / 10.0f;
            this.addFeather((byte)1, at, len, 2, WingLayout.fanAt(at), WingLayout.foldAt(at), -0.08f, 0.5f * d, 0xFFFCF4, 15331063, at);
        }
        for (i = 0; i < 10; ++i) {
            at = 0.53f + 0.47f * (float)i / 9.0f;
            len = 0.74f + 0.24f * class_3532.method_15374((double)((float)Math.PI * class_3532.method_15363((float)((at - 0.5f) / 0.62f), (float)0.0f, (float)1.0f)));
            this.addFeather((byte)0, at, len, 2, WingLayout.fanAt(at), WingLayout.foldAt(at), -0.14f, 0.0f, 16775146, 14608116, at);
        }
    }

    private static float fanAt(float at) {
        float s = at * at * (3.0f - 2.0f * at);
        return class_3532.method_16439((float)s, (float)1.62f, (float)0.18f);
    }

    private static float foldAt(float at) {
        return -1.5708f + 0.28f * at;
    }

    private void addFeather(byte kind, float at, float len, int width, float fanAngle, float foldAngle, float curve, float back, int baseColor, int tipColor, float reachBase) {
        int steps = Math.max(1, Math.round(len / this.spacing));
        for (int i = 0; i < steps; ++i) {
            float a = ((float)i + 0.5f) / (float)steps;
            for (int c = 0; c < width; ++c) {
                if (c == width - 1 && width > 1 && a > 0.76f) continue;
                int k = this.grow();
                this.u[k] = at;
                this.along[k] = a;
                this.length[k] = len;
                this.across[k] = ((float)c - (float)(width - 1) * 0.5f) * this.spacing * 0.95f;
                this.depth[k] = back;
                this.fan[k] = fanAngle;
                this.fold[k] = foldAngle;
                this.bend[k] = curve;
                this.layer[k] = kind;
                this.reach[k] = class_3532.method_15363((float)(reachBase + a * len / 1.4f * 0.6f), (float)0.0f, (float)1.0f);
                int mixed = WingLayout.mix(baseColor, tipColor, a);
                if (kind == 3) {
                    mixed = a < 0.5f ? baseColor : tipColor;
                }
                this.color[k] = WingLayout.shade(mixed, 0.97f + 0.06f * WingLayout.hash(k));
            }
        }
    }

    private int grow() {
        if (this.count == this.u.length) {
            int size = Math.max(256, this.count * 2);
            this.u = Arrays.copyOf(this.u, size);
            this.along = Arrays.copyOf(this.along, size);
            this.length = Arrays.copyOf(this.length, size);
            this.across = Arrays.copyOf(this.across, size);
            this.depth = Arrays.copyOf(this.depth, size);
            this.fan = Arrays.copyOf(this.fan, size);
            this.fold = Arrays.copyOf(this.fold, size);
            this.bend = Arrays.copyOf(this.bend, size);
            this.reach = Arrays.copyOf(this.reach, size);
            this.layer = Arrays.copyOf(this.layer, size);
            this.color = Arrays.copyOf(this.color, size);
        }
        return this.count++;
    }

    private static int mix(int a, int b, float t) {
        int r = Math.round(class_3532.method_16439((float)t, (float)(a >> 16 & 0xFF), (float)(b >> 16 & 0xFF)));
        int g = Math.round(class_3532.method_16439((float)t, (float)(a >> 8 & 0xFF), (float)(b >> 8 & 0xFF)));
        int bl = Math.round(class_3532.method_16439((float)t, (float)(a & 0xFF), (float)(b & 0xFF)));
        return r << 16 | g << 8 | bl;
    }

    private static int shade(int rgb, float f) {
        int r = Math.min(255, Math.round((float)(rgb >> 16 & 0xFF) * f));
        int g = Math.min(255, Math.round((float)(rgb >> 8 & 0xFF) * f));
        int b = Math.min(255, Math.round((float)(rgb & 0xFF) * f));
        return r << 16 | g << 8 | b;
    }

    private static float hash(int k) {
        int h = k * -1640531535 + 2135587861;
        h ^= h >>> 15;
        h *= 739982445;
        h ^= h >>> 12;
        h *= 695872825;
        h ^= h >>> 15;
        return (float)(h >>> 8) / 1.6777216E7f;
    }
}

