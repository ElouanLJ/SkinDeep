/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_2350
 *  net.minecraft.class_243
 *  net.minecraft.class_2540
 */
package fr.skindeep.network;

import net.minecraft.class_2350;
import net.minecraft.class_243;
import net.minecraft.class_2540;

public record Passage(double x, double y, double z, class_2350 dir, float depth) {
    public void write(class_2540 buf) {
        buf.method_52940(this.x);
        buf.method_52940(this.y);
        buf.method_52940(this.z);
        buf.method_52997(this.dir.method_10146());
        buf.method_52941(this.depth);
    }

    public static Passage read(class_2540 buf) {
        return new Passage(buf.readDouble(), buf.readDouble(), buf.readDouble(), class_2350.method_10143((int)buf.readByte()), buf.readFloat());
    }

    public class_243 pos() {
        return new class_243(this.x, this.y, this.z);
    }
}

