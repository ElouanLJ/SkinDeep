/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  it.unimi.dsi.fastutil.ints.IntArrayList
 *  it.unimi.dsi.fastutil.ints.IntArrays
 *  it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap
 *  net.minecraft.class_1921
 *  net.minecraft.class_2960
 *  net.minecraft.class_3532
 */
package fr.skindeep.client.swarm;

import fr.skindeep.client.swarm.BodyFrame;
import fr.skindeep.client.swarm.Swarm;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.ints.IntArrays;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import java.util.Arrays;
import net.minecraft.class_1921;
import net.minecraft.class_2960;
import net.minecraft.class_3532;

public final class Shapeshift {
    private static final int LAYERS = 16;
    public final BodyFrame from;
    public final class_2960 fromSkin;
    private final int fromCount;
    public final int[] source;
    public final boolean[] primary;
    private final float[] launchAt;
    private final float[] blendStart;
    public final float[] blend;
    public final int leftCount;
    public final int[] leftSource;
    private final int[] leftBuddy;
    private final float[] leftLaunch;
    public final float[] lpx;
    public final float[] lpy;
    public final float[] lpz;
    private final float[] lvx;
    private final float[] lvy;
    private final float[] lvz;
    public final float[] leftForm;
    public final float[] leftScale;
    public final float[] leftSpin;
    public final float[] leftSpinX;
    public final float[] leftSpinY;
    public final float[] leftSpinZ;
    private final float[] leftSpinRate;
    public final boolean[] leftHeld;
    private boolean finished;
    private boolean equipment;
    private static final float SAME_VOXEL_DISTANCE = 0.3f;

    public boolean isEquipment() {
        return this.equipment;
    }

    private Shapeshift(BodyFrame from, class_2960 fromSkin, int[] source, int[] leftovers, int[] buddies) {
        this.from = from;
        this.fromSkin = fromSkin;
        this.fromCount = from.count;
        this.source = source;
        int n = source.length;
        this.primary = new boolean[n];
        boolean[] seen = new boolean[from.count];
        for (int k = 0; k < n; ++k) {
            this.primary[k] = !seen[source[k]];
            seen[source[k]] = true;
        }
        this.launchAt = new float[n];
        this.blendStart = new float[n];
        this.blend = new float[n];
        this.leftCount = leftovers.length;
        this.leftSource = leftovers;
        this.leftBuddy = buddies;
        this.leftLaunch = new float[this.leftCount];
        this.lpx = new float[this.leftCount];
        this.lpy = new float[this.leftCount];
        this.lpz = new float[this.leftCount];
        this.lvx = new float[this.leftCount];
        this.lvy = new float[this.leftCount];
        this.lvz = new float[this.leftCount];
        this.leftForm = new float[this.leftCount];
        this.leftScale = new float[this.leftCount];
        this.leftSpin = new float[this.leftCount];
        this.leftSpinX = new float[this.leftCount];
        this.leftSpinY = new float[this.leftCount];
        this.leftSpinZ = new float[this.leftCount];
        this.leftSpinRate = new float[this.leftCount];
        this.leftHeld = new boolean[this.leftCount];
    }

    public static Swarm fromSwarm(Swarm old, BodyFrame oldFrame, class_2960 oldSkin, BodyFrame target, float time) {
        Mapping map = Mapping.between(oldFrame, target);
        Swarm swarm = new Swarm(target, old, map.source);
        Shapeshift shift = new Shapeshift(oldFrame, oldSkin, map.source, map.leftovers, map.buddies);
        for (int k = 0; k < swarm.size; ++k) {
            shift.launchAt[k] = -1.0f;
            shift.blendStart[k] = time + target.height(k) * 0.25f + swarm.r3[k] * 0.1f;
        }
        for (int i = 0; i < shift.leftCount; ++i) {
            int p = shift.leftSource[i];
            shift.leftLaunch[i] = -1.0f;
            shift.lpx[i] = old.px[p];
            shift.lpy[i] = old.py[p];
            shift.lpz[i] = old.pz[p];
            shift.lvx[i] = old.vx[p];
            shift.lvy[i] = old.vy[p];
            shift.lvz[i] = old.vz[p];
            shift.leftForm[i] = old.form[p];
            shift.leftScale[i] = 1.0f;
            shift.leftSpin[i] = old.spin[p];
            shift.leftSpinX[i] = old.spinX[p];
            shift.leftSpinY[i] = old.spinY[p];
            shift.leftSpinZ[i] = old.spinZ[p];
            shift.leftSpinRate[i] = old.spinRate[p];
            shift.leftHeld[i] = false;
        }
        swarm.shift = shift;
        return swarm;
    }

