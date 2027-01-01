/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_11659
 *  net.minecraft.class_1268
 *  net.minecraft.class_1799
 *  net.minecraft.class_4587
 *  net.minecraft.class_742
 *  net.minecraft.class_759
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package fr.skindeep.mixin.client.mc26;

import fr.skindeep.client.ClientEvents;
import net.minecraft.class_11659;
import net.minecraft.class_1268;
import net.minecraft.class_1799;
import net.minecraft.class_4587;
import net.minecraft.class_742;
import net.minecraft.class_759;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={class_759.class})
public abstract class FirstPersonHandsMixin {
    @Inject(method={"method_3228"}, at={@At(value="HEAD")}, cancellable=true)
    private void skindeep$hand(class_742 player, float partialTicks, float xRot, class_1268 hand, float attack, class_1799 itemStack, float inverseArmHeight, class_4587 poseStack, class_11659 collector, int light, CallbackInfo ci) {
        if (ClientEvents.onRenderHand(hand, poseStack, collector, light)) {
            ci.cancel();
        }
    }
}

