/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1297
 *  net.minecraft.class_1309
 *  net.minecraft.class_1657
 *  net.minecraft.class_2338
 *  net.minecraft.class_238
 *  net.minecraft.class_243
 *  net.minecraft.class_310
 *  net.minecraft.class_5498
 *  org.jetbrains.annotations.Nullable
 */
package fr.skindeep.client.dev;

import fr.skindeep.client.KeyBindings;
import fr.skindeep.client.dev.DevAutoTest;
import fr.skindeep.client.dev.DevGame;
import fr.skindeep.client.dev.FilmStrip;
import fr.skindeep.client.dev.ToolLookSteps;
import fr.skindeep.client.form.Forms;
import fr.skindeep.client.form.PlayerForm;
import fr.skindeep.client.power.LocalPower;
import fr.skindeep.client.power.ToolArmInput;
import fr.skindeep.client.swarm.Swarm;
import fr.skindeep.network.PowerState;
import fr.skindeep.power.ArmTool;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.class_1297;
import net.minecraft.class_1309;
import net.minecraft.class_1657;
import net.minecraft.class_2338;
import net.minecraft.class_238;
import net.minecraft.class_243;
import net.minecraft.class_310;
import net.minecraft.class_5498;
import org.jetbrains.annotations.Nullable;

final class ToolMixSteps {
    private static final int MAX_RETURN_TICKS = 24;
    private static final int MAX_HURRY_TICKS = 9;
    private static final class_243 SIDE = new class_243(-1.5, 1.4, 2.1);
    private static final class_243 BODY = new class_243(-0.1, 0.85, 0.1);
    private static class_2338 spot = class_2338.field_10980;
    private static boolean watching;
    private static int voxels;
    private static float leftTicks;
    private static float longestLeft;
    private static float lastClock;
    private static float takenTicks;
    private static float longestTaken;
    private static final String TRIM = "[minecraft:trim={pattern:\"minecraft:coast\",material:\"minecraft:gold\"}]";

    private ToolMixSteps() {
    }

    static void track(class_310 mc) {
        Swarm swarm;
        float passed = (Forms.clock() - lastClock) * 20.0f;
        lastClock = Forms.clock();
        PlayerForm form = Forms.get(mc.field_1724.method_5628());
        Swarm swarm2 = swarm = form != null ? form.drawSwarm() : null;
        if (!watching || swarm == null) {
            return;
        }
        leftTicks = swarm.toolArm().active() && !form.wanted().arm().isTool() ? leftTicks + passed : 0.0f;
        longestLeft = Math.max(longestLeft, leftTicks);
        PowerState wanted = form.wanted();
        boolean taken = wanted.mob() != null || wanted.disguise() != null || wanted.transfer() != null || wanted.climb() || wanted.smother() >= 0 || wanted.boat();
        takenTicks = taken && swarm.toolArm().active() ? takenTicks + passed : 0.0f;
        longestTaken = Math.max(longestTaken, takenTicks);
    }

