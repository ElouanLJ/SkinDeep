/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1163
 *  net.minecraft.class_1920
 *  net.minecraft.class_1922
 *  net.minecraft.class_2338
 *  net.minecraft.class_2350
 *  net.minecraft.class_310
 *  net.minecraft.class_3218
 *  net.minecraft.class_3222
 *  net.minecraft.class_3610
 *  net.minecraft.class_3611
 *  net.minecraft.class_3612
 *  net.minecraft.class_5498
 *  org.jetbrains.annotations.Nullable
 */
package fr.skindeep.client.dev;

import fr.skindeep.client.KeyBindings;
import fr.skindeep.client.dev.AutoTestChecks;
import fr.skindeep.client.dev.DevAutoTest;
import fr.skindeep.client.dev.DevGame;
import fr.skindeep.client.disguise.DisguiseShape;
import fr.skindeep.client.disguise.FluidSurface;
import fr.skindeep.client.form.Forms;
import fr.skindeep.client.form.PlayerForm;
import fr.skindeep.client.render.TerrainOverlay;
import fr.skindeep.client.swarm.Swarm;
import fr.skindeep.network.Disguise;
import fr.skindeep.power.FluidSpread;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import net.minecraft.class_1163;
import net.minecraft.class_1920;
import net.minecraft.class_1922;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_310;
import net.minecraft.class_3218;
import net.minecraft.class_3222;
import net.minecraft.class_3610;
import net.minecraft.class_3611;
import net.minecraft.class_3612;
import net.minecraft.class_5498;
import org.jetbrains.annotations.Nullable;

final class FluidSteps {
    private static final int TWIN = 20;
    private static List<FluidSpread.Cell> predicted = List.of();
    @Nullable
    private static class_2338 source;

    private FluidSteps() {
    }

