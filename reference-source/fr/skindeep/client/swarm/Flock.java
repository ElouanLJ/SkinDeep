/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_3532
 */
package fr.skindeep.client.swarm;

import fr.skindeep.client.swarm.BodyFrame;
import fr.skindeep.client.swarm.Flight;
import fr.skindeep.client.swarm.Swarm;
import net.minecraft.class_3532;

final class Flock {
    private float p0x;
    private float p0y;
    private float p0z;
    private float p1x;
    private float p1y;
    private float p1z;
    private final float arc;
    private final float sway;
    private final float acrossX;
    private final float acrossZ;
    private final float travelStart;
    private final float travelTime;
    private final float[] bx;
    private final float[] by;
    private final float[] bz;
    private final float[] phase;
    private final float[] leaveAt;
    private final float[] settle;
    private final float[] departAt;
    private final float[] kick;
    private float frameTime = Float.NaN;
    private float mx;
    private float my;
    private float mz;
    private float fx;
    private float fy;
    private float fz;
    private float sx;
    private float sy;
    private float sz;
    private float ux;
    private float uy;
    private float uz;
    private float stretch;
    private float radius;

    private Flock(int size, float arc, float sway, float acrossX, float acrossZ, float travelStart, float travelTime) {
        this.arc = arc;
        this.sway = sway;
        this.acrossX = acrossX;
        this.acrossZ = acrossZ;
        this.travelStart = travelStart;
        this.travelTime = travelTime;
        this.bx = new float[size];
        this.by = new float[size];
        this.bz = new float[size];
        this.phase = new float[size];
        this.leaveAt = new float[size];
        this.settle = new float[size];
        this.departAt = new float[size];
        this.kick = new float[size];
    }

    static Flock plan(Swarm swarm, BodyFrame body, float time, float dx, float dy, float dz, float hx, float hy, float hz, float[] departAt, float[] duration) {
        int n = swarm.size;
        float distance = (float)Math.sqrt(dx * dx + dy * dy + dz * dz);
        float horizontal = (float)Math.sqrt(dx * dx + dz * dz);
        float wayX = horizontal > 0.001f ? dx / horizontal : 1.0f;
        float wayZ = horizontal > 0.001f ? dz / horizontal : 0.0f;
        float travelStart = time + 0.33f;
        float travelTime = 0.45f + distance / 34.0f;
        float sway = (Flock.hash(Float.floatToIntBits(time), 7) - 0.5f) * 2.0f * 0.12f * distance;
        Flock f = new Flock(n, 0.12f * distance + 0.5f, sway, -wayZ, wayX, travelStart, travelTime);
        f.p0x = wayX * 0.4f;
        f.p0y = 1.6f;
        f.p0z = wayZ * 0.4f;
        f.p1x = dx - wayX * 0.3f;
        f.p1y = dy + 1.3f;
        f.p1z = dz - wayZ * 0.3f;
        float[] fromHand = new float[n];
        float farthest = 0.001f;
        for (int k = 0; k < n; ++k) {
            float ex = body.cx[k] - hx;
            float ey = body.cy[k] - hy;
            float ez = body.cz[k] - hz;
            fromHand[k] = (float)Math.sqrt(ex * ex + ey * ey + ez * ez);
            farthest = Math.max(farthest, fromHand[k]);
        }
        float arrive = travelStart + travelTime;
        for (int k = 0; k < n; ++k) {
            float u = Flock.hash(k, 11) * 2.0f - 1.0f;
            float a = Flock.hash(k, 12) * ((float)Math.PI * 2);
            float r = (float)Math.pow(Flock.hash(k, 13), 0.5);
            float ring = (float)Math.sqrt(1.0f - u * u);
            f.bx[k] = r * u;
            f.by[k] = r * ring * class_3532.method_15362((double)a);
            f.bz[k] = r * ring * class_3532.method_15374((double)a);
            f.phase[k] = Flock.hash(k, 14);
            f.kick[k] = 0.2f + 0.4f * Flock.hash(k, 15);
            f.departAt[k] = departAt[k] = time + Flight.departDelay(fromHand[k] / farthest) + 0.06f * swarm.r0[k];
            float leave = arrive - 0.15f + 0.35f * body.height(k) + 0.08f * swarm.r1[k];
            f.leaveAt[k] = Math.max(leave, departAt[k] + 0.35f);
            f.settle[k] = 0.35f * (0.85f + 0.3f * swarm.r2[k]);
            duration[k] = f.leaveAt[k] + f.settle[k] - departAt[k];
        }
        return f;
    }

    void followAnchor(float mx, float my, float mz) {
        this.p0x -= mx;
        this.p0y -= my;
        this.p0z -= mz;
        this.p1x -= mx;
        this.p1y -= my;
        this.p1z -= mz;
        this.frameTime = Float.NaN;
    }