    public static Swarm fromPinned(BodyFrame oldFrame, class_2960 oldSkin, BodyFrame target, float time) {
        int s;
        Mapping map = Mapping.between(oldFrame, target);
        Swarm swarm = new Swarm(target);
        Shapeshift shift = new Shapeshift(oldFrame, oldSkin, map.source, map.leftovers, map.buddies);
        for (int k = 0; k < swarm.size; ++k) {
            float launch;
            s = shift.source[k];
            shift.launchAt[k] = launch = time + oldFrame.height(s) * 0.4f + swarm.r0[k] * 0.1f;
            shift.blendStart[k] = launch + 0.05f + swarm.r3[k] * 0.1f;
            swarm.spin[k] = 0.0f;
        }
        for (int i = 0; i < shift.leftCount; ++i) {
            s = shift.leftSource[i];
            shift.leftLaunch[i] = time + oldFrame.height(s) * 0.4f + Shapeshift.hash(i, 1) * 0.1f;
            shift.leftHeld[i] = true;
            shift.leftScale[i] = 1.0f;
            shift.leftForm[i] = 0.0f;
            float theta = Shapeshift.hash(i, 2) * ((float)Math.PI * 2);
            float axisZ = Shapeshift.hash(i, 3) * 2.0f - 1.0f;
            float ring = (float)Math.sqrt(1.0f - axisZ * axisZ);
            shift.leftSpinX[i] = ring * class_3532.method_15362((double)theta);
            shift.leftSpinY[i] = ring * class_3532.method_15374((double)theta);
            shift.leftSpinZ[i] = axisZ;
            shift.leftSpinRate[i] = (4.0f + 9.0f * Shapeshift.hash(i, 4)) * (Shapeshift.hash(i, 5) < 0.5f ? -1.0f : 1.0f);
            shift.lpx[i] = oldFrame.cx[s];
            shift.lpy[i] = oldFrame.cy[s];
            shift.lpz[i] = oldFrame.cz[s];
        }
        swarm.shift = shift;
        return swarm;
    }

    public static Swarm reequip(Swarm old, BodyFrame oldFrame, class_2960 oldSkin, BodyFrame target, float time) {
        int s;
        int s2;
        int i;
        int n = oldFrame.count;
        int m = target.count;
        Long2ObjectOpenHashMap byPixel = new Long2ObjectOpenHashMap();
        for (int s3 = 0; s3 < n; ++s3) {
            ((IntArrayList)byPixel.computeIfAbsent(Shapeshift.pixelKey(oldFrame, s3), key -> new IntArrayList())).add(s3);
        }
        int[] source = new int[m];
        boolean[] same = new boolean[m];
        boolean[] used = new boolean[n];
        for (int k = 0; k < m; ++k) {
            IntArrayList candidates = (IntArrayList)byPixel.get(Shapeshift.pixelKey(target, k));
            if (candidates == null) continue;
            int best = -1;
            float bestDistance = 0.09f;
            for (i = 0; i < candidates.size(); ++i) {
                float d;
                s2 = candidates.getInt(i);
                if (used[s2] || !Shapeshift.samePixel(oldFrame, s2, target, k) || !((d = Shapeshift.distance(oldFrame, s2, target, k)) < bestDistance)) continue;
                bestDistance = d;
                best = s2;
            }
            if (best < 0) continue;
            source[k] = best;
            same[k] = true;
            used[best] = true;
        }
        boolean[] matched = (boolean[])used.clone();
        for (int k = 0; k < m; ++k) {
            if (same[k]) continue;
            s = Shapeshift.nearest(oldFrame, target, k, matched, true);
            if (s < 0 || Shapeshift.distance(oldFrame, s, target, k) > 0.09f) {
                s = Shapeshift.nearest(oldFrame, target, k, matched, false);
            }
            source[k] = s;
            used[s] = true;
        }
        int leftCount = 0;
        for (s = 0; s < n; ++s) {
            if (used[s]) continue;
            ++leftCount;
        }
        int[] leftovers = new int[leftCount];
        int[] buddies = new int[leftCount];
        i = 0;
        for (s2 = 0; s2 < n; ++s2) {
            if (used[s2]) continue;
            leftovers[i] = s2;
            buddies[i] = Shapeshift.nearestTarget(oldFrame, s2, target);
            ++i;
        }
        Swarm swarm = Swarm.continued(target, old, source, same);
        Shapeshift shift = new Shapeshift(oldFrame, oldSkin, source, leftovers, buddies);
        for (int k = 0; k < m; ++k) {
            shift.launchAt[k] = -1.0f;
            shift.blendStart[k] = same[k] ? -1000000.0f : time + swarm.r3[k] * 0.3f;
        }
        for (int l = 0; l < leftCount; ++l) {
            int p = leftovers[l];
            shift.leftLaunch[l] = -1.0f;
            shift.lpx[l] = class_3532.method_16439((float)old.pin[p], (float)old.px[p], (float)old.tx[p]);
            shift.lpy[l] = class_3532.method_16439((float)old.pin[p], (float)old.py[p], (float)old.ty[p]);
            shift.lpz[l] = class_3532.method_16439((float)old.pin[p], (float)old.pz[p], (float)old.tz[p]);
            shift.lvx[l] = old.vx[p];
            shift.lvy[l] = old.vy[p];
            shift.lvz[l] = old.vz[p];
            shift.leftForm[l] = old.form[p];
            shift.leftScale[l] = old.scale[p];
            shift.leftSpin[l] = old.spin[p];
            shift.leftSpinX[l] = old.spinX[p];
            shift.leftSpinY[l] = old.spinY[p];
            shift.leftSpinZ[l] = old.spinZ[p];
            shift.leftSpinRate[l] = old.spinRate[p];
            shift.leftHeld[l] = false;
        }
        shift.equipment = true;
        swarm.shift = shift;
        return swarm;
    }

