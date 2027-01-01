/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1657
 *  net.minecraft.class_2561
 *  net.minecraft.class_364
 *  net.minecraft.class_437
 *  net.minecraft.class_490
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package fr.skindeep.mixin.client;

import fr.skindeep.client.ability.ClientAbilities;
import fr.skindeep.client.gui.FormsButton;
import fr.skindeep.client.gui.SkillTreeButton;
import fr.skindeep.network.SkinDeepNetwork;
import net.minecraft.class_1657;
import net.minecraft.class_2561;
import net.minecraft.class_364;
import net.minecraft.class_437;
import net.minecraft.class_490;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={class_490.class})
public abstract class InventoryScreenMixin
extends class_437 {
    private InventoryScreenMixin(class_2561 title) {
        super(title);
    }

    @Inject(method={"method_25426"}, at={@At(value="TAIL")})
    private void skindeep$skillTreeButton(CallbackInfo ci) {
        boolean tree = ClientAbilities.skillTreeApplies((class_1657)this.field_22787.field_1724);
        int x = 4;
        if (tree) {
            SkillTreeButton skills = new SkillTreeButton(this, x, 4);
            this.method_37063((class_364)skills);
            x += skills.method_25368() + 2;
        }
        if (tree || SkinDeepNetwork.serverHasMod() && !ClientAbilities.forms().isEmpty()) {
            this.method_37063((class_364)new FormsButton(this, x, 4));
        }
    }
}

