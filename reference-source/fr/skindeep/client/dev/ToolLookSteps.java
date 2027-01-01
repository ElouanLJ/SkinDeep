/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1297
 *  net.minecraft.class_1306
 *  net.minecraft.class_1531
 *  net.minecraft.class_1937
 *  net.minecraft.class_2338
 *  net.minecraft.class_243
 *  net.minecraft.class_310
 *  net.minecraft.class_5498
 *  org.jetbrains.annotations.Nullable
 */
package fr.skindeep.client.dev;

import fr.skindeep.client.KeyBindings;
import fr.skindeep.client.dev.DevAutoTest;
import fr.skindeep.client.dev.DevGame;
import fr.skindeep.client.form.FirstPersonArms;
import fr.skindeep.client.form.Forms;
import fr.skindeep.client.form.PlayerForm;
import fr.skindeep.client.power.ToolArmInput;
import fr.skindeep.client.swarm.Swarm;
import fr.skindeep.client.swarm.ToolMotes;
import fr.skindeep.power.ArmTool;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.class_1297;
import net.minecraft.class_1306;
import net.minecraft.class_1531;
import net.minecraft.class_1937;
import net.minecraft.class_2338;
import net.minecraft.class_243;
import net.minecraft.class_310;
import net.minecraft.class_5498;
import org.jetbrains.annotations.Nullable;

final class ToolLookSteps {
    private static final float MAX_SPEED = 160.0f;
    private static final float MAX_GAP = 0.09f;
    private static class_2338 spot = class_2338.field_10980;
    @Nullable
    private static class_1531 camera;
    private static class_243 cameraFrom;
    private static class_243 cameraTo;
    private static double running;
    private static boolean watching;
    private static float fastest;
    private static float widestGap;
    private static int ticks;
    private static final class_243 ARM;
    private static final class_243 FRONT;
    private static final class_243 SIDE;
    private static final class_243 BACK;

    private ToolLookSteps() {
    }

    static void track(class_310 mc) {
        Swarm arm;
        if (running > 0.0) {
            mc.field_1724.method_5728(true);
            mc.field_1724.method_18800(0.0, mc.field_1724.method_18798().field_1351, running);
        }
        if (camera != null) {
            ToolLookSteps.placeCamera(mc, false);
            mc.field_1724.field_6220 = 0.0f;
            mc.field_1724.field_6283 = 0.0f;
        }
        if (!watching) {
            return;
        }
        ++ticks;
        PlayerForm form = Forms.get(mc.field_1724.method_5628());
        if (form != null && form.swarm() != null) {
            ToolLookSteps.watch(form.swarm());
        }
        if ((arm = FirstPersonArms.swarm(mc.field_1724.method_6068())) != null && camera == null) {
            ToolLookSteps.watch(arm);
        }
    }

    private static void watch(Swarm swarm) {
        ToolMotes tool = swarm.toolArm();
        for (int m = 0; m < tool.motes() && tool.active(); ++m) {
            if (Float.isFinite(tool.x(m) + tool.y(m) + tool.z(m))) continue;
            DevAutoTest.fail("a mote of the tool arm is not a number");
            watching = false;
            return;
        }
        fastest = Math.max(fastest, tool.takeFastest());
        widestGap = Math.max(widestGap, tool.gapAtElbow(swarm));
    }

    private static void startWatch() {
        watching = true;
        widestGap = 0.0f;
        fastest = 0.0f;
        ticks = 0;
    }

    private static void endWatch(String what) {
        watching = false;
        DevAutoTest.log(String.format(Locale.ROOT, "tool look, %s: %d ticks, fastest mote %.1f px/s, widest gap at the elbow %.3f", what, ticks, Float.valueOf(fastest), Float.valueOf(widestGap)));
        if (fastest > 160.0f) {
            DevAutoTest.fail("a mote of the tool arm jumped (" + what + ")");
        }
        if (widestGap > 0.09f) {
            DevAutoTest.fail("the tool left the elbow (" + what + ")");
        }
    }

