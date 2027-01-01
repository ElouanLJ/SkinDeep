/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1661
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable
 */
package fr.skindeep.mixin;

import fr.skindeep.power.ToolArm;
import net.minecraft.class_1661;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value={class_1661.class})
public abstract class InventoryMixin {
    @Inject(method={"method_7376"}, at={@At(value="RETURN")}, cancellable=true)
    private void skindeep$keepHandEmpty(CallbackInfoReturnable<Integer> cir) {
        int slot = ToolArm.freeSlot((class_1661)this, cir.getReturnValueI());
        if (slot != cir.getReturnValueI()) {
            cir.setReturnValue((Object)slot);
        }
    }
}

