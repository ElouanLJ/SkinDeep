/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1657
 *  net.minecraft.class_3222
 *  net.minecraft.class_4050
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package fr.skindeep.mixin;

import fr.skindeep.power.MobActions;
import fr.skindeep.power.MobPowers;
import fr.skindeep.power.PowerHitbox;
import fr.skindeep.power.SwarmBoat;
import fr.skindeep.power.SwarmSmother;
import fr.skindeep.power.ToolArm;
import fr.skindeep.power.WallClimb;
import fr.skindeep.power.WaterWalk;
import fr.skindeep.server.PlayerAbilities;
import net.minecraft.class_1657;
import net.minecraft.class_3222;
import net.minecraft.class_4050;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={class_1657.class})
public abstract class PlayerMixin {
    @Inject(method={"method_5773"}, at={@At(value="HEAD")})
    private void skindeep$tickStart(CallbackInfo ci) {
        WaterWalk.onPlayerTickStart((class_1657)this);
        WallClimb.onPlayerTickStart((class_1657)this);
        MobPowers.onPlayerTickStart((class_1657)this);
    }

    @Inject(method={"method_5773"}, at={@At(value="TAIL")})
    private void skindeep$tickEnd(CallbackInfo ci) {
        PlayerMixin playerMixin = this;
        if (playerMixin instanceof class_3222) {
            class_3222 player = (class_3222)playerMixin;
            PlayerAbilities.tick(player);
            SwarmBoat.onPlayerTickEnd(player);
            MobPowers.onServerTick(player);
            MobActions.onServerTick(player);
            SwarmSmother.onServerTick(player);
            ToolArm.updateSword(player);
        }
    }

    @Inject(method={"method_7318"}, at={@At(value="HEAD")}, cancellable=true)
    private void skindeep$forcedPose(CallbackInfo ci) {
        class_1657 player = (class_1657)this;
        class_4050 forced = PowerHitbox.forcedPose(player);
        if (forced == null) {
            return;
        }
        player.method_18380(forced);
        ci.cancel();
    }
}

