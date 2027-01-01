/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1297
 *  net.minecraft.class_1309
 *  net.minecraft.class_1657
 *  net.minecraft.class_1671
 *  net.minecraft.class_1799
 *  net.minecraft.class_1802
 *  net.minecraft.class_1935
 *  net.minecraft.class_1937
 *  net.minecraft.class_2338
 *  net.minecraft.class_243
 *  net.minecraft.class_2902$class_2903
 *  net.minecraft.class_310
 *  net.minecraft.class_3222
 *  net.minecraft.class_5498
 */
package fr.skindeep.client.dev;

import fr.skindeep.client.KeyBindings;
import fr.skindeep.client.dev.AutoTestChecks;
import fr.skindeep.client.dev.DevAutoTest;
import fr.skindeep.client.dev.DevGame;
import fr.skindeep.client.form.AscensionStages;
import fr.skindeep.client.form.Forms;
import fr.skindeep.client.form.PlayerForm;
import fr.skindeep.client.render.mc26.HeavenSky;
import fr.skindeep.client.swarm.Swarm;
import fr.skindeep.power.SwarmTransfer;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.class_1297;
import net.minecraft.class_1309;
import net.minecraft.class_1657;
import net.minecraft.class_1671;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_1935;
import net.minecraft.class_1937;
import net.minecraft.class_2338;
import net.minecraft.class_243;
import net.minecraft.class_2902;
import net.minecraft.class_310;
import net.minecraft.class_3222;
import net.minecraft.class_5498;

final class WingSteps {
    private static final int ROCKETS = 24;
    private static final int ROCKET_EVERY = 8;
    private static float worstFar = 0.0f;
    private static int worstBad = 0;
    private static double startX;
    private static double startZ;
    private static float strayed;
    private static float maxLift;
    private static float maxBeam;
    private static float maxHalo;
    private static float maxDark;
    private static float haloGapMin;
    private static float haloGapMax;
    private static final float[] ASCENSION_SHOTS;
    private static final int GLIDE_WATCH = 90;
    private static class_243 glideTarget;
    private static int glideFewest;
    private static float glideFarthest;
    private static class_243 glidePlatform;
    private static double glideGroundX;
    private static double glideGroundZ;
    private static int glideGroundY;
    private static boolean watching;

    private WingSteps() {
    }

