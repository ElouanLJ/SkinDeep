/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1087
 *  net.minecraft.class_1920
 *  net.minecraft.class_1921
 *  net.minecraft.class_2246
 *  net.minecraft.class_2338
 *  net.minecraft.class_2350
 *  net.minecraft.class_2680
 *  net.minecraft.class_310
 *  net.minecraft.class_4587
 *  net.minecraft.class_4588
 *  net.minecraft.class_4608
 *  net.minecraft.class_4696
 *  net.minecraft.class_5819
 *  net.minecraft.class_638
 *  net.minecraft.class_776
 */
package fr.skindeep.client.render.mc26;

import fr.skindeep.client.render.mc26.PreviewLevel;
import java.util.HashMap;
import java.util.function.Function;
import net.minecraft.class_1087;
import net.minecraft.class_1920;
import net.minecraft.class_1921;
import net.minecraft.class_2246;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_2680;
import net.minecraft.class_310;
import net.minecraft.class_4587;
import net.minecraft.class_4588;
import net.minecraft.class_4608;
import net.minecraft.class_4696;
import net.minecraft.class_5819;
import net.minecraft.class_638;
import net.minecraft.class_776;

public final class BlockModels {
    private BlockModels() {
    }

    public static class_1921 tesselate(class_1920 level, class_2680 state, class_2338 pos, class_4587 pose, Function<class_1921, class_4588> consumerFor) {
        class_310 mc = class_310.method_1551();
        class_776 dispatcher = mc.method_1541();
        class_1087 blockModel = dispatcher.method_3349(state);
        class_1921 moving = class_4696.method_29359((class_2680)state);
        dispatcher.method_3350().method_3374(level, blockModel.method_68512(class_5819.method_43049((long)state.method_26190(pos))), state, pos, pose, consumerFor.apply(moving), true, class_4608.field_21444);
        return moving;
    }

    public static class_1921 tesselateAlone(class_638 level, class_2680 state, class_2338 pos, class_4587 pose, Function<class_1921, class_4588> consumerFor) {
        HashMap<class_2338, class_2680> overlay = new HashMap<class_2338, class_2680>();
        overlay.put(pos, state);
        for (class_2350 direction : class_2350.values()) {
            overlay.put(pos.method_10093(direction), class_2246.field_10124.method_9564());
        }
        return BlockModels.tesselate(new PreviewLevel(level, overlay), state, pos, pose, consumerFor);
    }
}

