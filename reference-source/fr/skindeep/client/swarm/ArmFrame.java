/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_3532
 */
package fr.skindeep.client.swarm;

import fr.skindeep.client.render.VoxelTypes;
import fr.skindeep.client.swarm.BodyFrame;
import net.minecraft.class_3532;

final class ArmFrame {
    static final byte OTHER = 0;
    static final byte UPPER = 1;
    static final byte LOWER = 2;
    private static final float LENGTH = 12.0f;
    private static final float DEPTH = 4.0f;
    private static final float SLEEVE = 0.25f;
    private static final float ARMOR = 1.0f;
    private static final int SAMPLES = 16;
    final byte[] part;
    final float[] row;
    int width = 4;
    float x;
    float y;
    float z;
    float ax;
    float ay;
    float az;
    float fx;
    float fy;
    float fz;
    float rx;
    float ry;
    float rz;
    float pixel;
    private final int[] samples = new int[16];
    private final float[] sampleDown = new float[16];
    private final float[] sampleAcross = new float[16];
    private final float[] sampleInflate = new float[16];
    private int sampleCount;
    private int regionU;
    private int regionV;
    private int sleeveU;
    private int sleeveV;
    private boolean armorOnly;

    ArmFrame(int size) {
        this.part = new byte[size];
        this.row = new float[size];
    }

    boolean classify(BodyFrame body, int size, boolean rightArm) {
        float across;
        float down;
        boolean sleeve;
        boolean base;
        float v;
        float u;
        int k;
        this.regionU = rightArm ? 40 : 32;
        this.regionV = rightArm ? 16 : 48;
        this.sleeveV = rightArm ? 32 : 48;
        this.sleeveU = rightArm ? 40 : 48;
        int count = Math.min(size, body.count);
        this.width = 3;
        int found = 0;
        for (k = 0; k < count; ++k) {
            this.part[k] = 0;
            if (body.material[k] != 0) continue;
            u = body.texU[k] * 64.0f;
            v = body.texV[k] * 64.0f;
            base = u >= (float)this.regionU && u < (float)(this.regionU + 16) && v >= (float)this.regionV && v < (float)(this.regionV + 16);
            boolean bl = sleeve = !base && u >= (float)this.sleeveU && u < (float)(this.sleeveU + 16) && v >= (float)this.sleeveV && v < (float)(this.sleeveV + 16);
            if (!base && !sleeve) continue;
            down = v - (float)(base ? this.regionV : this.sleeveV) - 4.0f;
            across = u - (float)(base ? this.regionU : this.sleeveU);
            if (down >= 0.0f && across >= 14.0f) {
                this.width = 4;
            }
            ++found;
        }
        for (k = 0; k < count; ++k) {
            if (body.material[k] != 0) continue;
            u = body.texU[k] * 64.0f;
            v = body.texV[k] * 64.0f;
            base = u >= (float)this.regionU && u < (float)(this.regionU + 16) && v >= (float)this.regionV && v < (float)(this.regionV + 16);
            boolean bl = sleeve = !base && u >= (float)this.sleeveU && u < (float)(this.sleeveU + 16) && v >= (float)this.sleeveV && v < (float)(this.sleeveV + 16);
            if (!base && !sleeve) continue;
            down = v - (float)(base ? this.regionV : this.sleeveV) - 4.0f;
            across = u - (float)(base ? this.regionU : this.sleeveU);
            if (down < 0.0f) {
                boolean hand = across >= 4.0f + (float)this.width;
                this.part[k] = hand ? 2 : 1;
                this.row[k] = hand ? 6.0f : 0.0f;
                continue;
            }
            this.part[k] = down < 6.0f ? 1 : 2;
            this.row[k] = this.part[k] == 1 ? down / 6.0f : down - 6.0f;
        }
        this.pickSamples(body, count, rightArm);
        if (this.sampleCount == 0 || !this.update(body)) {
            return false;
        }
        this.classifyArmor(body, count);
        return found > 0 || this.armorOnly;
    }