    static List<DevAutoTest.Step> steps(class_310 mc) {
        ArrayList<DevAutoTest.Step> steps = new ArrayList<DevAutoTest.Step>();
        WingSteps.ascension(mc, steps);
        steps.add(new DevAutoTest.Step("wings", 50, () -> {
            mc.field_1690.method_31043(class_5498.field_26665);
            DevGame.command(mc, "item replace entity @s armor.chest with minecraft:elytra");
            DevGame.command(mc, "tp @s ~ ~200 ~");
        }));
        steps.add(new DevAutoTest.Step("wings formed", 4, () -> {
            WingSteps.report(mc, "wings formed");
            DevAutoTest.shot(mc, "100-wings");
        }));
        steps.add(new DevAutoTest.Step("wings glide", 10, () -> {
            mc.field_1724.method_36457(-20.0f);
            class_3222 server = AutoTestChecks.serverPlayer(mc);
            if (server != null) {
                mc.method_1576().execute(() -> ((class_3222)server).method_23669());
            }
        }));
        for (int i = 0; i < 24; ++i) {
            int n = i;
            steps.add(new DevAutoTest.Step("wings rocket " + i, 8, () -> {
                mc.field_1724.method_36457(-20.0f);
                class_3222 server = AutoTestChecks.serverPlayer(mc);
                if (server != null) {
                    mc.method_1576().execute(() -> server.method_51469().method_8649((class_1297)new class_1671((class_1937)server.method_51469(), new class_1799((class_1935)class_1802.field_8639), (class_1309)server)));
                }
                WingSteps.report(mc, "rocket " + n);
                if (n % 6 == 5) {
                    DevAutoTest.shot(mc, "101-wings-rocket-" + n);
                }
            }));
        }
        steps.add(new DevAutoTest.Step("wings after the rockets", 2, () -> {
            DevAutoTest.log(String.format(Locale.ROOT, "wings rockets: farthest mean distance %.2f, at most %d voxels not finite", Float.valueOf(worstFar), worstBad));
            if (worstBad > 0) {
                DevAutoTest.fail("voxels with no position (NaN) during the rocket burst");
            }
            if (worstFar > 3.0f) {
                DevAutoTest.fail("the swarm was lost far from the player during the rocket burst");
            }
        }));
        steps.add(new DevAutoTest.Step("wings wall", 4, () -> {
            DevGame.command(mc, "kill @e[type=minecraft:firework_rocket]");
            int x = mc.field_1724.method_31477();
            int y = mc.field_1724.method_31478();
            int z = mc.field_1724.method_31479();
            DevGame.command(mc, String.format("fill %d %d %d %d %d %d minecraft:air", x - 2, y - 5, z - 6, x + 5, y + 5, z + 6));
            DevGame.command(mc, String.format("fill %d %d %d %d %d %d minecraft:stone", x + 6, y - 5, z - 6, x + 6, y + 5, z + 6));
            DevGame.command(mc, String.format(Locale.ROOT, "tp @s %.1f %d %.1f -90 0", (double)x + 0.5, y, (double)z + 0.5));
            class_3222 server = AutoTestChecks.serverPlayer(mc);
            if (server != null) {
                mc.method_1576().execute(() -> ((class_3222)server).method_23669());
            }
        }));
        steps.add(new DevAutoTest.Step("wings wall crash", 2, () -> WingSteps.crashToward(mc, 1.6, 0.0)));
        steps.add(new DevAutoTest.Step("wings wall crashed", 5, () -> DevAutoTest.shot(mc, "102-wings-wall-crash")));
        steps.add(new DevAutoTest.Step("wings wall spread", 10, () -> {
            DevAutoTest.shot(mc, "102b-wings-wall-crash");
            WingSteps.checkCrash(mc, "wall crash", 0.3f);
        }));
        steps.add(new DevAutoTest.Step("wings dive", 4, () -> {
            int x = mc.field_1724.method_31477() - 20;
            int z = mc.field_1724.method_31479();
            int ground = mc.field_1724.method_73183().method_8624(class_2902.class_2903.field_13197, x, z);
            DevGame.command(mc, String.format(Locale.ROOT, "tp @s %.1f %d %.1f -90 60", (double)x + 0.5, ground + 24, (double)z + 0.5));
            class_3222 server = AutoTestChecks.serverPlayer(mc);
            if (server != null) {
                mc.method_1576().execute(() -> ((class_3222)server).method_23669());
            }
        }));
        steps.add(new DevAutoTest.Step("wings dive down", 14, () -> WingSteps.crashToward(mc, 0.3, -2.2)));
        steps.add(new DevAutoTest.Step("wings dive crashed", 4, () -> DevAutoTest.shot(mc, "103-wings-dive-crash")));
        steps.add(new DevAutoTest.Step("wings dive spread", 10, () -> {
            DevAutoTest.shot(mc, "103b-wings-dive-crash");
            WingSteps.checkCrash(mc, "dive crash", 0.3f);
        }));
        WingSteps.glideChanges(mc, steps);
        return steps;
    }

