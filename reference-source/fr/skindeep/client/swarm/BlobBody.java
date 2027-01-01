/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_3532
 *  org.jetbrains.annotations.Nullable
 */
package fr.skindeep.client.swarm;

import fr.skindeep.client.swarm.BlobPose;
import fr.skindeep.client.swarm.BodyFrame;
import fr.skindeep.client.swarm.Swarm;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Random;
import net.minecraft.class_3532;
import org.jetbrains.annotations.Nullable;

final class BlobBody {
    private static final int PODS = 8;
    private static final float RADIUS_ALONG = 0.42f;
    private static final float RADIUS_ACROSS = 0.38f;
    private static final float RADIUS_UP = 0.3f;
    private static final int BAND = 48;
    private static final float SPLAT = 0.3f;
    private static final float STRAND_BASE = 0.2f;
    private static final float INNER = 0.78f;
    private final int size;
    private final float[] homeA;
    private final float[] homeB;
    private final float[] homeC;
    private final float[] angle;
    private final byte[] pod;
    private final float[] rank;
    private final float[] around;
    private final float[] offAxis;
    private final int[] seen = new int[8];
    private final float[] podA = new float[8];
    private final float[] podB = new float[8];
    private final float[] podC = new float[8];
    private final float[] podDistance = new float[8];
    private final float spacing;
    @Nullable
    private float[][] places;
    private boolean on;
    final float[] frames;
    private final double[] scratch = new double[3];

    BlobBody(int size) {
        this.size = size;
        this.homeA = new float[size];
        this.homeB = new float[size];
        this.homeC = new float[size];
        this.angle = new float[size];
        this.pod = new byte[size];
        this.rank = new float[size];
        this.around = new float[size];
        this.offAxis = new float[size];
        this.frames = new float[size * 9];
        Arrays.fill(this.pod, (byte)-1);
        float volume = 0.1470768f;
        this.spacing = (float)Math.cbrt(volume / (float)Math.max(1, size));
        Random random = new Random((long)size * 7919L + 17L);
        for (int k = 0; k < size; ++k) {
            this.around[k] = random.nextFloat() * ((float)Math.PI * 2);
            this.offAxis[k] = (float)Math.sqrt(random.nextFloat());
        }
    }

    boolean active() {
        return this.on;
    }

    boolean inPod(int k) {
        return this.pod[k] >= 0;
    }

    float spacing() {
        return this.spacing;
    }

    void begin(BodyFrame body, Swarm.Motion m) {
        boolean wanted;
        BlobPose pose = m.blob;
        boolean bl = wanted = m.climb > 0.0f && pose != null;
        if (wanted) {
            if (!this.on) {
                this.assign(body, m.climbYaw);
                Arrays.fill(this.pod, (byte)-1);
                Arrays.fill(this.seen, 0);
            }
            for (int p = 0; p < 8; ++p) {
                if (pose.podId[p] != this.seen[p]) {
                    this.release(p);
                    if (pose.podId[p] != 0) {
                        this.recruit(p, pose);
                    }
                    this.seen[p] = pose.podId[p];
                }
                if (pose.podId[p] == 0) continue;
                double dx = pose.anchorX[p] - pose.coreX;
                double dy = pose.anchorY[p] - pose.coreY;
                double dz = pose.anchorZ[p] - pose.coreZ;
                float a = (float)(dx * (double)pose.fx + dy * (double)pose.fy + dz * (double)pose.fz);
                float b = (float)(dx * (double)pose.sx + dy * (double)pose.sy + dz * (double)pose.sz);
                float c = (float)(dx * (double)pose.nx + dy * (double)pose.ny + dz * (double)pose.nz);
                float length = class_3532.method_15355((float)(a * a + b * b + c * c)) + 1.0E-6f;
                this.podA[p] = a / length;
                this.podB[p] = b / length;
                this.podC[p] = c / length;
                this.podDistance[p] = length;
            }
        }
        this.on = wanted;
    }