    private static void placeCamera(class_310 mc, boolean cut) {
        class_243 feet = mc.field_1724.method_73189();
        class_243 at = feet.method_1019(cameraFrom);
        class_243 to = cameraTo.method_1020(cameraFrom);
        float yaw = (float)Math.toDegrees(Math.atan2(-to.field_1352, to.field_1350));
        float pitch = (float)(-Math.toDegrees(Math.atan2(to.field_1351, Math.sqrt(to.field_1352 * to.field_1352 + to.field_1350 * to.field_1350))));
        double y = at.field_1351 - (double)camera.method_5751();
        ToolLookSteps.camera.field_6014 = cut ? at.field_1352 : camera.method_23317();
        ToolLookSteps.camera.field_6036 = cut ? y : camera.method_23318();
        ToolLookSteps.camera.field_5969 = cut ? at.field_1350 : camera.method_23321();
        ToolLookSteps.camera.field_6038 = ToolLookSteps.camera.field_6014;
        ToolLookSteps.camera.field_5971 = ToolLookSteps.camera.field_6036;
        ToolLookSteps.camera.field_5989 = ToolLookSteps.camera.field_5969;
        camera.method_5814(at.field_1352, y, at.field_1350);
        camera.method_36456(yaw);
        camera.method_36457(pitch);
        ToolLookSteps.camera.field_5982 = yaw;
        ToolLookSteps.camera.field_6004 = pitch;
        ToolLookSteps.camera.field_6241 = ToolLookSteps.camera.field_6259 = yaw;
    }

    static void look(class_310 mc, class_243 from, class_243 to) {
        cameraFrom = from;
        cameraTo = to;
        if (camera == null) {
            camera = new class_1531((class_1937)mc.field_1687, 0.0, 0.0, 0.0);
        }
        ToolLookSteps.placeCamera(mc, true);
        mc.field_1690.method_31043(class_5498.field_26664);
        mc.method_1504((class_1297)camera);
        DevGame.hideGui(mc, true);
    }

    static void ownEyes(class_310 mc) {
        camera = null;
        mc.method_1504((class_1297)mc.field_1724);
        mc.field_1690.method_31043(class_5498.field_26664);
        DevGame.hideGui(mc, false);
    }