    static List<DevAutoTest.Step> steps(class_310 mc) {
        ArrayList<DevAutoTest.Step> steps = new ArrayList<DevAutoTest.Step>();
        ToolMixSteps.ground(mc, steps, "tool mix");
        for (boolean midway : new boolean[]{false, true}) {
            ToolMixSteps.play(mc, steps, "mob", midway, 120, SIDE, BODY, new Act(0, () -> LocalPower.tryImitate(mc, (class_1297)ToolMixSteps.nearest(mc))), new Act(45, () -> DevAutoTest.press(KeyBindings.TOGGLE_FORM)));
            ToolMixSteps.play(mc, steps, "mob-first", midway, 120, null, null, new Act(0, () -> LocalPower.tryImitate(mc, (class_1297)ToolMixSteps.nearest(mc))), new Act(45, () -> DevAutoTest.press(KeyBindings.TOGGLE_FORM)));
            ToolMixSteps.play(mc, steps, "block", midway, 110, SIDE, BODY, new Act(0, () -> DevGame.command(mc, "item replace entity @s weapon.mainhand with minecraft:oak_log")), new Act(3, () -> DevAutoTest.press(KeyBindings.DISGUISE)), new Act(55, () -> DevAutoTest.press(KeyBindings.DISGUISE)), new Act(75, () -> DevGame.command(mc, "clear @s")));
            ToolMixSteps.play(mc, steps, "transfer", midway, 100, new class_243(-5.0, 2.4, 2.5), new class_243(0.0, 1.0, 2.5), new Act(0, () -> {
                mc.field_1724.method_36457(18.0f);
                DevAutoTest.press(KeyBindings.TRANSFER);
            }), new Act(10, () -> DevAutoTest.press(KeyBindings.TRANSFER)));
        }
        ToolMixSteps.ground(mc, steps, "tool mix falls");
        for (boolean midway : new boolean[]{false, true}) {
            ToolMixSteps.play(mc, steps, "fall-5", midway, 90, SIDE, BODY, new Act(0, () -> ToolMixSteps.lift(mc, 5)));
            ToolMixSteps.play(mc, steps, "fall-25", midway, 170, new class_243(-3.6, 1.6, 2.4), BODY, new Act(0, () -> ToolMixSteps.lift(mc, 25)));
        }
        ToolMixSteps.fallFirstPerson(mc, steps);
        ToolMixSteps.ground(mc, steps, "tool mix places");
        for (boolean midway : new boolean[]{false, true}) {
            ToolMixSteps.play(mc, steps, "climb", midway, 90, SIDE, BODY, new Act(0, () -> DevAutoTest.press(KeyBindings.CLIMB)), new Act(40, () -> DevAutoTest.press(KeyBindings.CLIMB)));
            ToolMixSteps.play(mc, steps, "boat", midway, 100, SIDE, BODY, new Act(0, () -> ToolMixSteps.tp(mc, 0.0, 1.0, -14.0)), new Act(60, () -> ToolMixSteps.tp(mc, 0.0, 0.0, 0.0)));
            ToolMixSteps.play(mc, steps, "smother", midway, 130, SIDE, BODY, new Act(0, () -> {
                ToolMixSteps.aimWithOwnEyes(mc);
                DevAutoTest.press(mc.field_1690.field_1886);
                mc.field_1690.field_1886.method_23481(true);
            }), new Act(12, () -> {
                mc.field_1690.field_1886.method_23481(false);
                ToolLookSteps.look(mc, SIDE, BODY);
            }), new Act(55, () -> DevAutoTest.press(mc.field_1690.field_1886)));
        }
        ToolMixSteps.armor(mc, steps);
        ToolMixSteps.views(mc, steps);
        steps.add(new DevAutoTest.Step("tool mix end", 30, () -> {
            ToolArmInput.force(null);
            ToolMixSteps.noCow(mc);
            DevGame.command(mc, "gamemode creative");
            ToolLookSteps.ownEyes(mc);
            mc.field_1690.method_31043(class_5498.field_26665);
            DevGame.hideGui(mc, true);
        }));
        return steps;
    }

    private static void ground(class_310 mc, List<DevAutoTest.Step> steps, String name) {
        steps.add(new DevAutoTest.Step(name, 40, () -> {
            DevGame.command(mc, "clear @s");
            DevGame.command(mc, "gamemode creative");
            DevGame.command(mc, "difficulty peaceful");
            DevGame.command(mc, "time set noon");
            DevGame.resizeWindow(mc, 1280, 720);
            class_2338 at = mc.field_1724.method_24515();
            spot = new class_2338(at.method_10263() - 120, -60, at.method_10260());
            ToolMixSteps.tp(mc, 0.0, 0.0, 0.0);
            PlayerForm form = Forms.get(mc.field_1724.method_5628());
            if (form == null || !form.wanted().swarm()) {
                DevAutoTest.press(KeyBindings.TOGGLE_FORM);
            }
        }));
        steps.add(new DevAutoTest.Step(name + " floor", 20, () -> {
            DevGame.command(mc, String.format("fill %d %d %d %d %d %d minecraft:light_gray_concrete", spot.method_10263() - 10, spot.method_10264() - 1, spot.method_10260() - 22, spot.method_10263() + 10, spot.method_10264() - 1, spot.method_10260() + 30));
            DevGame.command(mc, String.format("fill %d %d %d %d %d %d minecraft:water", spot.method_10263() - 4, spot.method_10264() - 2, spot.method_10260() - 18, spot.method_10263() + 4, spot.method_10264() - 1, spot.method_10260() - 10));
        }));
    }

    private static void play(class_310 mc, List<DevAutoTest.Step> steps, String what, boolean midway, int film, @Nullable class_243 from, @Nullable class_243 to, Act ... acts) {
        String name = what + (midway ? "-midway" : "");
        ToolMixSteps.prepare(mc, steps, name, () -> {
            if (from != null) {
                ToolLookSteps.look(mc, from, to);
            } else {
                ToolLookSteps.ownEyes(mc);
            }
        });
        steps.add(new DevAutoTest.Step("mix " + name + " axe", midway ? 10 : 38, () -> {
            ToolArmInput.force(ArmTool.AXE);
            ToolMixSteps.startWatch();
            if (midway) {
                FilmStrip.film("mix-" + name, FilmStrip.Region.ALL, 66.0f, (float)film / 20.0f);
            }
        }));
        for (int i = 0; i < acts.length; ++i) {
            int next = i + 1 < acts.length ? acts[i + 1].at : film;
            Act act = acts[i];
            boolean first = i == 0;
            steps.add(new DevAutoTest.Step("mix " + name + " act " + i, Math.max(0, next - act.at - 1), () -> {
                if (first && !midway) {
                    FilmStrip.film("mix-" + name, FilmStrip.Region.ALL, 66.0f, (float)film / 20.0f);
                }
                act.run.run();
            }));
        }
        ToolMixSteps.finish(mc, steps, name);
    }

