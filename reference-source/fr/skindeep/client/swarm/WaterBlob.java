/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_3532
 */
package fr.skindeep.client.swarm;

import fr.skindeep.client.swarm.BlockSwarm;
import net.minecraft.class_3532;

final class WaterBlob {
    final float radius;
    private final float[] dirX;
    private final float[] dirY;
    private final float[] dirZ;
    private final float[] depth;
    private final float[] phase;
    float slosh;
    private float lastVx;
    private float lastVy;
    private float lastVz;
    private boolean started;
    boolean pouring;
    float pourTime;
    final float[] destX;
    final float[] destY;
    final float[] destZ;
    final float[] mergeStart;

    WaterBlob(int size, int amount, float[] r0, float[] r2) {
        this.radius = BlockSwarm.dropRadius(amount);
        this.dirX = new float[size];
        this.dirY = new float[size];
        this.dirZ = new float[size];
        this.depth = new float[size];
        this.phase = new float[size];
        this.destX = new float[size];
        this.destY = new float[size];
        this.destZ = new float[size];
        this.mergeStart = new float[size];
        for (int k = 0; k < size; ++k) {
            float y = 1.0f - 2.0f * ((float)k + 0.5f) / (float)size;
            float ring = (float)Math.sqrt(Math.max(0.0f, 1.0f - y * y));
            float theta = (float)k * 2.3999631f;
            this.dirX[k] = ring * class_3532.method_15362((double)theta);
            this.dirY[k] = y;
            this.dirZ[k] = ring * class_3532.method_15374((double)theta);
            this.depth[k] = 0.8f + 0.2f * r2[k];
            this.phase[k] = r0[k] * ((float)Math.PI * 2);
            this.mergeStart[k] = -1.0f;
        }
    }

    void feel(float vx, float vy, float vz, float dt) {
        if (this.started) {
            float dx = vx - this.lastVx;
            float dy = vy - this.lastVy;
            float dz = vz - this.lastVz;
            float jolt = (float)Math.sqrt(dx * dx + dy * dy + dz * dz);
            this.slosh = Math.min(1.0f, this.slosh + jolt * 0.05f);
        }
        this.started = true;
        this.lastVx = vx;
        this.lastVy = vy;
        this.lastVz = vz;
        this.slosh *= (float)Math.exp(-dt * 1.6f);
    }

    void place(int k, float time, float vx, float vy, float vz, float[] out) {
        float speed;
        float wobble = (0.04f + this.slosh * 0.3f) * (0.6f * class_3532.method_15374((double)(time * 3.3f + 2.5f * this.dirY[k] + this.phase[k] * 0.3f)) + 0.4f * class_3532.method_15374((double)(time * 5.1f + 3.0f * (float)class_3532.method_15349((double)this.dirZ[k], (double)this.dirX[k]))));
        float r = this.radius * this.depth[k] * (1.0f + wobble);
        float ox = this.dirX[k] * r;
        float oy = this.dirY[k] * r;
        float oz = this.dirZ[k] * r;
        float floor = -0.7f * this.radius;
        if ((oy *= 0.82f) < floor) {
            oy = floor + (oy - floor) * 0.3f;
        }
        if ((speed = (float)Math.sqrt(vx * vx + vy * vy + vz * vz)) > 0.01f) {
            float ux = vx / speed;
            float uy = vy / speed;
            float uz = vz / speed;
            float along = ox * ux + oy * uy + oz * uz;
            float stretch = Math.min(1.4f, speed * 0.07f);
            float across = 1.0f / (float)Math.sqrt(1.0f + stretch);
            ox = ux * along * (1.0f + stretch) + (ox - ux * along) * across;
            oy = uy * along * (1.0f + stretch) + (oy - uy * along) * across;
            oz = uz * along * (1.0f + stretch) + (oz - uz * along) * across;
        }
        out[0] = ox;
        out[1] = oy;
        out[2] = oz;
    }

    void pour(float time, float[] cells, float[] r0, float[] r1, float[] r2) {
        this.pouring = true;
        this.pourTime = time;
        int count = Math.max(1, cells.length / 3);
        for (int k = 0; k < this.destX.length; ++k) {
            int c = Math.min(count - 1, (int)(r1[k] * (float)count));
            if (cells.length == 0) {
                this.destZ[k] = 0.0f;
                this.destY[k] = 0.0f;
                this.destX[k] = 0.0f;
            } else {
                this.destX[k] = cells[c * 3] + (r0[k] - 0.5f) * 0.8f;
                this.destY[k] = cells[c * 3 + 1] - 0.4f + 0.5f * r2[k];
                this.destZ[k] = cells[c * 3 + 2] + (class_3532.method_22450((float)(r0[k] * 7.31f + r2[k])) - 0.5f) * 0.8f;
            }
            this.mergeStart[k] = -1.0f;
        }
    }

    float melt(int k, float time) {
        if (this.mergeStart[k] < 0.0f) {
            return 1.0f;
        }
        float t = class_3532.method_15363((float)((time - this.mergeStart[k]) / 0.3f), (float)0.0f, (float)1.0f);
        return 1.0f - t * t * (3.0f - 2.0f * t);
    }
}

