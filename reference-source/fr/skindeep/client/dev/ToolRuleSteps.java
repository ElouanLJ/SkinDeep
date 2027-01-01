/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1297
 *  net.minecraft.class_1299
 *  net.minecraft.class_1309
 *  net.minecraft.class_1542
 *  net.minecraft.class_1657
 *  net.minecraft.class_1802
 *  net.minecraft.class_2246
 *  net.minecraft.class_2248
 *  net.minecraft.class_2338
 *  net.minecraft.class_238
 *  net.minecraft.class_2382
 *  net.minecraft.class_243
 *  net.minecraft.class_2680
 *  net.minecraft.class_310
 *  net.minecraft.class_3222
 *  net.minecraft.class_3966
 *  net.minecraft.class_437
 *  net.minecraft.class_5134
 *  net.minecraft.class_5498
 */
package fr.skindeep.client.dev;

import fr.skindeep.ability.SkillTree;
import fr.skindeep.client.KeyBindings;
import fr.skindeep.client.dev.AutoTestChecks;
import fr.skindeep.client.dev.CarrySteps;
import fr.skindeep.client.dev.DevAutoTest;
import fr.skindeep.client.dev.DevGame;
import fr.skindeep.client.form.Forms;
import fr.skindeep.client.form.PlayerForm;
import fr.skindeep.client.gui.SkillTreeScreen;
import fr.skindeep.network.PowerState;
import fr.skindeep.power.ArmTool;
import fr.skindeep.power.ToolArm;
import fr.skindeep.server.ServerPowerStates;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import net.minecraft.class_1297;
import net.minecraft.class_1299;
import net.minecraft.class_1309;
import net.minecraft.class_1542;
import net.minecraft.class_1657;
import net.minecraft.class_1802;
import net.minecraft.class_2246;
import net.minecraft.class_2248;
import net.minecraft.class_2338;
import net.minecraft.class_238;
import net.minecraft.class_2382;
import net.minecraft.class_243;
import net.minecraft.class_2680;
import net.minecraft.class_310;
import net.minecraft.class_3222;
import net.minecraft.class_3966;
import net.minecraft.class_437;
import net.minecraft.class_5134;
import net.minecraft.class_5498;

final class ToolRuleSteps {
    private static class_2338 base = class_2338.field_10980;
    private static class_2338 target = class_2338.field_10980;
    private static boolean mining;
    private static int miningTicks;
    private static int minedAt;
    private static boolean watching;
    private static final Set<ArmTool> seen;
    private static ArmTool lastSeen;
    private static int changes;
    private static int sweepLeft;
    private static int sweepLength;
    private static class_243 sweepFrom;
    private static class_243 sweepTo;
    private static boolean sweepJumps;
    private static float swordDamage;

    private ToolRuleSteps() {
    }

    static void track(class_310 mc) {
        if (sweepLeft > 0) {
            double t = sweepJumps ? (double)(sweepLeft % 2) : 1.0 - (double)(--sweepLeft) / (double)sweepLength;
            CarrySteps.lookAt(mc, sweepFrom.method_35590(sweepTo, t));
        }
        if (mining) {
            ++miningTicks;
            if (minedAt < 0 && mc.field_1687.method_8320(target).method_26215()) {
                minedAt = miningTicks;
            }
        }
        if (watching) {
            ArmTool now = ToolRuleSteps.clientArm(mc);
            seen.add(now);
            if (now != lastSeen) {
                ++changes;
            }
            lastSeen = now;
        }
    }

