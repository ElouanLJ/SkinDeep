/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.llamalad7.mixinextras.injector.wrapoperation.Operation
 *  com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation
 *  net.minecraft.class_10017
 *  net.minecraft.class_1297
 *  net.minecraft.class_1690
 *  net.minecraft.class_310
 *  net.minecraft.class_4604
 *  net.minecraft.class_761
 *  net.minecraft.class_898
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 */
package fr.skindeep.mixin.client.mc26;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import fr.skindeep.client.dev.BoatWatch;
import fr.skindeep.power.SwarmBoat;
import net.minecraft.class_10017;
import net.minecraft.class_1297;
import net.minecraft.class_1690;
import net.minecraft.class_310;
import net.minecraft.class_4604;
import net.minecraft.class_761;
import net.minecraft.class_898;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value={class_761.class})
public abstract class LevelRendererBoatMixin {
    @WrapOperation(method={"method_72917"}, at={@At(value="INVOKE", target="Lnet/minecraft/class_898;method_3950(Lnet/minecraft/class_1297;Lnet/minecraft/class_4604;DDD)Z")})
    private boolean skindeep$hideSwarmBoat(class_898 dispatcher, class_1297 entity, class_4604 frustum, double x, double y, double z, Operation<Boolean> original) {
        return !SwarmBoat.isSwarmBoat(entity) && (Boolean)original.call(new Object[]{dispatcher, entity, frustum, x, y, z}) != false;
    }

    @WrapOperation(method={"method_72917"}, at={@At(value="INVOKE", target="Lnet/minecraft/class_1297;method_5821(Lnet/minecraft/class_1297;)Z")})
    private boolean skindeep$hideOwnSwarmBoat(class_1297 entity, class_1297 passenger, Operation<Boolean> original) {
        return !SwarmBoat.isSwarmBoat(entity) && (Boolean)original.call(new Object[]{entity, passenger}) != false;
    }

    @WrapOperation(method={"method_72917"}, at={@At(value="INVOKE", target="Lnet/minecraft/class_761;method_72914(Lnet/minecraft/class_1297;F)Lnet/minecraft/class_10017;")})
    private class_10017 skindeep$countVanillaBoat(class_761 renderer, class_1297 entity, float partialTick, Operation<class_10017> original) {
        class_1690 boat;
        if (entity instanceof class_1690 && (boat = (class_1690)entity).method_5626((class_1297)class_310.method_1551().field_1724)) {
            BoatWatch.vanillaBoatDrawn();
        }
        return (class_10017)original.call(new Object[]{renderer, entity, Float.valueOf(partialTick)});
    }
}

