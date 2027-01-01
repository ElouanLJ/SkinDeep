/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1297
 *  net.minecraft.class_1309
 *  net.minecraft.class_1508
 *  net.minecraft.class_1531
 *  net.minecraft.class_1657
 *  net.minecraft.class_1661
 *  net.minecraft.class_1792
 *  net.minecraft.class_1799
 *  net.minecraft.class_1802
 *  net.minecraft.class_1922
 *  net.minecraft.class_1935
 *  net.minecraft.class_2248
 *  net.minecraft.class_2338
 *  net.minecraft.class_2680
 *  net.minecraft.class_2682
 *  net.minecraft.class_3222
 *  net.minecraft.class_3481
 *  net.minecraft.class_5134
 *  net.minecraft.class_6862
 *  org.jetbrains.annotations.Nullable
 */
package fr.skindeep.power;

import fr.skindeep.network.PowerState;
import fr.skindeep.power.ArmTool;
import fr.skindeep.power.MobPowers;
import fr.skindeep.power.PowerHitbox;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.class_1297;
import net.minecraft.class_1309;
import net.minecraft.class_1508;
import net.minecraft.class_1531;
import net.minecraft.class_1657;
import net.minecraft.class_1661;
import net.minecraft.class_1792;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_1922;
import net.minecraft.class_1935;
import net.minecraft.class_2248;
import net.minecraft.class_2338;
import net.minecraft.class_2680;
import net.minecraft.class_2682;
import net.minecraft.class_3222;
import net.minecraft.class_3481;
import net.minecraft.class_5134;
import net.minecraft.class_6862;
import org.jetbrains.annotations.Nullable;

public final class ToolArm {
    public static final double SWORD_DAMAGE = 6.0;
    public static final double SWORD_SPEED = -2.4;
    private static final float SWORD_WEAK_SPEED = 1.5f;
    private static final float BARE_HAND_SPEED = 1.0f;
    @Nullable
    private static volatile Lookup lookup;

    private ToolArm() {
    }

    public static ArmTool of(class_1657 player) {
        PowerState state = PowerHitbox.stateOf(player);
        return state != null && state.swarm() && player.method_6047().method_7960() ? state.arm() : ArmTool.OFF;
    }

    private static Lookup lookup() {
        Lookup current = lookup;
        if (current == null) {
            lookup = current = new Lookup();
        }
        return current;
    }

    public static void onTagsBound() {
        lookup = null;
    }

    public static ArmTool forBlock(class_2680 state) {
        Lookup current = ToolArm.lookup();
        ArmTool known = current.chosen.get(state);
        if (known != null) {
            return known;
        }
        ArmTool tool = current.choose(state);
        current.chosen.put(state, tool);
        return tool;
    }

    public static ArmTool forEntity(class_1297 entity) {
        class_1657 player;
        class_1309 living;
        if (entity instanceof class_1508) {
            class_1508 part = (class_1508)entity;
            entity = part.field_7007;
        }
        if (!(entity instanceof class_1309) || (living = (class_1309)entity) instanceof class_1531) {
            return ArmTool.FIST;
        }
        if (!living.method_5805() || !living.method_5732()) {
            return ArmTool.FIST;
        }
        if (living.method_5655()) {
            return ArmTool.FIST;
        }
        if (living instanceof class_1657 && ((player = (class_1657)living).method_7325() || player.method_31549().field_7480)) {
            return ArmTool.FIST;
        }
        return ArmTool.SWORD;
    }

    public static float destroySpeed(class_1657 player, class_2680 state, float bare) {
        if (ToolArm.of(player) == ArmTool.OFF) {
            return bare;
        }
        ArmTool tool = ToolArm.forBlock(state);
        return tool.isTool() ? Math.max(bare, ToolArm.lookup().stack(tool).method_7924(state)) : bare;
    }

