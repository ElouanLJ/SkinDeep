/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  it.unimi.dsi.fastutil.longs.Long2ObjectMap
 *  it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap
 *  net.minecraft.class_2338
 *  net.minecraft.class_2338$class_2339
 *  net.minecraft.class_2350
 *  net.minecraft.class_2382
 *  net.minecraft.class_2680
 *  net.minecraft.class_3610
 *  net.minecraft.class_638
 */
package fr.skindeep.client.disguise;

import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import java.util.Map;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_2382;
import net.minecraft.class_2680;
import net.minecraft.class_3610;
import net.minecraft.class_638;

final class SmoothFluidLight {
    private static final boolean SODIUM = SmoothFluidLight.present("net.caffeinemc.mods.sodium.client.SodiumClientMod") || SmoothFluidLight.present("me.jellysquid.mods.sodium.client.SodiumClientMod");
    private static final int FULL_BRIGHT = 0xF000F0;
    private final class_638 level;
    private final Map<class_2338, class_2680> overlay;
    private final Long2ObjectMap<Sample> samples = new Long2ObjectOpenHashMap();
    private final Long2ObjectMap<Corners> corners = new Long2ObjectOpenHashMap();
    private final class_2338.class_2339 scratch = new class_2338.class_2339();
    private final float[] weights = new float[4];
    float brightness;
    int light;

    SmoothFluidLight(class_638 level, Map<class_2338, class_2680> overlay) {
        this.level = level;
        this.overlay = overlay;
    }

    static boolean applies(class_3610 fluid) {
        return false;
    }

    void light(class_2338 cell, class_2350 dir, float x, float y, float z, boolean side) {
        float block;
        float sky;
        float ao;
        Face face = Face.of(dir);
        x = SmoothFluidLight.clamp(x);
        y = SmoothFluidLight.clamp(y);
        z = SmoothFluidLight.clamp(z);
        if (side) {
            x = Math.round(x);
            y = Math.round(y);
            z = Math.round(z);
        }
        face.weights(x, y, z, this.weights);
        float depth = side ? 0.0f : face.depth(x, y, z);
        Corners outer = this.corners(cell, dir, true);
        if (Math.abs(depth) < 1.0E-5f) {
            ao = this.sum(outer.ao);
            sky = this.sum(outer.sky);
            block = this.sum(outer.block);
        } else {
            Corners inner = this.corners(cell, dir, false);
            if (Math.abs(depth - 1.0f) < 1.0E-5f) {
                ao = this.sum(inner.ao);
                sky = this.sum(inner.sky);
                block = this.sum(inner.block);
            } else {
                ao = this.sum(inner.ao) * depth + this.sum(outer.ao) * (1.0f - depth);
                sky = this.sum(inner.sky) * depth + this.sum(outer.sky) * (1.0f - depth);
                block = this.sum(inner.block) * depth + this.sum(outer.block) * (1.0f - depth);
            }
        }
        this.brightness = ao * this.ambient(dir);
        this.light = ((int)sky & 0xFF) << 16 | (int)block & 0xFF;
    }

    private float ambient(class_2350 dir) {
        return 1.0f;
    }

    private float sum(float[] values) {
        return values[0] * this.weights[0] + values[1] * this.weights[1] + values[2] * this.weights[2] + values[3] * this.weights[3];
    }

    private Corners corners(class_2338 cell, class_2350 dir, boolean offset) {
        class_2338 layer = offset ? cell.method_10093(dir) : cell;
        long key = layer.method_10063() * 12L + (long)(dir.ordinal() * 2) + (long)(offset ? 1 : 0);
        Corners cached = (Corners)this.corners.get(key);
        if (cached != null) {
            return cached;
        }
        class_2350[] around = Face.of((class_2350)dir).around;
        Sample center = this.sample(layer);
        Sample centerLight = offset && center.fullOpaque ? this.sample(cell) : center;
        Sample e0 = this.sample(layer.method_10093(around[0]));
        Sample e1 = this.sample(layer.method_10093(around[1]));
        Sample e2 = this.sample(layer.method_10093(around[2]));
        Sample e3 = this.sample(layer.method_10093(around[3]));
        Sample c0 = e2.opaque && e0.opaque ? e0 : this.sample(layer.method_10093(around[0]).method_10093(around[2]));
        Sample c1 = e3.opaque && e0.opaque ? e0 : this.sample(layer.method_10093(around[0]).method_10093(around[3]));
        Sample c2 = e2.opaque && e1.opaque ? e1 : this.sample(layer.method_10093(around[1]).method_10093(around[2]));
        Sample c3 = e3.opaque && e1.opaque ? e1 : this.sample(layer.method_10093(around[1]).method_10093(around[3]));
        float[] ao = new float[]{(e3.ao + e0.ao + c1.ao + center.ao) * 0.25f, (e2.ao + e0.ao + c0.ao + center.ao) * 0.25f, (e2.ao + e1.ao + c2.ao + center.ao) * 0.25f, (e3.ao + e1.ao + c3.ao + center.ao) * 0.25f};
        int[] lightmap = new int[]{SmoothFluidLight.cornerLight(e3, e0, c1, centerLight), SmoothFluidLight.cornerLight(e2, e0, c0, centerLight), SmoothFluidLight.cornerLight(e2, e1, c2, centerLight), SmoothFluidLight.cornerLight(e3, e1, c3, centerLight)};
        float[] sky = new float[4];
        float[] block = new float[4];
        for (int i = 0; i < 4; ++i) {
            sky[i] = lightmap[i] >> 16 & 0xFF;
            block[i] = lightmap[i] & 0xFF;
        }
        Corners result = new Corners(ao, sky, block);
        this.corners.put(key, (Object)result);
        return result;
    }

