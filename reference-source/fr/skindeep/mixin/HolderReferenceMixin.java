/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_6880$class_6883
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package fr.skindeep.mixin;

import fr.skindeep.power.ToolArm;
import net.minecraft.class_6880;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={class_6880.class_6883.class})
public abstract class HolderReferenceMixin {
    @Inject(method={"method_40235"}, at={@At(value="TAIL")})
    private void skindeep$tagsBound(CallbackInfo ci) {
        ToolArm.onTagsBound();
    }
}

