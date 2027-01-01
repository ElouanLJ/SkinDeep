/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_3532
 *  org.jetbrains.annotations.Nullable
 */
package fr.skindeep.client.swarm;

import fr.skindeep.client.swarm.Swarm;
import net.minecraft.class_3532;
import org.jetbrains.annotations.Nullable;

public final class GroundField {
    public static final int REACH = 6;
    public static final int SIZE = 13;
    private int minX;
    private int minZ;
    private final float[] top = new float[169];
    private float outside;

    public void begin(int x, int z) {
        this.minX = x - 6;
        this.minZ = z - 6;
    }

    public void set(int column, int row, float worldY) {
        this.top[column + row * 13] = worldY;
    }

    public void finish() {
        float lowest = Float.MAX_VALUE;
        for (float y : this.top) {
            lowest = Math.min(lowest, y);
        }
        this.outside = lowest;
    }

    public float floorAt(double x, double z) {
        int column = class_3532.method_15357((double)x) - this.minX;
        int row = class_3532.method_15357((double)z) - this.minZ;
        if (column < 0 || row < 0 || column >= 13 || row >= 13) {
            return this.outside;
        }
        return this.top[column + row * 13];
    }

    float floor(Swarm.Motion m, float x, float z) {
        return (float)((double)this.floorAt(m.anchorX + (double)x, m.anchorZ + (double)z) - m.anchorY);
    }

    static boolean move(@Nullable GroundField field, Swarm s, int k, Swarm.Motion m, float dt) {
        boolean grounded;
        float x = s.px[k] + s.vx[k] * dt;
        float z = s.pz[k] + s.vz[k] * dt;
        float y = s.py[k];
        if (field != null) {
            float step = y + 0.3f;
            if (field.floor(m, x, s.pz[k]) > step) {
                x = s.px[k];
                int n = k;
                s.vx[n] = s.vx[n] * -0.3f;
            }
            if (field.floor(m, x, z) > step) {
                z = s.pz[k];
                int n = k;
                s.vz[n] = s.vz[n] * -0.3f;
            }
        }
        float floor = field != null ? field.floor(m, x, z) : 0.0f;
        boolean bl = grounded = (y += s.vy[k] * dt) <= floor;
        if (grounded) {
            y = floor;
        }
        s.px[k] = x;
        s.py[k] = y;
        s.pz[k] = z;
        return grounded;
    }

    static float springFloor(@Nullable GroundField field, Swarm.Motion m, float x, float z) {
        return field != null ? Math.min(0.0f, field.floor(m, x, z)) : 0.0f;
    }
}

