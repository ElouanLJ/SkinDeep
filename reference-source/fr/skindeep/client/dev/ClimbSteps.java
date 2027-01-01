/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_2350
 *  net.minecraft.class_310
 *  net.minecraft.class_5498
 */
package fr.skindeep.client.dev;

import fr.skindeep.client.KeyBindings;
import fr.skindeep.client.dev.AutoTestChecks;
import fr.skindeep.client.dev.ClimbWatch;
import fr.skindeep.client.dev.DevAutoTest;
import fr.skindeep.client.dev.DevGame;
import fr.skindeep.client.form.Forms;
import fr.skindeep.client.form.PlayerForm;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.class_2350;
import net.minecraft.class_310;
import net.minecraft.class_5498;

final class ClimbSteps {
    private static double startY;

    private ClimbSteps() {
    }

    static List<DevAutoTest.Step> steps(class_310 mc) {
        String[] names;
        ArrayList<DevAutoTest.Step> steps = new ArrayList<DevAutoTest.Step>(List.of(new DevAutoTest.Step("climb", 20, () -> {
            mc.field_1690.method_31043(class_5498.field_26665);
            DevGame.hideGui(mc, true);
            DevGame.command(mc, "clear @s");
            DevGame.command(mc, "tp @s ~40 ~ ~ -90 25");
        }), new DevAutoTest.Step("climb course", 20, () -> {
            DevGame.command(mc, "fill ~-2 ~ ~-3 ~12 ~8 ~3 minecraft:air");
            DevGame.command(mc, "fill ~3 ~ ~-2 ~3 ~ ~2 minecraft:stone");
            DevGame.command(mc, "fill ~4 ~ ~-2 ~4 ~1 ~2 minecraft:stone");
            DevGame.command(mc, "fill ~5 ~ ~-2 ~7 ~4 ~2 minecraft:stone");
            DevGame.command(mc, "fill ~2 ~4 ~-2 ~4 ~4 ~2 minecraft:cobblestone");
            DevGame.command(mc, "fill ~8 ~ ~-2 ~8 ~3 ~2 minecraft:stone_bricks");
            DevGame.command(mc, "fill ~9 ~ ~-2 ~9 ~2 ~2 minecraft:stone_bricks");
            DevGame.command(mc, "fill ~10 ~ ~-2 ~10 ~1 ~2 minecraft:stone_bricks");
            DevGame.command(mc, "fill ~11 ~ ~-2 ~11 ~ ~2 minecraft:stone_bricks");
            PlayerForm form = Forms.get(mc.field_1724.method_5628());
            if (form == null || !form.wanted().swarm()) {
                DevAutoTest.press(KeyBindings.TOGGLE_FORM);
            }
        }), new DevAutoTest.Step("climb start", 1, () -> {
            startY = mc.field_1724.method_23318();
            DevAutoTest.press(KeyBindings.CLIMB);
        })));
        ClimbSteps.burst(steps, mc, "70p", 8, 2);
        steps.add(new DevAutoTest.Step("climb pour settle", 12, () -> {}));
        steps.add(new DevAutoTest.Step("climb poured", 2, () -> {
            DevAutoTest.shot(mc, "70-climb-poured");
            PlayerForm form = Forms.get(mc.field_1724.method_5628());
            DevAutoTest.log(String.format("climb: blob %.2f", Float.valueOf(form != null ? form.climbBlend() : -1.0f)));
            if (form == null || form.climbBlend() < 0.99f) {
                DevAutoTest.fail("the swarm did not pour into the blob");
            }
            AutoTestChecks.checkHeight(mc, 0.6f, "climbing");
            ClimbWatch.start(mc);
            mc.field_1690.field_1894.method_23481(true);
        }));
        ClimbSteps.burst(steps, mc, "71p", 10, 1);
        for (String name : names = new String[]{"71a-climb-steps", "71b-climb-wall", "71c-climb-ceiling", "71d-climb-edge", "71e-climb-over", "71f-climb-top", "71g-climb-down", "71h-climb-down", "71i-climb-down", "71j-climb-down", "71k-climb-down"}) {
            steps.add(new DevAutoTest.Step(name, 6, () -> {
                DevAutoTest.shot(mc, name);
                PlayerForm form = Forms.get(mc.field_1724.method_5628());
                DevAutoTest.log(String.format("%s: at %.2f %.2f %.2f, projections holding %d", name, mc.field_1724.method_23317(), mc.field_1724.method_23318() - startY, mc.field_1724.method_23321(), ClimbWatch.podsHolding(mc)));
            }));
        }
        steps.addAll(List.of(new DevAutoTest.Step("climb stop", 20, () -> mc.field_1690.field_1894.method_23481(false)), new DevAutoTest.Step("climb at rest", 2, () -> {
            DevAutoTest.shot(mc, "72-climb-rest");
            ClimbWatch.watching = false;
            ClimbWatch.report("climb");
            if (!ClimbWatch.faces.contains(class_2350.field_11033)) {
                DevAutoTest.fail("the climb never crawled along the overhang's underside");
            }
            if (!ClimbWatch.faces.contains(class_2350.field_11039)) {
                DevAutoTest.fail("the climb never crawled up a wall");
            }
            if (ClimbWatch.highest - startY < 4.9) {
                DevAutoTest.fail("the climb did not reach the top of the overhang");
            }
            if (ClimbWatch.longestUnheld > 3) {
                DevAutoTest.fail("the climbing box went too long without a surface");
            }
            if (ClimbWatch.serverGap > 0.3) {
                DevAutoTest.fail("the server's player strayed from the client's (moved wrongly?)");
            }
            if (ClimbWatch.serverFall > 1.0) {
                DevAutoTest.fail("the server counted a fall while climbing");
            }
            if (ClimbWatch.jumps > 0) {
                DevAutoTest.fail("the climbing player jumped across a corner");
            }
            if (ClimbWatch.podsHeld < 15) {
                DevAutoTest.fail("the blob threw too few projections onto the blocks");
            }
            if (ClimbWatch.podsAdrift > 0) {
                DevAutoTest.fail("a projection of the blob stuck to nothing");
            }
            if (ClimbWatch.shareHolding() < 0.6f) {
                DevAutoTest.fail("the blob moved on without holding on to anything too often");
            }
            if (ClimbWatch.blobGap > 0.5) {
                DevAutoTest.fail("the blob strayed from the climbing box");
            }
            if (ClimbWatch.voxelLag > 0.3f) {
                DevAutoTest.fail("voxels of the blob trailed behind their places");
            }
            if (ClimbWatch.faces.contains(class_2350.field_11034)) {
                DevAutoTest.fail("the blob climbed down the steps face by face");
            }
            if (mc.field_1724.method_23318() > startY + 0.5) {
                DevAutoTest.fail("the blob did not glide down the staircase");
            }
        }), new DevAutoTest.Step("climb in first-person", 10, () -> {
            mc.field_1690.method_31043(class_5498.field_26664);
            mc.field_1724.method_36457(60.0f);
        }), new DevAutoTest.Step("climb first-person", 2, () -> DevAutoTest.shot(mc, "73-climb-first-person")), new DevAutoTest.Step("climb stand up", 1, () -> {
            mc.field_1690.method_31043(class_5498.field_26665);
            mc.field_1724.method_36457(25.0f);
            DevAutoTest.press(KeyBindings.CLIMB);
        })));
        ClimbSteps.burst(steps, mc, "74p", 8, 2);
        steps.addAll(List.of(new DevAutoTest.Step("climb stand settle", 13, () -> {}), new DevAutoTest.Step("climb standing", 2, () -> {
            DevAutoTest.shot(mc, "74-climb-standing");
            AutoTestChecks.checkHeight(mc, 1.8f, "standing up from the climb");
            PlayerForm form = Forms.get(mc.field_1724.method_5628());
            if (form != null && form.climbBlend() > 0.01f) {
                DevAutoTest.fail("the blob did not stand back up");
            }
        }), new DevAutoTest.Step("climb power off", 40, () -> DevAutoTest.press(KeyBindings.TOGGLE_FORM))));
        return steps;
    }

    private static void burst(List<DevAutoTest.Step> steps, class_310 mc, String prefix, int count, int every) {
        for (int i = 0; i < count; ++i) {
            String name = prefix + i;
            steps.add(new DevAutoTest.Step("climb " + name, every, () -> DevAutoTest.shot(mc, name)));
        }
    }
}

