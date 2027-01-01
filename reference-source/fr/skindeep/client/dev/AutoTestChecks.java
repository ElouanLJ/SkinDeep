/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1657
 *  net.minecraft.class_1690
 *  net.minecraft.class_1922
 *  net.minecraft.class_310
 *  net.minecraft.class_3222
 *  net.minecraft.class_3532
 *  net.minecraft.class_746
 *  org.jetbrains.annotations.Nullable
 */
package fr.skindeep.client.dev;

import fr.skindeep.client.dev.DevAutoTest;
import fr.skindeep.client.form.Forms;
import fr.skindeep.client.form.PlayerForm;
import fr.skindeep.client.swarm.Swarm;
import fr.skindeep.power.SwarmBoat;
import fr.skindeep.power.WaterWalk;
import java.util.List;
import net.minecraft.class_1657;
import net.minecraft.class_1690;
import net.minecraft.class_1922;
import net.minecraft.class_310;
import net.minecraft.class_3222;
import net.minecraft.class_3532;
import net.minecraft.class_746;
import org.jetbrains.annotations.Nullable;

final class AutoTestChecks {
    private AutoTestChecks() {
    }

    @Nullable
    static class_3222 serverPlayer(class_310 mc) {
        return mc.method_1576() != null ? mc.method_1576().method_3760().method_14602(mc.field_1724.method_5667()) : null;
    }

    static void checkImpact(class_310 mc, float min, float max, String when) {
        PlayerForm form = Forms.get(mc.field_1724.method_5628());
        float impact = form != null ? form.lastImpact() : -1.0f;
        DevAutoTest.log(String.format("%s: impact strength %.2f", when, Float.valueOf(impact)));
        if (impact < min - 0.001f || impact > max + 0.001f) {
            DevAutoTest.fail(when + String.format(": expected an impact strength between %.2f and %.2f", Float.valueOf(min), Float.valueOf(max)));
        }
    }

    static float serverHealth(class_310 mc) {
        class_3222 server = AutoTestChecks.serverPlayer(mc);
        return server != null ? server.method_6032() : -1.0f;
    }

    static void checkOnWater(class_310 mc, String when) {
        class_746 player = mc.field_1724;
        double surface = WaterWalk.surfaceNear((class_1922)player.method_73183(), player.method_23317(), player.method_23318(), player.method_23321(), 0.5);
        PlayerForm form = Forms.get(player.method_5628());
        float boat = form != null ? form.waterBlend() : -1.0f;
        boolean riding = SwarmBoat.rides((class_1657)player);
        double eyes = player.method_23320() - surface;
        DevAutoTest.log(String.format("%s: y %.3f, surface %.3f, eyes %.3f above it, in water %b, on ground %b, riding %b, boat %.2f", when, player.method_23318(), surface, eyes, player.method_5799(), player.method_24828(), riding, Float.valueOf(boat)));
        if (Double.isNaN(surface) || Math.abs(eyes - (double)0.8415f) > 0.03 || boat < 0.99f) {
            DevAutoTest.fail(when + ": the player should be on the water, eyes at a boat passenger's height, with the boat formed");
        }
        if (!riding) {
            if (player.method_5799() || Math.abs(player.method_23318() - surface) > 0.02) {
                DevAutoTest.fail(when + ": the player should sit on the water");
            }
            AutoTestChecks.checkHeight(mc, WaterWalk.BOAT_HITBOX.height(), when + " (seated)");
        }
    }

    static void checkRiding(class_310 mc, String when) {
        class_3222 server = AutoTestChecks.serverPlayer(mc);
        boolean client = SwarmBoat.rides((class_1657)mc.field_1724);
        boolean serverRides = server != null && SwarmBoat.rides((class_1657)server);
        DevAutoTest.log(String.format("%s: riding the swarm's boat: client %b, server %b", when, client, serverRides));
        if (!client || !serverRides) {
            DevAutoTest.fail(when + ": the player should ride their swarm's boat");
        }
    }

