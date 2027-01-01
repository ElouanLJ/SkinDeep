/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1921
 *  net.minecraft.class_2960
 *  org.jetbrains.annotations.Nullable
 */
package fr.skindeep.client.swarm;

import fr.skindeep.client.swarm.RawQuads;
import fr.skindeep.client.swarm.SkinPixels;
import java.util.Arrays;
import net.minecraft.class_1921;
import net.minecraft.class_2960;
import org.jetbrains.annotations.Nullable;

public final class BodyFrame {
    private static final float DEFAULT_TEXTURE_SIZE = 64.0f;
    private static final int MIN_ALPHA = 26;
    private static final int WHITE = -1;
    private static final float MAX_COVER_DEPTH = 0.19f;
    private static final float COPLANAR = 0.001f;
    public int count;
    public float[] cx = new float[0];
    public float[] cy = new float[0];
    public float[] cz = new float[0];
    public float[] ux = new float[0];
    public float[] uy = new float[0];
    public float[] uz = new float[0];
    public float[] vx = new float[0];
    public float[] vy = new float[0];
    public float[] vz = new float[0];
    public float[] nx = new float[0];
    public float[] ny = new float[0];
    public float[] nz = new float[0];
    public float[] texU = new float[0];
    public float[] texV = new float[0];
    public int[] material = new int[0];
    public int[] color = new int[0];
    public boolean[] seeThrough = new boolean[0];
    @Nullable
    public class_1921[] types;
    @Nullable
    public class_2960[] textures;
    public boolean[] glint = new boolean[0];
    public boolean anyGlint;
    @Nullable
    private BodyFrame previous;
    private int layoutQuads = -1;
    private int layoutTexels = -1;
    private SkinPixels.Image[] layoutImages = new SkinPixels.Image[0];
    private boolean[] keep = new boolean[0];
    private boolean[] opaqueRaw = new boolean[0];
    private float ax;
    private float ay;
    private float az;
    private float uA;
    private float vA;
    private float dux;
    private float duy;
    private float duz;
    private float dvx;
    private float dvy;
    private float dvz;
    private float uMin;
    private float vMin;
    private float qnx;
    private float qny;
    private float qnz;
    private float texW;
    private float texH;
    private int cols;
    private int rows;
    private int quadMaterial;
    private int quadColor;
    @Nullable
    private SkinPixels.Image quadImage;
    private float heightFrom = 0.0f;
    private float heightTo = 1.9f;
    public int hiddenByArmor;

    public boolean update(RawQuads raw) {
        boolean changed;
        int texels = 0;
        for (int q = 0; q < raw.quadCount; ++q) {
            if (!this.setupQuad(raw, q)) continue;
            texels += this.cols * this.rows;
        }
        boolean bl = changed = raw.quadCount != this.layoutQuads || texels != this.layoutTexels || !this.sameImages(raw) || !this.sameTypes(raw);
        if (changed) {
            this.previous = this.count > 0 ? this.copy() : null;
            this.buildLayout(raw, texels);
        }
        int rawIndex = 0;
        int k = 0;
        this.anyGlint = false;
        for (int q = 0; q < raw.quadCount; ++q) {
            if (!this.setupQuad(raw, q)) continue;
            boolean quadGlint = raw.glint[q];
            this.anyGlint |= quadGlint;
            for (int j = 0; j < this.rows; ++j) {
                for (int i = 0; i < this.cols; ++i) {
                    int texel;
                    if (!this.keep[texel = rawIndex++]) continue;
                    this.glint[k] = quadGlint;
                    this.seeThrough[k] = !this.opaqueRaw[texel] || this.quadColor >>> 24 < 255;
                    this.writeVoxel(k++, i, j);
                }
            }
        }
        return changed;
    }

    @Nullable
    public BodyFrame takePrevious() {
        BodyFrame frame = this.previous;
        this.previous = null;
        return frame;
    }