    private static void glideChanges(class_310 mc, List<DevAutoTest.Step> steps) {
        steps.add(new DevAutoTest.Step("glide morph", 40, () -> {
            glideGroundX = mc.field_1724.method_23317();
            glideGroundY = mc.field_1724.method_31478();
            glideGroundZ = mc.field_1724.method_23321();
            DevGame.command(mc, "kill @e[type=minecraft:firework_rocket]");
            mc.field_1690.method_31043(class_5498.field_26665);
            DevGame.command(mc, "item replace entity @s armor.chest with minecraft:elytra");
            DevGame.command(mc, "item replace entity @s weapon.mainhand with minecraft:firework_rocket 64");
            WingSteps.setSwarm(mc, false);
        }));
        steps.add(new DevAutoTest.Step("glide morph human", 40, () -> WingSteps.setSwarm(mc, false)));
        steps.add(new DevAutoTest.Step("glide morph up", 3, () -> {
            if (WingSteps.wantsSwarm(mc)) {
                DevAutoTest.fail("glide morph: the power could not be turned off");
            }
            DevGame.command(mc, String.format(Locale.ROOT, "tp @s %.1f %.1f %.1f -90 -20", mc.field_1724.method_23317(), mc.field_1724.method_23318() + 100.0, mc.field_1724.method_23321()));
        }));
        steps.add(new DevAutoTest.Step("glide morph glide", 4, () -> WingSteps.startGlide(mc)));
        steps.add(new DevAutoTest.Step("glide morph rocket", 4, () -> {
            DevAutoTest.log("glide morph: gliding " + mc.field_1724.method_6128() + ", holding " + String.valueOf(mc.field_1724.method_6047()));
            DevAutoTest.press(mc.field_1690.field_1904);
        }));
        steps.add(new DevAutoTest.Step("glide morph toggle", 0, () -> {
            DevAutoTest.log(String.format(Locale.ROOT, "glide morph: speed %.1f b/s", mc.field_1724.method_18798().method_1033() * 20.0));
            DevAutoTest.press(KeyBindings.TOGGLE_FORM);
            DevAutoTest.press(mc.field_1690.field_1904);
        }));
        WingSteps.watchGlide(mc, steps, "glide morph", "120-glide-morph");
        steps.add(new DevAutoTest.Step("glide transfer", 40, () -> {
            DevGame.command(mc, "kill @e[type=minecraft:firework_rocket]");
            mc.field_1690.method_31043(class_5498.field_26665);
            DevGame.command(mc, "item replace entity @s armor.chest with minecraft:elytra");
            DevGame.command(mc, "item replace entity @s weapon.mainhand with minecraft:firework_rocket 64");
            WingSteps.setSwarm(mc, true);
        }));
        steps.add(new DevAutoTest.Step("glide transfer up", 3, () -> {
            if (!WingSteps.wantsSwarm(mc)) {
                DevAutoTest.fail("glide transfer: the power could not be turned on");
            }
            int x = mc.field_1724.method_31477();
            int z = mc.field_1724.method_31479();
            int ground = mc.field_1724.method_73183().method_8624(class_2902.class_2903.field_13197, x, z);
            DevGame.command(mc, String.format(Locale.ROOT, "tp @s %.1f %d %.1f -90 -10", (double)x + 0.5, ground + 100, (double)z + 0.5));
        }));
        steps.add(new DevAutoTest.Step("glide transfer glide", 4, () -> WingSteps.startGlide(mc)));
        steps.add(new DevAutoTest.Step("glide transfer rocket", 6, () -> DevAutoTest.press(mc.field_1690.field_1904)));
        steps.add(new DevAutoTest.Step("glide transfer aim", 3, () -> {
            int x = mc.field_1724.method_31477() + 24;
            int y = mc.field_1724.method_31478() - 20;
            int z = mc.field_1724.method_31479();
            DevGame.command(mc, String.format("fill %d %d %d %d %d %d minecraft:stone", x - 4, y, z - 4, x + 4, y, z + 4));
            glidePlatform = new class_243((double)x + 0.5, (double)(y + 1), (double)z + 0.5);
            WingSteps.lookAt(mc, glidePlatform);
            PlayerForm form = Forms.get(mc.field_1724.method_5628());
            DevAutoTest.log("glide transfer: gliding " + mc.field_1724.method_6128() + ", swarm " + (form != null && form.wanted().swarm()) + ", wings " + (form != null && form.swarm() != null && form.swarm().wingsActive()));
            DevAutoTest.press(KeyBindings.TRANSFER);
        }));
        steps.add(new DevAutoTest.Step("glide transfer go", 0, () -> {
            WingSteps.lookAt(mc, glidePlatform);
            glideTarget = SwarmTransfer.findDestination((class_1657)mc.field_1724, 1.0f);
            DevAutoTest.log("glide transfer target: " + String.valueOf(glideTarget) + ", speed " + String.format(Locale.ROOT, "%.1f b/s", mc.field_1724.method_18798().method_1033() * 20.0));
            DevAutoTest.press(KeyBindings.TRANSFER);
        }));
        WingSteps.watchGlide(mc, steps, "glide transfer", "121-glide-transfer");
        steps.add(new DevAutoTest.Step("glide transfer moved", 0, () -> {
            DevAutoTest.log(String.format(Locale.ROOT, "glide transfer: ended %.2f blocks from its destination", glideTarget == null ? -1.0 : mc.field_1724.method_73189().method_1022(glideTarget)));
            if (glideTarget == null || Math.abs(WingSteps.glideTarget.field_1351 - WingSteps.glidePlatform.field_1351) > 0.5) {
                DevAutoTest.fail("glide transfer: the destination is not the platform");
            }
            if (glideTarget == null || mc.field_1724.method_73189().method_1022(glideTarget) > 0.5) {
                DevAutoTest.fail("glide transfer: the player was not moved to the destination");
            }
        }));
        steps.add(new DevAutoTest.Step("glide over", 30, () -> {
            DevGame.command(mc, "kill @e[type=minecraft:firework_rocket]");
            DevGame.command(mc, "item replace entity @s weapon.mainhand with minecraft:air");
            DevGame.command(mc, String.format(Locale.ROOT, "tp @s %.1f %d %.1f", glideGroundX, glideGroundY, glideGroundZ));
        }));
    }