    static List<DevAutoTest.Step> steps(class_310 mc) {
        ArrayList<DevAutoTest.Step> steps = new ArrayList<DevAutoTest.Step>(List.of(new DevAutoTest.Step("fluid", 30, () -> {
            DevGame.command(mc, "clear @s");
            DevGame.command(mc, "tp @s ~40 ~ ~ 0 35");
            DevGame.command(mc, "item replace entity @s weapon.mainhand with minecraft:water_bucket");
            mc.field_1690.method_31043(class_5498.field_26665);
        }), new DevAutoTest.Step("becoming water", 5, () -> FluidSteps.start(mc)), new DevAutoTest.Step("water wave", 8, () -> DevAutoTest.shot(mc, "70-fluid-wave")), new DevAutoTest.Step("water flowing out", 9, () -> DevAutoTest.shot(mc, "71-fluid-flowing")), new DevAutoTest.Step("water shape", 8, () -> {
            DevAutoTest.shot(mc, "72-fluid-shape");
            FluidSteps.checkShape(mc);
        }), new DevAutoTest.Step("water binding", 30, () -> DevAutoTest.shot(mc, "73-fluid-binding")), new DevAutoTest.Step("water puddle", 2, () -> {
            DevAutoTest.shot(mc, "74-fluid-puddle");
            FluidSteps.checkPuddle(mc);
            AutoTestChecks.checkHeight(mc, 1.0f, "as water");
        }), new DevAutoTest.Step("water in the terrain", 20, () -> {
            DevAutoTest.shot(mc, "74b-fluid-terrain");
            FluidSteps.checkTerrain(mc, true, "as water");
        }), new DevAutoTest.Step("water in first-person", 12, () -> mc.field_1690.method_31043(class_5498.field_26664)), new DevAutoTest.Step("water from inside", 2, () -> {
            DevAutoTest.shot(mc, "75-fluid-first-person");
            if (!TerrainOverlay.holds(mc.field_1724.method_5628())) {
                DevAutoTest.fail("in first-person: the puddle left the terrain");
            }
        }), new DevAutoTest.Step("water in F5", 10, () -> mc.field_1690.method_31043(class_5498.field_26665)), new DevAutoTest.Step("water back", 8, () -> DevAutoTest.press(KeyBindings.DISGUISE)), new DevAutoTest.Step("water gathering", 30, () -> DevAutoTest.shot(mc, "76-fluid-back")), new DevAutoTest.Step("swarm from water", 2, () -> {
            DevAutoTest.shot(mc, "77-fluid-swarm");
            FluidSteps.checkNoWater(mc, "after water");
            FluidSteps.checkTerrain(mc, false, "after water");
        }), new DevAutoTest.Step("water on the twin ground", 60, () -> FluidSteps.pourTwin(mc)), new DevAutoTest.Step("twin water spread", 30, () -> FluidSteps.checkTwin(mc, "flat ground")), new DevAutoTest.Step("fluid by a hole", 20, () -> {
            DevGame.command(mc, "tp @s ~ ~ ~-14 0 35");
            DevGame.command(mc, "fill ~ ~-1 ~2 ~ ~-2 ~2 minecraft:air");
            DevGame.command(mc, "fill ~20 ~-1 ~2 ~20 ~-2 ~2 minecraft:air");
        }), new DevAutoTest.Step("becoming water by the hole", 27, () -> FluidSteps.start(mc)), new DevAutoTest.Step("water shape by the hole", 11, () -> {
            DevAutoTest.shot(mc, "78-fluid-hole-shape");
            FluidSteps.checkShape(mc);
        }), new DevAutoTest.Step("water nearly merged by the hole", 14, () -> DevAutoTest.shot(mc, "79a-fluid-hole-merging")), new DevAutoTest.Step("water puddle by the hole", 2, () -> {
            DevAutoTest.shot(mc, "79-fluid-hole-puddle");
            FluidSteps.checkPuddle(mc);
        }), new DevAutoTest.Step("back from the hole", 40, () -> DevAutoTest.press(KeyBindings.DISGUISE)), new DevAutoTest.Step("standing again", 2, () -> {
            FluidSteps.checkNoWater(mc, "back from the hole");
            FluidSteps.checkTerrain(mc, false, "back from the hole");
            AutoTestChecks.checkHeight(mc, 1.8f, "back from water");
            DevGame.command(mc, "clear @s");
        }), new DevAutoTest.Step("water on the twin hole", 60, () -> FluidSteps.pourTwin(mc)), new DevAutoTest.Step("twin water by the hole", 30, () -> FluidSteps.checkTwin(mc, "by the hole")), new DevAutoTest.Step("fluid in a pit", 20, () -> {
            DevGame.command(mc, "item replace entity @s weapon.mainhand with minecraft:water_bucket");
            DevGame.command(mc, "tp @s ~ ~ ~-14 0 70");
            DevGame.command(mc, "fill ~-2 ~-1 ~ ~2 ~-1 ~1 minecraft:air");
        }), new DevAutoTest.Step("becoming water in the pit", 54, () -> FluidSteps.start(mc)), new DevAutoTest.Step("water puddle in the pit", 2, () -> {
            DevAutoTest.shot(mc, "79b-fluid-pit-puddle");
            FluidSteps.checkPuddle(mc);
        }), new DevAutoTest.Step("water of the pit in the terrain", 20, () -> {
            DevAutoTest.shot(mc, "79c-fluid-pit-terrain");
            FluidSteps.checkTerrain(mc, true, "in the pit");
        }), new DevAutoTest.Step("back from the pit", 40, () -> DevAutoTest.press(KeyBindings.DISGUISE)), new DevAutoTest.Step("out of the pit", 2, () -> {
            FluidSteps.checkNoWater(mc, "back from the pit");
            FluidSteps.checkTerrain(mc, false, "back from the pit");
            DevGame.command(mc, "clear @s");
            DevGame.command(mc, "tp @s ~ ~1 ~-4 0 35");
        }), new DevAutoTest.Step("fluid by a pond", 20, () -> {
            DevGame.command(mc, "item replace entity @s weapon.mainhand with minecraft:water_bucket");
            DevGame.command(mc, "tp @s ~ ~ ~-12 90 50");
            DevGame.command(mc, "fill ~-3 ~-1 ~-3 ~-7 ~-1 ~3 minecraft:water");
        }), new DevAutoTest.Step("becoming water by the pond", 36, () -> FluidSteps.start(mc))));
        for (int k = 0; k < 8; ++k) {
            String name = String.format("79d%02d-fluid-pond-relay", k);
            steps.add(new DevAutoTest.Step("pond relay " + k, 1, () -> FluidSteps.pondShot(mc, name)));
        }
        steps.addAll(List.of(new DevAutoTest.Step("water of the pond in the terrain", 12, () -> FluidSteps.pondShot(mc, "79f-fluid-pond-terrain")), new DevAutoTest.Step("back from the pond", 40, () -> DevAutoTest.press(KeyBindings.DISGUISE)), new DevAutoTest.Step("out of the pond", 2, () -> {
            FluidSteps.checkTerrain(mc, false, "back from the pond");
            DevGame.command(mc, "clear @s");
            DevGame.command(mc, "fill ~-3 ~-1 ~-3 ~-7 ~-1 ~3 minecraft:grass_block");
            DevGame.command(mc, "tp @s ~ ~ ~-8 0 35");
        })));
        return steps;
    }