    private BodyFrame copy() {
        BodyFrame c = new BodyFrame();
        c.ensureCapacity(this.count);
        c.count = this.count;
        System.arraycopy(this.cx, 0, c.cx, 0, this.count);
        System.arraycopy(this.cy, 0, c.cy, 0, this.count);
        System.arraycopy(this.cz, 0, c.cz, 0, this.count);
        System.arraycopy(this.ux, 0, c.ux, 0, this.count);
        System.arraycopy(this.uy, 0, c.uy, 0, this.count);
        System.arraycopy(this.uz, 0, c.uz, 0, this.count);
        System.arraycopy(this.vx, 0, c.vx, 0, this.count);
        System.arraycopy(this.vy, 0, c.vy, 0, this.count);
        System.arraycopy(this.vz, 0, c.vz, 0, this.count);
        System.arraycopy(this.nx, 0, c.nx, 0, this.count);
        System.arraycopy(this.ny, 0, c.ny, 0, this.count);
        System.arraycopy(this.nz, 0, c.nz, 0, this.count);
        System.arraycopy(this.texU, 0, c.texU, 0, this.count);
        System.arraycopy(this.texV, 0, c.texV, 0, this.count);
        System.arraycopy(this.material, 0, c.material, 0, this.count);
        System.arraycopy(this.color, 0, c.color, 0, this.count);
        System.arraycopy(this.glint, 0, c.glint, 0, this.count);
        System.arraycopy(this.seeThrough, 0, c.seeThrough, 0, this.count);
        c.anyGlint = this.anyGlint;
        c.types = this.types;
        c.textures = this.textures;
        c.heightFrom = this.heightFrom;
        c.heightTo = this.heightTo;
        return c;
    }

    float texels(int material, int height) {
        SkinPixels.Image image = material < this.layoutImages.length ? this.layoutImages[material] : null;
        return image != null ? (float)image.height() / (float)height : 1.0f;
    }

    int pixelColor(int k) {
        SkinPixels.Image image;
        SkinPixels.Image image2 = image = this.material[k] < this.layoutImages.length ? this.layoutImages[this.material[k]] : null;
        if (image == null) {
            return -1;
        }
        int p = image.at(this.texU[k], this.texV[k]);
        int t = this.color[k];
        int r = (p >> 16 & 0xFF) * (t >> 16 & 0xFF) / 255;
        int g = (p >> 8 & 0xFF) * (t >> 8 & 0xFF) / 255;
        int b = (p & 0xFF) * (t & 0xFF) / 255;
        return r << 16 | g << 8 | b;
    }

    private boolean sameImages(RawQuads raw) {
        if (this.layoutImages.length != raw.images.length) {
            return false;
        }
        for (int m = 0; m < raw.images.length; ++m) {
            if (this.layoutImages[m] == raw.images[m]) continue;
            return false;
        }
        return true;
    }

    private boolean sameTypes(RawQuads raw) {
        if (this.types == null || this.types.length != raw.types.size()) {
            return false;
        }
        for (int m = 0; m < this.types.length; ++m) {
            if (this.types[m] == raw.types.get(m)) continue;
            return false;
        }
        return true;
    }

    public void setHeightRange(float from, float to) {
        this.heightFrom = from;
        this.heightTo = to;
    }

    public float height(int k) {
        return Math.min(1.0f, Math.max(0.0f, (this.cy[k] - this.heightFrom) / (this.heightTo - this.heightFrom)));
    }

