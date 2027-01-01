/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.llamalad7.mixinextras.injector.wrapoperation.Operation
 *  com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation
 *  net.minecraft.class_1297
 *  net.minecraft.class_243
 *  net.minecraft.class_3532
 *  net.minecraft.class_4184
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.Shadow
 *  org.spongepowered.asm.mixin.injection.At
 */
package fr.skindeep.mixin.client.mc26;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import fr.skindeep.client.ClientEvents;
import fr.skindeep.client.form.CameraGlide;
import net.minecraft.class_1297;
import net.minecraft.class_243;
import net.minecraft.class_3532;
import net.minecraft.class_4184;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value={class_4184.class})
public abstract class CameraMixin {
    private static final String PLACE = "setup";
    @Shadow
    private class_1297 field_18711;
    @Shadow
    private class_243 field_18712;

    @Shadow
    protected abstract void method_19322(class_243 var1);

    @WrapOperation(method={"method_19321"}, at={@At(value="INVOKE", target="Lnet/minecraft/class_4184;method_19327(DDD)V")})
    private void skindeep$placeEyes(class_4184 camera, double x, double y, double z, Operation<Void> original) {
        class_243 eyes = ClientEvents.onCameraEyes(this.field_18711, x, y, z);
        original.call(new Object[]{camera, eyes.field_1352, eyes.field_1351, eyes.field_1350});
    }

    @WrapOperation(method={"method_19321"}, at={@At(value="INVOKE", target="Lnet/minecraft/class_4184;method_19318(F)F")})
    private float skindeep$distance(class_4184 camera, float distance, Operation<Float> original) {
        CameraGlide glide = ClientEvents.cameraGlide(this.field_18711);
        if (glide == null) {
            return ((Float)original.call(new Object[]{camera, Float.valueOf(distance)})).floatValue();
        }
        class_243 eyes = this.field_18712;
        this.method_19322(glide.start(eyes));
        float start = ((Float)original.call(new Object[]{camera, Float.valueOf(distance)})).floatValue();
        this.method_19322(glide.end(eyes));
        float end = ((Float)original.call(new Object[]{camera, Float.valueOf(distance)})).floatValue();
        this.method_19322(eyes);
        return class_3532.method_16439((float)glide.share(), (float)start, (float)end);
    }
}

