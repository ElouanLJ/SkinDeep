/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_2561
 *  net.minecraft.class_364
 *  net.minecraft.class_4185
 *  net.minecraft.class_433
 *  net.minecraft.class_437
 *  net.minecraft.class_7919
 *  org.spongepowered.asm.mixin.Final
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.Shadow
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package fr.skindeep.mixin.client;

import fr.skindeep.client.ability.ClientAbilities;
import fr.skindeep.client.gui.AbilityTreeScreen;
import net.minecraft.class_2561;
import net.minecraft.class_364;
import net.minecraft.class_4185;
import net.minecraft.class_433;
import net.minecraft.class_437;
import net.minecraft.class_7919;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={class_433.class})
public abstract class PauseScreenMixin
extends class_437 {
    @Shadow
    @Final
    private boolean field_19319;

    private PauseScreenMixin(class_2561 title) {
        super(title);
    }

    @Inject(method={"method_25426"}, at={@At(value="TAIL")})
    private void skindeep$adminButton(CallbackInfo ci) {
        if (!this.field_19319 || !ClientAbilities.showAdminButton(this.field_22787)) {
            return;
        }
        PauseScreenMixin pause = this;
        this.method_37063((class_364)class_4185.method_46430((class_2561)class_2561.method_43471((String)"skindeep.screen.abilities.button"), b -> this.field_22787.method_1507((class_437)new AbilityTreeScreen(pause))).method_46434(this.field_22789 - 84, this.field_22790 - 24, 80, 20).method_46436(class_7919.method_47407((class_2561)class_2561.method_43471((String)"skindeep.screen.abilities.button.desc"))).method_46431());
    }
}