    private void buildLayout(RawQuads raw, int texels) {
        this.layoutQuads = raw.quadCount;
        this.layoutTexels = texels;
        this.layoutImages = (SkinPixels.Image[])raw.images.clone();
        this.types = raw.types.toArray(new class_1921[0]);
        this.textures = raw.textures.toArray(new class_2960[0]);
        if (this.keep.length < texels) {
            this.keep = new boolean[texels];
        }
        if (this.opaqueRaw.length < texels) {
            this.opaqueRaw = new boolean[texels];
        }
        int rawIndex = 0;
        for (int q = 0; q < raw.quadCount; ++q) {
            if (!this.setupQuad(raw, q)) continue;
            for (int j = 0; j < this.rows; ++j) {
                for (int i = 0; i < this.cols; ++i) {
                    int alpha = this.quadImage == null ? 255 : this.quadImage.at(this.texelU(i), this.texelV(j)) >>> 24;
                    this.opaqueRaw[rawIndex] = alpha == 255;
                    this.keep[rawIndex++] = alpha >= 26;
                }
            }
        }
        this.hiddenByArmor = raw.covering.isEmpty() ? 0 : this.hideCovered(raw, texels);
        int kept = 0;
        for (int t = 0; t < texels; ++t) {
            if (!this.keep[t]) continue;
            ++kept;
        }
        this.ensureCapacity(kept);
        this.count = kept;
    }

    private int hideCovered(RawQuads raw, int texels) {
        Cover cover = new Cover(raw.quadCount);
        int rawIndex = 0;
        for (int q = 0; q < raw.quadCount; ++q) {
            if (!this.setupQuad(raw, q)) continue;
            if (raw.covering.get(this.quadMaterial)) {
                cover.add(this, q, rawIndex);
            }
            rawIndex += this.cols * this.rows;
        }
        if (cover.size == 0) {
            return 0;
        }
        boolean[] opaque = Arrays.copyOf(this.keep, texels);
        int hidden = 0;
        rawIndex = 0;
        for (int q = 0; q < raw.quadCount; ++q) {
            if (!this.setupQuad(raw, q)) continue;
            for (int j = 0; j < this.rows; ++j) {
                for (int i = 0; i < this.cols; ++i) {
                    float z;
                    float y;
                    float v;
                    float u;
                    float x;
                    int t;
                    if (!this.keep[t = rawIndex++] || !cover.hides(q, x = this.ax + (u = this.texelU(i) - this.uA) * this.dux + (v = this.texelV(j) - this.vA) * this.dvx, y = this.ay + u * this.duy + v * this.dvy, z = this.az + u * this.duz + v * this.dvz, this.qnx, this.qny, this.qnz, opaque)) continue;
                    this.keep[t] = false;
                    ++hidden;
                }
            }
        }
        return hidden;
    }

    private void writeVoxel(int k, int i, int j) {
        float tu = this.texelU(i);
        float tv = this.texelV(j);
        float u = tu - this.uA;
        float v = tv - this.vA;
        float depth = this.voxelDepth();
        this.cx[k] = this.ax + u * this.dux + v * this.dvx;
        this.cy[k] = this.ay + u * this.duy + v * this.dvy;
        this.cz[k] = this.az + u * this.duz + v * this.dvz;
        this.ux[k] = this.dux / this.texW;
        this.uy[k] = this.duy / this.texW;
        this.uz[k] = this.duz / this.texW;
        this.vx[k] = this.dvx / this.texH;
        this.vy[k] = this.dvy / this.texH;
        this.vz[k] = this.dvz / this.texH;
        this.nx[k] = this.qnx * depth;
        this.ny[k] = this.qny * depth;
        this.nz[k] = this.qnz * depth;
        this.texU[k] = tu;
        this.texV[k] = tv;
        this.material[k] = this.quadMaterial;
        this.color[k] = this.quadColor;
    }

    private float texelU(int i) {
        return this.uMin + ((float)i + 0.5f) / this.texW;
    }

    private float texelV(int j) {
        return this.vMin + ((float)j + 0.5f) / this.texH;
    }

    private float voxelDepth() {
        float lu = (float)Math.sqrt(this.dux * this.dux + this.duy * this.duy + this.duz * this.duz) / this.texW;
        float lv = (float)Math.sqrt(this.dvx * this.dvx + this.dvy * this.dvy + this.dvz * this.dvz) / this.texH;
        return (lu + lv) * 0.5f;
    }

