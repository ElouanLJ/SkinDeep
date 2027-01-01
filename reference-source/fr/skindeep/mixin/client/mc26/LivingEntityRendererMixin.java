/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.llamalad7.mixinextras.injector.wrapoperation.Operation
 *  com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation
 *  net.minecraft.class_10017
 *  net.minecraft.class_10042
 *  net.minecraft.class_10055
 *  net.minecraft.class_1058
 *  net.minecraft.class_11659
 *  net.minecraft.class_12075
 *  net.minecraft.class_1921
 *  net.minecraft.class_3879
 *  net.minecraft.class_3887
 *  net.minecraft.class_4587
 *  net.minecraft.class_922
 *  net.minecraft.class_989
 *  org.jetbrains.annotations.Nullable
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package fr.skindeep.mixin.client.mc26;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import fr.skindeep.client.ClientEvents;
import net.minecraft.class_10017;
import net.minecraft.class_10042;
import net.minecraft.class_10055;
import net.minecraft.class_1058;
import net.minecraft.class_11659;
import net.minecraft.class_12075;
import net.minecraft.class_1921;
import net.minecraft.class_3879;
import net.minecraft.class_3887;
import net.minecraft.class_4587;
import net.minecraft.class_922;
import net.minecraft.class_989;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={class_922.class})
public abstract class LivingEntityRendererMixin {
    private static final String SUBMIT = "submit(Lnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/CameraRenderState;)V";

    @Inject(method={"method_4054(Lnet/minecraft/class_10042;Lnet/minecraft/class_4587;Lnet/minecraft/class_11659;Lnet/minecraft/class_12075;)V"}, at={@At(value="HEAD")}, cancellable=true)
    private void skindeep$swarmInstead(class_10042 state, class_4587 poseStack, class_11659 collector, class_12075 camera, CallbackInfo ci) {
        if (state instanceof class_10055) {
            class_10055 avatar = (class_10055)state;
            if (ClientEvents.onSubmitPlayer(avatar.field_53528, poseStack, collector, state.field_61820)) {
                ClientEvents.onPlayerDrawn();
                ci.cancel();
            }
        }
    }

    @Inject(method={"method_4054(Lnet/minecraft/class_10042;Lnet/minecraft/class_4587;Lnet/minecraft/class_11659;Lnet/minecraft/class_12075;)V"}, at={@At(value="RETURN")})
    private void skindeep$drawn(class_10042 state, class_4587 poseStack, class_11659 collector, class_12075 camera, CallbackInfo ci) {
        ClientEvents.onPlayerDrawn();
    }

    @WrapOperation(method={"method_4054(Lnet/minecraft/class_10042;Lnet/minecraft/class_4587;Lnet/minecraft/class_11659;Lnet/minecraft/class_12075;)V"}, at={@At(value="INVOKE", target="Lnet/minecraft/class_11659;method_73490(Lnet/minecraft/class_3879;Ljava/lang/Object;Lnet/minecraft/class_4587;Lnet/minecraft/class_1921;IIILnet/minecraft/class_1058;ILnet/minecraft/class_11683$class_11792;)V")})
    private void skindeep$noBody(class_11659 collector, class_3879<?> model, Object state, class_4587 poseStack, class_1921 renderType, int light, int overlay, int tint, @Nullable class_1058 sprite, int outline, // Could not load outer class - annotation placement on inner may be incorrect
     @Nullable class_11683.class_11792 crumbling, Operation<Void> original) {
        if (!ClientEvents.drawsHeldItemsOnly()) {
            original.call(new Object[]{collector, model, state, poseStack, renderType, light, overlay, tint, sprite, outline, crumbling});
        }
    }

    @WrapOperation(method={"method_4054(Lnet/minecraft/class_10042;Lnet/minecraft/class_4587;Lnet/minecraft/class_11659;Lnet/minecraft/class_12075;)V"}, at={@At(value="INVOKE", target="Lnet/minecraft/class_3887;method_4199(Lnet/minecraft/class_4587;Lnet/minecraft/class_11659;ILnet/minecraft/class_10017;FF)V")})
    private void skindeep$heldItemsOnly(class_3887<?, ?> layer, class_4587 poseStack, class_11659 collector, int light, class_10017 state, float yRot, float xRot, Operation<Void> original) {
        if (!ClientEvents.drawsHeldItemsOnly() || layer instanceof class_989) {
            original.call(new Object[]{layer, poseStack, collector, light, state, Float.valueOf(yRot), Float.valueOf(xRot)});
        }
    }
}

