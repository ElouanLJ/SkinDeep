/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_3532
 */
package fr.skindeep.client.swarm;

import net.minecraft.class_3532;

public final class SurfacePath {
    private static final double SPACING = 0.04;
    private static final double SAME_NORMAL = 0.99;
    private static final double KEEP_MARGIN = 1.0;
    private final double keep;
    private int capacity = 256;
    private double[] x = new double[this.capacity];
    private double[] y = new double[this.capacity];
    private double[] z = new double[this.capacity];
    private double[] arc = new double[this.capacity];
    private float[] nx = new float[this.capacity];
    private float[] ny = new float[this.capacity];
    private float[] nz = new float[this.capacity];
    private int start;
    private int count;
    private double shownHead;
    private final double[] sampleOut = new double[3];

    public SurfacePath(float length) {
        this.keep = (double)length + 1.0;
    }

    public boolean isEmpty() {
        return this.count == 0;
    }

    public void clear() {
        this.count = 0;
        this.start = 0;
        this.shownHead = 0.0;
    }

    public float length() {
        return this.count == 0 ? 0.0f : (float)(this.shownHead - this.arc[this.index(0)]);
    }

    public float traveled() {
        return (float)this.shownHead;
    }

    public void push(double px, double py, double pz, float normalX, float normalY, float normalZ) {
        int before;
        float dotBefore;
        if (this.count == 0) {
            this.add(px, py, pz, normalX, normalY, normalZ, 0.0);
            this.shownHead = 0.0;
            return;
        }
        int last = this.index(this.count - 1);
        float dot = this.nx[last] * normalX + this.ny[last] * normalY + this.nz[last] * normalZ;
        if ((double)dot < 0.99 && (double)dot > -0.99) {
            double along = (px - this.x[last]) * (double)normalX + (py - this.y[last]) * (double)normalY + (pz - this.z[last]) * (double)normalZ;
            double cx = this.x[last] + (double)normalX * along;
            double cy = this.y[last] + (double)normalY * along;
            double cz = this.z[last] + (double)normalZ * along;
            float mx = this.nx[last] + normalX;
            float my = this.ny[last] + normalY;
            float mz = this.nz[last] + normalZ;
            float len = class_3532.method_15355((float)(mx * mx + my * my + mz * mz));
            if (this.distance(last, cx, cy, cz) > 0.001 && (double)len > 0.001) {
                this.add(cx, cy, cz, mx / len, my / len, mz / len, this.arc[last] + this.distance(last, cx, cy, cz));
                last = this.index(this.count - 1);
            }
            this.add(px, py, pz, normalX, normalY, normalZ, this.arc[last] + this.distance(last, px, py, pz));
            return;
        }
        double step = this.distance(last, px, py, pz);
        if (step < 0.04 && this.count > 1 && (double)(dotBefore = this.nx[before = this.index(this.count - 2)] * normalX + this.ny[before] * normalY + this.nz[before] * normalZ) >= 0.99 && this.distance(before, px, py, pz) < 0.04) {
            this.x[last] = px;
            this.y[last] = py;
            this.z[last] = pz;
            this.arc[last] = this.arc[before] + this.distance(before, px, py, pz);
            return;
        }
        if (step > 1.0E-4) {
            this.add(px, py, pz, normalX, normalY, normalZ, this.arc[last] + step);
        }
    }

    public void ease(float dt, float rate) {
        if (this.count == 0) {
            return;
        }
        double head = this.arc[this.index(this.count - 1)];
        this.shownHead += (head - this.shownHead) * (1.0 - Math.exp(-dt * rate));
        if (head - this.shownHead < 1.0E-4) {
            this.shownHead = head;
        }
    }

