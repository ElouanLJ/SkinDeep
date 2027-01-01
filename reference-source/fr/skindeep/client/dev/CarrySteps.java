/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_2246
 *  net.minecraft.class_2338
 *  net.minecraft.class_2382
 *  net.minecraft.class_243
 *  net.minecraft.class_310
 *  net.minecraft.class_3532
 *  net.minecraft.class_5498
 *  org.jetbrains.annotations.Nullable
 */
package fr.skindeep.client.dev;

import fr.skindeep.client.KeyBindings;
import fr.skindeep.client.dev.DevAutoTest;
import fr.skindeep.client.dev.DevGame;
import fr.skindeep.client.form.CarriedBlocks;
import fr.skindeep.client.form.CarryStages;
import fr.skindeep.client.form.Forms;
import fr.skindeep.client.form.PlayerForm;
import fr.skindeep.client.power.BlockCarrier;
import fr.skindeep.client.power.LocalPower;
import fr.skindeep.client.swarm.BlockSwarm;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.class_2246;
import net.minecraft.class_2338;
import net.minecraft.class_2382;
import net.minecraft.class_243;
import net.minecraft.class_310;
import net.minecraft.class_3532;
import net.minecraft.class_5498;
import org.jetbrains.annotations.Nullable;

final class CarrySteps {
    private static class_2338 base = class_2338.field_10980;
    private static class_2338 table = class_2338.field_10980;
    @Nullable
    private static class_2338 setDown;
    private static float sweepRate;
    private static int sweepTicks;
    private static float sweepExtent;
    private static float sweepWake;
    private static List<class_2338> waterCells;
    private static class_2338 pourAt;
    private static int sourcesBefore;

    private CarrySteps() {
    }

    static void track(class_310 mc) {
        if (sweepTicks <= 0) {
            return;
        }
        --sweepTicks;
        mc.field_1724.method_36456(mc.field_1724.method_36454() + sweepRate);
        mc.field_1724.field_5982 = mc.field_1724.method_36454() - sweepRate;
        BlockSwarm swarm = CarrySteps.swarm(mc);
        if (swarm == null) {
            return;
        }
        sweepExtent = Math.max(sweepExtent, swarm.extent());
        sweepWake = Math.max(sweepWake, swarm.wake);
    }

