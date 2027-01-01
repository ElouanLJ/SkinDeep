/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1007
 *  net.minecraft.class_11659
 *  net.minecraft.class_1306
 *  net.minecraft.class_2960
 *  net.minecraft.class_310
 *  net.minecraft.class_4587
 *  net.minecraft.class_742
 *  net.minecraft.class_746
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package fr.skindeep.mixin.client.mc26;

import fr.skindeep.client.ClientEvents;
import net.minecraft.class_1007;
import net.minecraft.class_11659;
import net.minecraft.class_1306;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_4587;
import net.minecraft.class_742;
import net.minecraft.class_746;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={class_1007.class})
public abstract class AvatarRendererMixin {
    @Inject(method={"method_4220"}, at={@At(value="HEAD")}, cancellable=true)
    private void skindeep$rightArm(class_4587 poseStack, class_11659 collector, int light, class_2960 skin, boolean sleeve, CallbackInfo ci) {
        class_746 player = class_310.method_1551().field_1724;
        if (player != null && ClientEvents.onRenderArm((class_742)player, class_1306.field_6183, poseStack, collector, light)) {
            ci.cancel();
        }
    }

    @Inject(method={"method_4221"}, at={@At(value="HEAD")}, cancellable=true)
    private void skindeep$leftArm(class_4587 poseStack, class_11659 collector, int light, class_2960 skin, boolean sleeve, CallbackInfo ci) {
        class_746 player = class_310.method_1551().field_1724;
        if (player != null && ClientEvents.onRenderArm((class_742)player, class_1306.field_6182, poseStack, collector, light)) {
            ci.cancel();
        }
    }
}