    private void pickSamples(BodyFrame body, int count, boolean rightArm) {
        for (int pass = 0; pass < 2; ++pass) {
            this.armorOnly = pass == 1;
            int n = 0;
            for (int k = 0; k < count; ++k) {
                if (!this.usable(body, k, rightArm)) continue;
                ++n;
            }
            this.sampleCount = Math.min(16, n);
            int i = 0;
            int taken = 0;
            for (int k = 0; k < count && taken < this.sampleCount; ++k) {
                if (!this.usable(body, k, rightArm) || (long)i++ < (long)taken * (long)n / (long)this.sampleCount) continue;
                this.samples[taken++] = k;
            }
            this.sampleCount = taken;
            for (int s = 0; s < taken; ++s) {
                boolean base;
                float u = body.texU[this.samples[s]] * 64.0f;
                float v = body.texV[this.samples[s]] * 64.0f;
                boolean bl = base = u >= (float)this.regionU && u < (float)(this.regionU + 16) && v >= (float)this.regionV && v < (float)(this.regionV + 16);
                float f = this.armorOnly ? v * 0.5f - 20.0f : (this.sampleDown[s] = v - (float)(base ? this.regionV : this.sleeveV) - 4.0f);
                this.sampleAcross[s] = u - (float)(this.armorOnly ? 40 : (base ? this.regionU : this.sleeveU));
                this.sampleInflate[s] = this.armorOnly ? 1.0f : (base ? 0.0f : 0.25f);
            }
            if (taken <= 0) continue;
            return;
        }
    }

    private boolean usable(BodyFrame body, int k, boolean rightArm) {
        if (!this.armorOnly) {
            return body.material[k] == 0 && this.part[k] != 0 && body.texV[k] * 64.0f % 16.0f >= 4.0f;
        }
        if (!ArmFrame.onArmor(body, k)) {
            return false;
        }
        float u = body.texU[k] * 64.0f;
        float v = body.texV[k] * 32.0f;
        if (u < 40.0f || u >= 56.0f || v < 20.0f || v >= 32.0f) {
            return false;
        }
        float cx = body.uy[k] * body.vz[k] - body.uz[k] * body.vy[k];
        float cy = body.uz[k] * body.vx[k] - body.ux[k] * body.vz[k];
        float cz = body.ux[k] * body.vy[k] - body.uy[k] * body.vx[k];
        boolean mirrored = cx * body.nx[k] + cy * body.ny[k] + cz * body.nz[k] > 0.0f;
        return mirrored != rightArm;
    }

    private static boolean onArmor(BodyFrame body, int k) {
        int m = body.material[k];
        return m > 0 && body.types != null && m < body.types.length && VoxelTypes.isArmor(body.types[m]) && !VoxelTypes.isElytra(body.types[m]);
    }

