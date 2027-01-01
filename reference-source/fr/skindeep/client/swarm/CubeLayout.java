/*
 * Decompiled with CFR 0.152.
 */
package fr.skindeep.client.swarm;

import fr.skindeep.client.swarm.BodyFrame;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;

public final class CubeLayout {
    public final float[] x;
    public final float[] y;
    public final float[] z;
    public final float spacing;

    public CubeLayout(BodyFrame body, int count) {
        this.x = new float[count];
        this.y = new float[count];
        this.z = new float[count];
        int edge = CubeLayout.edgeFor(count);
        this.spacing = 0.9f / (float)edge;
        ArrayList layers = new ArrayList();
        int totalSlots = 0;
        for (int j = 0; j < edge; ++j) {
            ArrayList<float[]> layer = new ArrayList<float[]>();
            for (int a = 0; a < edge; ++a) {
                for (int c = 0; c < edge; ++c) {
                    boolean shell;
                    boolean bl = shell = j == 0 || j == edge - 1 || a == 0 || a == edge - 1 || c == 0 || c == edge - 1;
                    if (!shell) continue;
                    layer.add(new float[]{this.coord(a), this.coord(j), this.coord(c)});
                }
            }
            layer.sort(Comparator.comparingDouble(slot -> Math.atan2(slot[2], slot[0])));
            layers.add(layer);
            totalSlots += layer.size();
        }
        Integer[] order = new Integer[count];
        for (int k2 = 0; k2 < count; ++k2) {
            order[k2] = k2;
        }
        Arrays.sort(order, Comparator.comparingDouble(k -> body.cy[k]));
        int start = 0;
        int slotsBefore = 0;
        for (int j = 0; j < edge; ++j) {
            int i;
            List layer = (List)layers.get(j);
            int end = j == edge - 1 ? count : Math.round((float)count * (float)(slotsBefore += layer.size()) / (float)totalSlots);
            int n = Math.min(end - start, layer.size());
            ArrayList<Integer> voxels = new ArrayList<Integer>(n);
            for (i = start; i < start + n; ++i) {
                voxels.add(order[i]);
            }
            voxels.sort(Comparator.comparingDouble(k -> Math.atan2(body.cz[k], body.cx[k])));
            for (i = 0; i < n; ++i) {
                float[] slot2 = (float[])layer.get(i * layer.size() / n);
                int k3 = (Integer)voxels.get(i);
                this.x[k3] = slot2[0];
                this.y[k3] = slot2[1];
                this.z[k3] = slot2[2];
            }
            start += n;
        }
        for (int i = start; i < count; ++i) {
            int k4 = order[i];
            this.z[k4] = 0.0f;
            this.y[k4] = 0.0f;
            this.x[k4] = 0.0f;
        }
    }

    private static int edgeFor(int count) {
        int edge = 2;
        while (edge * edge * edge - (edge - 2) * (edge - 2) * (edge - 2) < count) {
            ++edge;
        }
        return edge;
    }

    private float coord(int index) {
        return ((float)index + 0.5f) * this.spacing - 0.45f;
    }
}