    static List<DevAutoTest.Step> steps(class_310 mc) {
        class_310 minecraft = mc;
        ArrayList<DevAutoTest.Step> steps = new ArrayList<DevAutoTest.Step>();
        steps.add(new DevAutoTest.Step("tool rules", 60, () -> {
            DevGame.command(mc, "clear @s");
            mc.field_1690.method_31043(class_5498.field_26664);
            DevGame.hideGui(mc, false);
            class_2338 at = mc.field_1724.method_24515();
            base = new class_2338(at.method_10263() - 260, at.method_10264(), at.method_10260() - 60);
            target = base.method_10069(0, 1, 2);
            DevGame.command(mc, String.format(Locale.ROOT, "tp @s %.1f %d %.1f 0 0", (double)base.method_10263() + 0.5, base.method_10264(), (double)base.method_10260() + 0.5));
            DevGame.command(mc, "gamemode survival");
            DevGame.command(mc, "difficulty easy");
            DevGame.command(mc, "skindeep skilltree false");
        }));
        steps.add(new DevAutoTest.Step("tool rules ground", 50, () -> {
            DevGame.command(mc, CarrySteps.fill(base.method_10069(-6, 0, -6), base.method_10069(6, 5, 6), "air"));
            if (ToolRuleSteps.swarm(mc)) {
                DevAutoTest.press(KeyBindings.TOGGLE_FORM);
            }
        }));
        steps.add(new DevAutoTest.Step("tool rules key as a human", 2, () -> {
            if (ToolRuleSteps.swarm(mc)) {
                DevAutoTest.fail("the swarm should be off");
            }
            DevAutoTest.press(KeyBindings.TOOL_ARM);
        }));
        steps.add(new DevAutoTest.Step("tool rules swarm on", 60, () -> DevAutoTest.press(KeyBindings.TOGGLE_FORM)));
        steps.add(new DevAutoTest.Step("tool rules skills", 20, () -> {
            ToolRuleSteps.place(mc, target, "stone");
            ToolRuleSteps.expect(mc, "the key pressed as a human", ArmTool.OFF);
            DevGame.command(mc, "skindeep skills @s revoke all");
            DevGame.command(mc, "skindeep skills @s grant swarm");
            DevGame.command(mc, "experience set @s 30 levels");
            DevGame.command(mc, "skindeep skilltree true");
        }));
        steps.add(new DevAutoTest.Step("tool rules locked", 15, () -> {
            CarrySteps.lookAt(mc, class_243.method_24953((class_2382)target));
            DevAutoTest.press(KeyBindings.TOOL_ARM);
        }));
        steps.add(new DevAutoTest.Step("tool rules skill screen", 10, () -> {
            ToolRuleSteps.expect(mc, "the key without the skill", ArmTool.OFF);
            SkillTreeScreen screen = new SkillTreeScreen(null);
            minecraft.method_1507((class_437)screen);
            screen.showForTest(SkillTree.Branch.WORLD);
        }));
        steps.add(new DevAutoTest.Step("tool rules skill shot", 5, () -> {
            DevAutoTest.shot(mc, "170-skills-world");
            DevGame.command(mc, "skindeep skills @s grant tool_arm");
        }));
        steps.add(new DevAutoTest.Step("tool rules skill close", 15, () -> minecraft.method_1507(null)));
        steps.add(new DevAutoTest.Step("tool rules on", 8, () -> DevAutoTest.press(KeyBindings.TOOL_ARM)));
        steps.add(new DevAutoTest.Step("tool rules bought", 15, () -> {
            ToolRuleSteps.expect(mc, "the key with the skill, aiming at stone", ArmTool.PICKAXE);
            DevAutoTest.shot(mc, "171-tool-arm-message");
            if (!ToolArm.forBlock(class_2246.field_10340.method_9564()).equals((Object)ArmTool.PICKAXE)) {
                DevAutoTest.fail("stone is not a pickaxe's");
            }
            DevGame.command(mc, "skindeep skilltree false");
            ToolRuleSteps.tools();
        }));
        ToolRuleSteps.aim(mc, steps, "oak_log", 0.5, ArmTool.AXE);
        ToolRuleSteps.aim(mc, steps, "stone", 0.5, ArmTool.PICKAXE);
        ToolRuleSteps.aim(mc, steps, "sand", 0.5, ArmTool.SHOVEL);
        ToolRuleSteps.aim(mc, steps, "torch", 0.3, ArmTool.FIST);
        ToolRuleSteps.aim(mc, steps, "dirt", 0.5, ArmTool.SHOVEL);
        ToolRuleSteps.aim(mc, steps, "oak_leaves[persistent=true]", 0.5, ArmTool.HOE);
        ToolRuleSteps.aim(mc, steps, "white_wool", 0.5, ArmTool.FIST);
        ToolRuleSteps.aim(mc, steps, "cobweb", 0.5, ArmTool.SWORD);
        ToolRuleSteps.aim(mc, steps, "bedrock", 0.5, ArmTool.FIST);
        steps.add(new DevAutoTest.Step("tool rules out of reach", 20, () -> {
            ToolRuleSteps.clearTargets(mc);
            ToolRuleSteps.place(mc, target.method_10069(0, 0, 5), "stone");
            CarrySteps.lookAt(mc, class_243.method_24953((class_2382)target));
        }));
        steps.add(new DevAutoTest.Step("tool rules out of reach check", 2, () -> {
            ToolRuleSteps.expect(mc, "stone out of reach", ArmTool.FIST);
            ToolRuleSteps.place(mc, target.method_10069(0, 0, 5), "air");
        }));
        steps.add(new DevAutoTest.Step("tool rules gap", 15, () -> {
            ToolRuleSteps.place(mc, target.method_10069(-1, 0, 0), "stone");
            ToolRuleSteps.place(mc, target.method_10069(1, 0, 0), "stone");
            CarrySteps.lookAt(mc, class_243.method_24953((class_2382)target.method_10069(-1, 0, 0)));
        }));
        steps.add(new DevAutoTest.Step("tool rules gap sweep", 14, () -> {
            ToolRuleSteps.expect(mc, "the first stone", ArmTool.PICKAXE);
            ToolRuleSteps.sweep(mc, class_243.method_24953((class_2382)target.method_10069(-1, 0, 0)), class_243.method_24953((class_2382)target.method_10069(1, 0, 0)), 12, false);
        }));
        steps.add(new DevAutoTest.Step("tool rules gap check", 15, () -> {
            ToolRuleSteps.steady(mc, "crossing a gap", ArmTool.PICKAXE);
            ToolRuleSteps.place(mc, target.method_10069(1, 0, 0), "dirt");
            CarrySteps.lookAt(mc, class_243.method_24953((class_2382)target.method_10069(-1, 0, 0)));
        }));
        steps.add(new DevAutoTest.Step("tool rules jumps", 22, () -> ToolRuleSteps.sweep(mc, class_243.method_24953((class_2382)target.method_10069(-1, 0, 0)), class_243.method_24953((class_2382)target.method_10069(1, 0, 0)), 20, true)));
        steps.add(new DevAutoTest.Step("tool rules jumps check", 5, () -> ToolRuleSteps.steady(mc, "jumping between stone and dirt", ArmTool.PICKAXE)));
        steps.add(new DevAutoTest.Step("tool rules numbers", 15, () -> {
            ToolRuleSteps.clearTargets(mc);
            ToolRuleSteps.place(mc, target, "stone");
            CarrySteps.lookAt(mc, class_243.method_24953((class_2382)target));
            ToolRuleSteps.grabMouse(mc);
            ToolRuleSteps.numbers(mc, "the arm on", 8.0f, true);
            DevGame.command(mc, "effect give @s minecraft:haste 30 0");
        }));
        steps.add(new DevAutoTest.Step("tool rules haste", 10, () -> {
            ToolRuleSteps.numbers(mc, "the arm on, haste", 9.6f, true);
            DevGame.command(mc, "effect clear @s");
        }));
        steps.add(new DevAutoTest.Step("tool rules mine", 14, () -> {
            miningTicks = 0;
            minedAt = -1;
            mining = true;
            ToolRuleSteps.watch(mc);
            ToolRuleSteps.hold(mc, true);
        }));
        steps.add(new DevAutoTest.Step("tool rules mined", 15, () -> {
            ToolRuleSteps.hold(mc, false);
            mining = false;
            int expected = (int)Math.ceil(5.625);
            DevAutoTest.log("stone mined in " + minedAt + " ticks, a diamond pickaxe takes " + expected);
            if (minedAt < 0 || Math.abs(minedAt - expected) > 2) {
                DevAutoTest.fail("stone was not mined in a diamond pickaxe's time");
            }
            ToolRuleSteps.steady(mc, "mining stone", ArmTool.PICKAXE);
        }));
        steps.add(new DevAutoTest.Step("tool rules drops", 10, () -> {
            class_3222 server = AutoTestChecks.serverPlayer(mc);
            boolean air = mc.field_1687.method_8320(target).method_26215();
            int dropped = mc.field_1687.method_8390(class_1542.class, new class_238(target).method_1014(4.0), item -> item.method_6983().method_31574(class_1802.field_20412)).size();
            int held = mc.field_1724.method_31548().method_18861(class_1802.field_20412);
            DevAutoTest.log("after mining: block gone " + air + ", cobblestone on the ground " + dropped + ", picked up " + held);
            if (!air) {
                DevAutoTest.fail("the server put the mined stone back");
            }
            if (dropped + held == 0) {
                DevAutoTest.fail("the mined stone dropped nothing");
            }
            if (server == null || !server.method_6047().method_7960()) {
                DevAutoTest.fail("the cobblestone went into the empty hand");
            }
            DevGame.command(mc, "kill @e[type=minecraft:item]");
            DevGame.command(mc, "clear @s");
        }));
        steps.add(new DevAutoTest.Step("tool rules pick up", 10, () -> DevGame.command(mc, "give @s minecraft:dirt 1")));
        steps.add(new DevAutoTest.Step("tool rules picked up", 10, () -> {
            DevAutoTest.log("an item given: hand " + String.valueOf(mc.field_1724.method_6047()) + ", dirt in the inventory " + mc.field_1724.method_31548().method_18861(class_1802.field_8831));
            if (!mc.field_1724.method_6047().method_7960()) {
                DevAutoTest.fail("a picked up item should leave the hand empty");
            }
            if (mc.field_1724.method_31548().method_18861(class_1802.field_8831) != 1) {
                DevAutoTest.fail("the given item is lost");
            }
            DevGame.command(mc, "clear @s");
            ToolRuleSteps.place(mc, target, "stone");
            ToolRuleSteps.place(mc, target.method_10069(0, 0, 1), "stone");
            ToolRuleSteps.place(mc, target.method_10069(0, 0, 2), "stone");
        }));
        steps.add(new DevAutoTest.Step("tool rules tunnel", 45, () -> {
            ToolRuleSteps.watch(mc);
            ToolRuleSteps.hold(mc, true);
        }));
        steps.add(new DevAutoTest.Step("tool rules tunnel check", 20, () -> {
            ToolRuleSteps.hold(mc, false);
            mc.field_1729.method_1610();
            int left = 0;
            for (int i = 0; i < 3; ++i) {
                if (mc.field_1687.method_8320(target.method_10069(0, 0, i)).method_26215()) continue;
                ++left;
            }
            DevAutoTest.log("tunnel: " + left + " blocks left of 3");
            if (left > 0) {
                DevAutoTest.fail("the tunnel was not dug");
            }
            if (changes > 1 || seen.contains((Object)ArmTool.OFF)) {
                DevAutoTest.fail("the arm flickered while digging: " + String.valueOf(seen) + ", " + changes + " changes");
            }
            DevGame.command(mc, "clear @s");
            DevGame.command(mc, "kill @e[type=minecraft:item]");
            ToolRuleSteps.clearTargets(mc);
        }));
        ToolRuleSteps.husk(mc, steps, "real sword", () -> DevGame.command(mc, "item replace entity @s weapon.mainhand with minecraft:diamond_sword"), false);
        steps.add(new DevAutoTest.Step("tool rules real sword hit", 6, () -> DevAutoTest.press(mc.field_1690.field_1886)));
        steps.add(new DevAutoTest.Step("tool rules real sword check", 5, () -> {
            swordDamage = ToolRuleSteps.lost(mc, 0);
            DevAutoTest.log("a real diamond sword: " + swordDamage + " damage, the husk beside it " + ToolRuleSteps.lost(mc, 1));
            if (swordDamage < 5.0f) {
                DevAutoTest.fail("the reference blow did not land");
            }
            DevGame.command(mc, "clear @s");
        }));
        ToolRuleSteps.husk(mc, steps, "sword arm", () -> {}, false);
        steps.add(new DevAutoTest.Step("tool rules sword arm hit", 6, () -> {
            ToolRuleSteps.expect(mc, "a husk", ArmTool.SWORD);
            ToolRuleSteps.attributes(mc, "a sword arm", 7.0, 1.6);
            DevAutoTest.press(mc.field_1690.field_1886);
        }));
        steps.add(new DevAutoTest.Step("tool rules sword arm check", 5, () -> ToolRuleSteps.blow(mc, "the sword arm")));
        ToolRuleSteps.husk(mc, steps, "sudden blow", () -> ToolRuleSteps.place(mc, base.method_10069(2, 1, 0), "stone"), true);
        steps.add(new DevAutoTest.Step("tool rules sudden blow hit", 6, () -> {
            ToolRuleSteps.expect(mc, "stone before the blow", ArmTool.PICKAXE);
            ToolRuleSteps.attributes(mc, "a pickaxe arm", 1.0, 4.0);
            CarrySteps.lookAt(mc, ToolRuleSteps.huskChest());
            DevAutoTest.press(mc.field_1690.field_1886);
        }));
        steps.add(new DevAutoTest.Step("tool rules sudden blow check", 5, () -> {
            ToolRuleSteps.blow(mc, "the sudden blow");
            ToolRuleSteps.expect(mc, "after the sudden blow", ArmTool.SWORD);
        }));
        steps.add(new DevAutoTest.Step("tool rules armor stand", 20, () -> {
            DevGame.command(mc, "kill @e[type=minecraft:husk]");
            ToolRuleSteps.clearTargets(mc);
            ToolRuleSteps.place(mc, base.method_10069(2, 1, 0), "air");
            DevGame.command(mc, String.format(Locale.ROOT, "summon minecraft:armor_stand %.1f %d %.1f", (double)target.method_10263() + 0.5, base.method_10264(), (double)target.method_10260() + 0.5));
            CarrySteps.lookAt(mc, ToolRuleSteps.huskChest());
        }));
        steps.add(new DevAutoTest.Step("tool rules armor stand check", 15, () -> {
            boolean aimed = mc.field_1765 instanceof class_3966;
            DevAutoTest.log("armor stand aimed at: " + aimed);
            if (!aimed) {
                DevAutoTest.fail("the armor stand is not aimed at");
            }
            ToolRuleSteps.expect(mc, "an armor stand", ArmTool.FIST);
            DevGame.command(mc, "kill @e[type=minecraft:armor_stand]");
            ToolRuleSteps.place(mc, target, "stone");
            CarrySteps.lookAt(mc, class_243.method_24953((class_2382)target));
        }));
        steps.add(new DevAutoTest.Step("tool rules item", 10, () -> {
            ToolRuleSteps.expect(mc, "stone again", ArmTool.PICKAXE);
            DevGame.command(mc, "item replace entity @s weapon.mainhand with minecraft:stick");
        }));
        steps.add(new DevAutoTest.Step("tool rules item check", 10, () -> {
            ToolRuleSteps.expect(mc, "an item in hand", ArmTool.OFF);
            ToolRuleSteps.numbers(mc, "an item in hand", 1.0f, false);
            ToolRuleSteps.attributes(mc, "an item in hand", 1.0, 4.0);
            DevGame.command(mc, "clear @s");
        }));
        steps.add(new DevAutoTest.Step("tool rules swarm off", 50, () -> {
            ToolRuleSteps.expect(mc, "the hand empty again", ArmTool.PICKAXE);
            DevAutoTest.press(KeyBindings.TOGGLE_FORM);
        }));
        steps.add(new DevAutoTest.Step("tool rules human check", 60, () -> {
            ToolRuleSteps.expect(mc, "the swarm off", ArmTool.OFF);
            ToolRuleSteps.numbers(mc, "the swarm off", 1.0f, false);
            DevAutoTest.press(KeyBindings.TOGGLE_FORM);
        }));
        steps.add(new DevAutoTest.Step("tool rules kept", 10, () -> {
            ToolRuleSteps.expect(mc, "the swarm back on", ArmTool.PICKAXE);
            DevAutoTest.press(KeyBindings.TOOL_ARM);
        }));
        steps.add(new DevAutoTest.Step("tool rules off", 5, () -> {
            ToolRuleSteps.expect(mc, "turned off", ArmTool.OFF);
            ToolRuleSteps.numbers(mc, "turned off", 1.0f, false);
            ToolRuleSteps.attributes(mc, "turned off", 1.0, 4.0);
            ToolRuleSteps.clearTargets(mc);
        }));
        steps.add(new DevAutoTest.Step("tool rules end", 10, () -> {
            DevGame.command(mc, "skindeep skills @s revoke all");
            DevGame.command(mc, "experience set @s 0 levels");
            DevGame.command(mc, "kill @e[type=minecraft:item]");
            DevGame.command(mc, "difficulty peaceful");
            DevGame.command(mc, "gamemode creative");
        }));
        return steps;
    }

