/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1297
 *  net.minecraft.class_1937
 *  net.minecraft.class_2350
 *  net.minecraft.class_239$class_240
 *  net.minecraft.class_243
 *  net.minecraft.class_3532
 *  net.minecraft.class_3959
 *  net.minecraft.class_3959$class_242
 *  net.minecraft.class_3959$class_3960
 *  net.minecraft.class_3965
 */
package fr.skindeep.client.form;

import fr.skindeep.client.swarm.BlobPose;
import fr.skindeep.client.swarm.SurfacePath;
import java.util.Random;
import net.minecraft.class_1297;
import net.minecraft.class_1937;
import net.minecraft.class_2350;
import net.minecraft.class_239;
import net.minecraft.class_243;
import net.minecraft.class_3532;
import net.minecraft.class_3959;
import net.minecraft.class_3965;

final class BlobMotion {
    private final BlobPose pose = new BlobPose();
    private final float[] frame = new float[9];
    private final Random random = new Random();
    private final Phase[] phase = new Phase[8];
    private final float[] shootTime = new float[8];
    private final float[] retractTime = new float[8];
    private final float[] holdLeft = new float[8];
    private final float[] letGoBehind = new float[8];
    private final float[] stretch = new float[8];
    private boolean fresh = true;
    private double lastX;
    private double lastY;
    private double lastZ;
    private float velX;
    private float velY;
    private float velZ;
    private float headX;
    private float headY;
    private float headZ;
    private float nextPod;
    private int serial;
    private float hitNormalX;
    private float hitNormalY;
    private float hitNormalZ;

    BlobMotion() {
    }

    void reset() {
        this.fresh = true;
    }

    BlobPose update(class_1937 level, class_1297 entity, SurfacePath path, double anchorX, double anchorY, double anchorZ, float yaw, float dt, float time) {
        if (this.fresh) {
            for (int p = 0; p < 8; ++p) {
                this.end(p);
            }
            this.nextPod = 0.2f;
        }
        path.sample(0.0f, anchorX, anchorY, anchorZ, -class_3532.method_15374((double)yaw), class_3532.method_15362((double)yaw), this.frame);
        float nx = this.frame[3];
        float ny = this.frame[4];
        float nz = this.frame[5];
        double px = anchorX + (double)this.frame[0];
        double py = anchorY + (double)this.frame[1];
        double pz = anchorZ + (double)this.frame[2];
        if (!this.fresh && dt > 0.0f) {
            float ease = 1.0f - (float)Math.exp(-dt * 12.0f);
            this.velX += ((float)(px - this.lastX) / dt - this.velX) * ease;
            this.velY += ((float)(py - this.lastY) / dt - this.velY) * ease;
            this.velZ += ((float)(pz - this.lastZ) / dt - this.velZ) * ease;
        } else {
            this.velZ = 0.0f;
            this.velY = 0.0f;
            this.velX = 0.0f;
        }
        this.lastX = px;
        this.lastY = py;
        this.lastZ = pz;
        float speed = class_3532.method_15355((float)(this.velX * this.velX + this.velY * this.velY + this.velZ * this.velZ));
        this.face(nx, ny, nz, yaw, speed, dt);
        float fx = this.headX;
        float fy = this.headY;
        float fz = this.headZ;
        float sx = fy * nz - fz * ny;
        float sy = fz * nx - fx * nz;
        float sz = fx * ny - fy * nx;
        this.pose.coreX = px + (double)(nx * 0.14f);
        this.pose.coreY = py + (double)(ny * 0.14f);
        this.pose.coreZ = pz + (double)(nz * 0.14f);
        this.pose.fx = fx;
        this.pose.fy = fy;
        this.pose.fz = fz;
        this.pose.nx = nx;
        this.pose.ny = ny;
        this.pose.nz = nz;
        this.pose.sx = sx;
        this.pose.sy = sy;
        this.pose.sz = sz;
        this.pose.speed = speed;
        this.pose.rush = class_3532.method_15363((float)(speed / 8.4f), (float)0.0f, (float)1.0f);
        this.fresh = false;
        class_243 core = new class_243(this.pose.coreX, this.pose.coreY, this.pose.coreZ);
        for (int p = 0; p < 8; ++p) {
            if (this.pose.podId[p] == 0) continue;
            this.live(p, core, speed, dt);
        }
        this.nextPod -= dt;
        if (this.nextPod <= 0.0f) {
            boolean moving;
            boolean bl = moving = speed > 0.6f;
            if (moving || this.random.nextFloat() < 0.8f) {
                this.throwPod(level, entity, core, moving, speed);
            }
            this.nextPod = moving ? this.range(0.5f, 1.5f) * 0.55f / Math.max(speed, 1.0f) : this.range(0.5f, 1.6f);
        }
        return this.pose;
    }