    private boolean setupQuad(RawQuads raw, int q) {
        int base = q * 4;
        this.quadMaterial = raw.material[q];
        this.quadColor = raw.color[q];
        SkinPixels.Image image = this.quadImage = this.quadMaterial < raw.images.length ? raw.images[this.quadMaterial] : null;
        if (this.quadImage == null && raw.covering.get(this.quadMaterial)) {
            return false;
        }
        this.texW = this.quadImage != null ? (float)this.quadImage.width() : 64.0f;
        this.texH = this.quadImage != null ? (float)this.quadImage.height() : 64.0f;
        this.ax = raw.pos[base * 3];
        this.ay = raw.pos[base * 3 + 1];
        this.az = raw.pos[base * 3 + 2];
        this.uA = raw.uv[base * 2];
        this.vA = raw.uv[base * 2 + 1];
        int b = -1;
        int c = -1;
        for (int n = 1; n < 4; ++n) {
            float du = raw.uv[(base + n) * 2] - this.uA;
            float dv = raw.uv[(base + n) * 2 + 1] - this.vA;
            if (Math.abs(dv) < 1.0E-6f && Math.abs(du) > 1.0E-6f) {
                b = base + n;
                continue;
            }
            if (!(Math.abs(du) < 1.0E-6f) || !(Math.abs(dv) > 1.0E-6f)) continue;
            c = base + n;
        }
        if (b < 0 || c < 0) {
            return false;
        }
        float du = raw.uv[b * 2] - this.uA;
        float dv = raw.uv[c * 2 + 1] - this.vA;
        this.cols = Math.round(Math.abs(du) * this.texW);
        this.rows = Math.round(Math.abs(dv) * this.texH);
        if (this.cols == 0 || this.rows == 0) {
            return false;
        }
        this.dux = (raw.pos[b * 3] - this.ax) / du;
        this.duy = (raw.pos[b * 3 + 1] - this.ay) / du;
        this.duz = (raw.pos[b * 3 + 2] - this.az) / du;
        this.dvx = (raw.pos[c * 3] - this.ax) / dv;
        this.dvy = (raw.pos[c * 3 + 1] - this.ay) / dv;
        this.dvz = (raw.pos[c * 3 + 2] - this.az) / dv;
        this.uMin = Math.min(this.uA, this.uA + du);
        this.vMin = Math.min(this.vA, this.vA + dv);
        float nlx = raw.normal[q * 3];
        float nly = raw.normal[q * 3 + 1];
        float nlz = raw.normal[q * 3 + 2];
        float len = (float)Math.sqrt(nlx * nlx + nly * nly + nlz * nlz);
        if (len < 1.0E-6f) {
            return false;
        }
        this.qnx = nlx / len;
        this.qny = nly / len;
        this.qnz = nlz / len;
        return true;
    }

    public void resize(int n) {
        this.ensureCapacity(n);
        this.count = n;
        Arrays.fill(this.material, 0, n, 0);
        Arrays.fill(this.color, 0, n, -1);
        Arrays.fill(this.glint, 0, n, false);
        Arrays.fill(this.seeThrough, 0, n, false);
        this.anyGlint = false;
    }

    private void ensureCapacity(int n) {
        if (this.cx.length >= n) {
            return;
        }
        this.cx = Arrays.copyOf(this.cx, n);
        this.cy = Arrays.copyOf(this.cy, n);
        this.cz = Arrays.copyOf(this.cz, n);
        this.ux = Arrays.copyOf(this.ux, n);
        this.uy = Arrays.copyOf(this.uy, n);
        this.uz = Arrays.copyOf(this.uz, n);
        this.vx = Arrays.copyOf(this.vx, n);
        this.vy = Arrays.copyOf(this.vy, n);
        this.vz = Arrays.copyOf(this.vz, n);
        this.nx = Arrays.copyOf(this.nx, n);
        this.ny = Arrays.copyOf(this.ny, n);
        this.nz = Arrays.copyOf(this.nz, n);
        this.texU = Arrays.copyOf(this.texU, n);
        this.texV = Arrays.copyOf(this.texV, n);
        this.material = Arrays.copyOf(this.material, n);
        this.color = Arrays.copyOf(this.color, n);
        this.glint = Arrays.copyOf(this.glint, n);
        this.seeThrough = Arrays.copyOf(this.seeThrough, n);
    }