    static List<DevAutoTest.Step> steps(class_310 mc) {
        String name;
        int i;
        ArrayList<DevAutoTest.Step> steps = new ArrayList<DevAutoTest.Step>();
        steps.add(new DevAutoTest.Step("carry", 20, () -> {
            DevGame.command(mc, "clear @s");
            mc.field_1690.method_31043(class_5498.field_26664);
            DevGame.hideGui(mc, true);
            class_2338 at = mc.field_1724.method_24515();
            base = new class_2338(at.method_10263(), at.method_10264(), at.method_10260() + 140);
            table = base.method_10089(4);
            DevGame.command(mc, String.format(Locale.ROOT, "tp @s %.1f %d %.1f -90 20", (double)base.method_10263() + 0.5, base.method_10264(), (double)base.method_10260() + 0.5));
        }));
        steps.add(new DevAutoTest.Step("carry wall", 50, () -> {
            DevGame.command(mc, CarrySteps.fill(base.method_10069(-6, 0, -6), base.method_10069(8, 4, 6), "air"));
            DevGame.command(mc, CarrySteps.fill(table.method_10069(0, 0, -2), table.method_10069(0, 1, 2), "stone"));
            DevGame.command(mc, String.format(Locale.ROOT, "setblock %d %d %d minecraft:crafting_table", table.method_10263(), table.method_10264(), table.method_10260()));
            DevGame.command(mc, String.format(Locale.ROOT, "setblock %d %d %d minecraft:bedrock", base.method_10263() - 3, base.method_10264(), base.method_10260() + 3));
            PlayerForm form = Forms.get(mc.field_1724.method_5628());
            if (form == null || !form.wanted().swarm()) {
                DevAutoTest.press(KeyBindings.TOGGLE_FORM);
            }
        }));
        steps.add(new DevAutoTest.Step("carry aim", 4, () -> {
            CarrySteps.lookAt(mc, class_243.method_24953((class_2382)table));
            DevAutoTest.press(KeyBindings.CARRY);
        }));
        steps.add(new DevAutoTest.Step("carry preview", 2, () -> {
            DevAutoTest.shot(mc, "100-carry-preview");
            BlockCarrier.Preview preview = LocalPower.carryPreview(mc);
            DevAutoTest.log("preview: " + (String)(preview != null ? preview.pos().method_23854() + " allowed " + preview.allowed() + ", " + preview.skin().count + " pixels" : "none"));
            if (preview == null || !preview.pos().equals((Object)table) || !preview.allowed()) {
                DevAutoTest.fail("the table should be previewed, and allowed");
            }
        }));
        steps.add(new DevAutoTest.Step("carry take", 1, () -> DevAutoTest.press(mc.field_1690.field_1904)));
        for (i = 0; i < 8; ++i) {
            name = "101" + (char)(97 + i);
            steps.add(new DevAutoTest.Step("carry lift " + name, 2, () -> DevAutoTest.shot(mc, name + "-carry-lift")));
        }
        steps.add(new DevAutoTest.Step("carry lifted", 30, () -> {
            boolean gone = mc.field_1687.method_8320(table).method_26215();
            DevAutoTest.log("table lifted out of the level: " + gone + ", carry " + CarrySteps.carryState(mc));
            if (!gone) {
                DevAutoTest.fail("the server did not lift the table");
            }
            if (CarrySteps.swarm(mc) == null) {
                DevAutoTest.fail("no swarm for the carried table");
            }
        }));
        steps.add(new DevAutoTest.Step("carry floating", 2, () -> {
            DevAutoTest.shot(mc, "102-carry-floating");
            CarrySteps.logShape(mc, "floating");
            BlockSwarm swarm = CarrySteps.swarm(mc);
            if (swarm != null && swarm.spread() > 0.2f) {
                DevAutoTest.fail("the floating block should have built up again");
            }
        }));
        steps.add(new DevAutoTest.Step("carry sweep", 10, () -> {
            sweepRate = 6.0f;
            sweepTicks = 25;
            sweepExtent = 0.0f;
            sweepWake = 0.0f;
        }));
        steps.add(new DevAutoTest.Step("carry trail", 3, () -> DevAutoTest.shot(mc, "103a-carry-trail")));
        steps.add(new DevAutoTest.Step("carry trail 2", 3, () -> DevAutoTest.shot(mc, "103b-carry-trail")));
        steps.add(new DevAutoTest.Step("carry trail F5", 9, () -> {
            DevAutoTest.shot(mc, "103c-carry-trail");
            mc.field_1690.method_31043(class_5498.field_26665);
        }));
        steps.add(new DevAutoTest.Step("carry trail seen", 2, () -> {
            DevAutoTest.shot(mc, "103d-carry-trail-f5");
            DevAutoTest.log(String.format(Locale.ROOT, "sweep: swarm drawn out to %.2f blocks, wake %.2f", Float.valueOf(sweepExtent), Float.valueOf(sweepWake)));
            if (sweepExtent < 1.6f) {
                DevAutoTest.fail("the swarm should be drawn out into a trail while the view sweeps");
            }
        }));
        for (i = 0; i < 4; ++i) {
            name = "104" + (char)(97 + i);
            steps.add(new DevAutoTest.Step("carry catch up " + name, 3, () -> DevAutoTest.shot(mc, name + "-carry-catch-up")));
        }
        steps.add(new DevAutoTest.Step("carry rest", 20, () -> mc.field_1690.method_31043(class_5498.field_26664)));
        steps.add(new DevAutoTest.Step("carry rebuilt", 2, () -> {
            DevAutoTest.shot(mc, "105-carry-rebuilt");
            CarrySteps.logShape(mc, "rebuilt");
            BlockSwarm swarm = CarrySteps.swarm(mc);
            if (swarm == null || swarm.spread() > 0.2f || swarm.extent() > 1.3f) {
                DevAutoTest.fail("once the view stops, the block should build up again");
            }
        }));
        steps.add(new DevAutoTest.Step("carry set down", 1, () -> {
            DevAutoTest.log("setting down, carry " + CarrySteps.carryState(mc));
            DevAutoTest.press(KeyBindings.CARRY);
        }));
        for (i = 0; i < 6; ++i) {
            name = "106" + (char)(97 + i);
            steps.add(new DevAutoTest.Step("carry settle " + name, 3, () -> DevAutoTest.shot(mc, name + "-carry-settle")));
        }
        steps.add(new DevAutoTest.Step("carry settled", 30, () -> {
            BlockCarrier.Preview carry = LocalPower.carryPreview(mc);
            if (carry != null) {
                DevAutoTest.fail("no preview after setting down");
            }
        }));
        steps.add(new DevAutoTest.Step("carry placed", 2, () -> {
            DevAutoTest.shot(mc, "107-carry-placed");
            setDown = CarrySteps.findTable(mc);
            DevAutoTest.log("table now at " + (setDown != null ? setDown.method_23854() : "nowhere") + ", swarm " + (CarrySteps.swarm(mc) != null));
            if (setDown == null || setDown.equals((Object)table)) {
                DevAutoTest.fail("the table should have been set down elsewhere");
            }
            if (CarrySteps.swarm(mc) != null) {
                DevAutoTest.fail("the swarm should have handed over to the real block");
            }
        }));
        steps.add(new DevAutoTest.Step("carry again", 4, () -> {
            if (setDown != null) {
                CarrySteps.lookAt(mc, class_243.method_24953((class_2382)setDown));
            }
            DevAutoTest.press(KeyBindings.CARRY);
        }));
        steps.add(new DevAutoTest.Step("carry take again", 25, () -> DevAutoTest.press(mc.field_1690.field_1904)));
        steps.add(new DevAutoTest.Step("carry move", 10, () -> mc.field_1724.method_36456(mc.field_1724.method_36454() - 40.0f)));
        steps.add(new DevAutoTest.Step("carry put back", 3, () -> DevAutoTest.press(mc.field_1690.field_1886)));
        steps.add(new DevAutoTest.Step("carry going back", 2, () -> DevAutoTest.shot(mc, "108-carry-going-back")));
        steps.add(new DevAutoTest.Step("carry back", 40, () -> {}));
        steps.add(new DevAutoTest.Step("carry is back", 2, () -> {
            DevAutoTest.shot(mc, "109-carry-back");
            boolean back = setDown != null && mc.field_1687.method_8320(setDown).method_27852(class_2246.field_9980);
            DevAutoTest.log("put back: " + back + ", swarm " + (CarrySteps.swarm(mc) != null));
            if (!back) {
                DevAutoTest.fail("a left click should put the table back where it was taken from");
            }
        }));
        steps.add(new DevAutoTest.Step("carry bedrock clear", 2, () -> {
            DevGame.command(mc, CarrySteps.fill(base.method_10069(-6, 0, -6), base.method_10069(8, 4, 6), "air"));
            DevGame.command(mc, String.format(Locale.ROOT, "setblock %d %d %d minecraft:bedrock", base.method_10263() - 3, base.method_10264(), base.method_10260() + 3));
        }));
        steps.add(new DevAutoTest.Step("carry bedrock", 4, () -> {
            CarrySteps.lookAt(mc, class_243.method_24953((class_2382)base.method_10069(-3, 0, 3)));
            DevAutoTest.press(KeyBindings.CARRY);
        }));
        steps.add(new DevAutoTest.Step("carry bedrock preview", 2, () -> {
            DevAutoTest.shot(mc, "110-carry-denied");
            BlockCarrier.Preview preview = LocalPower.carryPreview(mc);
            DevAutoTest.log("bedrock preview: " + (String)(preview != null ? preview.pos().method_23854() + " allowed " + preview.allowed() : "none") + ", bedrock " + base.method_10069(-3, 0, 3).method_23854());
            if (preview == null || preview.allowed()) {
                DevAutoTest.fail("bedrock should be previewed as not allowed");
            }
            DevAutoTest.press(KeyBindings.CARRY);
        }));
        CarrySteps.water(mc, steps);
        steps.add(new DevAutoTest.Step("carry end", 5, () -> DevGame.hideGui(mc, false)));
        return steps;
    }