    boolean update(BodyFrame body) {
        float dot;
        float lf;
        float ex = 0.0f;
        float ey = 0.0f;
        float ez = 0.0f;
        float sax = 0.0f;
        float say = 0.0f;
        float saz = 0.0f;
        float sfx = 0.0f;
        float sfy = 0.0f;
        float sfz = 0.0f;
        float spx = 0.0f;
        block4: for (int i = 0; i < this.sampleCount; ++i) {
            float from;
            float faceWidth;
            int face;
            float w;
            int k = this.samples[i];
            float down = this.sampleDown[i];
            float across = this.sampleAcross[i];
            float inflate = this.sampleInflate[i];
            float f = w = this.armorOnly ? 4.0f : (float)this.width;
            if (across < 4.0f) {
                face = 0;
                faceWidth = 4.0f;
                from = 0.0f;
            } else if (across < 4.0f + w) {
                face = 1;
                faceWidth = w;
                from = 4.0f;
            } else if (across < 8.0f + w) {
                face = 2;
                faceWidth = 4.0f;
                from = 4.0f + w;
            } else {
                face = 3;
                faceWidth = w;
                from = 8.0f + w;
            }
            float lv = class_3532.method_15355((float)(body.vx[k] * body.vx[k] + body.vy[k] * body.vy[k] + body.vz[k] * body.vz[k]));
            float lu = class_3532.method_15355((float)(body.ux[k] * body.ux[k] + body.uy[k] * body.uy[k] + body.uz[k] * body.uz[k]));
            float ln = class_3532.method_15355((float)(body.nx[k] * body.nx[k] + body.ny[k] * body.ny[k] + body.nz[k] * body.nz[k]));
            if (lv < 1.0E-6f || lu < 1.0E-6f || ln < 1.0E-6f) continue;
            float vx = body.vx[k] / lv;
            float vy = body.vy[k] / lv;
            float vz = body.vz[k] / lv;
            float ux = body.ux[k] / lu;
            float uy = body.uy[k] / lu;
            float uz = body.uz[k] / lu;
            float nx = body.nx[k] / ln;
            float ny = body.ny[k] / ln;
            float nz = body.nz[k] / ln;
            float px = lv * body.texels(body.material[k], this.armorOnly ? 32 : 64) * 12.0f / (12.0f + 2.0f * inflate);
            float toElbow = (6.0f - down) * (12.0f + 2.0f * inflate) / 12.0f * px;
            float toMiddle = (faceWidth * 0.5f - (across - from)) * (faceWidth + 2.0f * inflate) / faceWidth * px;
            float inward = ((face == 1 || face == 3 ? 4.0f : w) * 0.5f + inflate) * px;
            ex += body.cx[k] + vx * toElbow + ux * toMiddle - nx * inward;
            ey += body.cy[k] + vy * toElbow + uy * toMiddle - ny * inward;
            ez += body.cz[k] + vz * toElbow + uz * toMiddle - nz * inward;
            sax += vx;
            say += vy;
            saz += vz;
            spx += px;
            switch (face) {
                case 1: {
                    sfx += nx;
                    sfy += ny;
                    sfz += nz;
                    continue block4;
                }
                case 3: {
                    sfx -= nx;
                    sfy -= ny;
                    sfz -= nz;
                    continue block4;
                }
                default: {
                    float s = face == 0 ? 1.0f : -1.0f;
                    sfx += s * (ny * vz - nz * vy);
                    sfy += s * (nz * vx - nx * vz);
                    sfz += s * (nx * vy - ny * vx);
                }
            }
        }
        float la = class_3532.method_15355((float)(sax * sax + say * say + saz * saz));
        if (!(la > 0.001f) || !Float.isFinite(ex + ey + ez + la)) {
            return false;
        }
        if (!((lf = class_3532.method_15355((float)((sfx -= (dot = sfx * (sax /= la) + sfy * (say /= la) + sfz * (saz /= la)) * sax) * sfx + (sfy -= dot * say) * sfy + (sfz -= dot * saz) * sfz))) > 0.001f)) {
            return false;
        }
        this.x = ex / (float)this.sampleCount;
        this.y = ey / (float)this.sampleCount;
        this.z = ez / (float)this.sampleCount;
        this.pixel = spx / (float)this.sampleCount;
        this.ax = sax;
        this.ay = say;
        this.az = saz;
        this.fx = sfx / lf;
        this.fy = sfy / lf;
        this.fz = sfz / lf;
        this.rx = this.ay * this.fz - this.az * this.fy;
        this.ry = this.az * this.fx - this.ax * this.fz;
        this.rz = this.ax * this.fy - this.ay * this.fx;
        return true;
    }

    private void classifyArmor(BodyFrame body, int count) {
        for (int k = 0; k < count; ++k) {
            float edge;
            boolean cap;
            if (!ArmFrame.onArmor(body, k)) continue;
            float dx = body.cx[k] - this.x;
            float dy = body.cy[k] - this.y;
            float dz = body.cz[k] - this.z;
            float a = (dx * this.ax + dy * this.ay + dz * this.az) / this.pixel;
            float f = (dx * this.fx + dy * this.fy + dz * this.fz) / this.pixel;
            float r = (dx * this.rx + dy * this.ry + dz * this.rz) / this.pixel;
            if (a <= 0.05f || a > 7.6f || Math.abs(f) > 3.4f || Math.abs(r) > 3.4f) continue;
            float nf = body.nx[k] * this.fx + body.ny[k] * this.fy + body.nz[k] * this.fz;
            float nr = body.nx[k] * this.rx + body.ny[k] * this.ry + body.nz[k] * this.rz;
            float na = body.nx[k] * this.ax + body.ny[k] * this.ay + body.nz[k] * this.az;
            boolean bl = cap = na > 0.7f * this.pixel;
            if (!cap && nf * f + nr * r <= 0.0f) continue;
            for (edge = class_3532.method_15355((float)(body.ux[k] * body.ux[k] + body.uy[k] * body.uy[k] + body.uz[k] * body.uz[k])) / this.pixel; edge > 0.01f && edge < 0.76f; edge *= 2.0f) {
            }
            if (edge < 1.38f || edge > 1.62f) continue;
            this.part[k] = 2;
            this.row[k] = a;
        }
    }
}