    private static void prepare(class_310 mc, List<DevAutoTest.Step> steps, String name, Runnable view) {
        steps.add(new DevAutoTest.Step("mix " + name, 34, () -> {
            ToolArmInput.force(ArmTool.FIST);
            DevGame.command(mc, "clear @s");
            ToolMixSteps.noCow(mc);
            ToolMixSteps.tp(mc, 0.0, 0.0, 0.0);
            view.run();
            if (name.startsWith("mob") || name.startsWith("smother")) {
                DevGame.command(mc, String.format(Locale.ROOT, "summon minecraft:cow %.1f %d %.1f {NoAI:1b,Silent:1b,Rotation:[90f,0f]}", (double)spot.method_10263() + 0.5, spot.method_10264(), (double)spot.method_10260() + 2.7));
            }
        }));
    }

    private static void finish(class_310 mc, List<DevAutoTest.Step> steps, String name) {
        steps.add(new DevAutoTest.Step("mix " + name + " over", 40, () -> {
            Swarm swarm;
            PlayerForm form = Forms.get(mc.field_1724.method_5628());
            Swarm swarm2 = swarm = form != null ? form.swarm() : null;
            if (swarm == null || !swarm.toolArm().formed()) {
                DevAutoTest.fail("the tool did not come back after it all (" + name + ")");
            }
            ToolArmInput.force(ArmTool.FIST);
        }));
        steps.add(new DevAutoTest.Step("mix " + name + " checks", 0, () -> {
            Swarm swarm;
            watching = false;
            PlayerForm form = Forms.get(mc.field_1724.method_5628());
            Swarm swarm2 = swarm = form != null ? form.swarm() : null;
            if (swarm == null) {
                DevAutoTest.fail("no swarm (" + name + ")");
                return;
            }
            float worst = 0.0f;
            int hidden = 0;
            for (int k = 0; k < swarm.size; ++k) {
                float dx = swarm.px[k] - form.body().cx[k];
                float dy = swarm.py[k] - form.body().cy[k];
                float dz = swarm.pz[k] - form.body().cz[k];
                worst = Math.max(worst, (float)Math.sqrt(dx * dx + dy * dy + dz * dz));
                if (!swarm.toolArm().hides(k) && !(swarm.scale[k] < 0.5f)) continue;
                ++hidden;
            }
            DevAutoTest.log(String.format(Locale.ROOT, "tool mix, %s: longest return %.1f ticks, %.1f with the body taken, %d voxels (%d before), farthest %.3f, %d hidden", name, Float.valueOf(longestLeft), Float.valueOf(longestTaken), swarm.size, voxels, Float.valueOf(worst), hidden));
            if (longestLeft > 24.0f) {
                DevAutoTest.fail("a tool was left behind (" + name + ")");
            }
            if (longestTaken > 9.0f) {
                DevAutoTest.fail("the tool stayed out while the body was taken (" + name + ")");
            }
            if (swarm.size != voxels) {
                DevAutoTest.fail("the body does not have the voxels it had (" + name + ")");
            }
            if (worst > 0.3f) {
                DevAutoTest.fail("a voxel stayed away from its place (" + name + ")");
            }
            if (hidden > 0) {
                DevAutoTest.fail("a hole in the body (" + name + ")");
            }
        }));
    }

    private static void startWatch() {
        PlayerForm form = Forms.get(class_310.method_1551().field_1724.method_5628());
        voxels = form != null && form.swarm() != null ? form.swarm().size : 0;
        watching = true;
        longestTaken = 0.0f;
        takenTicks = 0.0f;
        longestLeft = 0.0f;
        leftTicks = 0.0f;
    }

    private static void fallFirstPerson(class_310 mc, List<DevAutoTest.Step> steps) {
        String name = "fall-25-first";
        ToolMixSteps.prepare(mc, steps, name, () -> {
            ToolLookSteps.ownEyes(mc);
            mc.field_1724.method_36457(25.0f);
        });
        steps.add(new DevAutoTest.Step("mix " + name + " axe", 38, () -> {
            ToolArmInput.force(ArmTool.AXE);
            ToolMixSteps.startWatch();
        }));
        steps.add(new DevAutoTest.Step("mix " + name + " fall", 170, () -> {
            FilmStrip.film("mix-" + name, FilmStrip.Region.ALL, 66.0f, 8.5f);
            ToolMixSteps.lift(mc, 25);
        }));
        ToolMixSteps.finish(mc, steps, name);
    }