    private void recruit(int p, BlobPose pose) {
        double dx = pose.anchorX[p] - pose.coreX;
        double dy = pose.anchorY[p] - pose.coreY;
        double dz = pose.anchorZ[p] - pose.coreZ;
        float a = (float)(dx * (double)pose.fx + dy * (double)pose.fy + dz * (double)pose.fz);
        float b = (float)(dx * (double)pose.sx + dy * (double)pose.sy + dz * (double)pose.sz);
        float c = (float)(dx * (double)pose.nx + dy * (double)pose.ny + dz * (double)pose.nz);
        float length = class_3532.method_15355((float)(a * a + b * b + c * c)) + 1.0E-6f;
        a /= length;
        b /= length;
        c /= length;
        ArrayList<float[]> candidates = new ArrayList<float[]>(this.size);
        for (int k = 0; k < this.size; ++k) {
            if (this.pod[k] >= 0) continue;
            float na = this.homeA[k] / 0.42f;
            float nb = this.homeB[k] / 0.38f;
            float nc = this.homeC[k] / (this.homeC[k] > 0.0f ? 0.3f : 0.14f);
            float depth = class_3532.method_15355((float)(na * na + nb * nb + nc * nc));
            if (depth > 0.78f) continue;
            float score = (na * a + nb * b + nc * c) * 0.6f + (0.78f - depth);
            candidates.add(new float[]{k, score});
        }
        candidates.sort(Comparator.comparingDouble(e -> -e[1]));
        int n = Math.min(pose.voxels[p], candidates.size() / 2);
        for (int i = 0; i < n; ++i) {
            int k = (int)((float[])candidates.get(i))[0];
            this.pod[k] = (byte)p;
            this.rank[k] = 1.0f - ((float)i + 0.5f) / (float)n;
        }
    }

    private void release(int p) {
        for (int k = 0; k < this.size; ++k) {
            if (this.pod[k] != p) continue;
            this.pod[k] = -1;
        }
    }

    float target(Swarm s, int k, Swarm.Motion m, BodyFrame body, float[] out) {
        if (!this.on) {
            return 0.0f;
        }
        float h = body.height(k);
        float order = 0.75f * (m.climbForming ? h : 1.0f - h) + 0.25f * s.r1[k];
        float share = Swarm.smooth(class_3532.method_15363((float)(m.climb * 1.6f - order * 0.6f), (float)0.0f, (float)1.0f));
        if (share <= 0.0f) {
            return 0.0f;
        }
        BlobPose pose = m.blob;
        if (this.pod[k] >= 0 && pose.podId[this.pod[k]] != 0 && share >= 1.0f) {
            this.strand(k, this.pod[k], pose, m, out);
            return share;
        }
        this.mass(s, k, pose, m, out);
        return share;
    }

    private void mass(Swarm s, int k, BlobPose pose, Swarm.Motion m, float[] out) {
        float t = m.time;
        float phi = this.angle[k];
        float wobble = 0.1f;
        float lobes = 1.0f + wobble * (0.6f * class_3532.method_15374((double)(2.0f * phi + t * 1.9f + 1.3f)) + 0.4f * class_3532.method_15374((double)(3.0f * phi - t * 2.7f + 0.4f)));
        float ripple = 1.0f + wobble * 0.6f * class_3532.method_15374((double)(this.homeC[k] * 14.0f + t * 3.3f + phi));
        float rush = pose.rush;
        float a = this.homeA[k] * lobes * (this.homeA[k] < 0.0f ? 1.0f + 0.9f * rush : 1.0f + 0.15f * rush);
        float b = this.homeB[k] * lobes * (1.0f - 0.1f * rush);
        float c = this.homeC[k] * ripple * (1.0f - 0.3f * rush) * (1.0f + wobble * 0.5f * class_3532.method_15374((double)(t * 2.3f + 2.0f * phi)));
        float length = class_3532.method_15355((float)(this.homeA[k] * this.homeA[k] + this.homeB[k] * this.homeB[k] + this.homeC[k] * this.homeC[k])) + 1.0E-4f;
        for (int p = 0; p < 8; ++p) {
            float facing;
            if (pose.podId[p] == 0 || pose.pull[p] <= 0.0f || (facing = (this.homeA[k] * this.podA[p] + this.homeB[k] * this.podB[p] + this.homeC[k] * this.podC[p]) / length) <= 0.0f) continue;
            float lean = pose.pull[p] * 0.3f * facing * facing * Math.min(this.podDistance[p], 1.2f);
            a += this.podA[p] * lean;
            b += this.podB[p] * lean;
            c += this.podC[p] * lean;
        }
        c = Math.max(c, -0.14f + this.spacing * 0.5f);
        out[0] = (float)(pose.coreX - m.anchorX) + pose.fx * a + pose.sx * b + pose.nx * c;
        out[1] = (float)(pose.coreY - m.anchorY) + pose.fy * a + pose.sy * b + pose.ny * c;
        out[2] = (float)(pose.coreZ - m.anchorZ) + pose.fz * a + pose.sz * b + pose.nz * c;
        this.frame(k, pose.fx, pose.fy, pose.fz, pose.nx, pose.ny, pose.nz, pose.sx, pose.sy, pose.sz);
    }

