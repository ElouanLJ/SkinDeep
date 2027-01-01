/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_3532
 *  org.jetbrains.annotations.Nullable
 */
package fr.skindeep.client.swarm;

import fr.skindeep.client.disguise.BlockSkin;
import fr.skindeep.client.swarm.FlowField;
import fr.skindeep.client.swarm.WaterBlob;
import java.util.Arrays;
import net.minecraft.class_3532;
import org.jetbrains.annotations.Nullable;

public final class BlockSwarm {
    private static final float HELD = Float.MAX_VALUE;
    private static final int PATH = 512;
    public final BlockSkin skin;
    @Nullable
    public BlockSkin destSkin;
    public final int size;
    public final double refX;
    public final double refY;
    public final double refZ;
    public final float[] px;
    public final float[] py;
    public final float[] pz;
    public final float[] vx;
    public final float[] vy;
    public final float[] vz;
    public final float[] tx;
    public final float[] ty;
    public final float[] tz;
    private final float[] offX;
    private final float[] offY;
    private final float[] offZ;
    public final float[] pin;
    public final float[] cohesion;
    public final float[] holdUntil;
    public final float[] spin;
    public final float[] spinX;
    public final float[] spinY;
    public final float[] spinZ;
    public final float[] spinRate;
    private final float[] activation;
    private final float[] lag;
    private final float[] settleStart;
    public final float[] r0;
    public final float[] r1;
    public final float[] r2;
    public final float[] scale;
    public final float looseFill;
    @Nullable
    private final WaterBlob water;
    private int[] justMerged = new int[16];
    private int justMergedCount;
    private int merged;
    private float lastTime;
    private final float[] pathT = new float[512];
    private final float[] pathX = new float[512];
    private final float[] pathY = new float[512];
    private final float[] pathZ = new float[512];
    private int pathHead = -1;
    private int pathCount;
    private final float[] at = new float[3];
    public float wake;
    private float lastHomeX;
    private float lastHomeY;
    private float lastHomeZ;
    private boolean settling;
    private float destX;
    private float destY;
    private float destZ;
    private float settleTime;
    private boolean released;

    public BlockSwarm(BlockSkin skin, double refX, double refY, double refZ, int waterAmount) {
        this.skin = skin;
        this.refX = refX;
        this.refY = refY;
        this.refZ = refZ;
        this.size = skin.count;
        this.px = new float[this.size];
        this.py = new float[this.size];
        this.pz = new float[this.size];
        this.vx = new float[this.size];
        this.vy = new float[this.size];
        this.vz = new float[this.size];
        this.tx = new float[this.size];
        this.ty = new float[this.size];
        this.tz = new float[this.size];
        this.offX = new float[this.size];
        this.offY = new float[this.size];
        this.offZ = new float[this.size];
        this.pin = new float[this.size];
        this.cohesion = new float[this.size];
        this.holdUntil = new float[this.size];
        this.spin = new float[this.size];
        this.spinX = new float[this.size];
        this.spinY = new float[this.size];
        this.spinZ = new float[this.size];
        this.spinRate = new float[this.size];
        this.activation = new float[this.size];
        this.lag = new float[this.size];
        this.settleStart = new float[this.size];
        this.r0 = new float[this.size];
        this.r1 = new float[this.size];
        this.r2 = new float[this.size];
        this.scale = new float[this.size];
        for (int k = 0; k < this.size; ++k) {
            this.offX[k] = skin.x[k] - skin.nx[k] * 0.5f;
            this.offY[k] = skin.y[k] - skin.ny[k] * 0.5f;
            this.offZ[k] = skin.z[k] - skin.nz[k] * 0.5f;
            this.px[k] = this.tx[k] = this.offX[k];
            this.py[k] = this.ty[k] = this.offY[k];
            this.pz[k] = this.tz[k] = this.offZ[k];
            this.pin[k] = 1.0f;
            this.cohesion[k] = 1.0f;
            this.activation[k] = Float.MAX_VALUE;
            this.settleStart[k] = -1.0f;
            this.r0[k] = BlockSwarm.hash(k, 11);
            this.r1[k] = BlockSwarm.hash(k, 12);
            this.r2[k] = BlockSwarm.hash(k, 13);
            float theta = BlockSwarm.hash(k, 14) * ((float)Math.PI * 2);
            float z = BlockSwarm.hash(k, 15) * 2.0f - 1.0f;
            float ring = (float)Math.sqrt(1.0f - z * z);
            this.spinX[k] = ring * class_3532.method_15362((double)theta);
            this.spinY[k] = ring * class_3532.method_15374((double)theta);
            this.spinZ[k] = z;
            this.spinRate[k] = (4.0f + 9.0f * BlockSwarm.hash(k, 16)) * (BlockSwarm.hash(k, 17) < 0.5f ? -1.0f : 1.0f);
            this.lag[k] = (waterAmount > 0 ? 0.6f : 0.45f) * (float)Math.pow(this.r1[k], 1.6);
            this.scale[k] = 1.0f;
        }
        this.water = waterAmount > 0 ? new WaterBlob(this.size, waterAmount, this.r0, this.r2) : null;
        this.looseFill = this.water != null ? this.waterFill() : 0.72f;
    }