    private static void lookAt(class_310 mc, class_243 at) {
        class_243 d = at.method_1020(mc.field_1724.method_33571());
        mc.field_1724.method_36456((float)Math.toDegrees(Math.atan2(-d.field_1352, d.field_1350)));
        mc.field_1724.method_36457((float)Math.toDegrees(-Math.atan2(d.field_1351, Math.sqrt(d.field_1352 * d.field_1352 + d.field_1350 * d.field_1350))));
    }

    private static void startGlide(class_310 mc) {
        class_3222 server = AutoTestChecks.serverPlayer(mc);
        if (server != null) {
            mc.method_1576().execute(() -> ((class_3222)server).method_23669());
        }
    }

    private static boolean wantsSwarm(class_310 mc) {
        PlayerForm form = Forms.get(mc.field_1724.method_5628());
        return form != null && form.wanted().swarm();
    }

    private static void setSwarm(class_310 mc, boolean on) {
        boolean was = WingSteps.wantsSwarm(mc);
        DevAutoTest.log("power " + (was ? "on" : "off") + ", wanted " + (on ? "on" : "off"));
        if (was != on) {
            DevAutoTest.press(KeyBindings.TOGGLE_FORM);
        }
    }

    private static void watchGlide(class_310 mc, List<DevAutoTest.Step> steps, String what, String shotName) {
        steps.add(new DevAutoTest.Step(what + " watch", 0, () -> {
            glideFewest = Integer.MAX_VALUE;
            glideFarthest = 0.0f;
        }));
        for (int i = 0; i < 90; ++i) {
            int n = i;
            steps.add(new DevAutoTest.Step(what + " tick " + i, 1, () -> {
                PlayerForm form = Forms.get(mc.field_1724.method_5628());
                Swarm swarm = form != null ? form.drawSwarm() : null;
                boolean hidden = form != null && form.hidesModel();
                int drawn = 0;
                int bad = 0;
                double sum = 0.0;
                if (swarm != null && form.isVisible()) {
                    for (int k = 0; k < swarm.size; ++k) {
                        float x = swarm.px[k];
                        float y = swarm.py[k];
                        float z = swarm.pz[k];
                        if (!(Float.isFinite(x) && Float.isFinite(y) && Float.isFinite(z))) {
                            ++bad;
                            continue;
                        }
                        if (swarm.scale[k] > 0.05f) {
                            ++drawn;
                        }
                        sum += Math.sqrt((double)(x * x) + ((double)y - 0.9) * ((double)y - 0.9) + (double)(z * z));
                    }
                }
                float mean = (float)(sum / (double)Math.max(1, drawn));
                if (hidden && !form.isMobSolid() && !form.isSolidBlock()) {
                    glideFewest = Math.min(glideFewest, drawn);
                    if (swarm == null || !swarm.flying()) {
                        glideFarthest = Math.max(glideFarthest, mean);
                    }
                }
                DevAutoTest.log(String.format(Locale.ROOT, "%s %d: phase %s, model hidden %s, swarm %s, drawn %d, not finite %d, mean distance %.2f, gliding %s, at %.1f %.1f %.1f", what, n, form != null ? form.phase() : "none", hidden, swarm != null ? swarm.size : -1, drawn, bad, Float.valueOf(mean), mc.field_1724.method_6128(), mc.field_1724.method_23317(), mc.field_1724.method_23318(), mc.field_1724.method_23321()));
                if (n % 15 == 4) {
                    DevAutoTest.shot(mc, String.format(Locale.ROOT, "%s-%02d", shotName, n));
                }
            }));
        }
        steps.add(new DevAutoTest.Step(what + " verdict", 2, () -> {
            DevAutoTest.log(String.format(Locale.ROOT, "%s: fewest voxels drawn %d, farthest mean distance %.2f", what, glideFewest, Float.valueOf(glideFarthest)));
            if (glideFewest == Integer.MAX_VALUE) {
                DevAutoTest.fail(what + ": the player never turned into a swarm");
            } else if (glideFewest < 200) {
                DevAutoTest.fail(what + ": the player vanished (model hidden, " + glideFewest + " voxels drawn)");
            }
            if (glideFarthest > 3.0f) {
                DevAutoTest.fail(what + ": the voxels were lost far from the player");
            }
        }));
    }

