/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_310
 *  net.minecraft.class_636
 *  net.minecraft.class_746
 *  org.jetbrains.annotations.Nullable
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.Shadow
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable
 */
package fr.skindeep.mixin.client;

import fr.skindeep.client.ClientEvents;
import net.minecraft.class_310;
import net.minecraft.class_636;
import net.minecraft.class_746;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value={class_310.class})
public abstract class MinecraftMixin {
    @Shadow
    private int field_1752;
    @Shadow
    @Nullable
    public class_636 field_1761;
    @Shadow
    @Nullable
    public class_746 field_1724;

    @Inject(method={"method_1583"}, at={@At(value="HEAD")}, cancellable=true)
    private void skindeep$useKey(CallbackInfo ci) {
        if (this.field_1761 == null || this.field_1724 == null || this.field_1761.method_2923() || this.field_1724.method_3144()) {
            return;
        }
        if (!ClientEvents.onUseKey()) {
            return;
        }
        this.field_1752 = 4;
        ci.cancel();
    }

    @Inject(method={"method_1536"}, at={@At(value="HEAD")}, cancellable=true)
    private void skindeep$attackKey(CallbackInfoReturnable<Boolean> cir) {
        if (this.field_1724 == null || this.field_1724.method_3144()) {
            return;
        }
        if (ClientEvents.onAttackKey()) {
            cir.setReturnValue((Object)false);
        }
    }
}

