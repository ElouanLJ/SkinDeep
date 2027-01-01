/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_2338
 *  net.minecraft.class_2680
 *  net.minecraft.class_3610
 *  net.minecraft.class_853
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable
 */
package fr.skindeep.mixin.client.mc26;

import fr.skindeep.client.render.TerrainOverlay;
import net.minecraft.class_2338;
import net.minecraft.class_2680;
import net.minecraft.class_3610;
import net.minecraft.class_853;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value={class_853.class})
public abstract class RenderSectionRegionMixin {
    @Inject(method={"method_8320"}, at={@At(value="HEAD")}, cancellable=true)
    private void skindeep$overlayBlock(class_2338 pos, CallbackInfoReturnable<class_2680> cir) {
        class_2680 state = TerrainOverlay.stateAt(pos.method_10263(), pos.method_10264(), pos.method_10260());
        if (state != null) {
            cir.setReturnValue((Object)state);
        }
    }

    @Inject(method={"method_8316"}, at={@At(value="HEAD")}, cancellable=true)
    private void skindeep$overlayFluid(class_2338 pos, CallbackInfoReturnable<class_3610> cir) {
        class_2680 state = TerrainOverlay.stateAt(pos.method_10263(), pos.method_10264(), pos.method_10260());
        if (state != null) {
            cir.setReturnValue((Object)state.method_26227());
        }
    }
}