    private static void aim(class_310 mc, List<DevAutoTest.Step> steps, String block, double height, ArmTool tool) {
        String name = block.replaceAll("\\[.*", "").replace('_', ' ');
        steps.add(new DevAutoTest.Step("tool rules aim " + name, 18, () -> {
            ToolRuleSteps.clearTargets(mc);
            ToolRuleSteps.place(mc, target.method_10074(), "stone");
            ToolRuleSteps.place(mc, target, block);
            CarrySteps.lookAt(mc, new class_243((double)target.method_10263() + 0.5, (double)target.method_10264() + height, (double)target.method_10260() + 0.5));
        }));
        steps.add(new DevAutoTest.Step("tool rules aimed " + name, 1, () -> ToolRuleSteps.expect(mc, name, tool)));
    }

    private static void husk(class_310 mc, List<DevAutoTest.Step> steps, String name, Runnable setup, boolean away) {
        steps.add(new DevAutoTest.Step("tool rules husk for the " + name, 40, () -> {
            DevGame.command(mc, "kill @e[type=minecraft:husk]");
            ToolRuleSteps.clearTargets(mc);
            setup.run();
            for (int i = 0; i < 2; ++i) {
                DevGame.command(mc, String.format(Locale.ROOT, "summon minecraft:husk %.1f %d %.1f {NoAI:1b,Silent:1b,Rotation:[180f,0f],Tags:[\"arm%d\"]}", (double)target.method_10263() + 0.5 + (double)i, base.method_10264(), (double)target.method_10260() + 0.5, i));
            }
            CarrySteps.lookAt(mc, away ? class_243.method_24953((class_2382)base.method_10069(2, 1, 0)) : ToolRuleSteps.huskChest());
        }));
    }

