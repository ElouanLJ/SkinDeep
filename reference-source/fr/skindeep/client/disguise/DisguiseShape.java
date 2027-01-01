/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  it.unimi.dsi.fastutil.ints.IntArrays
 *  net.minecraft.class_3532
 *  org.jetbrains.annotations.Nullable
 */
package fr.skindeep.client.disguise;

import fr.skindeep.client.disguise.BlockSkin;
import fr.skindeep.client.disguise.TilePatches;
import fr.skindeep.client.swarm.Swarm;
import it.unimi.dsi.fastutil.ints.IntArrays;
import java.util.Arrays;
import net.minecraft.class_3532;
import org.jetbrains.annotations.Nullable;

public final class DisguiseShape {
    public final BlockSkin skin;
    public final Timing timing;
    public final boolean leavesBody;
    @Nullable
    private TilePatches patches;
    private static final int LAYERS = 16;
    private static final float MERGE_DELAY = 0.1f;
    public final int[] texelOf;
    public final boolean[] primary;
    public final float[] formAt;
    public final float[] breakAt;
    public final float[] flushAt;
    public final float[] unflushAt;
    public final Object owner;

    private DisguiseShape(BlockSkin skin, int count, Object owner, Timing timing, boolean leavesBody) {
        this.skin = skin;
        this.owner = owner;
        this.timing = timing;
        this.leavesBody = leavesBody;
        this.texelOf = new int[count];
        this.primary = new boolean[count];
        this.formAt = new float[count];
        this.breakAt = new float[count];
        this.flushAt = new float[count];
        this.unflushAt = new float[count];
    }

    private void schedule(int k, float bodyH, float blockH, Swarm swarm) {
        this.formAt[k] = bodyH * this.timing.wave() + swarm.r0[k] * 0.08f;
        this.flushAt[k] = this.timing.wave() + 0.08f + this.timing.hold() + blockH * this.timing.flushWave() + swarm.r2[k] * 0.04f;
        this.unflushAt[k] = (1.0f - blockH) * this.timing.flushWave() + swarm.r2[k] * 0.04f;
        this.breakAt[k] = this.timing.unflush() + (1.0f - bodyH) * this.timing.breakWave() + swarm.r1[k] * 0.06f;
    }

    public static DisguiseShape forBody(Swarm swarm, BlockSkin skin) {
        int count = swarm.size;
        DisguiseShape shape = new DisguiseShape(skin, count, swarm, Timing.BLOCK, false);
        Arrays.fill(shape.texelOf, -1);
        float[] blockH = new float[skin.count];
        if (skin.count > 0) {
            int[] voxels = DisguiseShape.pairingOrder(count, swarm.cubeLayout.x, swarm.cubeLayout.y, swarm.cubeLayout.z, null);
            int[] texels = DisguiseShape.pairingOrder(skin.count, skin.x, skin.y, skin.z, blockH);
            boolean[] used = new boolean[skin.count];
            for (int i = 0; i < count; ++i) {
                int t = texels[(int)((long)i * (long)skin.count / (long)count)];
                int k = voxels[i];
                shape.texelOf[k] = t;
                shape.primary[k] = !used[t];
                used[t] = true;
            }
        }
        for (int k = 0; k < count; ++k) {
            int t = shape.texelOf[k];
            float bodyH = class_3532.method_15363((float)(swarm.cubeLayout.y[k] / 0.9f + 0.5f), (float)0.0f, (float)1.0f);
            shape.schedule(k, bodyH, t >= 0 ? blockH[t] : 0.5f, swarm);
        }
        return shape;
    }

    private static int[] pairingOrder(int n, float[] x, float[] y, float[] z, float[] heights) {
        float min = Float.MAX_VALUE;
        float max = -3.4028235E38f;
        for (int i = 0; i < n; ++i) {
            min = Math.min(min, y[i]);
            max = Math.max(max, y[i]);
        }
        float span = Math.max(1.0E-4f, max - min);
        int[] layer = new int[n];
        float[] angle = new float[n];
        int[] order = new int[n];
        for (int i = 0; i < n; ++i) {
            float h = (y[i] - min) / span;
            if (heights != null) {
                heights[i] = h;
            }
            layer[i] = Math.min(15, (int)(h * 16.0f));
            angle[i] = (float)class_3532.method_15349((double)z[i], (double)x[i]);
            order[i] = i;
        }
        IntArrays.quickSort((int[])order, (a, b) -> layer[a] != layer[b] ? Integer.compare(layer[a], layer[b]) : Float.compare(angle[a], angle[b]));
        return order;
    }