    private void strand(int k, int p, BlobPose pose, Swarm.Motion m, float[] out) {
        double pz;
        double py;
        double px;
        double cx = pose.coreX;
        double cy = pose.coreY;
        double cz = pose.coreZ;
        double ax = pose.anchorX[p];
        double ay = pose.anchorY[p];
        double az = pose.anchorZ[p];
        double vx = ax - cx;
        double vy = ay - cy;
        double vz = az - cz;
        double length = Math.sqrt(vx * vx + vy * vy + vz * vz) + 1.0E-6;
        double base = Math.min((double)0.2f, length * 0.5);
        double bx = cx + (vx /= length) * base;
        double by = cy + (vy /= length) * base;
        double bz = cz + (vz /= length) * base;
        float reach = Swarm.smooth(pose.out[p]);
        double tx = bx + (ax - bx) * (double)reach;
        double ty = by + (ay - by) * (double)reach;
        double tz = bz + (az - bz) * (double)reach;
        float thick = pose.thickness[p];
        float r = this.rank[k];
        if (r > 0.7f) {
            float nx = pose.anchorNx[p];
            float ny = pose.anchorNy[p];
            float nz = pose.anchorNz[p];
            this.perpendicular(nx, ny, nz);
            float e1x = (float)this.scratch[0];
            float e1y = (float)this.scratch[1];
            float e1z = (float)this.scratch[2];
            float e2x = ny * e1z - nz * e1y;
            float e2y = nz * e1x - nx * e1z;
            float e2z = nx * e1y - ny * e1x;
            float spread = thick * (1.2f + 2.4f * (r - 0.7f) / 0.3f) * this.offAxis[k] * reach;
            float cos = class_3532.method_15362((double)this.around[k]);
            float sin = class_3532.method_15374((double)this.around[k]);
            px = tx + (double)((e1x * cos + e2x * sin) * spread) + (double)(nx * this.spacing * 0.4f);
            py = ty + (double)((e1y * cos + e2y * sin) * spread) + (double)(ny * this.spacing * 0.4f);
            pz = tz + (double)((e1z * cos + e2z * sin) * spread) + (double)(nz * this.spacing * 0.4f);
            this.frame(k, e1x, e1y, e1z, nx, ny, nz, e2x, e2y, e2z);
        } else {
            float along = r / 0.7f;
            double wx = tx - bx;
            double wy = ty - by;
            double wz = tz - bz;
            double wLen = Math.sqrt(wx * wx + wy * wy + wz * wz);
            if (wLen < 1.0E-4) {
                wx = vx;
                wy = vy;
                wz = vz;
            } else {
                wx /= wLen;
                wy /= wLen;
                wz /= wLen;
            }
            double ux = (double)pose.nx - wx * ((double)pose.nx * wx + (double)pose.ny * wy + (double)pose.nz * wz);
            double uy = (double)pose.ny - wy * ((double)pose.nx * wx + (double)pose.ny * wy + (double)pose.nz * wz);
            double uz = (double)pose.nz - wz * ((double)pose.nx * wx + (double)pose.ny * wy + (double)pose.nz * wz);
            double uLen = Math.sqrt(ux * ux + uy * uy + uz * uz);
            if (uLen < 0.001) {
                ux = pose.sx;
                uy = pose.sy;
                uz = pose.sz;
                uLen = 1.0;
            }
            double sx = wy * (uz /= uLen) - wz * (uy /= uLen);
            double sy = wz * (ux /= uLen) - wx * uz;
            double sz = wx * uy - wy * ux;
            float radius = thick * (1.15f - 0.45f * along) * this.offAxis[k];
            float cos = class_3532.method_15362((double)this.around[k]);
            float sin = class_3532.method_15374((double)this.around[k]);
            float arch = class_3532.method_15374((double)(along * (float)Math.PI)) * 0.06f * reach;
            float ripple = class_3532.method_15374((double)(along * 9.0f - m.time * 14.0f + (float)p * 2.1f)) * 0.018f * reach;
            px = class_3532.method_16436((double)along, (double)bx, (double)tx) + ux * (double)(radius * cos + arch) + sx * (double)(radius * sin + ripple);
            py = class_3532.method_16436((double)along, (double)by, (double)ty) + uy * (double)(radius * cos + arch) + sy * (double)(radius * sin + ripple);
            pz = class_3532.method_16436((double)along, (double)bz, (double)tz) + uz * (double)(radius * cos + arch) + sz * (double)(radius * sin + ripple);
            this.frame(k, (float)wx, (float)wy, (float)wz, (float)ux, (float)uy, (float)uz, (float)sx, (float)sy, (float)sz);
        }
        out[0] = (float)(px - m.anchorX);
        out[1] = (float)(py - m.anchorY);
        out[2] = (float)(pz - m.anchorZ);
    }

