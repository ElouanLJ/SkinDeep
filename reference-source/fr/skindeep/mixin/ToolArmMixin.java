/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.llamalad7.mixinextras.injector.ModifyExpressionValue
 *  com.llamalad7.mixinextras.injector.wrapoperation.Operation
 *  com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation
 *  net.minecraft.class_1657
 *  net.minecraft.class_1799
 *  net.minecraft.class_2680
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 */
package fr.skindeep.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import fr.skindeep.power.ToolArm;
import net.minecraft.class_1657;
import net.minecraft.class_1799;
import net.minecraft.class_2680;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value={class_1657.class})
public abstract class ToolArmMixin {
    @WrapOperation(method={"method_7351(Lnet/minecraft/class_2680;)F"}, at={@At(value="INVOKE", target="Lnet/minecraft/class_1799;method_7924(Lnet/minecraft/class_2680;)F")})
    private float skindeep$armSpeed(class_1799 held, class_2680 state, Operation<Float> original) {
        return ToolArm.destroySpeed((class_1657)this, state, ((Float)original.call(new Object[]{held, state})).floatValue());
    }

    @WrapOperation(method={"method_7305(Lnet/minecraft/class_2680;)Z"}, at={@At(value="INVOKE", target="Lnet/minecraft/class_1799;method_7951(Lnet/minecraft/class_2680;)Z")})
    private boolean skindeep$armDrops(class_1799 held, class_2680 state, Operation<Boolean> original) {
        return ToolArm.dropsBlock((class_1657)this, state, (Boolean)original.call(new Object[]{held, state}));
    }

    @ModifyExpressionValue(method={"method_75201"}, at={@At(value="INVOKE", target="Lnet/minecraft/class_1657;method_5998(Lnet/minecraft/class_1268;)Lnet/minecraft/class_1799;")})
    private class_1799 skindeep$armSweeps(class_1799 held) {
        return ToolArm.sweepingItem((class_1657)this, held);
    }
}