    private static void armor(class_310 mc, List<DevAutoTest.Step> steps) {
        String[][] pieces;
        for (String[] piece : pieces = new String[][]{{"iron", "iron_chestplate"}, {"leather", "leather_chestplate"}, {"trim", "netherite_chestplate[minecraft:trim={pattern:\"minecraft:coast\",material:\"minecraft:gold\"}]"}}) {
            String name = "armor-" + piece[0];
            steps.add(new DevAutoTest.Step("mix " + name, 40, () -> {
                ToolArmInput.force(ArmTool.FIST);
                ToolMixSteps.tp(mc, 0.0, 0.0, 0.0);
                DevGame.command(mc, "item replace entity @s armor.chest with minecraft:" + piece[1]);
                ToolLookSteps.look(mc, new class_243(-1.3, 1.2, 1.4), new class_243(-0.3, 0.8, 0.1));
            }));
            steps.add(new DevAutoTest.Step("mix " + name + " arm", 1, () -> DevAutoTest.shot(mc, "290-" + name + "-arm")));
            steps.add(new DevAutoTest.Step("mix " + name + " axe", 42, () -> {
                ToolArmInput.force(ArmTool.AXE);
                FilmStrip.film("mix-" + name, FilmStrip.Region.ALL, 66.0f, 1.8f);
            }));
            steps.add(new DevAutoTest.Step("mix " + name + " front", 2, () -> DevAutoTest.shot(mc, "290-" + name + "-front")));
            steps.add(new DevAutoTest.Step("mix " + name + " behind view", 4, () -> ToolLookSteps.look(mc, new class_243(-1.6, 1.3, -1.2), new class_243(-0.3, 0.8, 0.1))));
            steps.add(new DevAutoTest.Step("mix " + name + " behind", 2, () -> DevAutoTest.shot(mc, "290-" + name + "-behind")));
        }
        steps.add(new DevAutoTest.Step("mix armor off", 30, () -> {
            DevGame.command(mc, "clear @s");
            ToolArmInput.force(ArmTool.FIST);
        }));
    }

    private static void views(class_310 mc, List<DevAutoTest.Step> steps) {
        ToolMixSteps.prepare(mc, steps, "views", () -> ToolLookSteps.ownEyes(mc));
        steps.add(new DevAutoTest.Step("mix views axe", 9, () -> {
            ToolMixSteps.startWatch();
            FilmStrip.film("mix-views", FilmStrip.Region.ALL, 50.0f, 5.0f);
            ToolArmInput.force(ArmTool.AXE);
        }));
        steps.add(new DevAutoTest.Step("mix views front", 9, () -> mc.field_1690.method_31043(class_5498.field_26666)));
        steps.add(new DevAutoTest.Step("mix views first", 30, () -> mc.field_1690.method_31043(class_5498.field_26664)));
        steps.add(new DevAutoTest.Step("mix views front formed", 5, () -> mc.field_1690.method_31043(class_5498.field_26666)));
        steps.add(new DevAutoTest.Step("mix views sword", 9, () -> ToolArmInput.force(ArmTool.SWORD)));
        steps.add(new DevAutoTest.Step("mix views first again", 25, () -> mc.field_1690.method_31043(class_5498.field_26664)));
        ToolMixSteps.finish(mc, steps, "views");
    }

    private static void aimWithOwnEyes(class_310 mc) {
        ToolLookSteps.ownEyes(mc);
        mc.field_1690.method_31043(class_5498.field_26666);
        mc.field_1724.method_36456(0.0f);
        mc.field_1724.method_36457(20.0f);
    }

    private static void lift(class_310 mc, int height) {
        mc.field_1724.method_31549().field_7479 = false;
        ToolMixSteps.tp(mc, 0.0, height, 0.0);
    }

    private static void tp(class_310 mc, double dx, double dy, double dz) {
        DevGame.command(mc, String.format(Locale.ROOT, "tp @s %.1f %.1f %.1f 0 0", (double)spot.method_10263() + 0.5 + dx, (double)spot.method_10264() + dy, (double)spot.method_10260() + 0.5 + dz));
    }

    private static void noCow(class_310 mc) {
        DevGame.command(mc, "tp @e[type=minecraft:cow] ~ ~-400 ~");
    }

    private static class_1309 nearest(class_310 mc) {
        return mc.field_1687.method_8390(class_1309.class, new class_238(spot).method_1014(6.0), e -> !(e instanceof class_1657)).stream().findFirst().orElse(null);
    }

    private record Act(int at, Runnable run) {
    }
}

