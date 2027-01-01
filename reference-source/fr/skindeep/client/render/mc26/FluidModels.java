/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1920
 *  net.minecraft.class_2338
 *  net.minecraft.class_2680
 *  net.minecraft.class_310
 *  net.minecraft.class_3610
 *  net.minecraft.class_4588
 *  net.minecraft.class_638
 */
package fr.skindeep.client.render.mc26;

import fr.skindeep.client.render.mc26.PreviewLevel;
import java.util.Map;
import net.minecraft.class_1920;
import net.minecraft.class_2338;
import net.minecraft.class_2680;
import net.minecraft.class_310;
import net.minecraft.class_3610;
import net.minecraft.class_4588;
import net.minecraft.class_638;

public final class FluidModels {
    private FluidModels() {
    }

    public static void tesselate(class_638 level, Map<class_2338, class_2680> overlay, class_2338 pos, class_4588 out) {
        PreviewLevel preview = new PreviewLevel(level, overlay);
        class_2680 state = preview.method_8320(pos);
        class_3610 fluid = state.method_26227();
        class_310.method_1551().method_1541().method_3352(pos, (class_1920)preview, out, state, fluid);
    }
}