    static void checkNoSwarmBoat(class_310 mc, String when) {
        class_3222 server = AutoTestChecks.serverPlayer(mc);
        if (server == null) {
            return;
        }
        List boats = server.method_51469().method_18467(class_1690.class, server.method_5829().method_1014(32.0));
        DevAutoTest.log(when + ": boats left nearby: " + boats.size());
        if (!boats.isEmpty()) {
            DevAutoTest.fail(when + ": a boat was left behind");
        }
    }

    static void checkBoatOverlap(class_310 mc) {
        Swarm swarm;
        PlayerForm form = Forms.get(mc.field_1724.method_5628());
        Swarm swarm2 = swarm = form != null ? form.swarm() : null;
        if (swarm == null) {
            return;
        }
        float edge = swarm.boatSpacing() * 0.92f * 0.98f;
        float sin = class_3532.method_15374((double)swarm.boatYaw());
        float cos = class_3532.method_15362((double)swarm.boatYaw());
        int n = swarm.size;
        int overlaps = 0;
        int hull = 0;
        float[] f = new float[n];
        float[] s = new float[n];
        for (int k = 0; k < n; ++k) {
            f[k] = -swarm.tx[k] * sin + swarm.tz[k] * cos;
            s[k] = swarm.tx[k] * cos + swarm.tz[k] * sin;
        }
        for (int a = 0; a < n; ++a) {
            if (swarm.waterShare[a] < 0.99f || swarm.onPaddle(a)) continue;
            ++hull;
            for (int b = a + 1; b < n; ++b) {
                if (swarm.waterShare[b] < 0.99f || swarm.onPaddle(b) || !(Math.abs(f[a] - f[b]) < edge) || !(Math.abs(s[a] - s[b]) < edge) || !(Math.abs(swarm.ty[a] - swarm.ty[b]) < edge)) continue;
                ++overlaps;
            }
        }
        DevAutoTest.log(String.format("boat hull: %d voxels, %d overlapping pairs", hull, overlaps));
        if (overlaps > 0) {
            DevAutoTest.fail("voxels of the boat overlap");
        }
    }

    static int bodyCount(class_310 mc) {
        PlayerForm form = Forms.get(mc.field_1724.method_5628());
        return form != null ? form.body().count : 0;
    }

    static void checkHeight(class_310 mc, float expected, String when) {
        float client = mc.field_1724.method_17682();
        class_3222 server = AutoTestChecks.serverPlayer(mc);
        float serverHeight = server != null ? server.method_17682() : -1.0f;
        DevAutoTest.log(String.format("%s: client hitbox %.2f (eyes %.2f), server %.2f", when, Float.valueOf(client), Float.valueOf(mc.field_1724.method_5751()), Float.valueOf(serverHeight)));
        if (Math.abs(client - expected) > 0.001f || Math.abs(serverHeight - expected) > 0.001f) {
            DevAutoTest.fail(when + String.format(": expected hitbox of %.2f", Float.valueOf(expected)));
        }
    }

    static void checkCube(class_310 mc, boolean expected, String when) {
        boolean serverCube;
        float client = mc.field_1724.method_17682();
        class_3222 server = AutoTestChecks.serverPlayer(mc);
        float serverHeight = server != null ? server.method_17682() : -1.0f;
        DevAutoTest.log(String.format("%s: client hitbox %.2f (eyes %.2f), server %.2f", when, Float.valueOf(client), Float.valueOf(mc.field_1724.method_5751()), Float.valueOf(serverHeight)));
        boolean clientCube = Math.abs(client - 0.9f) < 0.001f;
        boolean bl = serverCube = Math.abs(serverHeight - 0.9f) < 0.001f;
        if (clientCube != expected || serverCube != expected) {
            DevAutoTest.fail(when + ": expected " + (expected ? "cube" : "normal") + " hitbox");
        }
    }
}

