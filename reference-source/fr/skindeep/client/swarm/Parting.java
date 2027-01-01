/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_3532
 */
package fr.skindeep.client.swarm;

import fr.skindeep.client.swarm.Swarm;
import net.minecraft.class_3532;

final class Parting {
    final float[] ox;
    final float[] oy;
    final float[] oz;
    private final float[] heldUntil;
    private boolean anyOpen;
    private boolean openNext;
    private float openEase;
    private float closeEase;
    private float[] paths = new float[0];
    private int count;
    float widest;
    float clearance;
    int sliceVoxels;
    int sliceBlocked;
    private static final float LEVEL = 0.1f;
    private static final float IN_SLIT = 0.04f;

    Parting(int size) {
        this.ox = new float[size];
        this.oy = new float[size];
        this.oz = new float[size];
        this.heldUntil = new float[size];
    }

    void begin(Swarm.Motion m) {
        this.paths = m.partings;
        this.count = m.partingCount;
        this.openEase = 1.0f - (float)Math.exp(-m.dt * 45.0f);
        this.closeEase = 1.0f - (float)Math.exp(-m.dt * 6.0f);
        this.anyOpen = this.openNext;
        this.openNext = false;
        this.widest = 0.0f;
        this.clearance = Float.MAX_VALUE;
        this.sliceVoxels = 0;
        this.sliceBlocked = 0;
    }

    boolean active() {
        return this.count > 0 || this.anyOpen;
    }