    private static class_243 huskChest() {
        return new class_243((double)target.method_10263() + 0.5, (double)base.method_10264() + 1.4, (double)target.method_10260() + 0.5);
    }

    private static void clearTargets(class_310 mc) {
        DevGame.command(mc, CarrySteps.fill(target.method_10069(-2, -1, 0), target.method_10069(2, 1, 3), "air"));
    }

    private static void place(class_310 mc, class_2338 at, String block) {
        DevGame.command(mc, String.format(Locale.ROOT, "setblock %d %d %d minecraft:%s", at.method_10263(), at.method_10264(), at.method_10260(), block));
    }

    private static void grabMouse(class_310 mc) {
        DevGame.takeFocus(mc);
        mc.field_1729.method_1612();
    }

    private static void hold(class_310 mc, boolean down) {
        if (down) {
            DevAutoTest.press(mc.field_1690.field_1886);
        }
        mc.field_1690.field_1886.method_23481(down);
    }

    private static void sweep(class_310 mc, class_243 from, class_243 to, int ticks, boolean jumps) {
        sweepFrom = from;
        sweepTo = to;
        sweepLeft = sweepLength = ticks;
        sweepJumps = jumps;
        ToolRuleSteps.watch(mc);
    }

    private static ArmTool clientArm(class_310 mc) {
        PlayerForm form = Forms.get(mc.field_1724.method_5628());
        return form != null ? form.wanted().arm() : ArmTool.OFF;
    }