    public static boolean dropsBlock(class_1657 player, class_2680 state, boolean bare) {
        if (bare || ToolArm.of(player) == ArmTool.OFF) {
            return bare;
        }
        ArmTool tool = ToolArm.forBlock(state);
        return tool.isTool() && ToolArm.lookup().stack(tool).method_7951(state);
    }

    public static int freeSlot(class_1661 inventory, int found) {
        int hand = inventory.method_67532();
        if (found != hand || ToolArm.of(inventory.field_7546) == ArmTool.OFF) {
            return found;
        }
        for (int slot = found + 1; slot < 36; ++slot) {
            if (!inventory.method_5438(slot).method_7960()) continue;
            return slot;
        }
        return found;
    }

    public static class_1799 sweepingItem(class_1657 player, class_1799 held) {
        return ToolArm.of(player) == ArmTool.SWORD ? ToolArm.lookup().stack(ArmTool.SWORD) : held;
    }

    public static void updateSword(class_3222 player) {
        ToolArm.setSword(player, ToolArm.of((class_1657)player) == ArmTool.SWORD);
    }

    public static void onLoggedOut(class_3222 player) {
        ToolArm.setSword(player, false);
    }

    private static void setSword(class_3222 player, boolean sword) {
        MobPowers.setModifier(player.method_5996(class_5134.field_23721), "tool_arm_damage", sword ? 6.0 : 0.0, false);
        MobPowers.setModifier(player.method_5996(class_5134.field_23723), "tool_arm_speed", sword ? -2.4 : 0.0, false);
    }

    private static final class Lookup {
        final List<Candidate> candidates = List.of(Candidate.of(ArmTool.PICKAXE, class_1802.field_8377, (class_6862<class_2248>)class_3481.field_33715), Candidate.of(ArmTool.AXE, class_1802.field_8556, (class_6862<class_2248>)class_3481.field_33713), Candidate.of(ArmTool.SHOVEL, class_1802.field_8250, (class_6862<class_2248>)class_3481.field_33716), Candidate.of(ArmTool.HOE, class_1802.field_8527, (class_6862<class_2248>)class_3481.field_33714), Candidate.of(ArmTool.SWORD, class_1802.field_8802, null));
        final Map<class_2680, ArmTool> chosen = new ConcurrentHashMap<class_2680, ArmTool>();

        private Lookup() {
        }

        class_1799 stack(ArmTool tool) {
            for (Candidate candidate : this.candidates) {
                if (candidate.tool != tool) continue;
                return candidate.stack;
            }
            return class_1799.field_8037;
        }

        ArmTool choose(class_2680 state) {
            if (state.method_26214((class_1922)class_2682.field_12294, class_2338.field_10980) <= 0.0f) {
                return ArmTool.FIST;
            }
            boolean picky = state.method_29291();
            Candidate best = null;
            float bestSpeed = 0.0f;
            boolean bestDrops = false;
            boolean bestTagged = false;
            for (Candidate candidate : this.candidates) {
                boolean better;
                boolean tagged;
                boolean drops;
                float speed = candidate.stack.method_7924(state);
                if (candidate.tool == ArmTool.SWORD && speed <= 1.5f) continue;
                boolean bl = drops = !picky || candidate.stack.method_7951(state);
                if (speed <= 1.0f && (!picky || !drops)) continue;
                boolean bl2 = tagged = candidate.mineable != null && state.method_26164(candidate.mineable);
                boolean bl3 = best == null || (drops != bestDrops ? drops : (speed != bestSpeed ? speed > bestSpeed : tagged && !bestTagged)) ? true : (better = false);
                if (!better) continue;
                best = candidate;
                bestSpeed = speed;
                bestDrops = drops;
                bestTagged = tagged;
            }
            return best != null ? best.tool : ArmTool.FIST;
        }
    }

    private record Candidate(ArmTool tool, class_1799 stack, @Nullable class_6862<class_2248> mineable) {
        static Candidate of(ArmTool tool, class_1792 item, @Nullable class_6862<class_2248> mineable) {
            return new Candidate(tool, new class_1799((class_1935)item), mineable);
        }
    }
}

