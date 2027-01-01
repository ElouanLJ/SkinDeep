/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_3532
 */
package fr.skindeep.client.disguise;

import net.minecraft.class_3532;

public final class TilePatches {
    private final int[] from;
    private final int[] to;
    private final int[] tiles;
    private final float[] splitAt;
    private final float[] joinAt;
    private final float[] split;

    TilePatches(int[] from, int[] to, int[] tiles, int voxels) {
        this.from = from;
        this.to = to;
        this.tiles = tiles;
        this.splitAt = new float[voxels];
        this.joinAt = new float[voxels];
        this.split = new float[voxels];
    }

    void schedule(int k, float formAt, float flushAt, float peeledAt, float breakAt) {
        this.splitAt[k] = Math.min(formAt + 0.35f, flushAt - 0.3f);
        this.joinAt[k] = Math.min(peeledAt, breakAt - 0.3f);
    }

    public void update(boolean forming, float time) {
        for (int k = 0; k < this.split.length; ++k) {
            float t = forming ? (time - this.splitAt[k]) / 0.3f : 1.0f - (time - this.joinAt[k]) / 0.3f;
            t = class_3532.method_15363((float)t, (float)0.0f, (float)1.0f);
            this.split[k] = t * t * (3.0f - 2.0f * t);
        }
    }

    public float split(int k) {
        return this.split[k];
    }

    public int from(int k) {
        return this.from[k];
    }

    public int to(int k) {
        return this.to[k];
    }

    public int tile(int i) {
        return this.tiles[i];
    }
}

