/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.llamalad7.mixinextras.injector.ModifyExpressionValue
 *  com.llamalad7.mixinextras.sugar.Local
 *  net.minecraft.class_2680
 *  net.minecraft.class_4076
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.Pseudo
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable
 */
package fr.skindeep.mixin.client;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import fr.skindeep.client.render.TerrainOverlay;
import net.minecraft.class_2680;
import net.minecraft.class_4076;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets={"net/caffeinemc/mods/sodium/client/world/LevelSlice", "me/jellysquid/mods/sodium/client/world/WorldSlice", "org/embeddedt/embeddium/impl/world/WorldSlice"})
public abstract class SodiumLevelSliceMixin {
    @Inject(method={"getBlockState(III)Lnet/minecraft/class_2680;"}, at={@At(value="HEAD")}, cancellable=true, require=0)
    private void skindeep$overlayBlock(int x, int y, int z, CallbackInfoReturnable<class_2680> cir) {
        class_2680 state = TerrainOverlay.stateAt(x, y, z);
        if (state != null) {
            cir.setReturnValue((Object)state);
        }
    }

    @Inject(method={"prepare"}, at={@At(value="HEAD")}, require=0)
    private static void skindeep$watchSection(CallbackInfoReturnable<Object> cir, @Local(argsOnly=true) class_4076 section) {
        TerrainOverlay.onRegion(section.method_18674(), section.method_18683(), section.method_18687());
    }

    @ModifyExpressionValue(method={"prepare"}, require=0, at={@At(value="INVOKE", target="Lnet/minecraft/class_2826;method_38292()Z")})
    private static boolean skindeep$buildOverlaid(boolean onlyAir, @Local(argsOnly=true) class_4076 section) {
        return onlyAir && !TerrainOverlay.coversSection(section.method_18674(), section.method_18683(), section.method_18687());
    }
}

