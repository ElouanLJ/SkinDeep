/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1922
 *  net.minecraft.class_2338
 *  net.minecraft.class_2338$class_2339
 *  net.minecraft.class_2350$class_2351
 *  net.minecraft.class_265
 *  net.minecraft.class_2680
 *  net.minecraft.class_310
 */
package fr.skindeep.client.dev;

import fr.skindeep.client.dev.DevAutoTest;
import fr.skindeep.client.dev.DevGame;
import fr.skindeep.client.form.Forms;
import fr.skindeep.client.form.PlayerForm;
import fr.skindeep.client.swarm.Swarm;
import net.minecraft.class_1922;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_265;
import net.minecraft.class_2680;
import net.minecraft.class_310;

final class LandingWatch {
    private static boolean watchingGround;
    private static int floating;
    private static boolean[] wasOnAir;
    private static float lowest;
    private static Object[] landingShots;
    private static boolean leftGround;
    private static int ticksOnGround;

    private LandingWatch() {
    }

    static void watchLanding(class_310 mc, String height, Object ... shots) {
        DevGame.command(mc, "tp @s ~ ~" + height + " ~");
        landingShots = shots;
        leftGround = false;
        ticksOnGround = 0;
    }

    static void watchGround() {
        watchingGround = true;
        floating = 0;
        wasOnAir = new boolean[0];
        lowest = 0.0f;
    }

    static int floatingVoxels() {
        watchingGround = false;
        return floating;
    }

    static float lowestVoxel() {
        return lowest;
    }

    static void trackGround(class_310 mc) {
        Swarm swarm;
        if (!watchingGround) {
            return;
        }
        PlayerForm form = Forms.get(mc.field_1724.method_5628());
        Swarm swarm2 = swarm = form != null ? form.swarm() : null;
        if (swarm == null) {
            return;
        }
        float now = Forms.clock();
        if (wasOnAir.length != swarm.size) {
            wasOnAir = new boolean[swarm.size];
        }
        int count = 0;
        class_2338.class_2339 pos = new class_2338.class_2339();
        for (int k = 0; k < swarm.size; ++k) {
            boolean onAir;
            lowest = Math.min(lowest, swarm.py[k]);
            if (swarm.holdUntil[k] <= now || swarm.vy[k] != 0.0f) {
                LandingWatch.wasOnAir[k] = false;
                continue;
            }
            double x = form.anchorX() + (double)swarm.px[k];
            double y = form.anchorY() + (double)swarm.py[k];
            double z = form.anchorZ() + (double)swarm.pz[k];
            pos.method_10102(x, y - 0.05, z);
            class_2680 state = mc.field_1687.method_8320((class_2338)pos);
            class_265 shape = state.method_26220((class_1922)mc.field_1687, (class_2338)pos);
            boolean held = !shape.method_1110() && (double)pos.method_10264() + shape.method_1105(class_2350.class_2351.field_11052) >= y - 0.15 || !state.method_26227().method_15769();
            boolean bl = onAir = !held;
            if (onAir && wasOnAir[k]) {
                ++count;
            }
            LandingWatch.wasOnAir[k] = onAir;
        }
        floating = Math.max(floating, count);
    }

    static void trackLanding(class_310 mc) {
        if (landingShots == null) {
            return;
        }
        if (!mc.field_1724.method_24828()) {
            leftGround = true;
            return;
        }
        if (!leftGround) {
            return;
        }
        ++ticksOnGround;
        int i = 0;
        while (i + 1 < landingShots.length) {
            if ((Integer)landingShots[i] == ticksOnGround) {
                Object object = landingShots[i + 1];
                if (object instanceof Runnable) {
                    Runnable action = (Runnable)object;
                    action.run();
                } else {
                    DevAutoTest.shot(mc, (String)landingShots[i + 1]);
                }
            }
            i += 2;
        }
        if (ticksOnGround > 30) {
            landingShots = null;
        }
    }

    static {
        wasOnAir = new boolean[0];
    }
}