    private static void water(class_310 mc, List<DevAutoTest.Step> steps) {
        String name;
        int i;
        class_2338[] pool = new class_2338[2];
        steps.add(new DevAutoTest.Step("carry water pool", 20, () -> {
            mc.field_1690.method_31043(class_5498.field_26664);
            pool[0] = base.method_10069(-5, -2, -5);
            pool[1] = base.method_10069(-2, -1, -2);
            DevGame.command(mc, CarrySteps.fill(pool[0], pool[1], "water"));
        }));
        steps.add(new DevAutoTest.Step("carry water aim", 4, () -> {
            CarrySteps.lookAt(mc, class_243.method_24953((class_2382)base.method_10069(-3, -1, -3)).method_1031(0.0, 0.3, 0.0));
            DevAutoTest.press(KeyBindings.CARRY);
        }));
        steps.add(new DevAutoTest.Step("carry water wheel", 2, () -> {
            for (int i = 0; i < 4; ++i) {
                LocalPower.onWheel(mc, 1);
            }
        }));
        steps.add(new DevAutoTest.Step("carry water preview", 2, () -> {
            DevAutoTest.shot(mc, "111-water-preview");
            BlockCarrier.Preview preview = LocalPower.carryPreview(mc);
            DevAutoTest.log("water preview: " + (String)(preview != null ? preview.cells().size() + " sources, " + preview.skin().count + " tiles, allowed " + preview.allowed() : "none"));
            if (preview == null || preview.cells().size() != 8 || !preview.allowed()) {
                DevAutoTest.fail("the wheel should choose 8 water sources");
            }
            if (preview != null) {
                waterCells = preview.cells();
            }
        }));
        steps.add(new DevAutoTest.Step("carry water take", 1, () -> DevAutoTest.press(mc.field_1690.field_1904)));
        for (i = 0; i < 6; ++i) {
            name = "112" + (char)(97 + i);
            steps.add(new DevAutoTest.Step("carry water lift " + name, 2, () -> {
                DevAutoTest.shot(mc, name + "-water-lift");
                if (name.endsWith("b")) {
                    long gone = waterCells.stream().filter(p -> !mc.field_1687.method_8320(p).method_27852(class_2246.field_10382) || !mc.field_1687.method_8316(p).method_15771()).count();
                    DevAutoTest.log("water sources taken out of the level: " + gone + " of " + waterCells.size());
                    if (gone == 0L) {
                        DevAutoTest.fail("the server did not take the water");
                    }
                }
            }));
        }
        steps.add(new DevAutoTest.Step("carry water gathered", 30, () -> {}));
        steps.add(new DevAutoTest.Step("carry water drop", 2, () -> {
            DevAutoTest.shot(mc, "113-water-drop");
            CarrySteps.logShape(mc, "water drop");
            BlockSwarm swarm = CarrySteps.swarm(mc);
            if (swarm == null || !swarm.isWater()) {
                DevAutoTest.fail("no water swarm");
            }
        }));
        steps.add(new DevAutoTest.Step("carry water sweep", 8, () -> {
            sweepRate = -7.0f;
            sweepTicks = 20;
            sweepExtent = 0.0f;
            sweepWake = 0.0f;
        }));
        steps.add(new DevAutoTest.Step("carry water stream", 3, () -> DevAutoTest.shot(mc, "114a-water-stream")));
        steps.add(new DevAutoTest.Step("carry water stream F5", 10, () -> {
            DevAutoTest.shot(mc, "114b-water-stream");
            mc.field_1690.method_31043(class_5498.field_26665);
        }));
        steps.add(new DevAutoTest.Step("carry water stream seen", 2, () -> {
            float drop;
            DevAutoTest.shot(mc, "114c-water-stream-f5");
            DevAutoTest.log(String.format(Locale.ROOT, "water sweep: drawn out to %.2f blocks, wake %.2f", Float.valueOf(sweepExtent), Float.valueOf(sweepWake)));
            BlockSwarm swarm = CarrySteps.swarm(mc);
            float f = drop = swarm != null ? swarm.waterRadius() * 2.0f : 0.0f;
            if (sweepExtent < drop + 1.0f) {
                DevAutoTest.fail("the water should stream out while the view sweeps");
            }
        }));
        for (i = 0; i < 3; ++i) {
            name = "115" + (char)(97 + i);
            steps.add(new DevAutoTest.Step("carry water slosh " + name, 4, () -> DevAutoTest.shot(mc, name + "-water-slosh")));
        }
        steps.add(new DevAutoTest.Step("carry water rest", 25, () -> mc.field_1690.method_31043(class_5498.field_26664)));
        steps.add(new DevAutoTest.Step("carry water still", 2, () -> {
            DevAutoTest.shot(mc, "116-water-still");
            CarrySteps.logShape(mc, "water at rest");
            BlockSwarm swarm = CarrySteps.swarm(mc);
            if (swarm == null || swarm.extent() > swarm.waterRadius() * 2.6f + 0.3f) {
                DevAutoTest.fail("once the view stops, the water should gather into a drop");
            }
        }));
        steps.add(new DevAutoTest.Step("carry water pour", 1, () -> {
            pourAt = mc.field_1724.method_24515();
            sourcesBefore = CarrySteps.countSources(mc, pourAt);
            DevAutoTest.press(KeyBindings.CARRY);
        }));
        for (i = 0; i < 6; ++i) {
            name = "117" + (char)(97 + i);
            steps.add(new DevAutoTest.Step("carry water pouring " + name, 3, () -> DevAutoTest.shot(mc, name + "-water-pour")));
        }
        steps.add(new DevAutoTest.Step("carry water poured", 40, () -> {}));
        steps.add(new DevAutoTest.Step("carry water placed", 2, () -> {
            DevAutoTest.shot(mc, "118-water-poured");
            int poured = CarrySteps.countSources(mc, pourAt) - sourcesBefore;
            DevAutoTest.log("water sources poured around the player: " + poured + ", swarm " + (CarrySteps.swarm(mc) != null));
            if (poured < 6) {
                DevAutoTest.fail("the 8 water sources should have been poured (some may refill the pool)");
            }
            if (CarrySteps.swarm(mc) != null) {
                DevAutoTest.fail("the water swarm should have melted into the water");
            }
        }));
    }