    private static long pixelKey(BodyFrame frame, int k) {
        int type = frame.types != null ? System.identityHashCode(frame.types[frame.material[k]]) : 0;
        return (long)type * -7046029254386353131L ^ (long)Float.floatToIntBits(frame.texU[k]) << 32 ^ (long)Float.floatToIntBits(frame.texV[k]);
    }

    private static boolean samePixel(BodyFrame a, int i, BodyFrame b, int k) {
        class_1921 typeA = a.types != null ? a.types[a.material[i]] : null;
        class_1921 typeB = b.types != null ? b.types[b.material[k]] : null;
        return typeA == typeB && a.texU[i] == b.texU[k] && a.texV[i] == b.texV[k] && a.color[i] == b.color[k];
    }

    private static float distance(BodyFrame a, int i, BodyFrame b, int k) {
        float dx = a.cx[i] - b.cx[k];
        float dy = a.cy[i] - b.cy[k];
        float dz = a.cz[i] - b.cz[k];
        return dx * dx + dy * dy + dz * dz;
    }

    private static int nearest(BodyFrame from, BodyFrame to, int k, boolean[] matched, boolean freeOnly) {
        int best = -1;
        float bestDistance = Float.MAX_VALUE;
        for (int s = 0; s < from.count; ++s) {
            float d;
            if (freeOnly && matched[s] || !((d = Shapeshift.distance(from, s, to, k)) < bestDistance)) continue;
            bestDistance = d;
            best = s;
        }
        return best;
    }

    private static int nearestTarget(BodyFrame from, int s, BodyFrame to) {
        int best = 0;
        float bestDistance = Float.MAX_VALUE;
        for (int k = 0; k < to.count; ++k) {
            float d = Shapeshift.distance(from, s, to, k);
            if (!(d < bestDistance)) continue;
            bestDistance = d;
            best = k;
        }
        return best;
    }

    public static float pinnedBlendEnd() {
        return 0.95000005f;
    }

    public boolean finished() {
        return this.finished;
    }

    boolean holds(int k, float time) {
        return this.launchAt[k] >= 0.0f && time < this.launchAt[k];
    }

    boolean takeLaunch(int k) {
        if (this.launchAt[k] < 0.0f) {
            return false;
        }
        this.launchAt[k] = -1.0f;
        return true;
    }

    boolean fromIsStale() {
        return this.from.count != this.fromCount;
    }

    void abort() {
        Arrays.fill(this.blend, 1.0f);
        Arrays.fill(this.launchAt, -1.0f);
        Arrays.fill(this.leftScale, 0.0f);
        this.finished = true;
    }

