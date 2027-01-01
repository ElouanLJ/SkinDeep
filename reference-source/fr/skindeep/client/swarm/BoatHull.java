/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_3532
 *  org.jetbrains.annotations.Nullable
 */
package fr.skindeep.client.swarm;

import fr.skindeep.client.swarm.BoatLayout;
import fr.skindeep.client.swarm.BodyFrame;
import fr.skindeep.client.swarm.Swarm;
import net.minecraft.class_3532;
import org.jetbrains.annotations.Nullable;

final class BoatHull {
    private final int size;
    @Nullable
    private BoatLayout layout;
    private boolean on;
    private float yaw;
    private float waterY;
    private float rowPhase;
    private float base;
    private final float[] place = new float[3];
    private final float[] placeBefore = new float[3];

    BoatHull(int size) {
        this.size = size;
    }

    boolean active() {
        return this.on;
    }

    float yaw() {
        return this.yaw;
    }

    boolean onPaddle(int k) {
        return this.layout != null && this.layout.onPaddle(k);
    }

    float spacing() {
        return this.layout != null ? this.layout.spacing : 0.06f;
    }

    float floor(int k) {
        if (this.layout == null) {
            return -1.0E9f;
        }
        this.layout.place(k, this.rowPhase, this.place);
        return this.waterY - 0.08f + this.place[1] - 0.015f - 0.030000001f;
    }

    void follow(Swarm s, BodyFrame body, Swarm.Motion m) {
        float lift;
        float turn;
        if (m.water > 0.0f) {
            if (this.layout == null) {
                this.layout = new BoatLayout(this.size);
            }
            if (!this.on) {
                this.layout.assign(body, m.boatYaw);
            }
        }
        float f = turn = this.on ? class_3532.method_15393((float)((m.boatYaw - this.yaw) * 57.295776f)) * ((float)Math.PI / 180) : 0.0f;
        if (turn != 0.0f) {
            for (int k = 0; k < this.size; ++k) {
                float a = turn * s.waterShare[k];
                if (a == 0.0f) continue;
                float sin = class_3532.method_15374((double)a);
                float cos = class_3532.method_15362((double)a);
                float x = s.px[k];
                float z = s.pz[k];
                s.px[k] = x * cos - z * sin;
                s.pz[k] = x * sin + z * cos;
                x = s.vx[k];
                z = s.vz[k];
                s.vx[k] = x * cos - z * sin;
                s.vz[k] = x * sin + z * cos;
            }
        }
        float f2 = lift = this.on ? m.boatBase - this.base : 0.0f;
        if (lift != 0.0f) {
            for (int k = 0; k < this.size; ++k) {
                int n = k;
                s.py[n] = s.py[n] + lift * s.waterShare[k];
            }
        }
        if (this.on && m.rowPhase != this.rowPhase) {
            float sin = class_3532.method_15374((double)m.boatYaw);
            float cos = class_3532.method_15362((double)m.boatYaw);
            for (int k = 0; k < this.size; ++k) {
                if (s.waterShare[k] <= 0.0f || !this.layout.onPaddle(k)) continue;
                this.layout.place(k, this.rowPhase, this.placeBefore);
                this.layout.place(k, m.rowPhase, this.place);
                float df = (this.place[0] - this.placeBefore[0]) * s.waterShare[k];
                float dy = (this.place[1] - this.placeBefore[1]) * s.waterShare[k];
                float ds = (this.place[2] - this.placeBefore[2]) * s.waterShare[k];
                int n = k;
                s.px[n] = s.px[n] + (-df * sin + ds * cos);
                int n2 = k;
                s.py[n2] = s.py[n2] + dy;
                int n3 = k;
                s.pz[n3] = s.pz[n3] + (df * cos + ds * sin);
            }
        }
        this.on = m.water > 0.0f;
        this.yaw = m.boatYaw;
        this.rowPhase = m.rowPhase;
        this.waterY = m.waterY;
        this.base = m.boatBase;
    }

    float target(Swarm s, int k, Swarm.Motion m, float[] out) {
        if (m.water <= 0.0f || this.layout == null) {
            return 0.0f;
        }
        float onBoat = Swarm.smooth(class_3532.method_15363((float)(m.water * 1.6f - s.r1[k] * 0.6f), (float)0.0f, (float)1.0f));
        if (onBoat <= 0.0f) {
            return 0.0f;
        }
        this.layout.place(k, m.rowPhase, this.place);
        float lf = this.place[0];
        float ls = this.place[2];
        float sin = class_3532.method_15374((double)m.boatYaw);
        float cos = class_3532.method_15362((double)m.boatYaw);
        float rock = 0.025f * (ls * class_3532.method_15374((double)(m.time * 1.7f)) + 0.5f * lf * class_3532.method_15374((double)(m.time * 1.1f + 1.0f)));
        out[0] = -lf * sin + ls * cos;
        out[1] = m.boatBase + this.place[1] + rock + 0.015f * class_3532.method_15374((double)(m.time * 2.1f));
        out[2] = lf * cos + ls * sin;
        return onBoat;
    }

    void keepAfloat(Swarm s, int k) {
        if (s.waterShare[k] < 0.99f) {
            return;
        }
        float floor = this.floor(k);
        if (s.py[k] < floor) {
            s.py[k] = floor;
            if (s.vy[k] < 0.0f) {
                s.vy[k] = 0.0f;
            }
        }
    }
}

