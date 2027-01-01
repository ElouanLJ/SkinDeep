/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_243
 */
package fr.skindeep.client.form;

import net.minecraft.class_243;

public record CameraGlide(class_243 way, float share) {
    public class_243 start(class_243 eyes) {
        return eyes.method_1020(this.way.method_1021((double)this.share));
    }

    public class_243 end(class_243 eyes) {
        return eyes.method_1019(this.way.method_1021((double)(1.0f - this.share)));
    }
}

