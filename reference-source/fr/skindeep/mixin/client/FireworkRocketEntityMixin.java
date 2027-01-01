/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.llamalad7.mixinextras.injector.wrapoperation.Operation
 *  com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation
 *  net.minecraft.class_1309
 *  net.minecraft.class_1671
 *  net.minecraft.class_1799
 *  net.minecraft.class_1937
 *  net.minecraft.class_2394
 *  net.minecraft.class_9284
 *  net.minecraft.class_9334
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.Shadow
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package fr.skindeep.mixin.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import fr.skindeep.client.ClientEvents;
import net.minecraft.class_1309;
import net.minecraft.class_1671;
import net.minecraft.class_1799;
import net.minecraft.class_1937;
import net.minecraft.class_2394;
import net.minecraft.class_9284;
import net.minecraft.class_9334;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={class_1671.class})
public abstract class FireworkRocketEntityMixin {
    @Shadow
    private class_1309 field_7616;

    @WrapOperation(method={"method_5773"}, at={@At(value="INVOKE", target="Lnet/minecraft/class_1937;method_8406(Lnet/minecraft/class_2394;DDDDDD)V")})
    private void skindeep$trail(class_1937 level, class_2394 particle, double x, double y, double z, double dx, double dy, double dz, Operation<Void> original) {
        if (!ClientEvents.hidesRocketParticles(this.field_7616)) {
            original.call(new Object[]{level, particle, x, y, z, dx, dy, dz});
        }
    }

    @Inject(method={"method_5711"}, at={@At(value="HEAD")}, cancellable=true)
    private void skindeep$end(byte id, CallbackInfo ci) {
        if (id == 17 && !this.hasStars() && ClientEvents.hidesRocketParticles(this.field_7616)) {
            ci.cancel();
        }
    }

    private boolean hasStars() {
        class_1799 item = ((class_1671)this).method_7495();
        class_9284 fireworks = (class_9284)item.method_58694(class_9334.field_49616);
        return fireworks != null && !fireworks.comp_2392().isEmpty();
    }
}

