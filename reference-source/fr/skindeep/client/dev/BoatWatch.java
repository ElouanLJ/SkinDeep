/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1657
 *  net.minecraft.class_1922
 *  net.minecraft.class_243
 *  net.minecraft.class_310
 *  net.minecraft.class_3532
 *  net.minecraft.class_4184
 *  net.minecraft.class_746
 */
package fr.skindeep.client.dev;

import fr.skindeep.client.dev.DevAutoTest;
import fr.skindeep.client.form.Forms;
import fr.skindeep.client.form.PlayerForm;
import fr.skindeep.client.swarm.Swarm;
import fr.skindeep.mixin.client.CameraAccess;
import fr.skindeep.power.SwarmBoat;
import fr.skindeep.power.WaterWalk;
import net.minecraft.class_1657;
import net.minecraft.class_1922;
import net.minecraft.class_243;
import net.minecraft.class_310;
import net.minecraft.class_3532;
import net.minecraft.class_4184;
import net.minecraft.class_746;

public final class BoatWatch {
    static boolean eyeWatch;
    static float eyeMax;
    private static int eyeTicks;
    static boolean mountWatch;
    private static int ridingTicks;
    private static float pulledBack;
    private static int vanillaBoatFrames;
    private static float boatTurn;
    private static float lastBoatYaw;
    private static float slowestStep;
    private static class_243 lastPos;
    private static class_243 lastStep;
    static boolean discWatch;
    private static float discOffset;
    private static float discSink;
    private static float discSpread;
    private static float discSpreadMax;
    private static int discTicks;
    private static int boatSettled;
    private static float rowed;
    private static float lastRow;
    private static float paddleLow;
    private static float paddleHigh;

    private BoatWatch() {
    }

    public static void vanillaBoatDrawn() {
        ++vanillaBoatFrames;
    }

    static void trackMount(class_310 mc) {
        if (!mountWatch) {
            return;
        }
        class_746 player = mc.field_1724;
        if (SwarmBoat.rides((class_1657)player) && ++ridingTicks > 5) {
            mountWatch = false;
            return;
        }
        PlayerForm form = Forms.get(player.method_5628());
        if (form != null && form.swarm() != null && form.waterBlend() >= 1.0f) {
            float yaw = form.swarm().boatYaw() * 57.295776f;
            if (!Float.isNaN(lastBoatYaw)) {
                boatTurn = Math.max(boatTurn, Math.abs(class_3532.method_15393((float)(yaw - lastBoatYaw))));
            }
            lastBoatYaw = yaw;
        }
        class_243 pos = player.method_73189();
        if (lastPos != null) {
            class_243 step = pos.method_1020(lastPos).method_18805(1.0, 0.0, 1.0);
            if (lastStep != null && lastStep.method_1033() > 0.05) {
                double along = step.method_1026(lastStep) / lastStep.method_1033();
                pulledBack = Math.max(pulledBack, (float)(-along));
                if (player.method_5765()) {
                    slowestStep = Math.min(slowestStep, (float)(along / lastStep.method_1033()));
                }
            }
            lastStep = step;
        }
        lastPos = pos;
    }

    static void trackEyes(class_310 mc) {
        boolean seated;
        if (!eyeWatch) {
            return;
        }
        class_746 player = mc.field_1724;
        boolean riding = SwarmBoat.rides((class_1657)player);
        boolean bl = seated = WaterWalk.isSeated((class_1657)player) && player.method_24828();
        if (!riding && !seated) {
            return;
        }
        double surface = WaterWalk.surfaceNear((class_1922)player.method_73183(), player.method_23317(), player.method_23318(), player.method_23321(), 0.5);
        if (Double.isNaN(surface)) {
            return;
        }
        class_4184 camera = mc.field_1773.method_19418();
        float eye = 0.8415f;
        CameraAccess eyes = (CameraAccess)camera;
        double now = player.method_23318() + (double)eyes.skindeep$eyeHeight() - (riding ? surface : player.method_23318()) - (double)eye;
        double before = player.field_6036 + (double)eyes.skindeep$eyeHeightOld() - (riding ? surface : player.field_6036) - (double)eye;
        eyeMax = Math.max(eyeMax, (float)Math.max(Math.abs(now), Math.abs(before)));
        ++eyeTicks;
    }

    static void logEyes(String when) {
        DevAutoTest.log(String.format("%s: camera at most %.3f from a boat passenger's eyes (%d ticks)", when, Float.valueOf(eyeMax), eyeTicks));
        if (eyeTicks < 10 || eyeMax > 0.06f) {
            DevAutoTest.fail(when + ": the view moved getting into or out of the boat");
        }
        eyeTicks = 0;
    }