    private static boolean swarm(class_310 mc) {
        PlayerForm form = Forms.get(mc.field_1724.method_5628());
        return form != null && form.wanted().swarm();
    }

    private static void expect(class_310 mc, String what, ArmTool tool) {
        class_3222 player = AutoTestChecks.serverPlayer(mc);
        PowerState state = player != null ? ServerPowerStates.get((class_1657)player) : null;
        ArmTool client = ToolRuleSteps.clientArm(mc);
        ArmTool server = state != null ? state.arm() : ArmTool.OFF;
        DevAutoTest.log("arm for " + what + ": " + String.valueOf((Object)client) + ", server " + String.valueOf((Object)server));
        if (client != tool) {
            DevAutoTest.fail(what + ": the arm is " + String.valueOf((Object)client) + ", expected " + String.valueOf((Object)tool));
        }
        if (server != client) {
            DevAutoTest.fail(what + ": the server sees " + String.valueOf((Object)server) + ", the client " + String.valueOf((Object)client));
        }
    }

    private static void watch(class_310 mc) {
        watching = true;
        seen.clear();
        changes = 0;
        lastSeen = ToolRuleSteps.clientArm(mc);
    }

    private static void steady(class_310 mc, String what, ArmTool tool) {
        watching = false;
        DevAutoTest.log(what + ": the arm was " + String.valueOf(seen) + ", " + changes + " changes");
        if (!seen.equals(EnumSet.of(tool))) {
            DevAutoTest.fail(what + ": the arm should have stayed " + String.valueOf((Object)tool));
        }
    }