    void place(Swarm s, int k, float time, float startX, float startY, float startZ, float[] out) {
        this.frame(time);
        float ax = this.bx[k];
        float ay = this.by[k];
        float az = this.bz[k];
        float t = time + this.phase[k] * 7.0f;
        float across = (float)Math.sqrt(ay * ay + az * az);
        float turn = time * 2.4f * (1.5f - across) + this.phase[k] * 0.6f;
        float cos = class_3532.method_15362((double)turn);
        float sin = class_3532.method_15374((double)turn);
        float oy = ay * cos - az * sin;
        float oz = ay * sin + az * cos;
        float ox = ax + 0.12f * class_3532.method_15374((double)(t * 2.9f));
        float along = ox * this.radius * this.stretch;
        float side = (oy += 0.126f * class_3532.method_15374((double)(ax * 3.0f + time * 4.3f + 1.7f))) * this.radius / (float)Math.sqrt(this.stretch);
        float up = (oz += 0.18f * class_3532.method_15374((double)(ax * 4.0f - time * 6.0f))) * this.radius / (float)Math.sqrt(this.stretch);
        float cx = this.mx + this.fx * along + this.sx * side + this.ux * up;
        float cy = this.my + this.fy * along + this.sy * side + this.uy * up;
        float cz = this.mz + this.fz * along + this.sz * side + this.uz * up;
        float joined = (time - this.departAt[k]) / 0.35f;
        if (joined < 1.0f) {
            float e = Swarm.smooth(Math.max(0.0f, joined));
            float lift = this.kick[k] * class_3532.method_15374((double)(e * (float)Math.PI));
            out[0] = class_3532.method_16439((float)e, (float)startX, (float)cx);
            out[1] = class_3532.method_16439((float)e, (float)startY, (float)cy) + lift;
            out[2] = class_3532.method_16439((float)e, (float)startZ, (float)cz);
            return;
        }
        float back = (time - this.leaveAt[k]) / this.settle[k];
        if (back <= 0.0f) {
            out[0] = cx;
            out[1] = cy;
            out[2] = cz;
            return;
        }
        float e = Swarm.smooth(Math.min(1.0f, back));
        float swirl = (this.phase[k] - 0.5f) * 0.6f * class_3532.method_15374((double)(e * (float)Math.PI));
        out[0] = class_3532.method_16439((float)e, (float)cx, (float)s.tx[k]) + this.acrossX * swirl;
        out[1] = class_3532.method_16439((float)e, (float)cy, (float)s.ty[k]);
        out[2] = class_3532.method_16439((float)e, (float)cz, (float)s.tz[k]) + this.acrossZ * swirl;
    }

    private float travel(float time) {
        return Swarm.smooth(class_3532.method_15363((float)((time - this.travelStart) / this.travelTime), (float)0.0f, (float)1.0f));
    }

    float cameraTravel(float time) {
        return this.travel(time - 0.12f);
    }

    void cameraArc(float e, float[] out) {
        float bend = class_3532.method_15374((double)(e * (float)Math.PI)) * 0.7f;
        out[0] = this.acrossX * this.sway * bend;
        out[1] = this.arc * bend;
        out[2] = this.acrossZ * this.sway * bend;
    }

    private void frame(float time) {
        float dz;
        float dy;
        if (time == this.frameTime) {
            return;
        }
        this.frameTime = time;
        float e = this.travel(time);
        float bend = class_3532.method_15374((double)(e * (float)Math.PI));
        float bob = 0.08f * class_3532.method_15374((double)(time * 4.0f)) * (1.0f - bend);
        this.mx = class_3532.method_16439((float)e, (float)this.p0x, (float)this.p1x) + this.acrossX * this.sway * bend;
        this.my = class_3532.method_16439((float)e, (float)this.p0y, (float)this.p1y) + this.arc * bend + bob;
        this.mz = class_3532.method_16439((float)e, (float)this.p0z, (float)this.p1z) + this.acrossZ * this.sway * bend;
        float slope = class_3532.method_15362((double)(e * (float)Math.PI)) * (float)Math.PI;
        float dx = this.p1x - this.p0x + this.acrossX * this.sway * slope;
        float length = (float)Math.sqrt(dx * dx + (dy = this.p1y - this.p0y + this.arc * slope) * dy + (dz = this.p1z - this.p0z + this.acrossZ * this.sway * slope) * dz);
        if (length < 0.001f) {
            dx = -this.acrossZ;
            dy = 0.0f;
            dz = this.acrossX;
            length = 1.0f;
        }
        this.fx = dx / length;
        this.fy = dy / length;
        this.fz = dz / length;
        float upX = -this.fy * this.fx;
        float upY = 1.0f - this.fy * this.fy;
        float upZ = -this.fy * this.fz;
        float upLength = (float)Math.sqrt(upX * upX + upY * upY + upZ * upZ);
        if (upLength < 0.001f) {
            upX = this.acrossX;
            upY = 0.0f;
            upZ = this.acrossZ;
            upLength = 1.0f;
        }
        this.ux = upX / upLength;
        this.uy = upY / upLength;
        this.uz = upZ / upLength;
        this.sx = this.fy * this.uz - this.fz * this.uy;
        this.sy = this.fz * this.ux - this.fx * this.uz;
        this.sz = this.fx * this.uy - this.fy * this.ux;
        float u = class_3532.method_15363((float)((time - this.travelStart) / this.travelTime), (float)0.0f, (float)1.0f);
        this.stretch = 1.0f + 6.4f * u * (1.0f - u);
        this.radius = 0.55f * (1.0f + 0.12f * class_3532.method_15374((double)(time * 2.3f)));
    }

    private static float hash(int k, int salt) {
        int h = k * -1640531535 + salt * -2048144777;
        h ^= h >>> 15;
        h *= 739982445;
        h ^= h >>> 12;
        h *= 695872825;
        h ^= h >>> 15;
        return (float)(h >>> 8) / 1.6777216E7f;
    }
}

