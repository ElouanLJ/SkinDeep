/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_3532
 */
package fr.skindeep.client.swarm;

import fr.skindeep.client.swarm.BodyFrame;
import fr.skindeep.client.swarm.Swarm;
import java.util.Arrays;
import java.util.Comparator;
import net.minecraft.class_3532;

final class SmotherShell {
    private static final int BANDS = 12;
    private final int size;
    private final int[] slot;
    private final int[] layer;
    private boolean on;
    private int layoutId = -1;
    private int layoutCount = -1;
    private float cover = 1.0f;
    private float pixel = 0.0625f;

    SmotherShell(int size) {
        this.size = size;
        this.slot = new int[size];
        this.layer = new int[size];
    }

    void begin(BodyFrame body, Swarm.Motion m) {
        BodyFrame mob = m.smotherFrame;
        if (m.smother > 0.0f && mob != null && mob.count > 0 && body.count > 0) {
            if (!this.on || m.smotherLayout != this.layoutId || mob.count != this.layoutCount) {
                this.assign(body, mob);
            }
            this.on = true;
            this.layoutId = m.smotherLayout;
            this.layoutCount = mob.count;
        } else if (m.smother <= 0.0f) {
            this.on = false;
        }
    }

    boolean active() {
        return this.on;
    }

    float cover() {
        return this.cover;
    }

    float target(Swarm s, int k, Swarm.Motion m, BodyFrame body, float[] out) {
        if (!this.on || k >= body.count) {
            return 0.0f;
        }
        BodyFrame mob = m.smotherFrame;
        if (mob == null || this.slot[k] >= mob.count) {
            return 0.0f;
        }
        float h = body.height(k);
        float order = 0.7f * (m.smotherForming ? 1.0f - h : h) + 0.3f * s.r1[k];
        float share = Swarm.smooth(class_3532.method_15363((float)(m.smother * 1.6f - order * 0.6f), (float)0.0f, (float)1.0f));
        if (share <= 0.0f) {
            return 0.0f;
        }
        int p = this.slot[k];
        float nx = mob.nx[p];
        float ny = mob.ny[p];
        float nz = mob.nz[p];
        float length = (float)Math.sqrt(nx * nx + ny * ny + nz * nz);
        if (length > 1.0E-6f) {
            nx /= length;
            ny /= length;
            nz /= length;
        }
        float breath = class_3532.method_15374((double)(m.time * 4.0f + s.r2[k] * ((float)Math.PI * 2))) * 0.012f;
        float lift = this.pixel * this.cover * (0.5f + (float)this.layer[k] * 1.0f) * (1.0f - 0.7f * m.smotherSqueeze) + breath;
        out[0] = m.smotherX + mob.cx[p] + nx * lift;
        out[1] = m.smotherY + mob.cy[p] + ny * lift;
        out[2] = m.smotherZ + mob.cz[p] + nz * lift;
        return share;
    }

    private void assign(BodyFrame body, BodyFrame mob) {
        int count = Math.min(this.size, body.count);
        int mobCount = mob.count;
        Integer[] bodyOrder = SmotherShell.sortedByHeight(body, count);
        Integer[] mobOrder = SmotherShell.sortedByHeight(mob, mobCount);
        float bodyX = SmotherShell.mean(body.cx, count);
        float bodyZ = SmotherShell.mean(body.cz, count);
        float mobX = SmotherShell.mean(mob.cx, mobCount);
        float mobZ = SmotherShell.mean(mob.cz, mobCount);
        int[] perSlot = new int[mobCount];
        int bands = Math.min(12, Math.max(1, Math.min(count, mobCount) / 8));
        for (int band = 0; band < bands; ++band) {
            Integer[] voxels = Arrays.copyOfRange(bodyOrder, band * count / bands, (band + 1) * count / bands);
            Integer[] pixels = Arrays.copyOfRange(mobOrder, band * mobCount / bands, (band + 1) * mobCount / bands);
            if (voxels.length == 0 || pixels.length == 0) continue;
            Arrays.sort(voxels, Comparator.comparingDouble(k -> Math.atan2(body.cz[k] - bodyZ, body.cx[k] - bodyX)));
            Arrays.sort(pixels, Comparator.comparingDouble(k -> Math.atan2(mob.cz[k] - mobZ, mob.cx[k] - mobX)));
            for (int i = 0; i < voxels.length; ++i) {
                int p;
                this.slot[voxels[i].intValue()] = p = pixels[(int)((long)i * (long)pixels.length / (long)voxels.length)].intValue();
                int n = p;
                int n2 = perSlot[n];
                perSlot[n] = n2 + 1;
                this.layer[voxels[i].intValue()] = n2;
            }
        }
        this.pixel = SmotherShell.meanEdge(body, count);
        float mobArea = 0.0f;
        for (int p = 0; p < mobCount; ++p) {
            mobArea += SmotherShell.edge(mob.ux[p], mob.uy[p], mob.uz[p]) * SmotherShell.edge(mob.vx[p], mob.vy[p], mob.vz[p]);
        }
        this.cover = class_3532.method_15363((float)((float)Math.sqrt(mobArea / Math.max(1.0E-6f, (float)count * this.pixel * this.pixel)) * 0.95f), (float)1.0f, (float)2.4f);
    }

    private static Integer[] sortedByHeight(BodyFrame frame, int count) {
        Integer[] order = new Integer[count];
        for (int k2 = 0; k2 < count; ++k2) {
            order[k2] = k2;
        }
        Arrays.sort(order, Comparator.comparingDouble(k -> -frame.cy[k]));
        return order;
    }

    private static float mean(float[] values, int count) {
        float sum = 0.0f;
        for (int k = 0; k < count; ++k) {
            sum += values[k];
        }
        return count > 0 ? sum / (float)count : 0.0f;
    }

    private static float meanEdge(BodyFrame frame, int count) {
        float sum = 0.0f;
        for (int k = 0; k < count; ++k) {
            sum += SmotherShell.edge(frame.ux[k], frame.uy[k], frame.uz[k]);
        }
        return count > 0 ? sum / (float)count : 0.0625f;
    }

    private static float edge(float x, float y, float z) {
        return (float)Math.sqrt(x * x + y * y + z * z);
    }
}

