/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1297
 *  net.minecraft.class_1941
 *  net.minecraft.class_2350
 *  net.minecraft.class_238
 *  net.minecraft.class_243
 *  net.minecraft.class_310
 *  net.minecraft.class_3222
 *  net.minecraft.class_3532
 *  net.minecraft.class_746
 */
package fr.skindeep.client.dev;

import fr.skindeep.client.dev.AutoTestChecks;
import fr.skindeep.client.dev.DevAutoTest;
import fr.skindeep.client.form.Forms;
import fr.skindeep.client.form.PlayerForm;
import fr.skindeep.client.swarm.BlobPose;
import fr.skindeep.client.swarm.Swarm;
import fr.skindeep.power.SurfaceContact;
import java.util.Arrays;
import java.util.EnumSet;
import java.util.Set;
import net.minecraft.class_1297;
import net.minecraft.class_1941;
import net.minecraft.class_2350;
import net.minecraft.class_238;
import net.minecraft.class_243;
import net.minecraft.class_310;
import net.minecraft.class_3222;
import net.minecraft.class_3532;
import net.minecraft.class_746;

final class ClimbWatch {
    static boolean watching;
    static final Set<class_2350> faces;
    static int longestUnheld;
    static double highest;
    static double serverGap;
    static double serverFall;
    static int jumps;
    static double blobGap;
    static float voxelLag;
    static int podsHeld;
    static int podsAdrift;
    private static int moving;
    private static int holdingWhileMoving;
    private static final int[] SEEN;
    private static int unheld;
    private static class_243 last;
    private static int leg;
    private static double startY;
    private static final SurfaceContact.Patch PATCH;

    private ClimbWatch() {
    }

    static void start(class_310 mc) {
        watching = true;
        faces.clear();
        unheld = 0;
        longestUnheld = 0;
        highest = mc.field_1724.method_23318();
        serverFall = 0.0;
        serverGap = 0.0;
        jumps = 0;
        blobGap = 0.0;
        voxelLag = 0.0f;
        podsAdrift = 0;
        podsHeld = 0;
        holdingWhileMoving = 0;
        moving = 0;
        Arrays.fill(SEEN, 0);
        last = mc.field_1724.method_73189();
        leg = 0;
        startY = mc.field_1724.method_23318();
    }

