/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_10017
 *  net.minecraft.class_10055
 *  net.minecraft.class_897
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable
 */
package fr.skindeep.mixin.client.mc26;

import fr.skindeep.client.ClientEvents;
import net.minecraft.class_10017;
import net.minecraft.class_10055;
import net.minecraft.class_897;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value={class_897.class})
public abstract class EntityRendererMixin {
    @Inject(method={"method_55831(Lnet/minecraft/class_10017;)F"}, at={@At(value="RETURN")}, cancellable=true)
    private void skindeep$mobShadow(class_10017 state, CallbackInfoReturnable<Float> cir) {
        if (state instanceof class_10055) {
            class_10055 avatar = (class_10055)state;
            cir.setReturnValue((Object)Float.valueOf(ClientEvents.playerShadowRadius(avatar.field_53528, ((Float)cir.getReturnValue()).floatValue())));
        }
    }

    @Inject(method={"method_3926(Lnet/minecraft/class_10017;Lnet/minecraft/class_4587;Lnet/minecraft/class_11659;Lnet/minecraft/class_12075;)V"}, at={@At(value="HEAD")}, cancellable=true)
    private void skindeep$noName(CallbackInfo ci) {
        if (ClientEvents.drawsHeldItemsOnly()) {
            ci.cancel();
        }
    }
}