    static void trackDisc(class_310 mc) {
        Swarm swarm;
        if (!discWatch) {
            return;
        }
        PlayerForm form = Forms.get(mc.field_1724.method_5628());
        Swarm swarm2 = swarm = form != null ? form.swarm() : null;
        if (swarm == null || form.waterBlend() < 1.0f) {
            boatSettled = 0;
            return;
        }
        if (++boatSettled < 15) {
            return;
        }
        float sumX = 0.0f;
        float sumZ = 0.0f;
        float spread = 0.0f;
        float paddleY = 0.0f;
        float hullY = 0.0f;
        int n = 0;
        int paddles = 0;
        for (int k = 0; k < swarm.size; ++k) {
            if (swarm.waterShare[k] < 0.99f) continue;
            sumX += swarm.px[k];
            sumZ += swarm.pz[k];
            if (swarm.onPaddle(k)) {
                paddleY += swarm.py[k];
                ++paddles;
            } else {
                hullY += swarm.py[k];
            }
            if (!swarm.onPaddle(k)) {
                discSink = Math.max(discSink, form.waterSurfaceY() - swarm.py[k]);
            }
            float dx = swarm.px[k] - swarm.tx[k];
            float dy = swarm.py[k] - swarm.ty[k];
            float dz = swarm.pz[k] - swarm.tz[k];
            spread += (float)Math.sqrt(dx * dx + dy * dy + dz * dz);
            ++n;
        }
        if (n == 0) {
            return;
        }
        if (paddles > 0 && paddles < n) {
            float lift = paddleY / (float)paddles - hullY / (float)(n - paddles);
            paddleLow = Math.min(paddleLow, lift);
            paddleHigh = Math.max(paddleHigh, lift);
        }
        float row = form.rowPhase();
        if (!Float.isNaN(lastRow)) {
            float advance = row - lastRow;
            if (advance < 0.0f) {
                advance += (float)Math.PI * 2;
            }
            rowed += advance;
        }
        lastRow = row;
        discOffset = Math.max(discOffset, (float)Math.sqrt(sumX * sumX + sumZ * sumZ) / (float)n);
        discSpread += spread / (float)n;
        discSpreadMax = Math.max(discSpreadMax, spread / (float)n);
        ++discTicks;
    }

    static void reportBoatRide() {
        DevAutoTest.log(String.format("boat: center at most %.2f blocks from the feet, voxels at most %.3f below the surface, %.3f blocks from their place on average, at most %.3f (%d ticks)", Float.valueOf(discOffset), Float.valueOf(discSink), Float.valueOf(discSpread / (float)Math.max(1, discTicks)), Float.valueOf(discSpreadMax), discTicks));
        if (discTicks < 40 || discOffset > 0.2f) {
            DevAutoTest.fail("the boat does not stay under the feet");
        }
        if (discSink > 0.13f) {
            DevAutoTest.fail("the boat sinks under the surface");
        }
        if (discSpreadMax > 0.12f) {
            DevAutoTest.fail("the boat loses its shape");
        }
        DevAutoTest.log(String.format("boat: the paddles rowed %.1f strokes", Float.valueOf(rowed / ((float)Math.PI * 2))));
        if (rowed < (float)Math.PI * 2) {
            DevAutoTest.fail("the paddles do not row");
        }
        DevAutoTest.log(String.format("boat: the paddles' voxels went up and down by %.2f blocks", Float.valueOf(paddleHigh - paddleLow)));
        if (!(paddleHigh - paddleLow >= 0.1f)) {
            DevAutoTest.fail("the paddles' voxels do not move with the rowing");
        }
        BoatWatch.logEyes("boat ride");
        DevAutoTest.log(String.format("getting into the boat: pulled back at most %.3f blocks in a tick", Float.valueOf(pulledBack)));
        if (ridingTicks == 0) {
            DevAutoTest.fail("the player never got into the boat");
        }
        if (pulledBack > 0.03f) {
            DevAutoTest.fail("getting into the boat pulled the player back");
        }
        DevAutoTest.log(String.format("getting into the boat: slowest step %.2f of the one before", Float.valueOf(slowestStep)));
        if (slowestStep < 0.6f) {
            DevAutoTest.fail("getting into the boat froze the player");
        }
        DevAutoTest.log(String.format("getting into the boat: voxel boat turned at most %.1f degrees in a tick, vanilla boat drawn in %d frames", Float.valueOf(boatTurn), vanillaBoatFrames));
        if (boatTurn > 5.0f) {
            DevAutoTest.fail("getting into the boat turned the voxel boat");
        }
        if (vanillaBoatFrames > 0) {
            DevAutoTest.fail("the vanilla boat showed");
        }
    }

    static {
        lastBoatYaw = Float.NaN;
        slowestStep = 1.0f;
        lastRow = Float.NaN;
        paddleLow = Float.MAX_VALUE;
        paddleHigh = -3.4028235E38f;
    }
}