    private void live(int p, class_243 core, float speed, float dt) {
        double ax = this.pose.anchorX[p] - core.field_1352;
        double ay = this.pose.anchorY[p] - core.field_1351;
        double az = this.pose.anchorZ[p] - core.field_1350;
        double away = Math.sqrt(ax * ax + ay * ay + az * az);
        switch (this.phase[p].ordinal()) {
            case 0: {
                this.pose.out[p] = Math.min(1.0f, this.pose.out[p] + dt / this.shootTime[p]);
                this.pose.pull[p] = this.pose.out[p] * 0.4f;
                if (!(this.pose.out[p] >= 1.0f)) break;
                this.phase[p] = Phase.HOLD;
                this.pose.holding[p] = true;
                break;
            }
            case 1: {
                boolean passed;
                this.pose.pull[p] = Math.min(1.0f, this.pose.pull[p] + dt * 6.0f);
                int n = p;
                this.holdLeft[n] = this.holdLeft[n] - dt;
                double behind = -(ax * (double)this.pose.fx + ay * (double)this.pose.fy + az * (double)this.pose.fz);
                boolean bl = passed = speed > 0.6f && behind > (double)this.letGoBehind[p];
                if (!passed && !(away > (double)this.stretch[p]) && (!(speed <= 0.6f) || !(this.holdLeft[p] <= 0.0f))) break;
                this.phase[p] = Phase.RETRACT;
                this.pose.holding[p] = false;
                break;
            }
            case 2: {
                int n = p;
                this.pose.out[n] = this.pose.out[n] - dt / this.retractTime[p];
                this.pose.pull[p] = Math.max(0.0f, this.pose.pull[p] - dt * 5.0f);
                if (!(this.pose.out[p] <= 0.0f)) break;
                this.end(p);
            }
        }
    }

    private void throwPod(class_1937 level, class_1297 entity, class_243 core, boolean moving, float speed) {
        int p;
        float reach;
        int free = -1;
        for (int p2 = 0; p2 < 8; ++p2) {
            if (this.pose.podId[p2] != 0) continue;
            free = p2;
            break;
        }
        if (free < 0) {
            return;
        }
        class_243 f = new class_243((double)this.pose.fx, (double)this.pose.fy, (double)this.pose.fz);
        class_243 s = new class_243((double)this.pose.sx, (double)this.pose.sy, (double)this.pose.sz);
        class_243 n = new class_243((double)this.pose.nx, (double)this.pose.ny, (double)this.pose.nz);
        float angle = moving ? this.range(-0.65f, 0.65f) : this.range((float)(-Math.PI), (float)Math.PI);
        class_243 aim = f.method_1021((double)class_3532.method_15362((double)angle)).method_1019(s.method_1021((double)class_3532.method_15374((double)angle)));
        class_243 hit = this.findHold(level, entity, core, aim, n, reach = moving ? this.range(0.7f, 1.4f) + speed * 0.12f : this.range(0.35f, 0.75f));
        if (hit == null) {
            return;
        }
        for (p = 0; p < 8; ++p) {
            if (this.pose.podId[p] == 0 || !(hit.method_1028(this.pose.anchorX[p], this.pose.anchorY[p], this.pose.anchorZ[p]) < 0.04)) continue;
            return;
        }
        p = free;
        this.pose.podId[p] = ++this.serial == 0 ? (this.serial = this.serial + 1) : this.serial;
        this.pose.anchorX[p] = hit.field_1352;
        this.pose.anchorY[p] = hit.field_1351;
        this.pose.anchorZ[p] = hit.field_1350;
        this.pose.anchorNx[p] = this.hitNormalX;
        this.pose.anchorNy[p] = this.hitNormalY;
        this.pose.anchorNz[p] = this.hitNormalZ;
        this.pose.out[p] = 0.0f;
        this.pose.pull[p] = 0.0f;
        this.pose.holding[p] = false;
        this.pose.voxels[p] = moving ? (int)this.range(80.0f, 200.0f) : (int)this.range(40.0f, 90.0f);
        this.pose.thickness[p] = this.range(0.06f, 0.12f);
        this.phase[p] = Phase.SHOOT;
        double distance = hit.method_1022(core);
        this.shootTime[p] = moving ? (float)distance / (this.range(2.2f, 3.4f) * Math.max(speed, 2.0f)) : this.range(0.25f, 0.45f);
        this.stretch[p] = (float)distance + this.range(0.4f, 0.9f);
        this.retractTime[p] = moving ? this.range(0.1f, 0.22f) : this.range(0.3f, 0.5f);
        this.holdLeft[p] = this.range(0.4f, 1.3f);
        this.letGoBehind[p] = this.range(0.15f, 0.7f);
    }