    private static void ascension(class_310 mc, List<DevAutoTest.Step> steps) {
        steps.add(new DevAutoTest.Step("ascension", 40, () -> {
            DevGame.command(mc, "clear @s");
            DevGame.command(mc, "gamemode creative");
            DevGame.command(mc, "time set noon");
            DevGame.command(mc, "weather clear");
            mc.field_1690.method_31043(class_5498.field_26665);
            class_2338 at = mc.field_1724.method_24515();
            class_2338 spot = new class_2338(at.method_10263() - 140, at.method_10264(), at.method_10260());
            DevGame.command(mc, String.format("fill %d %d %d %d %d %d minecraft:air", spot.method_10263() - 10, spot.method_10264(), spot.method_10260() - 10, spot.method_10263() + 10, spot.method_10264() + 12, spot.method_10260() + 10));
            DevGame.command(mc, String.format(Locale.ROOT, "tp @s %.1f %d %.1f 90 -28", (double)spot.method_10263() + 0.5, spot.method_10264(), (double)spot.method_10260() + 0.5));
            PlayerForm form = Forms.get(mc.field_1724.method_5628());
            if (form == null || !form.wanted().swarm()) {
                DevAutoTest.press(KeyBindings.TOGGLE_FORM);
            }
        }));
        steps.add(new DevAutoTest.Step("ascension elytra", 4, () -> {
            startX = mc.field_1724.method_23317();
            startZ = mc.field_1724.method_23321();
            maxDark = 0.0f;
            maxHalo = 0.0f;
            maxBeam = 0.0f;
            maxLift = 0.0f;
            strayed = 0.0f;
            haloGapMin = Float.MAX_VALUE;
            haloGapMax = 0.0f;
            watching = true;
            DevGame.command(mc, "item replace entity @s armor.chest with minecraft:elytra");
        }));
        steps.add(new DevAutoTest.Step("ascension started", 0, () -> {
            AscensionStages a = WingSteps.ascension(mc);
            if (a == null || !a.active()) {
                DevAutoTest.fail("the ascension did not start when the elytra were put on as a swarm");
            }
        }));
        float previous = 0.1f;
        for (int i = 0; i < ASCENSION_SHOTS.length; ++i) {
            float at = ASCENSION_SHOTS[i];
            int wait = Math.max(1, Math.round((at - previous) * 20.0f));
            previous = at;
            int n = i;
            steps.add(new DevAutoTest.Step("ascension wait " + i, wait - 1, () -> {}));
            steps.add(new DevAutoTest.Step("ascension " + i, 0, () -> {
                WingSteps.watch(mc);
                AscensionStages a = WingSteps.ascension(mc);
                DevAutoTest.log(String.format(Locale.ROOT, "ascension %.1f s: age %.2f, dark %.2f, clouds %.2f, hole %.2f, light %.2f (down %.2f), lift %.2f, halo %.2f, strayed %.3f", Float.valueOf(at), Float.valueOf(a != null ? a.age() : -1.0f), Float.valueOf(a != null ? a.darkness() : 0.0f), Float.valueOf(a != null ? a.clouds() : 0.0f), Float.valueOf(a != null ? a.holeOpen() : 0.0f), Float.valueOf(a != null ? a.beam() : 0.0f), Float.valueOf(a != null ? a.beamReach() : 0.0f), Float.valueOf(a != null ? a.lift() : 0.0f), Float.valueOf(a != null ? a.halo() : 0.0f), Float.valueOf(strayed)));
                DevAutoTest.shot(mc, String.format(Locale.ROOT, "110-ascension-%02d", n));
            }));
        }
        steps.add(new DevAutoTest.Step("ascension checks", 2, () -> {
            watching = false;
            AscensionStages a = WingSteps.ascension(mc);
            PlayerForm form = Forms.get(mc.field_1724.method_5628());
            Swarm swarm = form != null ? form.swarm() : null;
            DevAutoTest.log(String.format(Locale.ROOT, "ascension: most lift %.2f, light %.2f, halo %.2f, dark %.2f; strayed %.3f; sky drawn %d frames", Float.valueOf(maxLift), Float.valueOf(maxBeam), Float.valueOf(maxHalo), Float.valueOf(maxDark), Float.valueOf(strayed), WingSteps.skyFrames()));
            if (maxLift < 2.08f) {
                DevAutoTest.fail("the body did not rise into the light");
            }
            if (maxBeam < 0.9f || maxHalo < 0.9f || maxDark < 0.9f) {
                DevAutoTest.fail("a part of the ascension did not play fully");
            }
            if (strayed > 0.05f) {
                DevAutoTest.fail("the player moved during the ascension");
            }
            DevAutoTest.log(String.format(Locale.ROOT, "ascension halo above the head: %.2f to %.2f", Float.valueOf(haloGapMin), Float.valueOf(haloGapMax)));
            if (haloGapMin < 0.1f) {
                DevAutoTest.fail("the halo went into the head");
            }
            if (haloGapMax - haloGapMin > 0.08f) {
                DevAutoTest.fail("the halo did not stay at the same height above the head");
            }
            if (a != null && a.active()) {
                DevAutoTest.fail("the ascension did not end");
            }
            if (swarm == null || !swarm.wingsActive()) {
                DevAutoTest.fail("the wings were not formed after the ascension");
            }
            if (WingSteps.skyFrames() == 0) {
                DevAutoTest.fail("the ascension's sky was never drawn");
            }
        }));
        steps.add(new DevAutoTest.Step("ascension again", 30, () -> DevGame.command(mc, "item replace entity @s armor.chest with minecraft:air")));
        steps.add(new DevAutoTest.Step("ascension from below", 60, () -> {
            mc.field_1690.method_31043(class_5498.field_26664);
            mc.field_1724.method_36457(-65.0f);
            DevGame.command(mc, "item replace entity @s armor.chest with minecraft:elytra");
        }));
        steps.add(new DevAutoTest.Step("ascension from below shot", 140, () -> DevAutoTest.shot(mc, "111-ascension-up")));
        steps.add(new DevAutoTest.Step("ascension over", 2, () -> {
            mc.field_1690.method_31043(class_5498.field_26665);
            mc.field_1724.method_36457(-18.0f);
        }));
    }

