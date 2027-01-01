/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_238
 *  net.minecraft.class_243
 *  net.minecraft.class_4048
 */
package fr.skindeep.power;

import net.minecraft.class_238;
import net.minecraft.class_243;
import net.minecraft.class_4048;

public record Hitbox(float width, float height, float eyeHeight) {
    public class_4048 dimensions() {
        return class_4048.method_18384((float)this.width, (float)this.height).method_55685(this.eyeHeight);
    }

    public class_238 box(class_243 feet) {
        return this.dimensions().method_30757(feet);
    }

    public static float width(class_4048 dimensions) {
        return dimensions.comp_2185();
    }

    public static float height(class_4048 dimensions) {
        return dimensions.comp_2186();
    }
}

