/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_4184
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.gen.Accessor
 */
package fr.skindeep.mixin.client;

import net.minecraft.class_4184;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(value={class_4184.class})
public interface CameraAccess {
    @Accessor(value="field_18721")
    public float skindeep$eyeHeight();

    @Accessor(value="field_18721")
    public void skindeep$setEyeHeight(float var1);

    @Accessor(value="field_18722")
    public float skindeep$eyeHeightOld();

    @Accessor(value="field_18722")
    public void skindeep$setEyeHeightOld(float var1);
}