    private static int skyFrames() {
        return HeavenSky.drawnFrames();
    }

    private static AscensionStages ascension(class_310 mc) {
        PlayerForm form = Forms.get(mc.field_1724.method_5628());
        return form != null ? form.ascension() : null;
    }

    static void track(class_310 mc) {
        if (watching) {
            WingSteps.watch(mc);
        }
    }

    private static void watch(class_310 mc) {
        Swarm swarm;
        AscensionStages a = WingSteps.ascension(mc);
        if (a == null) {
            return;
        }
        maxLift = Math.max(maxLift, a.lift());
        maxBeam = Math.max(maxBeam, a.beam());
        maxHalo = Math.max(maxHalo, a.halo());
        maxDark = Math.max(maxDark, a.darkness());
        PlayerForm form = Forms.get(mc.field_1724.method_5628());
        Swarm swarm2 = swarm = form != null ? form.swarm() : null;
        if (a.halo() > 0.9f && swarm != null) {
            float top = -3.4028235E38f;
            for (int k = 0; k < swarm.size && k < form.body().count; ++k) {
                if (!(form.body().cy[k] >= 1.55f) || swarm.wingLook(k) || !(swarm.wingShare[k] <= 0.0f)) continue;
                top = Math.max(top, swarm.py[k]);
            }
            float[] lag = new float[3];
            form.headLag(lag);
            float gap = lag[1] + a.lift() + 2.2f - top;
            haloGapMin = Math.min(haloGapMin, gap);
            haloGapMax = Math.max(haloGapMax, gap);
        }
        double dx = mc.field_1724.method_23317() - startX;
        double dz = mc.field_1724.method_23321() - startZ;
        strayed = Math.max(strayed, (float)Math.sqrt(dx * dx + dz * dz));
    }

