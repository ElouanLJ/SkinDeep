/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_3532
 */
package fr.skindeep.client.swarm;

import net.minecraft.class_3532;

final class FlowField {
    private FlowField() {
    }

    static float x(float y, float z, float t) {
        return class_3532.method_15374((double)(y * 3.1f + t * 1.3f)) + class_3532.method_15362((double)(z * 4.3f - t * 0.9f)) * 0.6f;
    }

    static float y(float z, float x, float t) {
        return class_3532.method_15374((double)(z * 2.9f + t * 1.1f)) * 0.7f + class_3532.method_15362((double)(x * 3.7f + t * 0.7f)) * 0.5f;
    }

    static float z(float x, float y, float t) {
        return class_3532.method_15374((double)(x * 3.3f - t * 1.2f)) + class_3532.method_15362((double)(y * 4.1f + t * 1.4f)) * 0.6f;
    }
}

