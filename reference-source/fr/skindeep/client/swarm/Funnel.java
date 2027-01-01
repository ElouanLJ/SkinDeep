/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_3532
 */
package fr.skindeep.client.swarm;

import fr.skindeep.client.swarm.BodyFrame;
import fr.skindeep.client.swarm.Swarm;
import net.minecraft.class_3532;

final class Funnel {
    private final float[] holes;
    private final float reach;
    private final float dirX;
    private final float dirZ;
    private final int[] holeOf;
    private final float[] approach;
    private final float[] cross;
    private final float[] emerge;
    private final float[] bendX;
    private final float[] bendY;
    private final float[] bendZ;

    private Funnel(int size, float[] holes, float reach, float dirX, float dirZ) {
        this.holes = holes;
        this.reach = reach;
        this.dirX = dirX;
        this.dirZ = dirZ;
        this.holeOf = new int[size];
        this.approach = new float[size];
        this.cross = new float[size];
        this.emerge = new float[size];
        this.bendX = new float[size];
        this.bendY = new float[size];
        this.bendZ = new float[size];
    }

    static Funnel plan(Swarm swarm, BodyFrame body, float time, float[] holes, float dirX, float dirZ, float depth, float destX, float destY, float destZ, float[] departAt, float[] duration) {
        int n = swarm.size;
        Funnel f = new Funnel(n, (float[])holes.clone(), depth + 0.04f, dirX, dirZ);
        float sideX = -dirZ;
        float sideZ = dirX;
        int count = holes.length / 3;
        float[] toHole = new float[n];
        float farthest = 0.001f;
        for (int k = 0; k < n; ++k) {
            int h;
            float side = body.cx[k] * sideX + body.cz[k] * sideZ;
            float up = body.cy[k];
            float best = Float.MAX_VALUE;
            for (h = 0; h < count; ++h) {
                float ds = holes[3 * h] * sideX + holes[3 * h + 2] * sideZ - side;
                float du = holes[3 * h + 1] - up;
                float d = ds * ds + du * du;
                if (!(d < best)) continue;
                best = d;
                f.holeOf[k] = h;
            }
            h = 3 * f.holeOf[k];
            float ex = holes[h] - dirX * f.reach - body.cx[k];
            float ey = holes[h + 1] - body.cy[k];
            float ez = holes[h + 2] - dirZ * f.reach - body.cz[k];
            toHole[k] = (float)Math.sqrt(ex * ex + ey * ey + ez * ez);
            farthest = Math.max(farthest, toHole[k]);
        }
        float speed = 2.5f;
        for (int k = 0; k < n; ++k) {
            departAt[k] = time + 1.2f * toHole[k] / farthest + 0.08f * swarm.r0[k];
            f.approach[k] = Math.max(0.05f, toHole[k] / speed);
            f.cross[k] = 2.0f * f.reach / speed;
            int h = 3 * f.holeOf[k];
            float ox = holes[h] + dirX * f.reach;
            float oy = holes[h + 1];
            float oz = holes[h + 2] + dirZ * f.reach;
            float tx = destX + body.cx[k] - ox;
            float ty = destY + body.cy[k] - oy;
            float tz = destZ + body.cz[k] - oz;
            float out = (float)Math.sqrt(tx * tx + ty * ty + tz * tz);
            f.emerge[k] = Math.max(0.08f, out / speed) * (0.9f + 0.3f * swarm.r1[k]);
            float bend = 0.4f * Math.min(1.0f, out);
            f.bendX[k] = dirX * 0.35f + sideX * (swarm.r2[k] - 0.5f) * bend;
            f.bendY[k] = (swarm.r3[k] - 0.5f) * bend;
            f.bendZ[k] = dirZ * 0.35f + sideZ * (swarm.r2[k] - 0.5f) * bend;
            duration[k] = f.approach[k] + f.cross[k] + f.emerge[k];
        }
        return f;
    }

    float firstOut(float[] departAt) {
        float first = Float.MAX_VALUE;
        for (int k = 0; k < departAt.length; ++k) {
            first = Math.min(first, departAt[k] + this.approach[k] + this.cross[k]);
        }
        return first;
    }

    void followAnchor(float mx, float my, float mz) {
        for (int h = 0; h < this.holes.length; h += 3) {
            int n = h;
            this.holes[n] = this.holes[n] - mx;
            int n2 = h + 1;
            this.holes[n2] = this.holes[n2] - my;
            int n3 = h + 2;
            this.holes[n3] = this.holes[n3] - mz;
        }
    }

    void place(Swarm s, int k, float time, float departAt, float sx, float sy, float sz, float[] out) {
        int h = 3 * this.holeOf[k];
        float inX = this.holes[h] - this.dirX * this.reach;
        float inY = this.holes[h + 1];
        float inZ = this.holes[h + 2] - this.dirZ * this.reach;
        float outX = this.holes[h] + this.dirX * this.reach;
        float outY = inY;
        float outZ = this.holes[h + 2] + this.dirZ * this.reach;
        float t = time - departAt;
        if (t < this.approach[k]) {
            float u = t / this.approach[k];
            float e = u * u * (2.0f - u);
            out[0] = class_3532.method_16439((float)e, (float)sx, (float)inX);
            out[1] = class_3532.method_16439((float)e, (float)sy, (float)inY);
            out[2] = class_3532.method_16439((float)e, (float)sz, (float)inZ);
            return;
        }
        if ((t -= this.approach[k]) < this.cross[k]) {
            float u = t / this.cross[k];
            out[0] = class_3532.method_16439((float)u, (float)inX, (float)outX);
            out[1] = class_3532.method_16439((float)u, (float)inY, (float)outY);
            out[2] = class_3532.method_16439((float)u, (float)inZ, (float)outZ);
            return;
        }
        float u = class_3532.method_15363((float)((t - this.cross[k]) / this.emerge[k]), (float)0.0f, (float)1.0f);
        float e = 1.0f - (1.0f - u) * (1.0f - u);
        float a = (1.0f - e) * (1.0f - e);
        float b = 2.0f * (1.0f - e) * e;
        float c = e * e;
        out[0] = a * outX + b * (outX + this.bendX[k]) + c * s.tx[k];
        out[1] = a * outY + b * (outY + this.bendY[k]) + c * s.ty[k];
        out[2] = a * outZ + b * (outZ + this.bendZ[k]) + c * s.tz[k];
    }
}