    private static void pondShot(class_310 mc, String name) {
        DevAutoTest.shot(mc, name);
        PlayerForm form = Forms.get(mc.field_1724.method_5628());
        FluidSurface surface = form != null ? form.fluidSurface() : null;
        int captured = -1;
        if (surface != null) {
            for (int f = 0; f < surface.faces && captured == -1; ++f) {
                if (surface.facing(f) != class_2350.field_11036) continue;
                captured = surface.color(f * 4);
            }
        }
        int biome = source != null ? class_1163.method_4961((class_1920)mc.field_1687, (class_2338)source) : 0;
        DevAutoTest.log(String.format("%s: solid %s, drawn by the terrain %s, top face color %08X, water color of the biome %06X", name, form != null && form.isSolidBlock(), form != null && form.fluidInTerrain(), captured, biome & 0xFFFFFF));
    }

    private static void start(class_310 mc) {
        source = class_2338.method_49637((double)mc.field_1724.method_23317(), (double)(mc.field_1724.method_23318() + (double)0.45f), (double)mc.field_1724.method_23321());
        predicted = FluidSpread.predict((class_1922)mc.field_1687, source, FluidSpread.Rules.water());
        DevAutoTest.log("water source at " + source.method_23854() + ": " + predicted.size() + " cells predicted, " + (predicted.isEmpty() ? 0 : predicted.get(predicted.size() - 1).step()) + " rounds");
        DevAutoTest.press(KeyBindings.DISGUISE);
    }

    private static void checkShape(class_310 mc) {
        int t;
        Disguise disguise;
        PlayerForm form = Forms.get(mc.field_1724.method_5628());
        DisguiseShape shape = form != null ? form.disguiseShape() : null;
        Swarm swarm = form != null ? form.swarm() : null;
        Disguise disguise2 = disguise = form != null ? form.disguise() : null;
        if (shape == null || swarm == null || disguise == null || !disguise.isFluid()) {
            DevAutoTest.fail("the player is not becoming water");
            return;
        }
        HashSet<Integer> tiles = new HashSet<Integer>();
        int without = 0;
        float far = 0.0f;
        for (int k = 0; k < swarm.size; ++k) {
            t = shape.texelOf[k];
            if (t < 0) {
                ++without;
                continue;
            }
            tiles.add(t);
            if (shape.patches() == null) continue;
            for (int i = shape.patches().from(k); i < shape.patches().to(k); ++i) {
                tiles.add(shape.patches().tile(i));
            }
        }
        Iterator k = tiles.iterator();
        while (k.hasNext()) {
            t = (Integer)k.next();
            far = Math.max(far, (float)Math.sqrt(shape.skin.x[t] * shape.skin.x[t] + shape.skin.z[t] * shape.skin.z[t]));
        }
        int cells = form.fluidSurface() != null ? form.fluidSurface().cells.size() : 0;
        DevAutoTest.log(String.format("water shape: %d voxels on %d of %d tiles (%s), %d cells (of %d predicted), reaching %.2f blocks", swarm.size, tiles.size(), shape.skin.count, shape.patches() != null ? "split into patches" : "one each", cells, predicted.size(), Float.valueOf(far)));
        if (without > 0) {
            DevAutoTest.fail(without + " voxels have no tile of the water");
        }
        if (tiles.size() < shape.skin.count) {
            DevAutoTest.fail(shape.skin.count - tiles.size() + " tiles of the puddle have no voxel");
        }
        if (cells != predicted.size()) {
            DevAutoTest.fail("the puddle does not cover every predicted cell");
        }
    }

