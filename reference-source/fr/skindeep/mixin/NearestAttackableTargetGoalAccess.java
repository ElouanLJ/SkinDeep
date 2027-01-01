/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1400
 *  net.minecraft.class_4051
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.gen.Accessor
 */
package fr.skindeep.mixin;

import net.minecraft.class_1400;
import net.minecraft.class_4051;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(value={class_1400.class})
public interface NearestAttackableTargetGoalAccess {
    @Accessor(value="field_6643")
    public Class<?> skindeep$targetType();

    @Accessor(value="field_6642")
    public class_4051 skindeep$targetConditions();
}