    static void track(class_310 mc) {
        class_243 now;
        PlayerForm form;
        BlobPose pose;
        if (!watching) {
            return;
        }
        class_746 player = mc.field_1724;
        class_238 box = player.method_5829();
        class_2350 face = SurfaceContact.find((class_1941)player.method_73183(), (class_1297)player, box, null, 0.08, PATCH);
        boolean stalled = player.method_73189().method_1022(last) < 0.02;
        double height = player.method_23318() - startY;
        if (leg == 0 && stalled && height > 3.0) {
            leg = 1;
        } else if (leg == 1 && stalled && height > 4.0) {
            leg = 2;
        }
        float yaw = leg == 1 ? 90.0f : -90.0f;
        player.method_36456(yaw);
        player.field_5982 = yaw;
        player.method_36457(leg == 1 ? -30.0f : 25.0f);
        if (face != null) {
            faces.add(face);
            unheld = 0;
        } else if (!Double.isNaN(SurfaceContact.floorWithin((class_1941)player.method_73183(), (class_1297)player, box, 2.1))) {
            unheld = 0;
        } else {
            longestUnheld = Math.max(longestUnheld, ++unheld);
        }
        highest = Math.max(highest, player.method_23318());
        if (!player.method_5740()) {
            DevAutoTest.log(String.format("climb let go at %.2f %.2f %.2f (dy %.2f)", player.method_23317(), player.method_23318(), player.method_23321(), player.method_23318() - ClimbWatch.last.field_1351));
        }
        BlobPose blobPose = pose = (form = Forms.get(player.method_5628())) != null ? form.blobPose() : null;
        if (pose != null && form.climbBlend() >= 1.0f) {
            Swarm swarm;
            class_243 middle = box.method_1005();
            class_243 core = new class_243(pose.coreX, pose.coreY, pose.coreZ);
            class_243 before = middle.method_1031(player.field_6014 - player.method_23317(), player.field_6036 - player.method_23318(), player.field_5969 - player.method_23321());
            double gap = Math.min(middle.method_1022(core), before.method_1022(core));
            if (gap > 0.4 && gap > blobGap) {
                DevAutoTest.log(String.format("climb blob gap %.2f at %.2f %.2f %.2f, face %s, core %.2f %.2f %.2f, n %.2f %.2f %.2f", gap, player.method_23317(), player.method_23318(), player.method_23321(), face, pose.coreX, pose.coreY, pose.coreZ, Float.valueOf(pose.nx), Float.valueOf(pose.ny), Float.valueOf(pose.nz)));
            }
            blobGap = Math.max(blobGap, gap);
            for (int p = 0; p < 8; ++p) {
                if (pose.podId[p] == 0 || !pose.holding[p] || SEEN[p] == pose.podId[p]) continue;
                ClimbWatch.SEEN[p] = pose.podId[p];
                ++podsHeld;
                if (ClimbWatch.onBlock(mc, pose.anchorX[p], pose.anchorY[p], pose.anchorZ[p])) continue;
                ++podsAdrift;
            }
            if (pose.speed > 2.0f) {
                ++moving;
                if (ClimbWatch.podsHolding(mc) > 0) {
                    ++holdingWhileMoving;
                }
            }
            if ((swarm = form.drawSwarm()) != null) {
                for (int k = 0; k < swarm.px.length; ++k) {
                    if (swarm.climbShare[k] < 0.99f) continue;
                    float dx = swarm.px[k] - swarm.tx[k];
                    float dy = swarm.py[k] - swarm.ty[k];
                    float dz = swarm.pz[k] - swarm.tz[k];
                    float lag = class_3532.method_15355((float)(dx * dx + dy * dy + dz * dz));
                    if (lag > 0.3f && lag > voxelLag) {
                        DevAutoTest.log(String.format("climb voxel lag %.2f at %.2f %.2f %.2f, face %s", Float.valueOf(lag), player.method_23317(), player.method_23318(), player.method_23321(), face));
                    }
                    voxelLag = Math.max(voxelLag, lag);
                }
            }
        }
        if ((now = player.method_73189()).method_1022(last) > 0.5) {
            ++jumps;
            DevAutoTest.log(String.format("climb jump: %.2f %.2f %.2f -> %.2f %.2f %.2f, face %s", ClimbWatch.last.field_1352, ClimbWatch.last.field_1351, ClimbWatch.last.field_1350, now.field_1352, now.field_1351, now.field_1350, face));
        }
        last = now;
        class_3222 server = AutoTestChecks.serverPlayer(mc);
        if (server != null) {
            serverGap = Math.max(serverGap, Math.min(server.method_73189().method_1022(now), server.method_73189().method_1022(player.method_30950(0.0f))));
            serverFall = Math.max(serverFall, server.field_6017);
        }
    }

    static float shareHolding() {
        return moving == 0 ? 0.0f : (float)holdingWhileMoving / (float)moving;
    }

    static int podsHolding(class_310 mc) {
        BlobPose pose;
        PlayerForm form = Forms.get(mc.field_1724.method_5628());
        BlobPose blobPose = pose = form != null ? form.blobPose() : null;
        if (pose == null) {
            return 0;
        }
        int holding = 0;
        for (int p = 0; p < 8; ++p) {
            if (pose.podId[p] == 0 || !pose.holding[p] || !ClimbWatch.onBlock(mc, pose.anchorX[p], pose.anchorY[p], pose.anchorZ[p])) continue;
            ++holding;
        }
        return holding;
    }

    private static boolean onBlock(class_310 mc, double x, double y, double z) {
        return !mc.field_1687.method_18026(new class_238(x - 0.06, y - 0.06, z - 0.06, x + 0.06, y + 0.06, z + 0.06));
    }

    static void report(String when) {
        DevAutoTest.log(String.format("%s: faces held %s, longest without a surface %d ticks, highest y %.2f, server gap %.3f, server fall %.2f, jumps %d, blob to box %.2f, voxel lag %.2f, projections held %d (%d off a block), holding while moving %.0f%%", when, faces, longestUnheld, highest, serverGap, serverFall, jumps, blobGap, Float.valueOf(voxelLag), podsHeld, podsAdrift, Float.valueOf(ClimbWatch.shareHolding() * 100.0f)));
    }

    static {
        faces = EnumSet.noneOf(class_2350.class);
        SEEN = new int[8];
        PATCH = new SurfaceContact.Patch();
    }
}