    private float waterFill() {
        if (this.size == 0) {
            return 1.0f;
        }
        float spacing = (float)Math.sqrt(Math.PI * 4 * (double)this.water.radius * (double)this.water.radius / (double)this.size);
        float tile = (float)Math.sqrt(this.skin.ux[0] * this.skin.ux[0] + this.skin.uy[0] * this.skin.uy[0] + this.skin.uz[0] * this.skin.uz[0]);
        return class_3532.method_15363((float)(spacing * 1.15f / Math.max(tile, 0.001f)), (float)0.5f, (float)4.0f);
    }

    public static float dropRadius(int amount) {
        return (float)Math.cbrt(3.0 * (double)amount * (double)0.55f / (Math.PI * 4));
    }

    public boolean isWater() {
        return this.water != null;
    }

    public float waterRadius() {
        return this.water != null ? this.water.radius : 0.0f;
    }

    public void release(float time) {
        if (this.released) {
            return;
        }
        this.released = true;
        for (int k = 0; k < this.size; ++k) {
            this.activation[k] = time + this.skin.height(k) * 0.35f + this.r0[k] * 0.08f;
        }
    }

    public boolean released() {
        return this.released;
    }

    public void pushHome(float time, float x, float y, float z) {
        if (this.pathHead >= 0 && time <= this.pathT[this.pathHead]) {
            this.pathX[this.pathHead] = x;
            this.pathY[this.pathHead] = y;
            this.pathZ[this.pathHead] = z;
            return;
        }
        this.pathHead = (this.pathHead + 1) % 512;
        this.pathT[this.pathHead] = time;
        this.pathX[this.pathHead] = x;
        this.pathY[this.pathHead] = y;
        this.pathZ[this.pathHead] = z;
        if (this.pathCount < 512) {
            ++this.pathCount;
        }
    }

    private void homeAt(float time) {
        if (this.pathCount == 0) {
            this.at[2] = 0.0f;
            this.at[1] = 0.0f;
            this.at[0] = 0.0f;
            return;
        }
        int oldest = this.pathHead - this.pathCount + 1 + 512;
        int lo = 0;
        int hi = this.pathCount - 1;
        if (time >= this.pathT[this.pathHead]) {
            lo = hi;
        } else if (time <= this.pathT[oldest % 512]) {
            hi = lo;
        }
        while (lo < hi) {
            int mid = lo + hi + 1 >>> 1;
            if (this.pathT[(oldest + mid) % 512] <= time) {
                lo = mid;
                continue;
            }
            hi = mid - 1;
        }
        int i = (oldest + lo) % 512;
        if (lo == this.pathCount - 1) {
            this.at[0] = this.pathX[i];
            this.at[1] = this.pathY[i];
            this.at[2] = this.pathZ[i];
            return;
        }
        int next = (i + 1) % 512;
        float span = this.pathT[next] - this.pathT[i];
        float f = span > 0.0f ? class_3532.method_15363((float)((time - this.pathT[i]) / span), (float)0.0f, (float)1.0f) : 0.0f;
        this.at[0] = class_3532.method_16439((float)f, (float)this.pathX[i], (float)this.pathX[next]);
        this.at[1] = class_3532.method_16439((float)f, (float)this.pathY[i], (float)this.pathY[next]);
        this.at[2] = class_3532.method_16439((float)f, (float)this.pathZ[i], (float)this.pathZ[next]);
    }

