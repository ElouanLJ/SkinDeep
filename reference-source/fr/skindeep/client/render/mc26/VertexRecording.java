/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1921
 *  net.minecraft.class_4588
 */
package fr.skindeep.client.render.mc26;

import java.util.Arrays;
import net.minecraft.class_1921;
import net.minecraft.class_4588;

final class VertexRecording
implements class_4588 {
    class_1921 type;
    private int count = -1;
    private float[] pos = new float[3072];
    private float[] uv = new float[2048];
    private float[] normal = new float[3072];
    private int[] color = new int[1024];
    private int[] overlay = new int[1024];
    private int[] light = new int[1024];

    VertexRecording() {
    }

    boolean isEmpty() {
        return this.count < 0;
    }

    void clear() {
        this.count = -1;
    }

    void replay(class_4588 out) {
        for (int i = 0; i <= this.count; ++i) {
            out.method_23919(this.pos[i * 3], this.pos[i * 3 + 1], this.pos[i * 3 + 2], this.color[i], this.uv[i * 2], this.uv[i * 2 + 1], this.overlay[i], this.light[i], this.normal[i * 3], this.normal[i * 3 + 1], this.normal[i * 3 + 2]);
        }
    }

    private void next() {
        ++this.count;
        if (this.count == this.color.length) {
            int size = this.color.length * 2;
            this.pos = Arrays.copyOf(this.pos, size * 3);
            this.uv = Arrays.copyOf(this.uv, size * 2);
            this.normal = Arrays.copyOf(this.normal, size * 3);
            this.color = Arrays.copyOf(this.color, size);
            this.overlay = Arrays.copyOf(this.overlay, size);
            this.light = Arrays.copyOf(this.light, size);
        }
        this.color[this.count] = -1;
    }

    public void method_23919(float x, float y, float z, int argb, float u, float v, int overlayCoords, int lightCoords, float nx, float ny, float nz) {
        this.method_22912(x, y, z);
        this.color[this.count] = argb;
        this.uv[this.count * 2] = u;
        this.uv[this.count * 2 + 1] = v;
        this.overlay[this.count] = overlayCoords;
        this.light[this.count] = lightCoords;
        this.method_22914(nx, ny, nz);
    }

    public class_4588 method_22912(float x, float y, float z) {
        this.next();
        this.pos[this.count * 3] = x;
        this.pos[this.count * 3 + 1] = y;
        this.pos[this.count * 3 + 2] = z;
        return this;
    }

    public class_4588 method_1336(int r, int g, int b, int a) {
        this.color[this.count] = a << 24 | r << 16 | g << 8 | b;
        return this;
    }

    public class_4588 method_39415(int argb) {
        this.color[this.count] = argb;
        return this;
    }

    public class_4588 method_22913(float u, float v) {
        this.uv[this.count * 2] = u;
        this.uv[this.count * 2 + 1] = v;
        return this;
    }

    public class_4588 method_60796(int u, int v) {
        this.overlay[this.count] = v << 16 | u & 0xFFFF;
        return this;
    }

    public class_4588 method_22921(int u, int v) {
        this.light[this.count] = v << 16 | u & 0xFFFF;
        return this;
    }

    public class_4588 method_22914(float x, float y, float z) {
        this.normal[this.count * 3] = x;
        this.normal[this.count * 3 + 1] = y;
        this.normal[this.count * 3 + 2] = z;
        return this;
    }

    public class_4588 method_75298(float width) {
        return this;
    }
}

