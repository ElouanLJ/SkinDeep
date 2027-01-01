/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_3532
 */
package fr.skindeep.client.swarm;

import fr.skindeep.client.swarm.Swarm;
import net.minecraft.class_3532;

final class Blow {
    private Blow() {
    }

    static void strike(Swarm s, float now, float hx, float hy, float hz, float dx, float dy, float dz, float strength) {
        float radius = 0.42f * (0.75f + 0.5f * strength);
        for (int k = 0; k < s.size; ++k) {
            float rz;
            float ry;
            float rx;
            float d;
            if (s.pin[k] > 0.5f || (d = (float)Math.sqrt((rx = s.px[k] - hx) * rx + (ry = s.py[k] - hy) * ry + (rz = s.pz[k] - hz) * rz)) >= radius * 2.2f) continue;
            float w = 1.0f - Swarm.smooth(Math.min(1.0f, d / radius));
            if (w <= 0.0f) {
                float flinch = 0.5f * strength * (1.0f - d / (radius * 2.2f));
                int n = k;
                s.vx[n] = s.vx[n] + dx * flinch;
                int n2 = k;
                s.vy[n2] = s.vy[n2] + dy * flinch;
                int n3 = k;
                s.vz[n3] = s.vz[n3] + dz * flinch;
                continue;
            }
            float push = 3.2f * strength * w * (0.6f + 0.8f * s.r1[k]);
            float spread = 1.6f * strength * w * (0.3f + s.r2[k]);
            float inv = d > 0.001f ? 1.0f / d : 0.0f;
            int n = k;
            s.vx[n] = s.vx[n] + (dx * push + rx * inv * spread + (s.r0[k] - 0.5f) * spread);
            int n4 = k;
            s.vy[n4] = s.vy[n4] + (dy * push + ry * inv * spread + (s.r3[k] - 0.5f) * spread);
            int n5 = k;
            s.vz[n5] = s.vz[n5] + (dz * push + rz * inv * spread + (s.r2[k] - 0.5f) * spread);
            s.cohesion[k] = Math.min(s.cohesion[k], class_3532.method_16439((float)w, (float)1.0f, (float)0.15f));
            s.holdUntil[k] = Math.max(s.holdUntil[k], now + 0.18f * w * s.r3[k]);
        }
    }
}