    static List<DevAutoTest.Step> steps(class_310 mc) {
        int i;
        ArrayList<DevAutoTest.Step> steps = new ArrayList<DevAutoTest.Step>();
        steps.add(new DevAutoTest.Step("tool look", 30, () -> {
            DevGame.command(mc, "clear @s");
            DevGame.command(mc, "gamemode creative");
            DevGame.command(mc, "time set noon");
            DevGame.resizeWindow(mc, 1280, 720);
            class_2338 at = mc.field_1724.method_24515();
            spot = new class_2338(at.method_10263(), at.method_10264(), at.method_10260() + 260);
            DevGame.command(mc, String.format("tp @s %d %d %d 0 0", spot.method_10263(), spot.method_10264(), spot.method_10260()));
        }));
        steps.add(new DevAutoTest.Step("tool ground", 20, () -> {
            DevGame.command(mc, String.format("fill %d %d %d %d %d %d minecraft:light_gray_concrete", spot.method_10263() - 9, spot.method_10264() - 1, spot.method_10260() - 9, spot.method_10263() + 9, spot.method_10264() - 1, spot.method_10260() + 40));
            ToolLookSteps.home(mc, 0.0f);
            PlayerForm form = Forms.get(mc.field_1724.method_5628());
            if (form == null || !form.wanted().swarm()) {
                DevAutoTest.press(KeyBindings.TOGGLE_FORM);
            }
        }));
        steps.add(new DevAutoTest.Step("tool settle", 20, () -> ToolLookSteps.look(mc, FRONT, ARM)));
        ToolLookSteps.sequence(mc, steps, "front", "200-front", ArmTool.PICKAXE, 16);
        ToolLookSteps.sequence(mc, steps, "front back", "201-front-back", ArmTool.FIST, 13);
        steps.add(new DevAutoTest.Step("tool side view", 5, () -> ToolLookSteps.look(mc, SIDE, ARM)));
        ToolLookSteps.sequence(mc, steps, "side", "202-side", ArmTool.AXE, 16);
        ToolLookSteps.sequence(mc, steps, "side swap", "203-side-swap", ArmTool.SWORD, 10);
        steps.add(new DevAutoTest.Step("tool back view", 5, () -> ToolLookSteps.look(mc, BACK, new class_243(-0.2, 1.0, 0.0))));
        ToolLookSteps.sequence(mc, steps, "behind back", "204-behind-back", ArmTool.FIST, 13);
        ToolLookSteps.sequence(mc, steps, "behind", "205-behind", ArmTool.PICKAXE, 16);
        for (ArmTool tool : new ArmTool[]{ArmTool.PICKAXE, ArmTool.AXE, ArmTool.SHOVEL, ArmTool.HOE, ArmTool.SWORD}) {
            String name = tool.name().toLowerCase(Locale.ROOT);
            steps.add(new DevAutoTest.Step("tool rest " + name, 34, () -> {
                ToolLookSteps.look(mc, FRONT, ARM);
                ToolArmInput.force(tool);
            }));
            steps.add(new DevAutoTest.Step("tool rest front " + name, 3, () -> DevAutoTest.shot(mc, "210-rest-front-" + name)));
            steps.add(new DevAutoTest.Step("tool rest side view " + name, 3, () -> ToolLookSteps.look(mc, SIDE, ARM)));
            steps.add(new DevAutoTest.Step("tool rest side " + name, 3, () -> DevAutoTest.shot(mc, "211-rest-side-" + name)));
            steps.add(new DevAutoTest.Step("tool rest back view " + name, 3, () -> ToolLookSteps.look(mc, BACK, new class_243(-0.2, 1.0, 0.0))));
            steps.add(new DevAutoTest.Step("tool rest back " + name, 3, () -> DevAutoTest.shot(mc, "212-rest-back-" + name)));
            steps.add(new DevAutoTest.Step("tool rest own eyes " + name, 6, () -> ToolLookSteps.ownEyes(mc)));
            steps.add(new DevAutoTest.Step("tool rest first " + name, 3, () -> DevAutoTest.shot(mc, "213-rest-first-" + name)));
        }
        steps.add(new DevAutoTest.Step("tool swing view", 34, () -> {
            ToolLookSteps.look(mc, new class_243(-2.6, 1.1, 0.6), new class_243(-0.36, 1.0, 0.4));
            ToolArmInput.force(ArmTool.PICKAXE);
        }));
        ToolLookSteps.swing(mc, steps, "swing", "220-swing");
        steps.add(new DevAutoTest.Step("tool swing eyes", 10, () -> ToolLookSteps.ownEyes(mc)));
        ToolLookSteps.swing(mc, steps, "swing first", "221-swing-first");
        ToolLookSteps.sequence(mc, steps, "first back", "230-first-back", ArmTool.FIST, 13);
        ToolLookSteps.sequence(mc, steps, "first", "231-first", ArmTool.PICKAXE, 16);
        ToolLookSteps.sequence(mc, steps, "first swap", "232-first-swap", ArmTool.AXE, 10);
        ToolLookSteps.sequence(mc, steps, "first swap sword", "233-first-swap-sword", ArmTool.SWORD, 10);
        steps.add(new DevAutoTest.Step("tool left", 30, () -> ToolLookSteps.mainHand(mc, class_1306.field_6182)));
        steps.add(new DevAutoTest.Step("tool left first", 3, () -> {
            DevAutoTest.shot(mc, "234-left-first");
            if (mc.field_1724.method_6068() != class_1306.field_6182) {
                DevAutoTest.fail("the player is not left-handed");
            }
        }));
        steps.add(new DevAutoTest.Step("tool left view", 5, () -> ToolLookSteps.look(mc, new class_243(-ToolLookSteps.FRONT.field_1352, ToolLookSteps.FRONT.field_1351, ToolLookSteps.FRONT.field_1350), new class_243(-ToolLookSteps.ARM.field_1352, ToolLookSteps.ARM.field_1351, ToolLookSteps.ARM.field_1350))));
        steps.add(new DevAutoTest.Step("tool left front", 3, () -> DevAutoTest.shot(mc, "234-left-front")));
        ToolLookSteps.sequence(mc, steps, "left back", "235-left-back", ArmTool.FIST, 13);
        ToolLookSteps.sequence(mc, steps, "left", "236-left", ArmTool.AXE, 16);
        steps.add(new DevAutoTest.Step("tool right again", 10, () -> ToolLookSteps.mainHand(mc, class_1306.field_6183)));
        steps.add(new DevAutoTest.Step("tool mind view", 34, () -> {
            ToolLookSteps.look(mc, FRONT, ARM);
            ToolArmInput.force(ArmTool.FIST);
        }));
        steps.add(new DevAutoTest.Step("tool mind", 12, () -> {
            ToolLookSteps.startWatch();
            ToolArmInput.force(ArmTool.AXE);
        }));
        steps.add(new DevAutoTest.Step("tool mind back", 6, () -> ToolArmInput.force(ArmTool.FIST)));
        steps.add(new DevAutoTest.Step("tool mind again", 0, () -> ToolArmInput.force(ArmTool.SWORD)));
        for (i = 0; i < 12; ++i) {
            steps.add(ToolLookSteps.shotStep(mc, "tool mind", "240-mind", i));
        }
        steps.add(new DevAutoTest.Step("tool mind end", 10, () -> ToolLookSteps.endWatch("change of mind")));
        steps.add(new DevAutoTest.Step("tool sprint", 25, () -> {
            ToolLookSteps.look(mc, new class_243(-2.2, 1.2, 0.9), new class_243(-0.3, 0.9, 0.0));
            ToolArmInput.force(ArmTool.PICKAXE);
            ToolLookSteps.home(mc, 0.0f);
        }));
        steps.add(new DevAutoTest.Step("tool sprint go", 14, () -> {
            ToolLookSteps.startWatch();
            running = 0.28;
        }));
        for (i = 0; i < 8; ++i) {
            steps.add(ToolLookSteps.shotStep(mc, "tool sprint", "250-sprint", i));
        }
        steps.add(new DevAutoTest.Step("tool sprint end", 10, () -> {
            ToolLookSteps.endWatch("sprint");
            running = 0.0;
            mc.field_1724.method_5728(false);
            ToolLookSteps.home(mc, 0.0f);
        }));
        steps.add(new DevAutoTest.Step("tool armor view", 25, () -> ToolLookSteps.look(mc, FRONT, ARM)));
        steps.add(new DevAutoTest.Step("tool armor", 2, () -> DevGame.command(mc, "item replace entity @s armor.chest with minecraft:diamond_chestplate")));
        for (i = 0; i < 4; ++i) {
            steps.add(ToolLookSteps.shotStep(mc, "tool armor on", "260-armor-on", i));
        }
        ToolLookSteps.sequence(mc, steps, "armor back", "261-armor-back", ArmTool.FIST, 13);
        ToolLookSteps.sequence(mc, steps, "armor", "262-armor", ArmTool.PICKAXE, 16);
        steps.add(new DevAutoTest.Step("tool leather", 25, () -> DevGame.command(mc, "item replace entity @s armor.chest with minecraft:leather_chestplate")));
        steps.add(new DevAutoTest.Step("tool leather shot", 2, () -> DevAutoTest.shot(mc, "263-leather")));
        steps.add(new DevAutoTest.Step("tool armor off", 25, () -> DevGame.command(mc, "item replace entity @s armor.chest with minecraft:air")));
        steps.add(new DevAutoTest.Step("tool cube view", 30, () -> ToolLookSteps.look(mc, new class_243(-1.3, 1.3, 1.7), new class_243(-0.1, 0.8, 0.0))));
        steps.add(new DevAutoTest.Step("tool cube", 0, () -> mc.field_1690.field_1832.method_23481(true)));
        for (i = 0; i < 8; ++i) {
            steps.add(ToolLookSteps.shotStep(mc, "tool cube", "265-cube", i));
        }
        steps.add(new DevAutoTest.Step("tool cube back", 45, () -> mc.field_1690.field_1832.method_23481(false)));
        steps.add(new DevAutoTest.Step("tool blast", 1, () -> {
            DevGame.command(mc, "gamemode survival");
            DevGame.command(mc, "difficulty easy");
            ToolArmInput.force(ArmTool.AXE);
        }));
        steps.add(new DevAutoTest.Step("tool blast wait", 40, () -> {}));
        steps.add(new DevAutoTest.Step("tool blast now", 0, () -> DevGame.command(mc, String.format(Locale.ROOT, "summon minecraft:creeper %.2f %.2f %.2f {ExplosionRadius:1b,Fuse:1s,ignited:1b}", mc.field_1724.method_23317() - 1.6, mc.field_1724.method_23318(), mc.field_1724.method_23321() + 0.6))));
        for (i = 0; i < 12; ++i) {
            steps.add(ToolLookSteps.shotStep(mc, "tool blast", "266-blast", i));
        }
        steps.add(new DevAutoTest.Step("tool blast over", 110, () -> {}));
        steps.add(new DevAutoTest.Step("tool blast home", 40, () -> {
            DevAutoTest.shot(mc, "266-blast-over");
            DevGame.command(mc, "gamemode creative");
            DevGame.command(mc, "difficulty peaceful");
            DevGame.command(mc, String.format("fill %d %d %d %d %d %d minecraft:light_gray_concrete", spot.method_10263() - 9, spot.method_10264() - 1, spot.method_10260() - 9, spot.method_10263() + 9, spot.method_10264() - 1, spot.method_10260() + 9));
            ToolLookSteps.home(mc, 0.0f);
            ToolLookSteps.look(mc, FRONT, ARM);
        }));
        steps.add(new DevAutoTest.Step("tool power off", 0, () -> DevAutoTest.press(KeyBindings.TOGGLE_FORM)));
        for (i = 0; i < 12; ++i) {
            steps.add(ToolLookSteps.shotStep(mc, "tool power off", "270-power-off", i));
        }
        steps.add(new DevAutoTest.Step("tool look end", 40, () -> {
            ToolArmInput.force(null);
            mc.method_1504((class_1297)mc.field_1724);
            camera = null;
            mc.field_1690.method_31043(class_5498.field_26665);
            DevGame.hideGui(mc, true);
            DevAutoTest.press(KeyBindings.TOGGLE_FORM);
        }));
        return steps;
    }