    private static void crashToward(class_310 mc, double speedX, double speedY) {
        mc.field_1724.method_36456(-90.0f);
        mc.field_1724.method_18800(speedX, speedY, 0.0);
        DevAutoTest.log(String.format(Locale.ROOT, "wings crash: gliding %s, launched at %.1f b/s", mc.field_1724.method_6128(), Math.sqrt(speedX * speedX + speedY * speedY) * 20.0));
    }

    private static void checkCrash(class_310 mc, String when, float min) {
        PlayerForm form = Forms.get(mc.field_1724.method_5628());
        Swarm swarm = form != null ? form.drawSwarm() : null;
        boolean spread = swarm != null && swarm.impactActive();
        DevAutoTest.log(String.format(Locale.ROOT, "wings %s: hard landing in progress %s, spill level %.2f", when, spread, Float.valueOf(spread ? swarm.spillLevel() : 0.0f)));
        AutoTestChecks.checkImpact(mc, min, 1.0f, "wings " + when);
        if (!spread) {
            DevAutoTest.fail("the " + when + " with the elytra did not break the body apart");
        }
    }

    private static void report(class_310 mc, String when) {
        Swarm swarm;
        PlayerForm form = Forms.get(mc.field_1724.method_5628());
        Swarm swarm2 = swarm = form != null ? form.drawSwarm() : null;
        if (swarm == null) {
            DevAutoTest.log("wings " + when + ": no swarm");
            return;
        }
        int bad = 0;
        int far = 0;
        int feathers = 0;
        double sum = 0.0;
        double max = 0.0;
        for (int k = 0; k < swarm.size; ++k) {
            float x = swarm.px[k];
            float y = swarm.py[k];
            float z = swarm.pz[k];
            if (!(Float.isFinite(x) && Float.isFinite(y) && Float.isFinite(z))) {
                ++bad;
                continue;
            }
            if (swarm.wingLook(k)) {
                ++feathers;
            }
            double d = Math.sqrt((double)(x * x) + ((double)y - 0.9) * ((double)y - 0.9) + (double)(z * z));
            sum += d;
            max = Math.max(max, d);
            if (!(d > 3.0)) continue;
            ++far;
        }
        float mean = (float)(sum / (double)Math.max(1, swarm.size - bad));
        worstFar = Math.max(worstFar, mean);
        worstBad = Math.max(worstBad, bad);
        class_243 v = mc.field_1724.method_18798();
        DevAutoTest.log(String.format(Locale.ROOT, "wings %s: speed %.1f b/s, gliding %s, voxels %d (feathers %d), not finite %d, mean distance %.2f, max %.2f, beyond 3 blocks %d, projectiles parted %d", when, v.method_1033() * 20.0, mc.field_1724.method_6128(), swarm.size, feathers, bad, Float.valueOf(mean), max, far, form.projectilesInReach()));
    }

    static {
        ASCENSION_SHOTS = new float[]{0.9f, 1.9f, 2.6f, 3.5f, 4.6f, 5.3f, 6.0f, 6.9f, 7.8f, 9.4f};
    }
}

