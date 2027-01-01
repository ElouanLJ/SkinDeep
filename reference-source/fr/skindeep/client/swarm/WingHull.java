/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_3532
 */
package fr.skindeep.client.swarm;

import fr.skindeep.client.render.VoxelTypes;
import fr.skindeep.client.swarm.BodyFrame;
import fr.skindeep.client.swarm.Swarm;
import fr.skindeep.client.swarm.WingLayout;
import fr.skindeep.client.swarm.WingPose;
import java.util.Arrays;
import net.minecraft.class_3532;

final class WingHull {
    private static final float FOLD_SHOULDER = 1.3f;
    private static final float FOLD_ELBOW = 1.75f;
    private static final float FOLD_WRIST = -1.3f;
    private static final float SPREAD_SHOULDER = 0.42f;
    private static final float SPREAD_ELBOW = 0.17f;
    private static final float SPREAD_WRIST = -0.1f;
    private static final float TUCK_SHOULDER = -0.35f;
    private static final float TUCK_ELBOW = -0.8f;
    private static final float TUCK_WRIST = -1.1f;
    private static final float FLARE_RAISE = 0.35f;
    private static final float FOLD_SWEEP = 1.2f;
    private static final float SPREAD_SWEEP = 0.22f;
    private static final float TUCK_SWEEP = 0.35f;
    private static final float FLARE_SWEEP = -0.5f;
    private static final float TUCK_FAN = 0.65f;
    private static final float PRIMARY_FROM = 0.53f;
    private static final float PRIMARY_SPAN = 0.47f;
    private static final float ROOT_OFFSET = 0.09f;
    private static final float SETTLED = 0.15f;
    private final int size;
    private final int[] from;
    private final int[] to;
    private final int[] main;
    private final byte[] side;
    private final float[] split;
    final float[] frames;
    private final float[] heat;
    private final boolean[] look;
    private boolean assigned;
    private boolean active;
    private WingLayout layout;
    private WingPose pose;
    private float time;
    private float wings;
    private float dihedral;
    private float[] placed = new float[0];
    private float[] placedFrames = new float[0];
    private float shoulder;
    private float elbow;
    private float wrist;
    private float j1x;
    private float j1y;
    private float j2x;
    private float j2y;
    private final float[] point = new float[3];

    WingHull(int size) {
        this.size = size;
        this.from = new int[size];
        this.to = new int[size];
        this.main = new int[size];
        this.side = new byte[size];
        this.split = new float[size];
        this.frames = new float[size * 9];
        this.heat = new float[size];
        this.look = new boolean[size];
        Arrays.fill(this.main, -1);
    }

    boolean active() {
        return this.active;
    }

    boolean looksLikeFeather(int k) {
        return this.look[k];
    }

    float split(int k) {
        return this.split[k];
    }

    int patchFrom(int k) {
        return this.from[k];
    }

    int patchTo(int k) {
        return this.to[k];
    }

    int patchMain(int k) {
        return this.main[k];
    }

    void patchOffset(int k, int place, float[] out) {
        int a = (this.side[k] * this.layout.count + place) * 3;
        int b = (this.side[k] * this.layout.count + this.main[k]) * 3;
        out[0] = this.placed[a] - this.placed[b];
        out[1] = this.placed[a + 1] - this.placed[b + 1];
        out[2] = this.placed[a + 2] - this.placed[b + 2];
    }

    void placeFrame(int k, int place, float[] out) {
        System.arraycopy(this.placedFrames, (this.side[k] * this.layout.count + place) * 9, out, 0, 9);
    }

    int color(int place) {
        return this.layout != null && place >= 0 ? this.layout.color[place] : 0xFFFFFF;
    }

    float glow(int k, int place) {
        if (!this.look[k]) {
            return 0.0f;
        }
        return Math.max(this.heat[k], this.restGlow(place));
    }

    boolean hot(int k) {
        return this.heat[k] > 0.12f;
    }

    void begin(BodyFrame body, Swarm.Motion m) {
        this.time = m.time;
        boolean bl = this.active = m.wings > 0.0f && m.wingPose != null;
        if (!this.active) {
            Arrays.fill(this.look, false);
            Arrays.fill(this.split, 0.0f);
            Arrays.fill(this.heat, 0.0f);
            return;
        }
        this.pose = m.wingPose;
        this.wings = m.wings;
        if (!this.assigned) {
            this.assign(body);
        }
        if (this.layout == null) {
            return;
        }
        for (int s = 0; s < 2; ++s) {
            float flap = this.pose.flap - this.pose.bank * (s == 0 ? 1.0f : -1.0f);
            this.bones(flap * (1.0f - this.pose.gliding));
            this.dihedral = flap * this.pose.gliding;
            for (int i = 0; i < this.layout.count; ++i) {
                this.placeOf(s, i);
            }
        }
    }