    private static void mainHand(class_310 mc, class_1306 arm) {
        mc.field_1690.method_42552().method_41748((Object)arm);
        mc.field_1690.method_1643();
    }

    private static void home(class_310 mc, float pitch) {
        DevGame.command(mc, String.format(Locale.ROOT, "tp @s %.1f %d %.1f 0 %.0f", (double)spot.method_10263() + 0.5, spot.method_10264(), (double)spot.method_10260() + 0.5, Float.valueOf(pitch)));
    }

    private static DevAutoTest.Step shotStep(class_310 mc, String name, String shot, int i) {
        return new DevAutoTest.Step(name + " " + i, 1, () -> DevAutoTest.shot(mc, String.format(Locale.ROOT, "%s-%02d", shot, i)));
    }

    private static void sequence(class_310 mc, List<DevAutoTest.Step> steps, String name, String shot, ArmTool tool, int frames) {
        steps.add(new DevAutoTest.Step("tool " + name, 1, () -> {
            ToolLookSteps.startWatch();
            DevAutoTest.shot(mc, shot + "-00");
            ToolArmInput.force(tool);
        }));
        for (int i = 1; i < frames; ++i) {
            steps.add(ToolLookSteps.shotStep(mc, "tool " + name, shot, i));
        }
        steps.add(new DevAutoTest.Step("tool " + name + " done", 12, () -> {
            boolean right;
            ToolMotes arm;
            ToolLookSteps.endWatch(name);
            PlayerForm form = Forms.get(mc.field_1724.method_5628());
            ToolMotes toolMotes = arm = form != null && form.swarm() != null ? form.swarm().toolArm() : null;
            boolean bl = arm != null && (tool.isTool() ? arm.formed() && arm.tool() == tool : !arm.active()) ? true : (right = false);
            if (!right) {
                DevAutoTest.fail("the arm is not what it should be after " + frames * 2 + " ticks (" + name + ")");
            }
        }));
    }

    private static void swing(class_310 mc, List<DevAutoTest.Step> steps, String name, String shot) {
        steps.add(new DevAutoTest.Step("tool " + name, 0, () -> {
            ToolLookSteps.startWatch();
            DevGame.swing(mc);
        }));
        for (int i = 0; i < 8; ++i) {
            int frame = i;
            steps.add(new DevAutoTest.Step("tool " + name + " " + i, 0, () -> DevAutoTest.shot(mc, String.format(Locale.ROOT, "%s-%02d", shot, frame))));
        }
        steps.add(new DevAutoTest.Step("tool " + name + " done", 10, () -> ToolLookSteps.endWatch(name)));
    }

    static {
        cameraFrom = class_243.field_1353;
        cameraTo = class_243.field_1353;
        ARM = new class_243(-0.36, 0.72, 0.2);
        FRONT = new class_243(-0.95, 1.0, 1.15);
        SIDE = new class_243(-1.45, 0.85, 0.2);
        BACK = new class_243(0.0, 2.2, -2.4);
    }
}