    public static DisguiseShape forSpread(Swarm swarm, BlockSkin skin, int[] texels) {
        int count = swarm.size;
        DisguiseShape shape = new DisguiseShape(skin, count, swarm, Timing.FLUID, true);
        Arrays.fill(shape.texelOf, -1);
        int used = texels.length;
        float[] blockH = new float[skin.count];
        if (used > 0) {
            float[] x = new float[used];
            float[] reach = new float[used];
            float[] z = new float[used];
            for (int i = 0; i < used; ++i) {
                int t = texels[i];
                x[i] = skin.x[t];
                z[i] = skin.z[t];
                reach[i] = (float)Math.sqrt(x[i] * x[i] + z[i] * z[i]);
                blockH[t] = used > 1 ? (float)i / (float)(used - 1) : 0.0f;
            }
            int[] voxels = DisguiseShape.pairingOrder(count, swarm.cubeLayout.x, swarm.cubeLayout.y, swarm.cubeLayout.z, null);
            int[] order = DisguiseShape.pairingOrder(used, x, reach, z, null);
            if (used > count) {
                shape.patches = DisguiseShape.patchesOf(shape, voxels, order, texels);
            } else {
                boolean[] taken = new boolean[skin.count];
                for (int i = 0; i < count; ++i) {
                    int t = texels[order[(int)((long)i * (long)used / (long)count)]];
                    int k = voxels[i];
                    shape.texelOf[k] = t;
                    shape.primary[k] = !taken[t];
                    taken[t] = true;
                }
            }
        }
        for (int k = 0; k < count; ++k) {
            int t = shape.texelOf[k];
            float bodyH = class_3532.method_15363((float)(swarm.cubeLayout.y[k] / 0.9f + 0.5f), (float)0.0f, (float)1.0f);
            shape.schedule(k, bodyH, t >= 0 ? blockH[t] : 0.0f, swarm);
            if (shape.patches == null) continue;
            shape.patches.schedule(k, shape.formAt[k], shape.flushAt[k], shape.unflushAt[k] + shape.timing.flushTime(), shape.breakAt[k]);
        }
        return shape;
    }

    private static TilePatches patchesOf(DisguiseShape shape, int[] voxels, int[] order, int[] texels) {
        int count = voxels.length;
        int used = order.length;
        int[] from = new int[count];
        int[] to = new int[count];
        int[] tiles = new int[used];
        for (int j = 0; j < used; ++j) {
            tiles[j] = texels[order[j]];
        }
        for (int i = 0; i < count; ++i) {
            int k = voxels[i];
            from[k] = (int)((long)i * (long)used / (long)count);
            to[k] = (int)((long)(i + 1) * (long)used / (long)count);
            shape.texelOf[k] = tiles[(from[k] + to[k] - 1) / 2];
            shape.primary[k] = true;
        }
        return new TilePatches(from, to, tiles, count);
    }

    @Nullable
    public TilePatches patches() {
        return this.patches;
    }

    public static DisguiseShape forFrame(Swarm swarm, BlockSkin skin, DisguiseShape body) {
        int count = swarm.size;
        DisguiseShape shape = new DisguiseShape(skin, count, swarm, body.timing, false);
        for (int k = 0; k < count; ++k) {
            shape.texelOf[k] = skin.count > 0 ? (int)((long)k * 7919L % (long)skin.count) : -1;
            shape.primary[k] = true;
            float h = (float)k / (float)Math.max(1, count);
            shape.schedule(k, h, h, swarm);
        }
        return shape;
    }

    public boolean isBlock(int k, boolean forming, float time) {
        return forming ? time >= this.formAt[k] : time < this.breakAt[k];
    }

    public float size(int k, boolean forming, float time) {
        float t;
        if (this.primary[k]) {
            return 1.0f;
        }
        if (forming) {
            float start = this.formAt[k] + 0.1f;
            t = 1.0f - (time - start) / Math.max(0.1f, this.flushAt[k] - start);
        } else {
            t = (time - this.unflushAt[k]) / (this.timing.flushTime() + 0.15f);
        }
        t = Math.max(0.0f, Math.min(1.0f, t));
        return t * t * (3.0f - 2.0f * t);
    }

    public float flush(int k, boolean forming, float time) {
        float t = forming ? (time - this.flushAt[k]) / this.timing.flushTime() : 1.0f - (time - this.unflushAt[k]) / this.timing.flushTime();
        t = Math.max(0.0f, Math.min(1.0f, t));
        return t * t * (3.0f - 2.0f * t);
    }

    public record Timing(float wave, float hold, float flushWave, float flushTime, float breakWave) {
        public static final Timing BLOCK = new Timing(0.4f, 0.35f, 0.25f, 0.15f, 0.35f);
        public static final Timing FLUID = new Timing(0.6f, 0.7f, 0.4f, 0.2f, 0.5f);

        public float forming() {
            return this.wave + 0.08f + this.hold + this.flushWave + 0.04f + this.flushTime;
        }

        public float breaking() {
            return this.unflush() + this.breakWave + 0.06f;
        }

        private float unflush() {
            return this.flushWave + 0.04f + this.flushTime;
        }
    }
}