    private void bones(float flap) {
        WingPose p = this.pose;
        this.shoulder = class_3532.method_16439((float)p.tuck, (float)class_3532.method_16439((float)p.spread, (float)1.3f, (float)0.42f), (float)-0.35f) + p.flare * 0.35f + flap;
        this.elbow = class_3532.method_16439((float)p.tuck, (float)class_3532.method_16439((float)p.spread, (float)1.75f, (float)0.17f), (float)-0.8f) + p.flare * 0.35f * 0.7f + flap * 0.85f;
        this.wrist = class_3532.method_16439((float)p.tuck, (float)class_3532.method_16439((float)p.spread, (float)-1.3f, (float)-0.1f), (float)-1.1f) + p.flare * 0.35f * 0.4f + flap * 0.6f;
        this.j1x = 0.4f * class_3532.method_15362((double)this.shoulder);
        this.j1y = 0.4f * class_3532.method_15374((double)this.shoulder);
        this.j2x = this.j1x + 0.48f * class_3532.method_15362((double)this.elbow);
        this.j2y = this.j1y + 0.48f * class_3532.method_15374((double)this.elbow);
    }

    boolean stooping() {
        return this.active && this.layout != null && this.pose.tuck * this.wings > 0.01f;
    }

    void stoop(float[] p) {
        WingPose w = this.pose;
        float amount = w.tuck * this.wings;
        float cx = w.upX * 0.9f;
        float cy = w.upY * 0.9f;
        float cz = w.upZ * 0.9f;
        float dx = p[0] - cx;
        float dy = p[1] - cy;
        float dz = p[2] - cz;
        float t = dx * w.upX + dy * w.upY + dz * w.upZ;
        float rx = dx - w.upX * t;
        float ry = dy - w.upY * t;
        float rz = dz - w.upZ * t;
        float s = class_3532.method_15363((float)((t + 0.9f) / 1.8f), (float)0.0f, (float)1.0f);
        float girth = 0.18f + 0.72f * class_3532.method_15355((float)s);
        float along = t < 0.0f ? t * 1.3f : t;
        float nx = cx + w.upX * along + rx * girth;
        float ny = cy + w.upY * along + ry * girth;
        float nz = cz + w.upZ * along + rz * girth;
        p[0] = p[0] + (nx - p[0]) * amount;
        p[1] = p[1] + (ny - p[1]) * amount;
        p[2] = p[2] + (nz - p[2]) * amount;
    }

    float target(Swarm s, int k, Swarm.Motion m, float[] out) {
        boolean settled;
        boolean feather;
        if (!this.active || this.layout == null || this.main[k] < 0) {
            return 0.0f;
        }
        int i = this.main[k];
        float share = s.activation[k] >= 0.0f ? 0.0f : WingHull.smooth(class_3532.method_15363((float)((m.wings - this.layout.reach[i] * 0.6f) / 0.39999998f), (float)0.0f, (float)1.0f));
        int a = (this.side[k] * this.layout.count + i) * 3;
        out[0] = this.placed[a];
        out[1] = this.placed[a + 1];
        out[2] = this.placed[a + 2];
        System.arraycopy(this.placedFrames, a * 3, this.frames, k * 9, 9);
        boolean bl = feather = share >= 0.5f && s.pin[k] < 0.5f;
        if (feather != this.look[k]) {
            this.look[k] = feather;
            this.heat[k] = 1.0f;
        }
        float dx = s.px[k] - out[0];
        float dy = s.py[k] - out[1];
        float dz = s.pz[k] - out[2];
        boolean bl2 = settled = share >= 1.0f && dx * dx + dy * dy + dz * dz < 0.0225f;
        if (!this.look[k]) {
            this.split[k] = 0.0f;
        } else if (share < 1.0f) {
            this.split[k] = Math.max(0.0f, this.split[k] - m.dt / 0.15f);
        } else if (settled || this.split[k] > 0.0f) {
            this.split[k] = Math.min(1.0f, this.split[k] + m.dt / 0.3f);
        }
        if (this.look[k] && settled) {
            int n = k;
            this.heat[n] = this.heat[n] * (float)Math.exp(-m.dt / 0.75f);
        }
        return share;
    }

