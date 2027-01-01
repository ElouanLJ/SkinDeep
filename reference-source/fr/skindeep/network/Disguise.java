/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_2246
 *  net.minecraft.class_2248
 *  net.minecraft.class_2338
 *  net.minecraft.class_2404
 *  net.minecraft.class_2540
 *  net.minecraft.class_2680
 */
package fr.skindeep.network;

import net.minecraft.class_2246;
import net.minecraft.class_2248;
import net.minecraft.class_2338;
import net.minecraft.class_2404;
import net.minecraft.class_2540;
import net.minecraft.class_2680;

public record Disguise(class_2338 pos, class_2680 state) {
    public boolean isFluid() {
        return this.state.method_26204() instanceof class_2404 && this.state.method_26227().method_15771();
    }

    public void write(class_2540 buf) {
        buf.method_10807(this.pos);
        buf.method_10804(class_2248.field_10651.method_10206((Object)this.state));
    }

    public static Disguise read(class_2540 buf) {
        class_2338 pos = buf.method_10811();
        class_2680 state = (class_2680)class_2248.field_10651.method_10200(buf.method_10816());
        return new Disguise(pos, state != null ? state : class_2246.field_10340.method_9564());
    }
}