    private static void checkPuddle(class_310 mc) {
        PlayerForm form = Forms.get(mc.field_1724.method_5628());
        boolean drawn = form != null && form.isSolidBlock() && form.fluidSurface() != null;
        DevAutoTest.log("water puddle: drawn as water " + drawn);
        if (!drawn) {
            DevAutoTest.fail("the voxels did not become the puddle");
        }
        FluidSteps.checkNoWater(mc, "as water");
    }

    private static void checkTerrain(class_310 mc, boolean merged, String when) {
        PlayerForm form = Forms.get(mc.field_1724.method_5628());
        boolean held = TerrainOverlay.holds(mc.field_1724.method_5628());
        boolean drawn = form != null && form.fluidInTerrain();
        DevAutoTest.log(when + ": puddle in the terrain " + held + ", drawn by the terrain " + drawn + ", sections: " + TerrainOverlay.describe(mc.field_1724.method_5628()));
        if (merged && !held) {
            DevAutoTest.fail(when + ": the puddle was not given to the terrain");
        }
        if (merged && !drawn) {
            DevAutoTest.fail(when + ": the terrain did not take the puddle over");
        }
        if (!merged && (held || drawn)) {
            DevAutoTest.fail(when + ": the puddle was not withdrawn from the terrain");
        }
    }

    private static void checkNoWater(class_310 mc, String when) {
        class_3222 server = AutoTestChecks.serverPlayer(mc);
        if (server == null || source == null) {
            return;
        }
        int water = 0;
        for (class_2338 pos : class_2338.method_10097((class_2338)source.method_10069(-10, -4, -10), (class_2338)source.method_10069(10, 2, 10))) {
            if (server.method_51469().method_8316(pos).method_15769()) continue;
            ++water;
        }
        DevAutoTest.log(when + ": " + water + " cells of water in the level");
        if (water > 0) {
            DevAutoTest.fail(when + ": water was placed in the level");
        }
    }

    private static void pourTwin(class_310 mc) {
        if (source == null) {
            return;
        }
        class_2338 twin = source.method_10069(20, 0, 0);
        DevGame.command(mc, "setblock " + twin.method_10263() + " " + twin.method_10264() + " " + twin.method_10260() + " minecraft:water");
    }

    private static void checkTwin(class_310 mc, String where) {
        class_3222 server = AutoTestChecks.serverPlayer(mc);
        if (server == null || source == null) {
            return;
        }
        class_3218 level = server.method_51469();
        class_2338 twin = source.method_10069(20, 0, 0);
        int wrong = 0;
        HashSet<class_2338> cells = new HashSet<class_2338>();
        for (FluidSpread.Cell cell : predicted) {
            class_2338 pos = cell.pos().method_10069(20, 0, 0);
            cells.add(pos);
            class_3610 real = level.method_8316(pos);
            if (real.equals((Object)cell.state()) || wrong++ >= 5) continue;
            DevAutoTest.log("  " + pos.method_23854() + ": predicted " + String.valueOf(cell.state()) + ", real " + String.valueOf(real));
        }
        int extra = 0;
        for (class_2338 pos : class_2338.method_10097((class_2338)twin.method_10069(-10, -4, -10), (class_2338)twin.method_10069(10, 1, 10))) {
            if (!level.method_8316(pos).method_15772().method_15780((class_3611)class_3612.field_15910) || cells.contains(pos) || extra++ >= 5) continue;
            DevAutoTest.log("  water not predicted at " + pos.method_23854());
        }
        DevAutoTest.log(String.format("water %s: %d cells predicted, %d differ, %d not predicted (real source on the twin ground)", where, predicted.size(), wrong, extra));
        if (wrong > 0 || extra > 0) {
            DevAutoTest.fail("the puddle is not the shape vanilla's water takes (" + where + ")");
        }
        DevGame.command(mc, String.format("fill %d %d %d %d %d %d minecraft:air replace minecraft:water", twin.method_10263() - 10, twin.method_10264() - 4, twin.method_10260() - 10, twin.method_10263() + 10, twin.method_10264() + 1, twin.method_10260() + 10));
    }
}