    private void placeOf(int s, int i) {
        WingPose p = this.pose;
        float sideSign = s == 0 ? 1.0f : -1.0f;
        float u = this.layout.u[i];
        this.bone(u);
        float spreadAngle = this.point[2] - this.layout.fan[i] * (1.0f - 0.65f * p.tuck);
        float bend = this.layout.bend[i];
        if (this.layout.layer[i] == 0 && p.fingers > 0.0f) {
            spreadAngle += p.fingers * 0.5f * ((u - 0.53f) / 0.47f * 2.0f - 1.0f);
            bend += p.fingers * 0.25f;
        }
        float angle = class_3532.method_16439((float)p.spread, (float)this.layout.fold[i], (float)spreadAngle) + bend * this.layout.along[i];
        float cos = class_3532.method_15362((double)angle);
        float sin = class_3532.method_15374((double)angle);
        float alongLength = this.layout.along[i] * this.layout.length[i];
        float inX = this.point[0] + cos * alongLength - sin * this.layout.across[i];
        float inY = this.point[1] + sin * alongLength + cos * this.layout.across[i];
        float sweep = class_3532.method_16439((float)p.flare, (float)class_3532.method_16439((float)p.tuck, (float)class_3532.method_16439((float)p.spread, (float)1.2f, (float)0.22f), (float)0.35f), (float)-0.5f);
        float sc = class_3532.method_15362((double)(sweep + this.dihedral));
        float ss = class_3532.method_15374((double)(sweep + this.dihedral));
        float ox = p.rightX * sideSign;
        float oy = p.rightY * sideSign;
        float oz = p.rightZ * sideSign;
        float e1x = ox * sc + p.backX * ss;
        float e1y = oy * sc + p.backY * ss;
        float e1z = oz * sc + p.backZ * ss;
        float e2x = p.upX;
        float e2y = p.upY;
        float e2z = p.upZ;
        float folded = class_3532.method_15363((float)((sweep - 0.22f) / 0.98f), (float)0.0f, (float)1.0f);
        float lx = p.backX * (1.0f - folded) + ox * folded;
        float ly = p.backY * (1.0f - folded) + oy * folded;
        float lz = p.backZ * (1.0f - folded) + oz * folded;
        float depth = this.layout.depth[i] / (class_3532.method_15355((float)(lx * lx + ly * ly + lz * lz)) + 1.0E-6f);
        int a = (s * this.layout.count + i) * 3;
        this.placed[a] = p.rootX + ox * 0.09f + e1x * inX + e2x * inY + lx * depth;
        this.placed[a + 1] = p.rootY + oy * 0.09f + e1y * inX + e2y * inY + ly * depth;
        this.placed[a + 2] = p.rootZ + oz * 0.09f + e1z * inX + e2z * inY + lz * depth;
        int f = a * 3;
        float ax = e1x * cos + e2x * sin;
        float ay = e1y * cos + e2y * sin;
        float az = e1z * cos + e2z * sin;
        float cx = -e1x * sin + e2x * cos;
        float cy = -e1y * sin + e2y * cos;
        float cz = -e1z * sin + e2z * cos;
        this.placedFrames[f] = ax;
        this.placedFrames[f + 1] = ay;
        this.placedFrames[f + 2] = az;
        this.placedFrames[f + 3] = cx;
        this.placedFrames[f + 4] = cy;
        this.placedFrames[f + 5] = cz;
        this.placedFrames[f + 6] = ay * cz - az * cy;
        this.placedFrames[f + 7] = az * cx - ax * cz;
        this.placedFrames[f + 8] = ax * cy - ay * cx;
    }

    private void bone(float u) {
        float s = u * 1.4f;
        float h = 0.4f;
        float e = 0.88f;
        if (s < h) {
            this.point[0] = s * class_3532.method_15362((double)this.shoulder);
            this.point[1] = s * class_3532.method_15374((double)this.shoulder);
        } else if (s < e) {
            this.point[0] = this.j1x + (s - h) * class_3532.method_15362((double)this.elbow);
            this.point[1] = this.j1y + (s - h) * class_3532.method_15374((double)this.elbow);
        } else {
            this.point[0] = this.j2x + (s - e) * class_3532.method_15362((double)this.wrist);
            this.point[1] = this.j2y + (s - e) * class_3532.method_15374((double)this.wrist);
        }
        float m1 = h * 0.5f;
        float m2 = h + 0.24f;
        float m3 = e + 0.26f;
        this.point[2] = s < m1 ? this.shoulder : (s < m2 ? class_3532.method_16439((float)((s - m1) / (m2 - m1)), (float)this.shoulder, (float)this.elbow) : (s < m3 ? class_3532.method_16439((float)((s - m2) / (m3 - m2)), (float)this.elbow, (float)this.wrist) : this.wrist));
    }