    private void perpendicular(float x, float y, float z) {
        boolean alongY = Math.abs(y) >= 0.9f;
        double cx = alongY ? 0.0 : (double)(-z);
        double cy = alongY ? (double)z : 0.0;
        double cz = alongY ? (double)(-y) : (double)x;
        double len = Math.sqrt(cx * cx + cy * cy + cz * cz) + 1.0E-9;
        this.scratch[0] = cx / len;
        this.scratch[1] = cy / len;
        this.scratch[2] = cz / len;
    }

    private void frame(int k, float fx, float fy, float fz, float nx, float ny, float nz, float sx, float sy, float sz) {
        int f = k * 9;
        this.frames[f] = fx;
        this.frames[f + 1] = fy;
        this.frames[f + 2] = fz;
        this.frames[f + 3] = nx;
        this.frames[f + 4] = ny;
        this.frames[f + 5] = nz;
        this.frames[f + 6] = sx;
        this.frames[f + 7] = sy;
        this.frames[f + 8] = sz;
    }

    private void assign(BodyFrame body, float yaw) {
        if (this.places == null) {
            Random random = new Random((long)this.size * 31L + 5L);
            float[][] built = new float[this.size][];
            for (int i = 0; i < this.size; ++i) {
                float c;
                float b;
                float a;
                while ((a = random.nextFloat() * 2.0f - 1.0f) * a + (b = random.nextFloat() * 2.0f - 1.0f) * b + (c = random.nextFloat() * 2.0f - 1.0f) * c > 1.0f) {
                }
                c = c > 0.0f ? c * 0.3f : c * 0.14f;
                built[i] = new float[]{a * 0.42f, b * 0.38f, c, (float)Math.atan2(b, a)};
            }
            this.places = built;
        }
        int count = Math.min(this.size, body.count);
        Integer[] order = new Integer[count];
        for (int k2 = 0; k2 < count; ++k2) {
            order[k2] = k2;
        }
        Arrays.sort(order, Comparator.comparingDouble(k -> -body.cy[k]));
        float forwardX = -class_3532.method_15374((double)yaw);
        float forwardZ = class_3532.method_15362((double)yaw);
        ArrayList sorted = new ArrayList(Arrays.asList(this.places));
        sorted.sort(Comparator.comparingDouble(place -> -place[2]));
        int bands = Math.max(1, (count + 48 - 1) / 48);
        for (int band = 0; band < bands; ++band) {
            int i;
            int from = band * count / bands;
            int to = (band + 1) * count / bands;
            ArrayList<float[]> slots = new ArrayList<float[]>(sorted.subList(from, to));
            slots.sort(Comparator.comparingDouble(place -> place[3]));
            ArrayList<Integer> voxels = new ArrayList<Integer>(to - from);
            for (i = from; i < to; ++i) {
                voxels.add(order[i]);
            }
            voxels.sort(Comparator.comparingDouble(k -> Math.atan2(body.cz[k] * forwardX - body.cx[k] * forwardZ, body.cx[k] * forwardX + body.cz[k] * forwardZ)));
            for (i = 0; i < voxels.size(); ++i) {
                int k3 = (Integer)voxels.get(i);
                float[] place2 = (float[])slots.get(i);
                this.homeA[k3] = place2[0];
                this.homeB[k3] = place2[1];
                this.homeC[k3] = place2[2];
                this.angle[k3] = place2[3];
            }
        }
    }
}

