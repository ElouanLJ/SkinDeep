/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_3532
 */
package fr.skindeep.client.swarm;

import fr.skindeep.client.swarm.BodyFrame;
import fr.skindeep.client.swarm.GroundField;
import fr.skindeep.client.swarm.Swarm;
import net.minecraft.class_3532;

final class Blast {
    private final boolean[] torn;
    private final boolean[] thrown;
    private final boolean[] pending;
    private final float[] launchAt;
    private final float[] kickX;
    private final float[] kickY;
    private final float[] kickZ;
    private final float[] returnAt;
    boolean active;
    float time;
    private float end;
    float tornShare;
    private float heldUntil = -1.0f;

    Blast(int size) {
        this.torn = new boolean[size];
        this.thrown = new boolean[size];
        this.pending = new boolean[size];
        this.launchAt = new float[size];
        this.kickX = new float[size];
        this.kickY = new float[size];
        this.kickZ = new float[size];
        this.returnAt = new float[size];
    }

    void begin(Swarm s, BodyFrame body, float now, float ex, float ey, float ez, float strength) {
        this.active = true;
        this.time = now;
        float nearest = Float.MAX_VALUE;
        float farthest = 0.0f;
        for (int k = 0; k < s.size; ++k) {
            float d = Blast.distance(s, k, ex, ey, ez);
            nearest = Math.min(nearest, d);
            farthest = Math.max(farthest, d);
        }
        float depthSpan = Math.max(0.05f, farthest - nearest);
        float reach = class_3532.method_15363((float)((strength - 0.1f) / 0.65f), (float)0.0f, (float)1.0f);
        float lastReturn = 0.0f;
        float firstReturn = Float.MAX_VALUE;
        int tornCount = 0;
        for (int k = 0; k < s.size; ++k) {
            float rx = s.px[k] - ex;
            float ry = s.py[k] - ey;
            float rz = s.pz[k] - ez;
            float d = (float)Math.sqrt(rx * rx + ry * ry + rz * rz) + 1.0E-4f;
            float depth = (d - nearest) / depthSpan;
            this.pending[k] = true;
            this.thrown[k] = false;
            this.launchAt[k] = now + (d - nearest) / 6.0f;
            this.torn[k] = depth < reach * 1.15f + (s.r3[k] - 0.5f) * 0.3f && reach > 0.0f && s.pin[k] <= 0.5f;
            float ax = rx / d;
            float ay = ry / d;
            float az = rz / d;
            if (this.torn[k]) {
                ++tornCount;
                float speed = 6.5f * (0.35f + 0.65f * strength) * (1.0f - 0.45f * depth) * (0.55f + 0.9f * s.r1[k]);
                float scatter = 0.7f * speed;
                this.kickX[k] = ax * speed + (s.r0[k] - 0.5f) * scatter;
                this.kickY[k] = ay * speed + (s.r2[k] - 0.5f) * scatter + 4.5f * strength * (0.3f + s.r0[k] * s.r3[k] + 0.4f * s.r2[k]);
                this.kickZ[k] = az * speed + (s.r3[k] - 0.5f) * scatter;
                float back = this.launchAt[k] - now + 2.75f * (0.6f + 0.4f * strength) + body.height(k) * 0.45f + 0.35f * s.r1[k] * s.r2[k];
                this.returnAt[k] = now + back;
                lastReturn = Math.max(lastReturn, back);
                firstReturn = Math.min(firstReturn, this.returnAt[k]);
                continue;
            }
            float shake = 2.2f * strength * (1.0f - 0.6f * depth) * (0.5f + s.r1[k]);
            this.kickX[k] = ax * shake;
            this.kickY[k] = ay * shake;
            this.kickZ[k] = az * shake;
        }
        this.tornShare = (float)tornCount / (float)Math.max(1, s.size);
        this.end = lastReturn + 1.2f;
        this.heldUntil = this.tornShare >= 0.85f ? firstReturn : -1.0f;
    }

    boolean holdsBody(float now) {
        return this.active && now < this.heldUntil;
    }

    private static float distance(Swarm s, int k, float ex, float ey, float ez) {
        float rx = s.px[k] - ex;
        float ry = s.py[k] - ey;
        float rz = s.pz[k] - ez;
        return (float)Math.sqrt(rx * rx + ry * ry + rz * rz);
    }

    void update(float now) {
        if (this.active && now - this.time > this.end) {
            this.active = false;
        }
    }

    void reach(Swarm s, int k, float now) {
        if (!this.active || !this.pending[k] || now < this.launchAt[k]) {
            return;
        }
        this.pending[k] = false;
        if (this.torn[k]) {
            this.thrown[k] = true;
            s.vx[k] = this.kickX[k];
            s.vy[k] = this.kickY[k];
            s.vz[k] = this.kickZ[k];
            s.cohesion[k] = 0.0f;
            s.holdUntil[k] = this.returnAt[k];
        } else {
            int n = k;
            s.vx[n] = s.vx[n] + this.kickX[k];
            int n2 = k;
            s.vy[n2] = s.vy[n2] + this.kickY[k];
            int n3 = k;
            s.vz[n3] = s.vz[n3] + this.kickZ[k];
            s.cohesion[k] = Math.min(s.cohesion[k], 0.3f);
            s.holdUntil[k] = Math.max(s.holdUntil[k], now + 0.08f * s.r2[k]);
        }
    }

    boolean free(Swarm s, int k, float now) {
        if (!this.active || !this.thrown[k]) {
            return false;
        }
        if (now < this.returnAt[k]) {
            return true;
        }
        this.thrown[k] = false;
        int n = k;
        s.vy[n] = s.vy[n] + 3.2f * (0.6f + 0.8f * s.r0[k]);
        s.cohesion[k] = 0.3f * (0.6f + 0.8f * s.r3[k]);
        s.holdUntil[k] = now;
        return false;
    }

    boolean away(int k) {
        return this.active && this.thrown[k];
    }

    void flyFree(Swarm s, int k, Swarm.Motion m, float dt) {
        int n = k;
        s.px[n] = s.px[n] - m.moveX;
        int n2 = k;
        s.py[n2] = s.py[n2] - m.moveY;
        int n3 = k;
        s.pz[n3] = s.pz[n3] - m.moveZ;
        int n4 = k;
        s.vy[n4] = s.vy[n4] - 25.0f * dt;
        float drag = (float)Math.exp(-dt * 0.8f);
        int n5 = k;
        s.vx[n5] = s.vx[n5] * drag;
        int n6 = k;
        s.vz[n6] = s.vz[n6] * drag;
        if (GroundField.move(m.ground, s, k, m, dt)) {
            if (s.vy[k] < 0.0f) {
                s.vy[k] = s.vy[k] < -2.0f ? -s.vy[k] * (0.2f + 0.3f * s.r3[k]) : 0.0f;
            }
            float friction = (float)Math.exp(-dt * 5.0f * (0.6f + 0.8f * s.r2[k]));
            int n7 = k;
            s.vx[n7] = s.vx[n7] * friction;
            int n8 = k;
            s.vz[n8] = s.vz[n8] * friction;
        }
    }
}

