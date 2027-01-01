/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1920
 *  net.minecraft.class_2338
 *  net.minecraft.class_2350
 *  net.minecraft.class_2586
 *  net.minecraft.class_2680
 *  net.minecraft.class_3568
 *  net.minecraft.class_3610
 *  net.minecraft.class_638
 *  net.minecraft.class_6539
 *  org.jetbrains.annotations.Nullable
 */
package fr.skindeep.client.render.mc26;

import java.util.Map;
import net.minecraft.class_1920;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_2586;
import net.minecraft.class_2680;
import net.minecraft.class_3568;
import net.minecraft.class_3610;
import net.minecraft.class_638;
import net.minecraft.class_6539;
import org.jetbrains.annotations.Nullable;

public record PreviewLevel(class_638 level, Map<class_2338, class_2680> overlay) implements class_1920
{
    public class_2680 method_8320(class_2338 pos) {
        class_2680 state = this.overlay.get(pos);
        return state != null ? state : this.level.method_8320(pos);
    }

    public class_3610 method_8316(class_2338 pos) {
        return this.method_8320(pos).method_26227();
    }

    @Nullable
    public class_2586 method_8321(class_2338 pos) {
        return this.overlay.containsKey(pos) ? null : this.level.method_8321(pos);
    }

    public float method_24852(class_2350 direction, boolean shade) {
        return this.level.method_24852(direction, shade);
    }

    public class_3568 method_22336() {
        return this.level.method_22336();
    }

    public int method_23752(class_2338 pos, class_6539 resolver) {
        return this.level.method_23752(pos, resolver);
    }

    public int method_31605() {
        return this.level.method_31605();
    }

    public int method_31607() {
        return this.level.method_31607();
    }
}