    public void settle(float time, float x, float y, float z, @Nullable BlockSkin there) {
        if (this.settling) {
            return;
        }
        this.settling = true;
        this.destX = x;
        this.destY = y;
        this.destZ = z;
        this.settleTime = time;
        this.destSkin = there != null && there.count == this.size ? there : null;
        this.release(time);
    }

    public boolean settling() {
        return this.settling;
    }

    public boolean settled() {
        if (!this.settling) {
            return false;
        }
        if (this.water != null) {
            return (float)this.merged >= (float)this.size * 0.35f || this.lastTime - this.water.pourTime > 1.4f;
        }
        for (int k = 0; k < this.size; ++k) {
            if (!(this.pin[k] < 1.0f)) continue;
            return false;
        }
        return true;
    }

    public boolean melted() {
        if (this.water == null || !this.water.pouring) {
            return false;
        }
        for (int k = 0; k < this.size; ++k) {
            if (!(this.scale[k] > 0.0f)) continue;
            return false;
        }
        return true;
    }

    public void pour(float time, float[] cells) {
        if (this.water == null || this.settling) {
            return;
        }
        this.settling = true;
        this.settleTime = time;
        this.release(time);
        this.water.pour(time, cells, this.r0, this.r1, this.r2);
        for (int k = 0; k < this.size; ++k) {
            this.cohesion[k] = Math.min(this.cohesion[k], 0.25f);
            this.holdUntil[k] = time + 0.05f * this.r0[k];
        }
    }

    public int justMergedCount() {
        return this.justMergedCount;
    }

    public int justMerged(int i) {
        return this.justMerged[i];
    }

    public float pinnedX(int k) {
        return this.offX[k] + (this.settling ? this.destX : 0.0f);
    }

    public float pinnedY(int k) {
        return this.offY[k] + (this.settling ? this.destY : 0.0f);
    }

    public float pinnedZ(int k) {
        return this.offZ[k] + (this.settling ? this.destZ : 0.0f);
    }

    public void step(float time, float dt) {
        this.justMergedCount = 0;
        if (dt <= 0.0f) {
            return;
        }
        this.lastTime = time;
        this.updateWake(dt);
        if (this.water != null && this.pathCount > 0) {
            this.homeAt(time - 0.06f);
            float bx = this.at[0];
            float by = this.at[1];
            float bz = this.at[2];
            this.homeAt(time);
            this.water.feel((this.at[0] - bx) / 0.06f, (this.at[1] - by) / 0.06f, (this.at[2] - bz) / 0.06f, dt);
        }
        float pinRelease = 1.0f - (float)Math.exp(-dt * 4.0f);
        for (int k = 0; k < this.size; ++k) {
            if (this.activation[k] >= 0.0f) {
                if (time < this.activation[k]) {
                    this.px[k] = this.tx[k] = this.offX[k];
                    this.py[k] = this.ty[k] = this.offY[k];
                    this.pz[k] = this.tz[k] = this.offZ[k];
                    this.vz[k] = 0.0f;
                    this.vy[k] = 0.0f;
                    this.vx[k] = 0.0f;
                    this.pin[k] = 1.0f;
                    continue;
                }
                this.activation[k] = -1.0f;
                this.burst(k, time);
            }
            this.computeTarget(k, time);
            if (this.water != null) {
                int n = k;
                this.pin[n] = this.pin[n] + -this.pin[k] * pinRelease;
                if (this.water.pouring) {
                    this.melt(k, time);
                }
            } else if (this.settling) {
                float pinGoal = this.settlePin(k, time);
                this.pin[k] = pinGoal >= this.pin[k] ? pinGoal : this.pin[k] + (pinGoal - this.pin[k]) * pinRelease;
            } else {
                int n = k;
                this.pin[n] = this.pin[n] + -this.pin[k] * pinRelease;
            }
            this.updateCohesion(k, time, dt);
            this.integrate(k, time, dt);
            this.updateSpin(k, dt);
        }
    }

    private void updateWake(float dt) {
        if (this.pathCount == 0) {
            return;
        }
        float x = this.pathX[this.pathHead];
        float y = this.pathY[this.pathHead];
        float z = this.pathZ[this.pathHead];
        float dx = x - this.lastHomeX;
        float dy = y - this.lastHomeY;
        float dz = z - this.lastHomeZ;
        this.lastHomeX = x;
        this.lastHomeY = y;
        this.lastHomeZ = z;
        float speed = (float)Math.sqrt(dx * dx + dy * dy + dz * dz) / dt;
        float goal = this.settling ? 0.0f : class_3532.method_15363((float)(speed / 9.0f), (float)0.0f, (float)1.0f);
        float rate = goal > this.wake ? 12.0f : 3.0f;
        this.wake += (goal - this.wake) * (1.0f - (float)Math.exp(-dt * rate));
    }

