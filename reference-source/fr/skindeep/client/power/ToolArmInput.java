/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1657
 *  net.minecraft.class_239
 *  net.minecraft.class_239$class_240
 *  net.minecraft.class_2561
 *  net.minecraft.class_2680
 *  net.minecraft.class_310
 *  net.minecraft.class_3965
 *  net.minecraft.class_3966
 *  net.minecraft.class_746
 *  org.jetbrains.annotations.Nullable
 */
package fr.skindeep.client.power;

import fr.skindeep.ability.Ability;
import fr.skindeep.client.Hud;
import fr.skindeep.client.ability.ClientAbilities;
import fr.skindeep.network.SkinDeepNetwork;
import fr.skindeep.power.ArmTool;
import fr.skindeep.power.ToolArm;
import net.minecraft.class_1657;
import net.minecraft.class_239;
import net.minecraft.class_2561;
import net.minecraft.class_2680;
import net.minecraft.class_310;
import net.minecraft.class_3965;
import net.minecraft.class_3966;
import net.minecraft.class_746;
import org.jetbrains.annotations.Nullable;

public final class ToolArmInput {
    @Nullable
    private static ArmTool forced;
    private boolean on;
    private ArmTool arm = ArmTool.OFF;
    @Nullable
    private ArmTool next;
    private int nextTicks;
    private int idleTicks;

    public static void force(@Nullable ArmTool tool) {
        forced = tool;
    }

    void press(class_746 player, boolean swarm) {
        if (!swarm) {
            Hud.actionBar((class_1657)player, (class_2561)class_2561.method_43471((String)"skindeep.msg.tool_arm_needs_swarm"));
        } else if (this.on) {
            this.on = false;
            Hud.actionBar((class_1657)player, (class_2561)class_2561.method_43471((String)"skindeep.msg.tool_arm_off"));
        } else {
            if (!ClientAbilities.check(player, Ability.TOOL_ARM)) {
                return;
            }
            if (!SkinDeepNetwork.serverHasMod()) {
                Hud.actionBar((class_1657)player, (class_2561)class_2561.method_43471((String)"skindeep.msg.tool_arm_no_server"));
            } else {
                this.on = true;
                Hud.actionBar((class_1657)player, (class_2561)class_2561.method_43471((String)(player.method_6047().method_7960() ? "skindeep.msg.tool_arm_on" : "skindeep.msg.tool_arm_on_held")));
            }
        }
    }

    ArmTool tick(class_310 mc, class_746 player, boolean free) {
        ArmTool aimed;
        if (!free || !player.method_6047().method_7960() || !this.on && forced == null) {
            return this.turn(ArmTool.OFF);
        }
        if (forced != null) {
            return this.turn(forced);
        }
        if (this.arm == ArmTool.OFF) {
            this.arm = ArmTool.FIST;
        }
        if ((aimed = ToolArmInput.aimed(mc, player)) == null || !aimed.isTool()) {
            this.next = null;
            if (this.arm.isTool() && ++this.idleTicks >= 10) {
                this.turn(ArmTool.FIST);
            }
            return this.arm;
        }
        this.idleTicks = 0;
        if (aimed == this.arm) {
            this.next = null;
        } else if (aimed != this.next) {
            this.next = aimed;
            this.nextTicks = 1;
        } else if (++this.nextTicks >= 2) {
            this.turn(aimed);
        }
        return this.arm;
    }

    ArmTool strike(class_310 mc, class_746 player) {
        if (this.arm == ArmTool.OFF) {
            return this.arm;
        }
        if (!player.method_6047().method_7960()) {
            return this.turn(ArmTool.OFF);
        }
        ArmTool aimed = forced == null ? ToolArmInput.aimed(mc, player) : null;
        return aimed != null ? this.turn(aimed) : this.arm;
    }

    private ArmTool turn(ArmTool tool) {
        this.arm = tool;
        this.next = null;
        this.idleTicks = 0;
        return this.arm;
    }

    @Nullable
    private static ArmTool aimed(class_310 mc, class_746 player) {
        class_3965 block;
        block5: {
            block4: {
                class_239 hit = mc.field_1765;
                if (hit instanceof class_3966) {
                    class_3966 entity = (class_3966)hit;
                    return ToolArm.forEntity(entity.method_17782());
                }
                if (!(hit instanceof class_3965)) break block4;
                block = (class_3965)hit;
                if (hit.method_17783() != class_239.class_240.field_1333) break block5;
            }
            return null;
        }
        class_2680 state = player.method_73183().method_8320(block.method_17777());
        return state.method_26215() ? null : ToolArm.forBlock(state);
    }

    void reset() {
        this.on = false;
        this.turn(ArmTool.OFF);
    }
}