    private float restGlow(int i) {
        if (i < 0 || this.layout == null || this.pose == null) {
            return 0.0f;
        }
        float base = 0.06f * (1.0f + 1.5f * this.pose.gliding);
        byte layer = this.layout.layer[i];
        if (this.pose.wave > 0.0f) {
            float off = this.layout.reach[i] - this.pose.waveFront;
            float share = layer == 3 ? 1.0f : (layer == 2 ? 0.6f : 0.25f);
            base += this.pose.wave * share * (float)Math.exp(-off * off / 0.012f);
        }
        if (layer != 3 && layer != 2) {
            return base;
        }
        float wave = this.time * 0.45f - this.layout.reach[i] * 0.8f;
        float phase = wave - (float)class_3532.method_15375((float)wave) - 0.5f;
        float pulse = (float)Math.exp(-phase * phase / 0.006f);
        return base + 0.32f * pulse * (layer == 3 ? 1.0f : 0.4f);
    }

    private void assign(BodyFrame body) {
        this.assigned = true;
        WingPose p = this.pose;
        int[] right = new int[this.size];
        int[] left = new int[this.size];
        int rights = 0;
        int lefts = 0;
        for (int k = 0; k < this.size && k < body.count; ++k) {
            int material = body.material[k];
            if (body.types == null || material >= body.types.length || !VoxelTypes.isElytra(body.types[material])) continue;
            float dx = body.cx[k] - p.rootX;
            float dy = body.cy[k] - p.rootY;
            float dz = body.cz[k] - p.rootZ;
            if (dx * p.rightX + dy * p.rightY + dz * p.rightZ >= 0.0f) {
                right[rights++] = k;
                continue;
            }
            left[lefts++] = k;
        }
        if (rights + lefts == 0) {
            return;
        }
        this.layout = WingLayout.forVoxels(Math.max(rights, lefts));
        this.placed = new float[this.layout.count * 2 * 3];
        this.placedFrames = new float[this.layout.count * 2 * 9];
        this.pair(body, right, rights, (byte)0);
        this.pair(body, left, lefts, (byte)1);
    }

    private void pair(BodyFrame body, int[] voxels, int n, byte s) {
        int j;
        if (n == 0) {
            return;
        }
        WingPose p = this.pose;
        int places = this.layout.count;
        Integer[] patches = new Integer[n];
        for (int j2 = 0; j2 < n; ++j2) {
            patches[j2] = j2;
        }
        Arrays.sort(patches, (a, b) -> Float.compare(this.layout.reach[WingHull.middle(a, n, places)], this.layout.reach[WingHull.middle(b, n, places)]));
        Integer[] order = new Integer[n];
        for (j = 0; j < n; ++j) {
            order[j] = voxels[j];
        }
        Arrays.sort(order, (a, b) -> {
            int lb;
            int la = Math.round(WingHull.height(body, a, p) / 0.02f);
            if (la != (lb = Math.round(WingHull.height(body, b, p) / 0.02f))) {
                return Integer.compare(lb, la);
            }
            return Float.compare(WingHull.lateral(body, a, p), WingHull.lateral(body, b, p));
        });
        for (j = 0; j < n; ++j) {
            int k = order[j];
            int patch = patches[j];
            this.from[k] = (int)((long)patch * (long)places / (long)n);
            this.to[k] = Math.max(this.from[k] + 1, (int)((long)(patch + 1) * (long)places / (long)n));
            this.main[k] = WingHull.middle(patch, n, places);
            this.side[k] = s;
        }
    }

    private static int middle(int patch, int n, int places) {
        int a = (int)((long)patch * (long)places / (long)n);
        int b = Math.max(a + 1, (int)((long)(patch + 1) * (long)places / (long)n));
        return (a + b - 1) / 2;
    }

    private static float height(BodyFrame body, int k, WingPose p) {
        return (body.cx[k] - p.rootX) * p.upX + (body.cy[k] - p.rootY) * p.upY + (body.cz[k] - p.rootZ) * p.upZ;
    }

    private static float lateral(BodyFrame body, int k, WingPose p) {
        return Math.abs((body.cx[k] - p.rootX) * p.rightX + (body.cy[k] - p.rootY) * p.rightY + (body.cz[k] - p.rootZ) * p.rightZ);
    }

    private static float smooth(float t) {
        return t * t * (3.0f - 2.0f * t);
    }
}