    private void burst(int k, float time) {
        float nx = this.skin.nx[k];
        float ny = this.skin.ny[k];
        float nz = this.skin.nz[k];
        float len = (float)Math.sqrt(nx * nx + ny * ny + nz * nz) + 1.0E-6f;
        float speed = 0.6f + 1.8f * this.r1[k];
        this.vx[k] = nx / len * speed;
        this.vy[k] = ny / len * speed + 0.4f * this.r2[k];
        this.vz[k] = nz / len * speed;
        this.cohesion[k] = 0.0f;
        this.holdUntil[k] = time + 0.08f + 0.3f * this.r0[k];
    }

    private void computeTarget(int k, float time) {
        if (this.water != null) {
            if (this.water.pouring) {
                this.tx[k] = this.water.destX[k];
                this.ty[k] = this.water.destY[k];
                this.tz[k] = this.water.destZ[k];
                return;
            }
            float lagged = time - this.lag[k];
            this.homeAt(lagged - 0.06f);
            float bx = this.at[0];
            float by = this.at[1];
            float bz = this.at[2];
            this.homeAt(lagged);
            float cx = this.at[0];
            float cy = this.at[1];
            float cz = this.at[2];
            this.water.place(k, time, (cx - bx) / 0.06f, (cy - by) / 0.06f, (cz - bz) / 0.06f, this.at);
            float stray = this.wake * 0.45f * (0.3f + 0.7f * this.r2[k]);
            this.tx[k] = cx + this.at[0] + this.spinX[k] * stray;
            this.ty[k] = cy + this.at[1] + this.spinY[k] * stray;
            this.tz[k] = cz + this.at[2] + this.spinZ[k] * stray;
            return;
        }
        if (this.settling) {
            this.tx[k] = this.destX + this.offX[k];
            this.ty[k] = this.destY + this.offY[k];
            this.tz[k] = this.destZ + this.offZ[k];
            return;
        }
        this.homeAt(time - this.lag[k]);
        float stray = this.wake * 0.45f * (0.3f + 0.7f * this.r2[k]);
        this.tx[k] = this.at[0] + this.offX[k] + this.spinX[k] * stray;
        this.ty[k] = this.at[1] + this.offY[k] + this.spinY[k] * stray + 0.035f * class_3532.method_15374((double)(time * 2.1f + this.r0[k] * 0.6f));
        this.tz[k] = this.at[2] + this.offZ[k] + this.spinZ[k] * stray;
    }

    private float settlePin(int k, float time) {
        if (this.settleStart[k] < 0.0f) {
            boolean arrived;
            float dx = this.px[k] - this.tx[k];
            float dy = this.py[k] - this.ty[k];
            float dz = this.pz[k] - this.tz[k];
            boolean bl = arrived = dx * dx + dy * dy + dz * dz < 0.0144f;
            if (!arrived && time - this.settleTime < 0.8f) {
                return 0.0f;
            }
            this.settleStart[k] = Math.max(time, this.settleTime + this.skin.height(k) * 0.3f + this.r0[k] * 0.06f);
        }
        float t = class_3532.method_15363((float)((time - this.settleStart[k]) / 0.22f), (float)0.0f, (float)1.0f);
        return t * t * (3.0f - 2.0f * t);
    }

    private void melt(int k, float time) {
        float dz;
        float dy;
        float dx;
        if (this.water.mergeStart[k] < 0.0f && ((dx = this.px[k] - this.tx[k]) * dx + (dy = this.py[k] - this.ty[k]) * dy + (dz = this.pz[k] - this.tz[k]) * dz < 0.20249999f || time - this.water.pourTime > 2.8f)) {
            this.water.mergeStart[k] = time;
            ++this.merged;
            if (this.justMergedCount == this.justMerged.length) {
                this.justMerged = Arrays.copyOf(this.justMerged, this.justMergedCount * 2);
            }
            this.justMerged[this.justMergedCount++] = k;
        }
        this.scale[k] = this.water.melt(k, time);
    }

