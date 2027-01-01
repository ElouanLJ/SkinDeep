/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_10017
 *  net.minecraft.class_1007
 *  net.minecraft.class_11659
 *  net.minecraft.class_12075
 *  net.minecraft.class_1297
 *  net.minecraft.class_1306
 *  net.minecraft.class_1664
 *  net.minecraft.class_243
 *  net.minecraft.class_2960
 *  net.minecraft.class_310
 *  net.minecraft.class_4587
 *  net.minecraft.class_742
 *  net.minecraft.class_897
 *  net.minecraft.class_898
 */
package fr.skindeep.client.swarm.mc26;

import fr.skindeep.client.render.DrawTarget;
import fr.skindeep.client.swarm.mc26.SpyCollector;
import net.minecraft.class_10017;
import net.minecraft.class_1007;
import net.minecraft.class_11659;
import net.minecraft.class_12075;
import net.minecraft.class_1297;
import net.minecraft.class_1306;
import net.minecraft.class_1664;
import net.minecraft.class_243;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_4587;
import net.minecraft.class_742;
import net.minecraft.class_897;
import net.minecraft.class_898;

public final class ModelDraw {
    private static final int FULL_BRIGHT = 0xF000F0;
    private static final class_12075 CAMERA = new class_12075();

    private ModelDraw() {
    }

    public static void entity(class_1297 entity, float partialTick, DrawTarget out) {
        class_898 dispatcher = class_310.method_1551().method_1561();
        class_10017 state = dispatcher.method_72977(entity, partialTick);
        state.field_61820 = 0xF000F0;
        ModelDraw.submit(dispatcher.method_68832(state), state, out);
    }

    private static <S extends class_10017> void submit(class_897<?, ? super S> renderer, S state, DrawTarget out) {
        class_4587 pose = new class_4587();
        class_243 offset = renderer.method_23169(state);
        pose.method_22904(offset.field_1352, offset.field_1351, offset.field_1350);
        renderer.method_3936(state, pose, (class_11659)new SpyCollector(out), CAMERA);
    }

    public static void inWorld(class_1297 entity, float partialTick, class_4587 pose, class_11659 collector, int light) {
        class_898 dispatcher = class_310.method_1551().method_1561();
        class_10017 state = dispatcher.method_72977(entity, partialTick);
        state.field_61820 = light;
        ModelDraw.submitAt(dispatcher.method_68832(state), state, pose, collector);
    }

    private static <S extends class_10017> void submitAt(class_897<?, ? super S> renderer, S state, class_4587 pose, class_11659 collector) {
        class_243 offset = renderer.method_23169(state);
        pose.method_22903();
        pose.method_22904(offset.field_1352, offset.field_1351, offset.field_1350);
        renderer.method_3936(state, pose, collector, CAMERA);
        pose.method_22909();
    }

    public static float shadowRadius(class_1297 entity) {
        return class_310.method_1551().method_1561().method_72977((class_1297)entity, (float)1.0f).field_61822;
    }

    public static boolean arm(class_742 player, class_1306 arm, DrawTarget out) {
        class_897 class_8972 = class_310.method_1551().method_1561().method_3953((class_1297)player);
        if (!(class_8972 instanceof class_1007)) {
            return false;
        }
        class_1007 renderer = (class_1007)class_8972;
        class_4587 pose = new class_4587();
        SpyCollector spy = new SpyCollector(out);
        class_2960 skin = player.method_52814().comp_1626().comp_3627();
        if (arm == class_1306.field_6183) {
            renderer.method_4220(pose, (class_11659)spy, 0xF000F0, skin, player.method_74091(class_1664.field_7570));
        } else {
            renderer.method_4221(pose, (class_11659)spy, 0xF000F0, skin, player.method_74091(class_1664.field_7568));
        }
        return true;
    }
}