    private static int countSources(class_310 mc, class_2338 around) {
        int count = 0;
        for (class_2338 pos : class_2338.method_10097((class_2338)around.method_10069(-10, -4, -10), (class_2338)around.method_10069(10, 4, 10))) {
            if (!mc.field_1687.method_8320(pos).method_27852(class_2246.field_10382) || !mc.field_1687.method_8316(pos).method_15771()) continue;
            ++count;
        }
        return count;
    }

    @Nullable
    private static BlockSwarm swarm(class_310 mc) {
        CarryStages carry = CarriedBlocks.get(mc.field_1724.method_5628());
        return carry != null ? carry.swarm() : null;
    }

    private static String carryState(class_310 mc) {
        PlayerForm form = Forms.get(mc.field_1724.method_5628());
        return form != null && form.wanted().carry() != null ? form.wanted().carry().toString() : "none";
    }

    private static void logShape(class_310 mc, String when) {
        BlockSwarm swarm = CarrySteps.swarm(mc);
        if (swarm == null) {
            DevAutoTest.log(when + ": no swarm");
            return;
        }
        DevAutoTest.log(String.format(Locale.ROOT, "%s: %d voxels, farthest from its place %.3f, extent %.2f, wake %.2f", when, swarm.size, Float.valueOf(swarm.spread()), Float.valueOf(swarm.extent()), Float.valueOf(swarm.wake)));
    }

