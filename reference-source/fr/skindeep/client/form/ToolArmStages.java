/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1306
 *  net.minecraft.class_742
 */
package fr.skindeep.client.form;

import fr.skindeep.client.swarm.Swarm;
import fr.skindeep.power.ArmTool;
import net.minecraft.class_1306;
import net.minecraft.class_742;

final class ToolArmStages {
    private static final float KEEP_AFTER_EQUIP = 0.2f;
    private ArmTool shown = ArmTool.OFF;
    private float since = 100.0f;
    private boolean hurry;
    private boolean left;
    private float keep;

    ToolArmStages() {
    }

    void update(class_742 player, ArmTool wanted, boolean free, boolean equipping, float dt) {
        ArmTool next;
        this.since += dt;
        this.keep = equipping ? 0.2f : Math.max(0.0f, this.keep - dt);
        boolean able = free && player.method_6047().method_7960();
        ArmTool armTool = next = able && wanted.isTool() ? wanted : ArmTool.OFF;
        if (able && this.keep > 0.0f && wanted == ArmTool.OFF) {
            next = this.shown;
        }
        boolean bl = this.left = player.method_6068() == class_1306.field_6182;
        if (next == this.shown) {
            if (!able && !this.shown.isTool() && this.since < 0.95f) {
                this.hurry = true;
            }
            return;
        }
        this.shown = next;
        this.since = 0.0f;
        this.hurry = !able;
    }

    void fill(Swarm.Motion m) {
        m.tool = this.shown;
        m.toolTime = this.since;
        m.toolHurry = this.hurry;
        m.toolLeft = this.left;
    }
}