    void apply(Swarm s, int k, float time, boolean carry) {
        boolean opening;
        if (this.count == 0 && !this.anyOpen) {
            return;
        }
        float bx = s.tx[k];
        float by = s.ty[k];
        float bz = s.tz[k];
        float wantX = 0.0f;
        float wantY = 0.0f;
        float wantZ = 0.0f;
        for (int j = 0; j < this.count; ++j) {
            float cz;
            float cy;
            float cx;
            float dist;
            boolean cut;
            int o = j * 12;
            float rx = bx - this.paths[o + 0];
            float dx = this.paths[o + 3];
            float ry = by - this.paths[o + 1];
            float dy = this.paths[o + 4];
            float rz = bz - this.paths[o + 2];
            float dz = this.paths[o + 5];
            float along = rx * dx + ry * dy + rz * dz;
            float lead = this.paths[o + 6];
            if (along > lead || along < -0.4f) continue;
            float radius = this.paths[o + 7];
            float rim = radius * 1.7f;
            boolean bl = cut = this.paths[o + 11] > 0.5f;
            if (cut) {
                float nx = this.paths[o + 8];
                float ny = this.paths[o + 9];
                float nz = this.paths[o + 10];
                float side = rx * nx + ry * ny + rz * nz;
                dist = Math.abs(side);
                if (dist >= rim) continue;
                float sign = dist > 0.001f ? Math.signum(side) : (s.r0[k] < 0.5f ? -1.0f : 1.0f);
                cx = nx * sign;
                cy = ny * sign;
                cz = nz * sign;
            } else {
                cx = rx - along * dx;
                cy = ry - along * dy;
                cz = rz - along * dz;
                float dist2 = cx * cx + cy * cy + cz * cz;
                if (dist2 >= rim * rim) continue;
                dist = (float)Math.sqrt(dist2);
            }
            float open = along > 0.0f ? Swarm.smooth(class_3532.method_15363((float)((lead - along) / (lead * 0.5f)), (float)0.0f, (float)1.0f)) : Swarm.smooth(class_3532.method_15363((float)((0.4f + along) / 0.2f), (float)0.0f, (float)1.0f));
            float push = radius * (1.0f - Swarm.smooth(dist / rim)) * open;
            if (cut) {
                wantX += cx * push;
                wantY += cy * push;
                wantZ += cz * push;
            } else if (dist > 0.001f) {
                float inv = push / dist;
                wantX += cx * inv;
                wantY += cy * inv;
                wantZ += cz * inv;
            } else {
                boolean steep = Math.abs(dy) >= 0.9f;
                float ax = steep ? 0.0f : -dz;
                float ay = steep ? dz : 0.0f;
                float az = steep ? -dy : dx;
                float aLen = (float)Math.sqrt(ax * ax + ay * ay + az * az) + 1.0E-6f;
                float qx = dy * (az /= aLen) - dz * (ay /= aLen);
                float qy = dz * (ax /= aLen) - dx * az;
                float qz = dx * ay - dy * ax;
                float angle = s.r0[k] * ((float)Math.PI * 2);
                float c = class_3532.method_15362((double)angle) * push;
                float sn = class_3532.method_15374((double)angle) * push;
                wantX += ax * c + qx * sn;
                wantY += ay * c + qy * sn;
                wantZ += az * c + qz * sn;
            }
            if (!(along < 0.0f)) continue;
            float drag = 0.15f * open * (1.0f - Swarm.smooth(dist / rim));
            wantX += dx * drag;
            wantY += dy * drag;
            wantZ += dz * drag;
        }
        float curX = this.ox[k];
        float curY = this.oy[k];
        float curZ = this.oz[k];
        float want2 = wantX * wantX + wantY * wantY + wantZ * wantZ;
        float cur2 = curX * curX + curY * curY + curZ * curZ;
        if (want2 == 0.0f && cur2 == 0.0f) {
            if (this.count > 0) {
                this.measureClearance(s, k);
            }
            return;
        }
        boolean bl = opening = want2 > cur2;
        if (want2 > 0.5f * cur2 && want2 > 0.0f) {
            this.heldUntil[k] = time + 0.12f;
        } else if (time < this.heldUntil[k]) {
            wantX = curX;
            wantY = curY;
            wantZ = curZ;
        }
        boolean closing = !opening && time >= this.heldUntil[k];
        float ease = opening ? this.openEase : this.closeEase;
        float nx = curX + (wantX - curX) * ease;
        float ny = curY + (wantY - curY) * ease;
        float nz = curZ + (wantZ - curZ) * ease;
        float n2 = nx * nx + ny * ny + nz * nz;
        if (n2 < 1.0E-8f) {
            nz = 0.0f;
            ny = 0.0f;
            nx = 0.0f;
        } else {
            this.openNext = true;
        }
        if (opening && carry) {
            int n = k;
            s.px[n] = s.px[n] + (nx - curX);
            int n3 = k;
            s.py[n3] = s.py[n3] + (ny - curY);
            int n4 = k;
            s.pz[n4] = s.pz[n4] + (nz - curZ);
        }
        this.ox[k] = nx;
        this.oy[k] = ny;
        this.oz[k] = nz;
        s.tx[k] = bx + nx;
        s.ty[k] = by + ny;
        s.tz[k] = bz + nz;
        if (closing && this.heldUntil[k] > 0.0f && carry) {
            this.heldUntil[k] = 0.0f;
            int n = k;
            s.vx[n] = s.vx[n] - curX * 9.0f;
            int n5 = k;
            s.vy[n5] = s.vy[n5] - curY * 9.0f;
            int n6 = k;
            s.vz[n6] = s.vz[n6] - curZ * 9.0f;
        }
        if (closing && n2 > 4.0E-4f) {
            s.cohesion[k] = Math.min(s.cohesion[k], 0.7f + 0.15f * s.r1[k]);
            s.holdUntil[k] = Math.max(s.holdUntil[k], time + 0.05f + 0.15f * s.r2[k]);
        }
        this.widest = Math.max(this.widest, (float)Math.sqrt(n2));
        this.measureClearance(s, k);
    }

    private void measureClearance(Swarm s, int k) {
        for (int j = 0; j < this.count; ++j) {
            int o = j * 12;
            float rx = s.px[k] - this.paths[o + 0];
            float dx = this.paths[o + 3];
            float ry = s.py[k] - this.paths[o + 1];
            float dy = this.paths[o + 4];
            float rz = s.pz[k] - this.paths[o + 2];
            float dz = this.paths[o + 5];
            float along = rx * dx + ry * dy + rz * dz;
            if (Math.abs(along) > 0.1f) continue;
            if (this.paths[o + 11] > 0.5f) {
                float side = Math.abs(rx * this.paths[o + 8] + ry * this.paths[o + 9] + rz * this.paths[o + 10]);
                if (!(side < this.paths[o + 7] * 1.7f)) continue;
                ++this.sliceVoxels;
                if (!(side < 0.04f)) continue;
                ++this.sliceBlocked;
                continue;
            }
            float cx = rx - along * dx;
            float cy = ry - along * dy;
            float cz = rz - along * dz;
            this.clearance = Math.min(this.clearance, (float)Math.sqrt(cx * cx + cy * cy + cz * cz));
        }
    }
}