    private void updateCohesion(int k, float time, float dt) {
        float rest;
        float f = rest = this.settling ? 1.0f : 1.0f - this.wake * 0.7f * (0.4f + 0.6f * this.r2[k]);
        if (this.water != null) {
            float f2 = rest = this.water.pouring ? 0.25f : rest * 0.8f;
        }
        if (time < this.holdUntil[k]) {
            return;
        }
        float rate = 3.5f * (rest < this.cohesion[k] ? 3.0f : 1.0f);
        int n = k;
        this.cohesion[n] = this.cohesion[n] + (rest - this.cohesion[k]) * (1.0f - (float)Math.exp(-dt * rate));
    }

    private void integrate(int k, float time, float dt) {
        float c = this.cohesion[k];
        float stiffness = class_3532.method_16439((float)(c * c), (float)7.0f, (float)260.0f) * (0.75f + 0.5f * this.r0[k]);
        float damping = 2.0f * (float)Math.sqrt(stiffness) * (0.5f + 0.4f * c) + (1.0f - c) * 1.4f;
        float flow = 3.2f * (1.0f - c);
        float t = time + this.r0[k] * 10.0f;
        float ax = stiffness * (this.tx[k] - this.px[k]) + flow * FlowField.x(this.py[k], this.pz[k], t);
        float ay = stiffness * (this.ty[k] - this.py[k]) + flow * FlowField.y(this.pz[k], this.px[k], t);
        float az = stiffness * (this.tz[k] - this.pz[k]) + flow * FlowField.z(this.px[k], this.py[k], t);
        if (this.water != null && (!this.water.pouring || this.py[k] > this.ty[k] + 0.1f)) {
            ay -= 18.0f * (this.water.pouring ? 1.0f : (1.0f - c) * (1.0f - c));
        }
        float denominator = 1.0f + dt * damping + dt * dt * stiffness;
        this.vx[k] = (this.vx[k] + dt * ax) / denominator;
        this.vy[k] = (this.vy[k] + dt * ay) / denominator;
        this.vz[k] = (this.vz[k] + dt * az) / denominator;
        int n = k;
        this.px[n] = this.px[n] + this.vx[k] * dt;
        int n2 = k;
        this.py[n2] = this.py[n2] + this.vy[k] * dt;
        int n3 = k;
        this.pz[n3] = this.pz[n3] + this.vz[k] * dt;
    }

    private void updateSpin(int k, float dt) {
        float aligned;
        if (this.water != null) {
            return;
        }
        float detach = Math.min(1.0f, (1.0f - this.cohesion[k]) * 1.5f + this.wake * 0.5f);
        float angle = this.spin[k] + this.spinRate[k] * dt * detach;
        if ((angle += ((aligned = (float)Math.round(angle / 1.5707964f) * 1.5707964f) - angle) * (1.0f - (float)Math.exp(-dt * 6.0f * (1.0f - detach)))) > (float)Math.PI) {
            angle -= (float)Math.PI * 2;
        } else if (angle < (float)(-Math.PI)) {
            angle += (float)Math.PI * 2;
        }
        this.spin[k] = angle;
    }

    public float spread() {
        float worst = 0.0f;
        for (int k = 0; k < this.size; ++k) {
            float dx = this.px[k] - this.tx[k];
            float dy = this.py[k] - this.ty[k];
            float dz = this.pz[k] - this.tz[k];
            worst = Math.max(worst, dx * dx + dy * dy + dz * dz);
        }
        return (float)Math.sqrt(worst);
    }

    public float extent() {
        float minX = Float.MAX_VALUE;
        float minY = Float.MAX_VALUE;
        float minZ = Float.MAX_VALUE;
        float maxX = -3.4028235E38f;
        float maxY = -3.4028235E38f;
        float maxZ = -3.4028235E38f;
        for (int k = 0; k < this.size; ++k) {
            minX = Math.min(minX, this.px[k]);
            maxX = Math.max(maxX, this.px[k]);
            minY = Math.min(minY, this.py[k]);
            maxY = Math.max(maxY, this.py[k]);
            minZ = Math.min(minZ, this.pz[k]);
            maxZ = Math.max(maxZ, this.pz[k]);
        }
        return Math.max(maxX - minX, Math.max(maxY - minY, maxZ - minZ));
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

