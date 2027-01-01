/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1921
 *  net.minecraft.class_2960
 *  org.jetbrains.annotations.Nullable
 */
package fr.skindeep.client.swarm;

import fr.skindeep.client.swarm.SkinPixels;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.BitSet;
import java.util.List;
import net.minecraft.class_1921;
import net.minecraft.class_2960;
import org.jetbrains.annotations.Nullable;

public final class RawQuads {
    float[] pos = new float[3072];
    float[] uv = new float[2048];
    float[] normal = new float[768];
    int[] material = new int[256];
    int[] color = new int[256];
    boolean[] glint = new boolean[256];
    int quadCount;
    public final List<class_1921> types = new ArrayList<class_1921>();
    public final List<class_2960> textures = new ArrayList<class_2960>();
    final BitSet covering = new BitSet();
    final BitSet glinting = new BitSet();
    @Nullable
    SkinPixels.Image[] images = new SkinPixels.Image[0];

    void ensureQuads(int quads) {
        if (quads <= this.normal.length / 3) {
            return;
        }
        int capacity = Math.max(quads, this.normal.length / 3 * 2);
        this.pos = Arrays.copyOf(this.pos, capacity * 12);
        this.uv = Arrays.copyOf(this.uv, capacity * 8);
        this.normal = Arrays.copyOf(this.normal, capacity * 3);
        this.material = Arrays.copyOf(this.material, capacity);
        this.color = Arrays.copyOf(this.color, capacity);
        this.glint = Arrays.copyOf(this.glint, capacity);
    }

    public boolean imagesReady() {
        for (SkinPixels.Image image : this.images) {
            if (image != null) continue;
            return false;
        }
        return true;
    }
}