    private class_243 findHold(class_1937 level, class_1297 entity, class_243 core, class_243 aim, class_243 n, float reach) {
        class_243 ahead = core.method_1019(aim.method_1021((double)reach));
        class_243 hit = this.ray(level, entity, core.method_1019(n.method_1021(0.4)), ahead.method_1020(n.method_1021((double)this.range(0.1f, 0.25f))));
        if (hit != null) {
            return hit;
        }
        hit = this.ray(level, entity, ahead.method_1019(n.method_1021(0.3)), ahead.method_1020(n.method_1021(1.4)));
        if (hit != null) {
            return hit;
        }
        class_243 under = ahead.method_1020(n.method_1021(0.5));
        return this.ray(level, entity, under, core.method_1020(n.method_1021(0.5)));
    }

    private class_243 ray(class_1937 level, class_1297 entity, class_243 from, class_243 to) {
        class_3965 hit = level.method_17742(new class_3959(from, to, class_3959.class_3960.field_17558, class_3959.class_242.field_1348, entity));
        if (hit.method_17783() != class_239.class_240.field_1332) {
            return null;
        }
        class_2350 face = hit.method_17780();
        this.hitNormalX = face.method_10148();
        this.hitNormalY = face.method_10164();
        this.hitNormalZ = face.method_10165();
        return hit.method_17784().method_1031((double)face.method_10148() * 0.02, (double)face.method_10164() * 0.02, (double)face.method_10165() * 0.02);
    }

    private void end(int p) {
        this.pose.podId[p] = 0;
        this.pose.out[p] = 0.0f;
        this.pose.pull[p] = 0.0f;
        this.pose.holding[p] = false;
    }

    private float range(float low, float high) {
        return low + (high - low) * this.random.nextFloat();
    }

    private void face(float nx, float ny, float nz, float yaw, float speed, float dt) {
        float gz;
        float gy;
        float gx;
        if (speed > 0.5f) {
            gx = this.frame[6];
            gy = this.frame[7];
            gz = this.frame[8];
        } else if (ny > 0.7f || this.fresh) {
            gx = -class_3532.method_15374((double)yaw);
            gy = 0.0f;
            gz = class_3532.method_15362((double)yaw);
        } else {
            gx = this.headX;
            gy = this.headY;
            gz = this.headZ;
        }
        float ease = this.fresh ? 1.0f : 1.0f - (float)Math.exp(-dt * 12.0f);
        float x = this.headX + (gx - this.headX) * ease;
        float y = this.headY + (gy - this.headY) * ease;
        float z = this.headZ + (gz - this.headZ) * ease;
        float dot = x * nx + y * ny + z * nz;
        float len = class_3532.method_15355((float)((x -= nx * dot) * x + (y -= ny * dot) * y + (z -= nz * dot) * z));
        if (len < 0.001f) {
            x = this.frame[6];
            y = this.frame[7];
            z = this.frame[8];
            len = 1.0f;
        }
        this.headX = x / len;
        this.headY = y / len;
        this.headZ = z / len;
    }

    private static enum Phase {
        SHOOT,
        HOLD,
        RETRACT;

    }
}