    private static void numbers(class_310 mc, String what, float speed, boolean drops) {
        for (class_1657 player : new class_1657[]{mc.field_1724, AutoTestChecks.serverPlayer(mc)}) {
            if (player == null) continue;
            String side = player == mc.field_1724 ? "client" : "server";
            for (class_2248 block : new class_2248[]{class_2246.field_10340, class_2246.field_10540}) {
                class_2680 state = block.method_9564();
                float measured = player.method_7351(state);
                boolean correct = player.method_7305(state);
                DevAutoTest.log(String.format(Locale.ROOT, "%s, %s: %s speed %.2f, drops %s", what, side, block.method_63499(), Float.valueOf(measured), correct));
                if (!(Math.abs(measured - speed) > 0.01f) && correct == drops) continue;
                DevAutoTest.fail(what + " (" + side + "): expected speed " + speed + ", drops " + drops);
            }
        }
    }

    private static void attributes(class_310 mc, String what, double damage, double speed) {
        class_3222 player = AutoTestChecks.serverPlayer(mc);
        if (player == null) {
            return;
        }
        double d = player.method_45325(class_5134.field_23721);
        double s = player.method_45325(class_5134.field_23723);
        DevAutoTest.log(String.format(Locale.ROOT, "%s: attack damage %.2f, attack speed %.2f (client %.2f)", what, d, s, mc.field_1724.method_45325(class_5134.field_23723)));
        if (Math.abs(d - damage) > 0.01 || Math.abs(s - speed) > 0.01) {
            DevAutoTest.fail(what + ": expected damage " + damage + ", speed " + speed);
        }
    }

