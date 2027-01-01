/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_10185
 *  net.minecraft.class_241
 *  net.minecraft.class_744
 *  net.minecraft.class_746
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.Shadow
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.At$Shift
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package fr.skindeep.mixin.client.mc26;

import fr.skindeep.client.ClientEvents;
import fr.skindeep.mixin.client.mc26.ClientInputAccess;
import net.minecraft.class_10185;
import net.minecraft.class_241;
import net.minecraft.class_744;
import net.minecraft.class_746;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={class_746.class})
public abstract class LocalPlayerMixin {
    @Shadow
    public class_744 field_3913;

    @Inject(method={"method_6007"}, at={@At(value="INVOKE", target="Lnet/minecraft/class_744;method_3129()V", shift=At.Shift.AFTER)})
    private void skindeep$freezeInput(CallbackInfo ci) {
        if (!ClientEvents.onMovementInput()) {
            return;
        }
        this.field_3913.field_54155 = class_10185.field_54098;
        ((ClientInputAccess)this.field_3913).skindeep$setMoveVector(class_241.field_1340);
    }
}

