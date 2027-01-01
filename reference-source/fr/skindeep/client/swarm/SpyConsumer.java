/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_4588
 */
package fr.skindeep.client.swarm;

import net.minecraft.class_4588;

public abstract class SpyConsumer
implements class_4588 {
    protected abstract void onVertex(float var1, float var2, float var3);

    protected void onColor(int red, int green, int blue, int alpha) {
    }

    protected void onUv(float u, float v) {
    }

    protected void onLight(int block, int sky) {
    }

    protected void onNormal(float x, float y, float z) {
    }

    public final class_4588 method_22912(float x, float y, float z) {
        this.onVertex(x, y, z);
        return this;
    }

    public final class_4588 method_1336(int red, int green, int blue, int alpha) {
        this.onColor(red, green, blue, alpha);
        return this;
    }

    public final class_4588 method_22913(float u, float v) {
        this.onUv(u, v);
        return this;
    }

    public final class_4588 method_60796(int u, int v) {
        return this;
    }

    public final class_4588 method_22921(int u, int v) {
        this.onLight(u, v);
        return this;
    }

    public final class_4588 method_22914(float x, float y, float z) {
        this.onNormal(x, y, z);
        return this;
    }

    public final class_4588 method_39415(int argb) {
        this.onColor(argb >> 16 & 0xFF, argb >> 8 & 0xFF, argb & 0xFF, argb >>> 24);
        return this;
    }

    public final class_4588 method_75298(float width) {
        return this;
    }
}

