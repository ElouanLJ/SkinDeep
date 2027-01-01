/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1282
 *  net.minecraft.class_1297
 *  net.minecraft.class_1309
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.ModifyArg
 *  org.spongepowered.asm.mixin.injection.ModifyVariable
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable
 */
package fr.skindeep.mixin;

import fr.skindeep.power.FallCushion;
import fr.skindeep.power.MobActions;
import fr.skindeep.power.MobCamouflage;
import fr.skindeep.power.MobPowers;
import fr.skindeep.power.SwarmBoat;
import fr.skindeep.power.SwarmSmother;
import fr.skindeep.power.WaterWalk;
import net.minecraft.class_1282;
import net.minecraft.class_1297;
import net.minecraft.class_1309;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value={class_1309.class})
public abstract class LivingEntityMixin {
    @Inject(method={"method_6038(Lnet/minecraft/class_1297;)V"}, at={@At(value="HEAD")}, cancellable=true)
    private void skindeep$stayInPlace(class_1297 vehicle, CallbackInfo ci) {
        if (SwarmBoat.isSwarmBoat(vehicle)) {
            ci.cancel();
        }
    }

    @Inject(method={"method_6101"}, at={@At(value="HEAD")}, cancellable=true)
    private void skindeep$mobClimbs(CallbackInfoReturnable<Boolean> cir) {
        if (MobPowers.climbsWall(this)) {
            cir.setReturnValue((Object)true);
        }
    }

    @Inject(method={"method_6094"}, at={@At(value="HEAD")}, cancellable=true)
    private void skindeep$mobBreathes(CallbackInfoReturnable<Boolean> cir) {
        if (MobPowers.breathesUnderwater(this)) {
            cir.setReturnValue((Object)true);
        }
    }

    @Inject(method={"method_18395(Lnet/minecraft/class_1309;)Z"}, at={@At(value="HEAD")}, cancellable=true)
    private void skindeep$camouflage(class_1309 target, CallbackInfoReturnable<Boolean> cir) {
        if (MobCamouflage.hidesFrom((class_1309)this, target) || SwarmSmother.disarmed((class_1309)this)) {
            cir.setReturnValue((Object)false);
        }
    }

    @Inject(method={"method_6070"}, at={@At(value="HEAD")}, cancellable=true)
    private void skindeep$noPushWhileSmothering(CallbackInfo ci) {
        if (SwarmSmother.noPush(this)) {
            ci.cancel();
        }
    }

    @Inject(method={"method_5810"}, at={@At(value="HEAD")}, cancellable=true)
    private void skindeep$notPushedWhileSmothering(CallbackInfoReturnable<Boolean> cir) {
        if (SwarmSmother.noPush(this)) {
            cir.setReturnValue((Object)false);
        }
    }

    @Inject(method={"method_6015"}, at={@At(value="HEAD")})
    private void skindeep$provoked(class_1309 attacker, CallbackInfo ci) {
        MobCamouflage.onHurtBy((class_1309)this, attacker);
    }

    @ModifyArg(method={"method_76087"}, at=@At(value="INVOKE", target="Lnet/minecraft/class_1309;method_5724(FLnet/minecraft/class_243;)V"), index=0)
    private float skindeep$swimSpeed(float speed) {
        return MobPowers.swimSpeed(this, speed);
    }

    @ModifyVariable(method={"method_5747"}, at=@At(value="HEAD"), ordinal=0, argsOnly=true)
    private float skindeep$fallMultiplier(float multiplier) {
        return MobPowers.fallMultiplier(this, WaterWalk.fallMultiplier(this, FallCushion.fallMultiplier(this, multiplier)));
    }

    @Inject(method={"method_6036"}, at={@At(value="RETURN")}, cancellable=true)
    private void skindeep$capFall(class_1282 source, float damage, CallbackInfoReturnable<Float> cir) {
        float capped = FallCushion.capDamage(this, source, MobActions.guardDamage(this, cir.getReturnValueF()));
        if (capped != cir.getReturnValueF()) {
            cir.setReturnValue((Object)Float.valueOf(capped));
        }
    }
}

