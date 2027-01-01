/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_11658
 *  net.minecraft.class_11659
 *  net.minecraft.class_4587
 *  net.minecraft.class_761
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package fr.skindeep.mixin.client.mc26;

import fr.skindeep.client.ClientEvents;
import net.minecraft.class_11658;
import net.minecraft.class_11659;
import net.minecraft.class_4587;
import net.minecraft.class_761;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={class_761.class})
public abstract class LevelRendererMixin {
    @Inject(method={"method_72916"}, at={@At(value="HEAD")})
    private void skindeep$entitiesStart(class_4587 poseStack, class_11658 state, class_11659 output, CallbackInfo ci) {
        ClientEvents.onWorldRenderStart();
    }

    @Inject(method={"method_72916"}, at={@At(value="TAIL")})
    private void skindeep$entitiesDone(class_4587 poseStack, class_11658 state, class_11659 output, CallbackInfo ci) {
        ClientEvents.onWorldEntitiesSubmitted(output, poseStack);
    }
}