    void step(Swarm swarm, Swarm.Motion m) {
        if (this.finished) {
            return;
        }
        float dt = m.dt;
        boolean done = true;
        for (int k = 0; k < swarm.size; ++k) {
            float t = class_3532.method_15363((float)((m.time - this.blendStart[k]) / 0.3f), (float)0.0f, (float)1.0f);
            float f = this.blend[k] = this.launchAt[k] >= 0.0f ? 0.0f : t * t * (3.0f - 2.0f * t);
            if (!(this.blend[k] < 1.0f)) continue;
            done = false;
        }
        float formEase = 1.0f - (float)Math.exp(-dt * 7.0f);
        for (int i = 0; i < this.leftCount; ++i) {
            if (this.leftScale[i] <= 0.0f) continue;
            done = false;
            int s = this.leftSource[i];
            if (this.leftHeld[i]) {
                this.lpx[i] = this.from.cx[s];
                this.lpy[i] = this.from.cy[s];
                this.lpz[i] = this.from.cz[s];
                if (m.time < this.leftLaunch[i]) continue;
                this.leftHeld[i] = false;
                this.leftLaunch[i] = m.time;
                float len = (float)Math.sqrt(this.from.nx[s] * this.from.nx[s] + this.from.ny[s] * this.from.ny[s] + this.from.nz[s] * this.from.nz[s]) + 1.0E-6f;
                float speed = 0.6f + 1.6f * Shapeshift.hash(i, 6);
                this.lvx[i] = this.from.nx[s] / len * speed;
                this.lvy[i] = this.from.ny[s] / len * speed + 0.3f * Shapeshift.hash(i, 7);
                this.lvz[i] = this.from.nz[s] / len * speed;
            } else if (this.leftLaunch[i] < 0.0f) {
                this.leftLaunch[i] = m.time;
            }
            int b = this.leftBuddy[i];
            float stiffness = 30.0f;
            float damping = 2.0f * (float)Math.sqrt(stiffness) * 0.6f;
            float denominator = 1.0f + dt * damping + dt * dt * stiffness;
            this.lvx[i] = (this.lvx[i] + dt * stiffness * (swarm.px[b] - this.lpx[i])) / denominator;
            this.lvy[i] = (this.lvy[i] + dt * stiffness * (swarm.py[b] - this.lpy[i])) / denominator;
            this.lvz[i] = (this.lvz[i] + dt * stiffness * (swarm.pz[b] - this.lpz[i])) / denominator;
            int n = i;
            this.lpx[n] = this.lpx[n] + (this.lvx[i] * dt - m.moveX * 0.4f);
            int n2 = i;
            this.lpy[n2] = this.lpy[n2] + (this.lvy[i] * dt - m.moveY * 0.4f);
            int n3 = i;
            this.lpz[n3] = this.lpz[n3] + (this.lvz[i] * dt - m.moveZ * 0.4f);
            int n4 = i;
            this.leftForm[n4] = this.leftForm[n4] + (1.0f - this.leftForm[i]) * formEase;
            int n5 = i;
            this.leftSpin[n5] = this.leftSpin[n5] + this.leftSpinRate[i] * dt;
            float age = (m.time - this.leftLaunch[i] - 0.12f) / 0.4f;
            float melt = class_3532.method_15363((float)age, (float)0.0f, (float)1.0f);
            this.leftScale[i] = 1.0f - melt * melt * (3.0f - 2.0f * melt);
        }
        this.finished = done;
    }

    private static float hash(int i, int salt) {
        int h = i * -1640531535 + salt * 1663821227;
        h ^= h >>> 15;
        h *= 739982445;
        h ^= h >>> 12;
        h *= 695872825;
        h ^= h >>> 15;
        return (float)(h >>> 8) / 1.6777216E7f;
    }

    private record Mapping(int[] source, int[] leftovers, int[] buddies) {
        static Mapping between(BodyFrame from, BodyFrame to) {
            int[] fromOrder = Mapping.order(from);
            int[] toOrder = Mapping.order(to);
            int n = from.count;
            int m = to.count;
            int[] source = new int[m];
            boolean[] used = new boolean[n];
            int usedCount = 0;
            for (int r = 0; r < m; ++r) {
                int s;
                source[toOrder[r]] = s = fromOrder[Math.min(n - 1, (int)(((float)r + 0.5f) * (float)n / (float)m))];
                if (used[s]) continue;
                used[s] = true;
                ++usedCount;
            }
            int[] leftovers = new int[n - usedCount];
            int[] buddies = new int[n - usedCount];
            int i = 0;
            for (int r = 0; r < n; ++r) {
                int s = fromOrder[r];
                if (used[s]) continue;
                leftovers[i] = s;
                buddies[i] = toOrder[Math.min(m - 1, (int)(((float)r + 0.5f) * (float)m / (float)n))];
                ++i;
            }
            return new Mapping(source, leftovers, buddies);
        }

        private static int[] order(BodyFrame frame) {
            int n = frame.count;
            float minY = Float.MAX_VALUE;
            float maxY = -3.4028235E38f;
            float meanX = 0.0f;
            float meanZ = 0.0f;
            for (int k = 0; k < n; ++k) {
                minY = Math.min(minY, frame.cy[k]);
                maxY = Math.max(maxY, frame.cy[k]);
                meanX += frame.cx[k];
                meanZ += frame.cz[k];
            }
            meanX /= (float)Math.max(1, n);
            meanZ /= (float)Math.max(1, n);
            float span = Math.max(1.0E-4f, maxY - minY);
            float[] key = new float[n];
            int[] order = new int[n];
            for (int k = 0; k < n; ++k) {
                int layer = Math.min(15, (int)((frame.cy[k] - minY) / span * 16.0f));
                float angle = (float)(class_3532.method_15349((double)(frame.cz[k] - meanZ), (double)(frame.cx[k] - meanX)) / 6.2831854820251465 + 0.5);
                key[k] = (float)layer + Math.min(angle, 0.9999f);
                order[k] = k;
            }
            IntArrays.quickSort((int[])order, (a, b) -> Float.compare(key[a], key[b]));
            return order;
        }
    }
}

