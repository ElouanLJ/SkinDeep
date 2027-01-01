/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_2350
 */
package fr.skindeep.client.disguise;

import fr.skindeep.client.swarm.SpyConsumer;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.class_2350;

final class QuadSink
extends SpyConsumer {
    private static final int U = 3;
    private static final int BLOCK_LIGHT = 5;
    private static final int SKY_LIGHT = 6;
    private static final int NORMAL = 8;
    private static final int ALPHA = 11;
    private final List<float[]> vertices = new ArrayList<float[]>();
    private final boolean windingFacing;
    private float[] current;

    QuadSink(boolean windingFacing) {
        this.windingFacing = windingFacing;
    }

    int quadCount() {
        return this.vertices.size() / 4;
    }

    float pos(int quad, int vertex, int axis) {
        return this.vertices.get(quad * 4 + vertex)[axis];
    }

    class_2350 facing(int quad) {
        if (!this.windingFacing) {
            float[] v = this.vertices.get(quad * 4);
            return class_2350.method_10147((float)v[8], (float)v[9], (float)v[10]);
        }
        float e1x = this.pos(quad, 1, 0) - this.pos(quad, 0, 0);
        float e1y = this.pos(quad, 1, 1) - this.pos(quad, 0, 1);
        float e1z = this.pos(quad, 1, 2) - this.pos(quad, 0, 2);
        float e2x = this.pos(quad, 3, 0) - this.pos(quad, 0, 0);
        float e2y = this.pos(quad, 3, 1) - this.pos(quad, 0, 1);
        float e2z = this.pos(quad, 3, 2) - this.pos(quad, 0, 2);
        return class_2350.method_10147((float)(e1y * e2z - e1z * e2y), (float)(e1z * e2x - e1x * e2z), (float)(e1x * e2y - e1y * e2x));
    }

    float[] locate(int quad, int a, int b, float pa, float pb) {
        float p0a = this.pos(quad, 0, a);
        float p0b = this.pos(quad, 0, b);
        float ea = this.pos(quad, 1, a) - p0a;
        float eb = this.pos(quad, 1, b) - p0b;
        float fa = this.pos(quad, 3, a) - p0a;
        float fb = this.pos(quad, 3, b) - p0b;
        float ga = p0a - this.pos(quad, 1, a) + this.pos(quad, 2, a) - this.pos(quad, 3, a);
        float gb = p0b - this.pos(quad, 1, b) + this.pos(quad, 2, b) - this.pos(quad, 3, b);
        float ha = pa - p0a;
        float hb = pb - p0b;
        float k2 = QuadSink.cross(ga, gb, fa, fb);
        float k1 = QuadSink.cross(ea, eb, fa, fb) + QuadSink.cross(ha, hb, ga, gb);
        float k0 = QuadSink.cross(ha, hb, ea, eb);
        if (Math.abs(k2) < 1.0E-7f) {
            if (Math.abs(k1) < 1.0E-9f) {
                return null;
            }
            return QuadSink.inside(-k0 / k1, ea, eb, fa, fb, ga, gb, ha, hb);
        }
        float w = k1 * k1 - 4.0f * k0 * k2;
        if (w < 0.0f) {
            return null;
        }
        float[] st = QuadSink.inside((-k1 - (w = (float)Math.sqrt(w))) / (2.0f * k2), ea, eb, fa, fb, ga, gb, ha, hb);
        return st != null ? st : QuadSink.inside((-k1 + w) / (2.0f * k2), ea, eb, fa, fb, ga, gb, ha, hb);
    }

    private static float[] inside(float t, float ea, float eb, float fa, float fb, float ga, float gb, float ha, float hb) {
        float[] fArray;
        float da = ea + ga * t;
        float db = eb + gb * t;
        float s = Math.abs(da) > Math.abs(db) ? (ha - fa * t) / da : (hb - fb * t) / db;
        float eps = 1.0E-4f;
        if (s < -1.0E-4f || s > 1.0001f || t < -1.0E-4f || t > 1.0001f) {
            fArray = null;
        } else {
            float[] fArray2 = new float[2];
            fArray2[0] = Math.max(0.0f, Math.min(1.0f, s));
            fArray = fArray2;
            fArray2[1] = Math.max(0.0f, Math.min(1.0f, t));
        }
        return fArray;
    }

    private static float cross(float xa, float xb, float ya, float yb) {
        return xa * yb - xb * ya;
    }

    private float bilinear(int quad, float s, float t, int index) {
        float v0 = this.vertices.get(quad * 4)[index];
        float v1 = this.vertices.get(quad * 4 + 1)[index];
        float v2 = this.vertices.get(quad * 4 + 2)[index];
        float v3 = this.vertices.get(quad * 4 + 3)[index];
        return v0 * (1.0f - s) * (1.0f - t) + v1 * s * (1.0f - t) + v2 * s * t + v3 * (1.0f - s) * t;
    }

    float posAt(int quad, float s, float t, int axis) {
        return this.bilinear(quad, s, t, axis);
    }

    float uvAt(int quad, float s, float t, int component) {
        return this.bilinear(quad, s, t, 3 + component);
    }

    int colorAt(int quad, float s, float t) {
        int argb = 0;
        for (int channel = 0; channel < 4; ++channel) {
            int value = Math.round(this.bilinear(quad, s, t, 11 + channel));
            argb |= Math.max(0, Math.min(255, value)) << 24 - channel * 8;
        }
        return argb;
    }

    int lightAt(int quad, float s, float t) {
        int block = Math.round(this.bilinear(quad, s, t, 5));
        int sky = Math.round(this.bilinear(quad, s, t, 6));
        return block | sky << 16;
    }

    @Override
    protected void onVertex(float x, float y, float z) {
        this.current = new float[15];
        this.current[0] = x;
        this.current[1] = y;
        this.current[2] = z;
        this.current[11] = 255.0f;
        this.current[14] = 255.0f;
        this.current[13] = 255.0f;
        this.current[12] = 255.0f;
        this.vertices.add(this.current);
    }

    @Override
    protected void onColor(int red, int green, int blue, int alpha) {
        this.current[11] = alpha;
        this.current[12] = red;
        this.current[13] = green;
        this.current[14] = blue;
    }

    @Override
    protected void onUv(float u, float v) {
        this.current[3] = u;
        this.current[4] = v;
    }

    @Override
    protected void onLight(int block, int sky) {
        this.current[5] = block;
        this.current[6] = sky;
    }

    @Override
    protected void onNormal(float x, float y, float z) {
        this.current[8] = x;
        this.current[9] = y;
        this.current[10] = z;
    }
}

