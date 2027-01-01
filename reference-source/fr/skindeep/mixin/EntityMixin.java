/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.llamalad7.mixinextras.injector.wrapoperation.Operation
 *  com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation
 *  net.minecraft.class_1297
 *  net.minecraft.class_1657
 *  net.minecraft.class_4048
 *  net.minecraft.class_4050
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable
 */
package fr.skindeep.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import fr.skindeep.power.Hitbox;
import fr.skindeep.power.MobPowers;
import fr.skindeep.power.PowerHitbox;
import fr.skindeep.power.SwarmBoat;
import net.minecraft.class_1297;
import net.minecraft.class_1657;
import net.minecraft.class_4048;
import net.minecraft.class_4050;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value={class_1297.class})
public abstract class EntityMixin {
    @WrapOperation(method={"method_18382"}, at={@At(value="INVOKE", target="Lnet/minecraft/class_1297;method_18377(Lnet/minecraft/class_4050;)Lnet/minecraft/class_4048;")})
    private class_4048 skindeep$powerSize(class_1297 self, class_4050 pose, Operation<class_4048> original) {
        Hitbox hitbox;
        if (self instanceof class_1657) {
            class_1657 player = (class_1657)self;
            hitbox = PowerHitbox.forcedSize(player);
        } else {
            hitbox = null;
        }
        Hitbox forced = hitbox;
        return forced != null ? forced.dimensions() : (class_4048)original.call(new Object[]{self, pose});
    }

    @Inject(method={"method_5873(Lnet/minecraft/class_1297;ZZ)Z"}, at={@At(value="HEAD")}, cancellable=true)
    private void skindeep$swarmBoatOwnerOnly(class_1297 vehicle, boolean force, boolean sendEvents, CallbackInfoReturnable<Boolean> cir) {
        if (!SwarmBoat.mayMount((class_1297)this, vehicle)) {
            cir.setReturnValue((Object)false);
        }
    }

    @Inject(method={"method_5753"}, at={@At(value="HEAD")}, cancellable=true)
    private void skindeep$mobFireImmune(CallbackInfoReturnable<Boolean> cir) {
        if (MobPowers.fireImmune(this)) {
            cir.setReturnValue((Object)true);
        }
    }

    @Inject(method={"method_5748"}, at={@At(value="RETURN")}, cancellable=true)
    private void skindeep$mobAir(CallbackInfoReturnable<Integer> cir) {
        int air = MobPowers.maxAir(this, cir.getReturnValueI());
        if (air != cir.getReturnValueI()) {
            cir.setReturnValue((Object)air);
        }
    }
}

