/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1297
 *  net.minecraft.class_1657
 *  net.minecraft.class_243
 *  net.minecraft.class_310
 *  net.minecraft.class_5498
 */
package fr.skindeep.client.dev;

import fr.skindeep.client.ClientEvents;
import fr.skindeep.client.KeyBindings;
import fr.skindeep.client.dev.AutoTestChecks;
import fr.skindeep.client.dev.DevAutoTest;
import fr.skindeep.client.dev.DevGame;
import fr.skindeep.client.form.FirstPersonArms;
import fr.skindeep.client.form.Forms;
import fr.skindeep.client.form.PlayerForm;
import fr.skindeep.client.swarm.Swarm;
import fr.skindeep.power.SwarmTransfer;
import java.util.List;
import net.minecraft.class_1297;
import net.minecraft.class_1657;
import net.minecraft.class_243;
import net.minecraft.class_310;
import net.minecraft.class_5498;

final class MoveSteps {
    private static double tunnelStartX;
    private static class_243 transferStart;
    private static boolean watchTransfer;
    private static class_243 lastCamera;
    private static class_243 lastFeet;
    private static double cameraMaxStep;
    private static double cameraStepAtMove;
    private static double flockSpread;
    static int armVoxels;

    private MoveSteps() {
    }

    static void trackTransfer(class_310 mc) {
        if (!watchTransfer) {
            return;
        }
        class_243 eyes = mc.field_1724.method_33571();
        class_243 camera = ClientEvents.onCameraEyes((class_1297)mc.field_1724, eyes.field_1352, eyes.field_1351, eyes.field_1350);
        class_243 feet = mc.field_1724.method_73189();
        if (lastCamera != null) {
            double step = camera.method_1022(lastCamera);
            cameraMaxStep = Math.max(cameraMaxStep, step);
            if (feet.method_1022(lastFeet) > 5.0) {
                cameraStepAtMove = Math.max(cameraStepAtMove, step);
            }
        }
        lastCamera = camera;
        lastFeet = feet;
    }

    private static double spread(class_310 mc) {
        Swarm swarm;
        PlayerForm form = Forms.get(mc.field_1724.method_5628());
        Swarm swarm2 = swarm = form != null ? form.swarm() : null;
        if (swarm == null || swarm.size == 0) {
            return Double.MAX_VALUE;
        }
        double mx = 0.0;
        double my = 0.0;
        double mz = 0.0;
        for (int k = 0; k < swarm.size; ++k) {
            mx += (double)swarm.px[k];
            my += (double)swarm.py[k];
            mz += (double)swarm.pz[k];
        }
        mx /= (double)swarm.size;
        my /= (double)swarm.size;
        mz /= (double)swarm.size;
        double sum = 0.0;
        for (int k = 0; k < swarm.size; ++k) {
            double dx = (double)swarm.px[k] - mx;
            double dy = (double)swarm.py[k] - my;
            double dz = (double)swarm.pz[k] - mz;
            sum += dx * dx + dy * dy + dz * dz;
        }
        return Math.sqrt(sum / (double)swarm.size);
    }