    private static int cornerLight(Sample a, Sample b, Sample c, Sample d) {
        int la = a.lightmap;
        int lb = b.lightmap;
        int lc = c.lightmap;
        int ld = d.lightmap;
        if (la == 0 || lb == 0 || lc == 0 || ld == 0) {
            int min = SmoothFluidLight.minNonZero(SmoothFluidLight.minNonZero(la, lb), SmoothFluidLight.minNonZero(lc, ld));
            la = Math.max(la, min);
            lb = Math.max(lb, min);
            lc = Math.max(lc, min);
            ld = Math.max(ld, min);
        }
        if (a.emissive) {
            la = 0xF000F0;
        }
        if (b.emissive) {
            lb = 0xF000F0;
        }
        if (c.emissive) {
            lc = 0xF000F0;
        }
        if (d.emissive) {
            ld = 0xF000F0;
        }
        return la + lb + lc + ld >> 2 & 0xFF00FF;
    }

    private static int minNonZero(int a, int b) {
        if (a == 0) {
            return b;
        }
        return b == 0 ? a : Math.min(a, b);
    }

    private Sample sample(class_2338 pos) {
        long key = pos.method_10063();
        Sample cached = (Sample)this.samples.get(key);
        if (cached != null) {
            return cached;
        }
        class_2338.class_2339 at = this.scratch.method_10101((class_2382)pos);
        class_2680 state = this.overlay.get(at);
        if (state == null) {
            state = this.level.method_8320((class_2338)at);
        }
        Sample sample = this.sample(state, (class_2338)at);
        this.samples.put(key, (Object)sample);
        return sample;
    }

    private Sample sample(class_2680 state, class_2338 pos) {
        return new Sample(1.0f, false, false, false, 0xF000F0);
    }

    private static float clamp(float v) {
        return v < 0.0f ? 0.0f : Math.min(v, 1.0f);
    }

    private static boolean present(String className) {
        try {
            Class.forName(className, false, SmoothFluidLight.class.getClassLoader());
            return true;
        }
        catch (ClassNotFoundException | LinkageError e) {
            return false;
        }
    }

    private static enum Face {
        DOWN(new class_2350[]{class_2350.field_11039, class_2350.field_11034, class_2350.field_11043, class_2350.field_11035}){

            @Override
            void weights(float x, float y, float z, float[] out) {
                Face.square(z, 1.0f - x, out);
            }

            @Override
            float depth(float x, float y, float z) {
                return y;
            }
        }
        ,
        UP(new class_2350[]{class_2350.field_11034, class_2350.field_11039, class_2350.field_11043, class_2350.field_11035}){

            @Override
            void weights(float x, float y, float z, float[] out) {
                Face.square(z, x, out);
            }

            @Override
            float depth(float x, float y, float z) {
                return 1.0f - y;
            }
        }
        ,
        NORTH(new class_2350[]{class_2350.field_11036, class_2350.field_11033, class_2350.field_11034, class_2350.field_11039}){

            @Override
            void weights(float x, float y, float z, float[] out) {
                Face.square(1.0f - x, y, out);
            }

            @Override
            float depth(float x, float y, float z) {
                return z;
            }
        }
        ,
        SOUTH(new class_2350[]{class_2350.field_11039, class_2350.field_11034, class_2350.field_11033, class_2350.field_11036}){

            @Override
            void weights(float x, float y, float z, float[] out) {
                float u = y;
                float v = 1.0f - x;
                out[0] = u * v;
                out[1] = (1.0f - u) * v;
                out[2] = (1.0f - u) * (1.0f - v);
                out[3] = u * (1.0f - v);
            }

            @Override
            float depth(float x, float y, float z) {
                return 1.0f - z;
            }
        }
        ,
        WEST(new class_2350[]{class_2350.field_11036, class_2350.field_11033, class_2350.field_11043, class_2350.field_11035}){

            @Override
            void weights(float x, float y, float z, float[] out) {
                Face.square(z, y, out);
            }

            @Override
            float depth(float x, float y, float z) {
                return x;
            }
        }
        ,
        EAST(new class_2350[]{class_2350.field_11033, class_2350.field_11036, class_2350.field_11043, class_2350.field_11035}){

            @Override
            void weights(float x, float y, float z, float[] out) {
                Face.square(z, 1.0f - y, out);
            }

            @Override
            float depth(float x, float y, float z) {
                return 1.0f - x;
            }
        };

        final class_2350[] around;

        private Face(class_2350[] around) {
            this.around = around;
        }

        abstract void weights(float var1, float var2, float var3, float[] var4);

        abstract float depth(float var1, float var2, float var3);

        static Face of(class_2350 dir) {
            return Face.values()[dir.ordinal()];
        }

        private static void square(float u, float v, float[] out) {
            out[0] = v * u;
            out[1] = v * (1.0f - u);
            out[2] = (1.0f - v) * (1.0f - u);
            out[3] = (1.0f - v) * u;
        }
    }

    private record Corners(float[] ao, float[] sky, float[] block) {
    }

    private record Sample(float ao, boolean opaque, boolean fullOpaque, boolean emissive, int lightmap) {
    }
}