    private static float lost(class_310 mc, int index) {
        double x = (double)target.method_10263() + 0.5 + (double)index;
        class_1309 husk = null;
        for (class_1297 entity : mc.field_1687.method_18112()) {
            if (entity.method_5864() != class_1299.field_6071 || !(entity instanceof class_1309)) continue;
            class_1309 living = (class_1309)entity;
            if (husk != null && !(Math.abs(living.method_23317() - x) < Math.abs(husk.method_23317() - x))) continue;
            husk = living;
        }
        return husk != null ? husk.method_6063() - husk.method_6032() : -1.0f;
    }

    private static void blow(class_310 mc, String what) {
        float damage = ToolRuleSteps.lost(mc, 0);
        float beside = ToolRuleSteps.lost(mc, 1);
        DevAutoTest.log(what + ": " + damage + " damage (a real diamond sword " + swordDamage + "), the husk beside it " + beside);
        if (Math.abs(damage - swordDamage) > 0.01f) {
            DevAutoTest.fail(what + " does not hit like a diamond sword");
        }
        if (beside <= 0.0f) {
            DevAutoTest.fail(what + " does not sweep");
        }
    }

    private static void tools() {
        ToolRuleSteps.tool(class_2246.field_10540, ArmTool.PICKAXE);
        ToolRuleSteps.tool(class_2246.field_10085, ArmTool.PICKAXE);
        ToolRuleSteps.tool(class_2246.field_46282, ArmTool.AXE);
        ToolRuleSteps.tool(class_2246.field_9980, ArmTool.AXE);
        ToolRuleSteps.tool(class_2246.field_10491, ArmTool.SHOVEL);
        ToolRuleSteps.tool(class_2246.field_10255, ArmTool.SHOVEL);
        ToolRuleSteps.tool(class_2246.field_10359, ArmTool.HOE);
        ToolRuleSteps.tool(class_2246.field_37568, ArmTool.HOE);
        ToolRuleSteps.tool(class_2246.field_10033, ArmTool.FIST);
        ToolRuleSteps.tool(class_2246.field_10449, ArmTool.FIST);
        ToolRuleSteps.tool(class_2246.field_10293, ArmTool.FIST);
        ToolRuleSteps.tool(class_2246.field_10382, ArmTool.FIST);
        ToolRuleSteps.tool(class_2246.field_10398, ArmTool.FIST);
        DevAutoTest.log("bamboo: " + String.valueOf((Object)ToolArm.forBlock(class_2246.field_10211.method_9564())));
    }

    private static void tool(class_2248 block, ArmTool expected) {
        ArmTool tool = ToolArm.forBlock(block.method_9564());
        DevAutoTest.log(block.method_63499() + ": " + String.valueOf((Object)tool));
        if (tool != expected) {
            DevAutoTest.fail(block.method_63499() + ": " + String.valueOf((Object)tool) + ", expected " + String.valueOf((Object)expected));
        }
    }

    static {
        seen = EnumSet.noneOf(ArmTool.class);
        lastSeen = ArmTool.OFF;
        sweepFrom = class_243.field_1353;
        sweepTo = class_243.field_1353;
    }
}