    static List<DevAutoTest.Step> steps(class_310 mc) {
        return List.of(new DevAutoTest.Step("loading", 100, () -> {
            DevGame.command(mc, "skindeep skilltree false");
            DevGame.command(mc, "time set noon");
            DevGame.gameRule(mc, "doDaylightCycle", false);
            mc.field_1690.method_31043(class_5498.field_26665);
            DevGame.hideGui(mc, true);
            mc.field_1724.method_36456(-90.0f);
            mc.field_1724.method_36457(10.0f);
        }), new DevAutoTest.Step("human", 5, () -> DevAutoTest.shot(mc, "01-human")), new DevAutoTest.Step("activation", 7, () -> DevAutoTest.press(KeyBindings.TOGGLE_FORM)), new DevAutoTest.Step("wave", 25, () -> DevAutoTest.shot(mc, "02-wave")), new DevAutoTest.Step("swarm", 5, () -> DevAutoTest.shot(mc, "03-swarm")), new DevAutoTest.Step("jump", 4, () -> mc.field_1724.method_6043()), new DevAutoTest.Step("in the air", 7, () -> DevAutoTest.shot(mc, "04-jump")), new DevAutoTest.Step("landing", 30, () -> DevAutoTest.shot(mc, "05-landing")), new DevAutoTest.Step("transfer aim", 6, () -> {
            mc.field_1724.method_36457(5.0f);
            transferStart = mc.field_1724.method_73189();
            DevAutoTest.press(KeyBindings.TRANSFER);
        }), new DevAutoTest.Step("transfer ghost", 3, () -> {
            DevAutoTest.shot(mc, "06a-transfer-aim");
            DevAutoTest.log("transfer target: " + String.valueOf(SwarmTransfer.findDestination((class_1657)mc.field_1724, 1.0f)));
        }), new DevAutoTest.Step("transfer go", 6, () -> {
            DevAutoTest.press(KeyBindings.TRANSFER);
            watchTransfer = true;
            lastCamera = null;
            cameraStepAtMove = 0.0;
            cameraMaxStep = 0.0;
            flockSpread = 0.0;
        }), new DevAutoTest.Step("transfer flock 0", 4, () -> DevAutoTest.shot(mc, "06b0-transfer-flock")), new DevAutoTest.Step("transfer flock 1", 4, () -> DevAutoTest.shot(mc, "06b1-transfer-flock")), new DevAutoTest.Step("transfer flock 2", 4, () -> DevAutoTest.shot(mc, "06b2-transfer-flock")), new DevAutoTest.Step("transfer flock 3", 4, () -> {
            DevAutoTest.shot(mc, "06b3-transfer-flock");
            flockSpread = MoveSteps.spread(mc);
        }), new DevAutoTest.Step("transfer flock 4", 4, () -> DevAutoTest.shot(mc, "06b4-transfer-flock")), new DevAutoTest.Step("transfer flock 5", 4, () -> DevAutoTest.shot(mc, "06b5-transfer-flock")), new DevAutoTest.Step("transfer flock 6", 4, () -> DevAutoTest.shot(mc, "06b6-transfer-flock")), new DevAutoTest.Step("transfer flock 7", 4, () -> DevAutoTest.shot(mc, "06b7-transfer-flock")), new DevAutoTest.Step("transfer landing", 12, () -> DevAutoTest.shot(mc, "07a-transfer-landing")), new DevAutoTest.Step("transfer arrived", 5, () -> {
            DevAutoTest.shot(mc, "07b-transfer-arrived");
            watchTransfer = false;
            double moved = mc.field_1724.method_73189().method_1022(transferStart);
            DevAutoTest.log(String.format("transfer: moved %.2f blocks", moved));
            if (moved < 10.0) {
                DevAutoTest.fail("the transfer did not move the player");
            }
            DevAutoTest.log(String.format("transfer: the voxels flew %.2f blocks from the flock's middle (root mean square), mid-way", flockSpread));
            if (flockSpread > 1.2) {
                DevAutoTest.fail("the voxels did not fly together as a flock");
            }
            DevAutoTest.log(String.format("transfer: the camera's eyes moved at most %.3f blocks in a tick, %.3f when the player was moved", cameraMaxStep, cameraStepAtMove));
            if (cameraMaxStep > 2.5) {
                DevAutoTest.fail("the camera did not glide to the destination");
            }
            if (cameraStepAtMove > 0.3) {
                DevAutoTest.fail("the camera jumped when the player was moved");
            }
        }), new DevAutoTest.Step("transfer settled", 5, () -> DevAutoTest.shot(mc, "07c-transfer-settled")), new DevAutoTest.Step("deactivation", 9, () -> DevAutoTest.press(KeyBindings.TOGGLE_FORM)), new DevAutoTest.Step("recomposition", 30, () -> DevAutoTest.shot(mc, "08-recomposition")), new DevAutoTest.Step("back", 10, () -> DevAutoTest.shot(mc, "09-human")), new DevAutoTest.Step("first-person view", 20, () -> {
            mc.field_1690.method_31043(class_5498.field_26664);
            DevGame.hideGui(mc, false);
            mc.field_1724.method_36457(20.0f);
        }), new DevAutoTest.Step("human arm", 5, () -> DevAutoTest.shot(mc, "10-arm-human")), new DevAutoTest.Step("arm activation", 6, () -> DevAutoTest.press(KeyBindings.TOGGLE_FORM)), new DevAutoTest.Step("arm wave", 25, () -> DevAutoTest.shot(mc, "11-arm-wave")), new DevAutoTest.Step("arm swarm", 5, () -> {
            DevAutoTest.shot(mc, "12-arm-swarm");
            armVoxels = FirstPersonArms.lastVoxelCount();
        }), new DevAutoTest.Step("arm deactivation", 9, () -> DevAutoTest.press(KeyBindings.TOGGLE_FORM)), new DevAutoTest.Step("arm recomposition", 30, () -> DevAutoTest.shot(mc, "13-arm-recomposition")), new DevAutoTest.Step("arm back", 10, () -> DevAutoTest.shot(mc, "14-arm-human")), new DevAutoTest.Step("activation in F5", 30, () -> {
            mc.field_1690.method_31043(class_5498.field_26665);
            DevAutoTest.press(KeyBindings.TOGGLE_FORM);
        }), new DevAutoTest.Step("back to first-person", 8, () -> mc.field_1690.method_31043(class_5498.field_26664)), new DevAutoTest.Step("arm after F5, wave", 20, () -> DevAutoTest.shot(mc, "15-arm-after-f5")), new DevAutoTest.Step("arm after F5", 2, () -> DevAutoTest.shot(mc, "16-arm-after-f5")), new DevAutoTest.Step("crouching", 15, () -> mc.field_1690.field_1832.method_23481(true)), new DevAutoTest.Step("cube in first-person", 2, () -> {
            DevAutoTest.shot(mc, "17-cube-first-person");
            AutoTestChecks.checkCube(mc, true, "crouching");
        }), new DevAutoTest.Step("cube in F5", 6, () -> mc.field_1690.method_31043(class_5498.field_26665)), new DevAutoTest.Step("cube", 2, () -> DevAutoTest.shot(mc, "18-cube")), new DevAutoTest.Step("tunnel", 10, () -> {
            mc.field_1724.method_36456(-90.0f);
            mc.field_1724.method_36457(15.0f);
            tunnelStartX = mc.field_1724.method_23317();
            DevGame.command(mc, "fill ~2 ~1 ~-1 ~7 ~1 ~1 minecraft:stone");
            DevGame.command(mc, "fill ~2 ~ ~-1 ~7 ~ ~-1 minecraft:stone");
            DevGame.command(mc, "fill ~2 ~ ~1 ~7 ~ ~1 minecraft:stone");
        }), new DevAutoTest.Step("into the tunnel", 70, () -> mc.field_1690.field_1894.method_23481(true)), new DevAutoTest.Step("stop in the tunnel", 10, () -> {
            mc.field_1690.field_1894.method_23481(false);
            mc.field_1690.field_1832.method_23481(false);
        }), new DevAutoTest.Step("released under the ceiling", 2, () -> {
            DevAutoTest.shot(mc, "19-cube-tunnel");
            double advanced = mc.field_1724.method_23317() - tunnelStartX;
            DevAutoTest.log(String.format("progress into the tunnel: %.2f blocks, in a wall: %s", advanced, mc.field_1724.method_5757()));
            if (advanced < 3.0) {
                DevAutoTest.fail("the cube did not enter the tunnel");
            }
            if (mc.field_1724.method_5757()) {
                DevAutoTest.fail("the player is suffocating in the tunnel");
            }
            AutoTestChecks.checkCube(mc, true, "under the ceiling, key released");
        }), new DevAutoTest.Step("out of the tunnel", 120, () -> mc.field_1690.field_1894.method_23481(true)), new DevAutoTest.Step("unfolded", 10, () -> mc.field_1690.field_1894.method_23481(false)), new DevAutoTest.Step("outside", 2, () -> {
            DevAutoTest.log(String.format("exited %.2f blocks from the entrance", mc.field_1724.method_23317() - tunnelStartX));
            AutoTestChecks.checkCube(mc, false, "out of the tunnel");
            DevAutoTest.shot(mc, "20-unfolded");
        }));
    }

    static {
        transferStart = class_243.field_1353;
    }
}

