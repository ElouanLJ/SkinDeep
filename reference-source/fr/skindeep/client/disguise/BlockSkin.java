/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1920
 *  net.minecraft.class_1921
 *  net.minecraft.class_2338
 *  net.minecraft.class_2350
 *  net.minecraft.class_2680
 *  net.minecraft.class_4587
 *  net.minecraft.class_638
 */
package fr.skindeep.client.disguise;

import fr.skindeep.client.disguise.QuadSink;
import fr.skindeep.client.render.mc26.BlockModels;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.class_1920;
import net.minecraft.class_1921;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_2680;
import net.minecraft.class_4587;
import net.minecraft.class_638;

public final class BlockSkin {
    static final int GRID = 16;
    static final float TEXEL = 0.0625f;
    public final float[] x;
    public final float[] y;
    public final float[] z;
    public final float[] ux;
    public final float[] uy;
    public final float[] uz;
    public final float[] vx;
    public final float[] vy;
    public final float[] vz;
    public final float[] nx;
    public final float[] ny;
    public final float[] nz;
    public final float[] u;
    public final float[] v;
    public final float[] duU;
    public final float[] dvU;
    public final float[] duV;
    public final float[] dvV;
    public final int[] color;
    public final int[] light;
    public final int count;
    public final class_1921 renderType;
    public final boolean normalsUp;

    BlockSkin(List<float[]> texels, List<int[]> colorLight, class_1921 renderType) {
        this(texels, colorLight, renderType, false);
    }

    BlockSkin(List<float[]> texels, List<int[]> colorLight, class_1921 renderType, boolean normalsUp) {
        this.renderType = renderType;
        this.normalsUp = normalsUp;
        this.count = texels.size();
        this.x = new float[this.count];
        this.y = new float[this.count];
        this.z = new float[this.count];
        this.ux = new float[this.count];
        this.uy = new float[this.count];
        this.uz = new float[this.count];
        this.vx = new float[this.count];
        this.vy = new float[this.count];
        this.vz = new float[this.count];
        this.nx = new float[this.count];
        this.ny = new float[this.count];
        this.nz = new float[this.count];
        this.u = new float[this.count];
        this.v = new float[this.count];
        this.duU = new float[this.count];
        this.dvU = new float[this.count];
        this.duV = new float[this.count];
        this.dvV = new float[this.count];
        this.color = new int[this.count];
        this.light = new int[this.count];
        for (int i = 0; i < this.count; ++i) {
            float[] t = texels.get(i);
            this.x[i] = t[0];
            this.y[i] = t[1];
            this.z[i] = t[2];
            this.ux[i] = t[3];
            this.uy[i] = t[4];
            this.uz[i] = t[5];
            this.vx[i] = t[6];
            this.vy[i] = t[7];
            this.vz[i] = t[8];
            this.nx[i] = t[9];
            this.ny[i] = t[10];
            this.nz[i] = t[11];
            this.u[i] = t[12];
            this.v[i] = t[13];
            if (t.length >= 18) {
                this.duU[i] = t[14];
                this.dvU[i] = t[15];
                this.duV[i] = t[16];
                this.dvV[i] = t[17];
            }
            this.color[i] = colorLight.get(i)[0];
            this.light[i] = colorLight.get(i)[1];
        }
    }

    public float height(int i) {
        return this.y[i] + 0.5f;
    }

    public static BlockSkin of(class_2680 state, class_2338 pos, class_638 level) {
        QuadSink sink = new QuadSink(false);
        class_1921 renderType = BlockModels.tesselate((class_1920)level, state, pos, new class_4587(), layer -> sink);
        Map<Integer, Texel> texels = BlockSkin.texels(sink);
        return new BlockSkin(texels.values().stream().map(Texel::geometry).toList(), texels.values().stream().map(Texel::colorLight).toList(), renderType);
    }

    public static BlockSkin whole(class_2680 state, class_2338 pos, class_638 level) {
        QuadSink inWorld = new QuadSink(false);
        class_1921 renderType = BlockModels.tesselate((class_1920)level, state, pos, new class_4587(), layer -> inWorld);
        QuadSink alone = new QuadSink(false);
        BlockModels.tesselateAlone(level, state, pos, new class_4587(), layer -> alone);
        Map<Integer, Texel> seen = BlockSkin.texels(inWorld);
        ArrayList<float[]> geometry = new ArrayList<float[]>();
        ArrayList<int[]> colorLight = new ArrayList<int[]>();
        for (Map.Entry<Integer, Texel> entry : BlockSkin.texels(alone).entrySet()) {
            Texel texel = seen.getOrDefault(entry.getKey(), entry.getValue());
            geometry.add(texel.geometry());
            colorLight.add(texel.colorLight());
        }
        return new BlockSkin(geometry, colorLight, renderType);
    }

    private static Map<Integer, Texel> texels(QuadSink sink) {
        LinkedHashMap<Integer, Texel> texels = new LinkedHashMap<Integer, Texel>();
        for (class_2350 face : class_2350.values()) {
            ArrayList<Integer> quads = new ArrayList<Integer>();
            for (int q = 0; q < sink.quadCount(); ++q) {
                if (sink.facing(q) != face) continue;
                quads.add(q);
            }
            if (quads.isEmpty()) continue;
            BlockSkin.addFace(face, quads, sink, texels);
        }
        return texels;
    }

    private static void addFace(class_2350 face, List<Integer> quads, QuadSink sink, Map<Integer, Texel> texels) {
        int depth = face.method_10166().ordinal();
        int a = depth == 0 ? 2 : 0;
        int b = depth == 1 ? 2 : 1;
        float outward = face.method_10171().method_10181();
        for (int j = 0; j < 16; ++j) {
            for (int i = 0; i < 16; ++i) {
                float pa = ((float)i + 0.5f) * 0.0625f;
                float pb = ((float)j + 0.5f) * 0.0625f;
                int bestQuad = -1;
                float bestS = 0.0f;
                float bestT = 0.0f;
                float bestDepth = 0.0f;
                for (int q : quads) {
                    float[] st = sink.locate(q, a, b, pa, pb);
                    if (st == null) continue;
                    float d = sink.posAt(q, st[0], st[1], depth);
                    if (bestQuad >= 0 && !(d * outward > bestDepth * outward)) continue;
                    bestQuad = q;
                    bestS = st[0];
                    bestT = st[1];
                    bestDepth = d;
                }
                if (bestQuad < 0) continue;
                float[] t = new float[14];
                t[a] = pa - 0.5f;
                t[b] = pb - 0.5f;
                t[depth] = bestDepth - 0.5f;
                t[3 + a] = 0.0625f;
                t[6 + b] = 0.0625f;
                t[9 + depth] = 0.0625f * outward;
                t[12] = sink.uvAt(bestQuad, bestS, bestT, 0);
                t[13] = sink.uvAt(bestQuad, bestS, bestT, 1);
                texels.put((face.ordinal() * 16 + j) * 16 + i, new Texel(t, new int[]{sink.colorAt(bestQuad, bestS, bestT), sink.lightAt(bestQuad, bestS, bestT)}));
            }
        }
    }

    private record Texel(float[] geometry, int[] colorLight) {
    }
}