    private static final class Cover {
        int size;
        final int[] quad;
        final int[] start;
        final int[] cols;
        final int[] rows;
        final float[] ax;
        final float[] ay;
        final float[] az;
        final float[] nx;
        final float[] ny;
        final float[] nz;
        final float[] iux;
        final float[] iuy;
        final float[] iuz;
        final float[] ivx;
        final float[] ivy;
        final float[] ivz;
        final float[] u0;
        final float[] v0;
        final float[] texW;
        final float[] texH;

        Cover(int capacity) {
            this.quad = new int[capacity];
            this.start = new int[capacity];
            this.cols = new int[capacity];
            this.rows = new int[capacity];
            this.ax = new float[capacity];
            this.ay = new float[capacity];
            this.az = new float[capacity];
            this.nx = new float[capacity];
            this.ny = new float[capacity];
            this.nz = new float[capacity];
            this.iux = new float[capacity];
            this.iuy = new float[capacity];
            this.iuz = new float[capacity];
            this.ivx = new float[capacity];
            this.ivy = new float[capacity];
            this.ivz = new float[capacity];
            this.u0 = new float[capacity];
            this.v0 = new float[capacity];
            this.texW = new float[capacity];
            this.texH = new float[capacity];
        }

        void add(BodyFrame f, int q, int rawStart) {
            int c = this.size++;
            this.quad[c] = q;
            this.start[c] = rawStart;
            this.cols[c] = f.cols;
            this.rows[c] = f.rows;
            this.ax[c] = f.ax;
            this.ay[c] = f.ay;
            this.az[c] = f.az;
            this.nx[c] = f.qnx;
            this.ny[c] = f.qny;
            this.nz[c] = f.qnz;
            float lu = f.dux * f.dux + f.duy * f.duy + f.duz * f.duz;
            float lv = f.dvx * f.dvx + f.dvy * f.dvy + f.dvz * f.dvz;
            this.iux[c] = f.dux / lu;
            this.iuy[c] = f.duy / lu;
            this.iuz[c] = f.duz / lu;
            this.ivx[c] = f.dvx / lv;
            this.ivy[c] = f.dvy / lv;
            this.ivz[c] = f.dvz / lv;
            this.u0[c] = (f.uA - f.uMin) * f.texW;
            this.v0[c] = (f.vA - f.vMin) * f.texH;
            this.texW[c] = f.texW;
            this.texH[c] = f.texH;
        }

        boolean hides(int q, float x, float y, float z, float px, float py, float pz, boolean[] opaque) {
            for (int c = 0; c < this.size; ++c) {
                float dz;
                float dy;
                float dx;
                float depth;
                int o = this.quad[c];
                if (o == q || px * this.nx[c] + py * this.ny[c] + pz * this.nz[c] < 0.99f || (depth = (dx = x - this.ax[c]) * this.nx[c] + (dy = y - this.ay[c]) * this.ny[c] + (dz = z - this.az[c]) * this.nz[c]) > 0.001f || depth < -0.19f || depth > -0.001f && o < q) continue;
                int col = (int)Math.floor(this.u0[c] + (dx * this.iux[c] + dy * this.iuy[c] + dz * this.iuz[c]) * this.texW[c]);
                int row = (int)Math.floor(this.v0[c] + (dx * this.ivx[c] + dy * this.ivy[c] + dz * this.ivz[c]) * this.texH[c]);
                if (col < 0 || row < 0 || col >= this.cols[c] || row >= this.rows[c] || !opaque[this.start[c] + row * this.cols[c] + col]) continue;
                return true;
            }
            return false;
        }
    }
}

