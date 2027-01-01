/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.llamalad7.mixinextras.injector.wrapoperation.Operation
 *  com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation
 *  net.minecraft.class_1661
 *  net.minecraft.class_312
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 */
package fr.skindeep.mixin.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import fr.skindeep.client.ClientEvents;
import net.minecraft.class_1661;
import net.minecraft.class_312;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value={class_312.class})
public abstract class MouseHandlerMixin {
    @WrapOperation(method={"method_1598"}, at={@At(value="INVOKE", target="Lnet/minecraft/class_1661;method_61496(I)V")})
    private void skindeep$scroll(class_1661 inventory, int slot, Operation<Void> original) {
        int size = class_1661.method_7368();
        int moved = Math.floorMod(slot - inventory.method_67532() + size / 2, size) - size / 2;
        if (!ClientEvents.onWheel(-moved)) {
            original.call(new Object[]{inventory, slot});
        }
    }
}

