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

final class HardLanding {
    final boolean[] splashed;
    boolean active;
    float time;
    float spillLevel;
    private float spillRadius;
    private float standingSquash;
    private float top;
    private float hold;
    private float end;

    HardLanding(int size) {
        this.splashed = new boolean[size];
    }

    void continueFrom(HardLanding from, int[] source) {
        for (int k = 0; k < this.splashed.length; ++k) {
            this.splashed[k] = from.splashed[source[k]];
        }
        this.active = from.active;
        this.time = from.time;
        this.spillLevel = from.spillLevel;
        this.spillRadius = from.spillRadius;
        this.standingSquash = from.standingSquash;
        this.top = from.top;
        this.hold = from.hold;
        this.end = from.end;
    }

    void begin(Swarm s, BodyFrame body, float now, float strength, float fallSpeed) {
        this.active = true;
        this.time = now;
        this.spillLevel = class_3532.method_16439((float)strength, (float)0.22f, (float)1.0f);
        this.spillRadius = class_3532.method_16439((float)strength, (float)0.55f, (float)1.7f);
        this.standingSquash = class_3532.method_16439((float)strength, (float)0.18f, (float)0.4f);
        float height = 0.3f;
        for (int k = 0; k < s.size; ++k) {
            height = Math.max(height, body.cy[k]);
        }
        this.top = height;
        float slam = Math.max(fallSpeed * 0.6f, -14.0f);
        float highest = 0.0f;
        for (int k = 0; k < s.size; ++k) {
            if (!(s.pin[k] <= 0.5f)) continue;
            highest = Math.max(highest, s.py[k] - body.cy[k]);
        }
        this.hold = class_3532.method_16439((float)strength, (float)0.05f, (float)0.18f) + highest / 14.0f;
        float lastReturn = 0.0f;
        for (int k = 0; k < s.size; ++k) {
            this.splashed[k] = false;
            if (s.pin[k] > 0.5f) continue;
            s.vy[k] = Math.min(s.vy[k], slam * (0.7f + 0.3f * s.r2[k]));
            float h = class_3532.method_15363((float)(body.cy[k] / this.top), (float)0.0f, (float)1.0f);
            if (h >= this.spillLevel + (s.r3[k] - 0.5f) * 0.15f) {
                s.cohesion[k] = 1.0f - 0.3f * strength * s.r1[k] * s.r1[k];
                s.holdUntil[k] = now;
                continue;
            }
            this.splashed[k] = true;
            float depth = class_3532.method_15363((float)(1.0f - h / Math.max(0.05f, this.spillLevel)), (float)0.0f, (float)1.0f);
            float x = body.cx[k];
            float z = body.cz[k];
            float outward = x * x + z * z > 1.0E-6f ? (float)class_3532.method_15349((double)z, (double)x) : s.r0[k] * ((float)Math.PI * 2);
            float angle = outward + (s.r1[k] - 0.5f) * 1.6f + (s.r0[k] - 0.5f) * (s.r2[k] - 0.5f) * 4.0f;
            float speed = this.spillRadius * 5.0f * (0.25f + 0.75f * depth) * (0.3f + 0.9f * s.r1[k] * s.r2[k] + 0.2f * s.r3[k]);
            s.vx[k] = class_3532.method_15362((double)angle) * speed;
            s.vz[k] = class_3532.method_15374((double)angle) * speed;
            int n = k;
            s.vy[n] = s.vy[n] + 2.5f * (0.3f + strength) * s.r0[k] * s.r3[k];
            s.cohesion[k] = 0.0f;
            float stay = 0.2f + this.hold + 0.45f * (0.5f * (s.r2[k] + s.r3[k]) + 0.5f * depth * s.r0[k]);
            s.holdUntil[k] = now + stay;
            lastReturn = Math.max(lastReturn, stay);
        }
        this.end = Math.max(lastReturn + 1.2f, 0.2f + this.hold + 0.05f + Math.max(0.45f, 0.70769227f));
    }

    void update(float now) {
        if (this.active && now - this.time > this.end) {
            this.active = false;
        }
    }

    boolean crashing(float now) {
        return this.active && now - this.time < 0.2f + this.hold;
    }

    boolean free(Swarm s, int k, float now) {
        return this.active && this.splashed[k] && now < s.holdUntil[k];
    }

    float returnDelay(float a, float b) {
        return 0.2f + this.hold + 0.225f * (a + b);
    }

    void applyTarget(Swarm s, int k, float now, BodyFrame body) {
        if (this.splashed[k]) {
            return;
        }
        float h = class_3532.method_15363((float)(body.cy[k] / this.top), (float)0.0f, (float)1.0f);
        float u = now - this.time - h * 0.05f - s.r3[k] * 0.04f;
        if (u <= 0.0f) {
            return;
        }
        float floor = this.spillLevel * this.top;
        float squash = this.standingSquash * this.squashEnvelope(u) * (0.8f + 0.4f * s.r2[k]);
        float bulge = 1.0f + 0.6f * squash * (0.7f + 0.6f * s.r1[k]);
        int n = k;
        s.tx[n] = s.tx[n] * bulge;
        int n2 = k;
        s.tz[n2] = s.tz[n2] * bulge;
        int n3 = k;
        s.ty[n3] = s.ty[n3] - (Math.max(0.0f, floor - 0.06f) * this.spillEnvelope(u) + (s.ty[k] - floor) * squash);
    }

    void afterSpring(Swarm s, int k, Swarm.Motion m, boolean crashing, float dt) {
        if (crashing && s.py[k] > s.ty[k]) {
            s.py[k] = Math.max(s.ty[k], s.py[k] - 14.0f * dt);
        }
        if (!this.active || s.py[k] >= 0.0f) {
            return;
        }
        float floor = GroundField.springFloor(m.ground, m, s.px[k], s.pz[k]);
        if (s.py[k] < floor) {
            s.py[k] = floor;
            if (s.vy[k] < 0.0f) {
                s.vy[k] = 0.0f;
            }
        }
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
        if (GroundField.move(m.ground, s, k, m, dt)) {
            if (s.vy[k] < 0.0f) {
                s.vy[k] = s.vy[k] < -2.0f ? -s.vy[k] * (0.15f + 0.25f * s.r3[k]) : 0.0f;
            }
            float follow = 1.0f * (0.7f + 0.6f * s.r1[k]);
            float goalX = m.velX * follow;
            float goalZ = m.velZ * follow;
            float friction = (float)Math.exp(-dt * 5.0f * (0.6f + 0.8f * s.r2[k]));
            s.vx[k] = goalX + (s.vx[k] - goalX) * friction;
            s.vz[k] = goalZ + (s.vz[k] - goalZ) * friction;
        }
    }

    private float spillEnvelope(float u) {
        if (u < 0.2f) {
            return Swarm.smooth(u / 0.2f);
        }
        if ((u -= 0.2f + this.hold) < 0.0f) {
            return 1.0f;
        }
        return 1.0f - Swarm.smooth(Math.min(1.0f, u / 0.45f));
    }

    private float squashEnvelope(float u) {
        if (u < 0.06f) {
            return Swarm.smooth(u / 0.06f);
        }
        if ((u -= 0.2f + this.hold) < 0.0f) {
            return 1.0f;
        }
        return (float)Math.exp(-u * 6.5f) * class_3532.method_15362((double)(u * 9.0f));
    }
}

