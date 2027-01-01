/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1297
 *  net.minecraft.class_1676
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable
 */
package fr.skindeep.mixin;

import fr.skindeep.power.ProjectilePass;
import net.minecraft.class_1297;
import net.minecraft.class_1676;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value={class_1676.class})
public abstract class ProjectileMixin {
    @Inject(method={"method_26958"}, at={@At(value="HEAD")}, cancellable=true)
    private void skindeep$throughTheSwarm(class_1297 target, CallbackInfoReturnable<Boolean> cir) {
        if (ProjectilePass.passesThrough(target)) {
            cir.setReturnValue((Object)false);
        }
    }
}