    @Nullable
    private static class_2338 findTable(class_310 mc) {
        for (class_2338 pos : class_2338.method_10097((class_2338)base.method_10069(-7, -1, -7), (class_2338)base.method_10069(8, 4, 7))) {
            if (!mc.field_1687.method_8320(pos).method_27852(class_2246.field_9980)) continue;
            return pos.method_10062();
        }
        return null;
    }

    static void lookAt(class_310 mc, class_243 target) {
        class_243 eye = mc.field_1724.method_33571();
        double dx = target.field_1352 - eye.field_1352;
        double dy = target.field_1351 - eye.field_1351;
        double dz = target.field_1350 - eye.field_1350;
        float yaw = (float)(class_3532.method_15349((double)dz, (double)dx) * 57.2957763671875) - 90.0f;
        float pitch = (float)(-class_3532.method_15349((double)dy, (double)Math.sqrt(dx * dx + dz * dz)) * 57.2957763671875);
        mc.field_1724.method_36456(yaw);
        mc.field_1724.method_36457(pitch);
        mc.field_1724.field_5982 = yaw;
        mc.field_1724.field_6004 = pitch;
    }

    static String fill(class_2338 from, class_2338 to, String block) {
        return String.format(Locale.ROOT, "fill %d %d %d %d %d %d minecraft:%s", from.method_10263(), from.method_10264(), from.method_10260(), to.method_10263(), to.method_10264(), to.method_10260(), block);
    }

    static {
        waterCells = List.of();
        pourAt = class_2338.field_10980;
    }
}

