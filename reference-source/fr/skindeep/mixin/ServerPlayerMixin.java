/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.llamalad7.mixinextras.injector.wrapoperation.Operation
 *  com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation
 *  net.minecraft.class_10182
 *  net.minecraft.class_1297
 *  net.minecraft.class_2709
 *  net.minecraft.class_3222
 *  net.minecraft.class_3244
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 */
package fr.skindeep.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import fr.skindeep.power.SwarmBoat;
import java.util.Set;
import net.minecraft.class_10182;
import net.minecraft.class_1297;
import net.minecraft.class_2709;
import net.minecraft.class_3222;
import net.minecraft.class_3244;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value={class_3222.class})
public abstract class ServerPlayerMixin {
    @WrapOperation(method={"method_5873(Lnet/minecraft/class_1297;ZZ)Z"}, at={@At(value="INVOKE", target="Lnet/minecraft/class_3244;method_14360(Lnet/minecraft/class_10182;Ljava/util/Set;)V")})
    private void skindeep$noTeleportIntoSwarmBoat(class_3244 connection, class_10182 move, Set<class_2709> relatives, Operation<Void> original, class_1297 vehicle, boolean force, boolean sendEvents) {
        if (!SwarmBoat.isSwarmBoat(vehicle)) {
            original.call(new Object[]{connection, move, relatives});
        }
    }
}

