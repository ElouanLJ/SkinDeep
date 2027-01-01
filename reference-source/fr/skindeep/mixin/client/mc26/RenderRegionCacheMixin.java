/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1937
 *  net.minecraft.class_4076
 *  net.minecraft.class_6850
 *  net.minecraft.class_853
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable
 */
package fr.skindeep.mixin.client.mc26;

import fr.skindeep.client.render.TerrainOverlay;
import net.minecraft.class_1937;
import net.minecraft.class_4076;
import net.minecraft.class_6850;
import net.minecraft.class_853;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value={class_6850.class})
public abstract class RenderRegionCacheMixin {
    @Inject(method={"method_39969"}, at={@At(value="HEAD")})
    private void skindeep$watchSection(class_1937 level, long sectionNode, CallbackInfoReturnable<class_853> cir) {
        TerrainOverlay.onRegion(class_4076.method_18686((long)sectionNode), class_4076.method_18689((long)sectionNode), class_4076.method_18690((long)sectionNode));
    }
}