    public void sample(float behind, double originX, double originY, double originZ, float fallbackX, float fallbackZ, float[] out) {
        double dot;
        double fLen;
        double at = this.shownHead - (double)behind;
        int i = this.find(at);
        int a = this.index(i);
        int b = this.index(Math.min(i + 1, this.count - 1));
        double span = this.arc[b] - this.arc[a];
        double t = span > 1.0E-6 ? class_3532.method_15350((double)((at - this.arc[a]) / span), (double)0.0, (double)1.0) : 0.0;
        float normalX = class_3532.method_16439((float)((float)t), (float)this.nx[a], (float)this.nx[b]);
        float normalY = class_3532.method_16439((float)((float)t), (float)this.ny[a], (float)this.ny[b]);
        float normalZ = class_3532.method_16439((float)((float)t), (float)this.nz[a], (float)this.nz[b]);
        float nLen = class_3532.method_15355((float)(normalX * normalX + normalY * normalY + normalZ * normalZ)) + 1.0E-6f;
        normalX /= nLen;
        normalY /= nLen;
        normalZ /= nLen;
        this.direction(i, this.sampleOut);
        double fx = this.sampleOut[0];
        double fy = this.sampleOut[1];
        double fz = this.sampleOut[2];
        if (i + 2 < this.count && t > 0.5) {
            this.direction(i + 1, this.sampleOut);
            w = t - 0.5;
            fx += (this.sampleOut[0] - fx) * w;
            fy += (this.sampleOut[1] - fy) * w;
            fz += (this.sampleOut[2] - fz) * w;
        } else if (i > 0 && t < 0.5) {
            this.direction(i - 1, this.sampleOut);
            w = 0.5 - t;
            fx += (this.sampleOut[0] - fx) * w;
            fy += (this.sampleOut[1] - fy) * w;
            fz += (this.sampleOut[2] - fz) * w;
        }
        if (fx * fx + fy * fy + fz * fz < 1.0E-8) {
            fx = fallbackX;
            fy = 0.0;
            fz = fallbackZ;
        }
        double px = class_3532.method_16436((double)t, (double)this.x[a], (double)this.x[b]);
        double py = class_3532.method_16436((double)t, (double)this.y[a], (double)this.y[b]);
        double pz = class_3532.method_16436((double)t, (double)this.z[a], (double)this.z[b]);
        double past = this.arc[this.index(0)] - at;
        if (past > 0.0) {
            px -= fx * past;
            py -= fy * past;
            pz -= fz * past;
        }
        if ((fLen = Math.sqrt((fx -= (double)normalX * (dot = fx * (double)normalX + fy * (double)normalY + fz * (double)normalZ)) * fx + (fy -= (double)normalY * dot) * fy + (fz -= (double)normalZ * dot) * fz)) < 1.0E-4) {
            boolean flat = Math.abs(normalY) > 0.7f;
            fx = flat ? 1.0 : (double)(-normalZ);
            fy = 0.0;
            fz = flat ? 0.0 : (double)normalX;
            fLen = Math.sqrt(fx * fx + fz * fz) + 1.0E-9;
        }
        out[0] = (float)(px - originX);
        out[1] = (float)(py - originY);
        out[2] = (float)(pz - originZ);
        out[3] = normalX;
        out[4] = normalY;
        out[5] = normalZ;
        out[6] = (float)(fx / fLen);
        out[7] = (float)(fy / fLen);
        out[8] = (float)(fz / fLen);
    }

    private void direction(int i, double[] out) {
        double dz;
        double dy;
        if (this.count < 2) {
            out[2] = 0.0;
            out[1] = 0.0;
            out[0] = 0.0;
            return;
        }
        int from = Math.min(i, this.count - 2);
        int a = this.index(from);
        int b = this.index(from + 1);
        double dx = this.x[b] - this.x[a];
        double len = Math.sqrt(dx * dx + (dy = this.y[b] - this.y[a]) * dy + (dz = this.z[b] - this.z[a]) * dz);
        if (len < 1.0E-9) {
            out[2] = 0.0;
            out[1] = 0.0;
            out[0] = 0.0;
            return;
        }
        out[0] = dx / len;
        out[1] = dy / len;
        out[2] = dz / len;
    }

    private int find(double at) {
        int low = 0;
        int high = this.count - 1;
        if (this.count <= 1 || at <= this.arc[this.index(0)]) {
            return 0;
        }
        while (low < high) {
            int mid = low + high + 1 >>> 1;
            if (this.arc[this.index(mid)] <= at) {
                low = mid;
                continue;
            }
            high = mid - 1;
        }
        return Math.min(low, Math.max(0, this.count - 2));
    }

    private void add(double px, double py, double pz, float normalX, float normalY, float normalZ, double distance) {
        if (this.count == this.capacity) {
            if (this.count > 0 && this.arc[this.index(this.count - 1)] - this.arc[this.index(1)] > this.keep) {
                this.start = (this.start + 1) % this.capacity;
                --this.count;
            } else {
                this.grow();
            }
        }
        int i = this.index(this.count++);
        this.x[i] = px;
        this.y[i] = py;
        this.z[i] = pz;
        this.nx[i] = normalX;
        this.ny[i] = normalY;
        this.nz[i] = normalZ;
        this.arc[i] = distance;
        while (this.count > 2 && this.arc[this.index(this.count - 1)] - this.arc[this.index(1)] > this.keep) {
            this.start = (this.start + 1) % this.capacity;
            --this.count;
        }
    }

    private void grow() {
        int size = this.capacity * 2;
        double[] gx = new double[size];
        double[] gy = new double[size];
        double[] gz = new double[size];
        double[] ga = new double[size];
        float[] fx = new float[size];
        float[] fy = new float[size];
        float[] fz = new float[size];
        for (int k = 0; k < this.count; ++k) {
            int i = this.index(k);
            gx[k] = this.x[i];
            gy[k] = this.y[i];
            gz[k] = this.z[i];
            ga[k] = this.arc[i];
            fx[k] = this.nx[i];
            fy[k] = this.ny[i];
            fz[k] = this.nz[i];
        }
        this.x = gx;
        this.y = gy;
        this.z = gz;
        this.arc = ga;
        this.nx = fx;
        this.ny = fy;
        this.nz = fz;
        this.capacity = size;
        this.start = 0;
    }

    private int index(int k) {
        return (this.start + k) % this.capacity;
    }

    private double distance(int i, double px, double py, double pz) {
        double dx = px - this.x[i];
        double dy = py - this.y[i];
        double dz = pz - this.z[i];
        return Math.sqrt(dx * dx + dy * dy + dz * dz);
    }
}

