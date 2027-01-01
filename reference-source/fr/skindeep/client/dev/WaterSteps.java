/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1657
 *  net.minecraft.class_304
 *  net.minecraft.class_310
 *  net.minecraft.class_3675$class_306
 *  net.minecraft.class_5498
 *  net.minecraft.class_746
 */
package fr.skindeep.client.dev;

import fr.skindeep.client.KeyBindings;
import fr.skindeep.client.dev.AutoTestChecks;
import fr.skindeep.client.dev.BoatWatch;
import fr.skindeep.client.dev.DevAutoTest;
import fr.skindeep.client.dev.DevGame;
import fr.skindeep.client.dev.LandingWatch;
import fr.skindeep.client.form.Forms;
import fr.skindeep.client.form.PlayerForm;
import fr.skindeep.power.WaterWalk;
import java.util.List;
import net.minecraft.class_1657;
import net.minecraft.class_304;
import net.minecraft.class_310;
import net.minecraft.class_3675;
import net.minecraft.class_5498;
import net.minecraft.class_746;

final class WaterSteps {
    private static float waterHealth;

    private WaterSteps() {
    }

    static List<DevAutoTest.Step> steps(class_310 mc) {
        return List.of(new DevAutoTest.Step("pool", 30, () -> {
            DevGame.command(mc, "clear @s");
            DevGame.command(mc, "fill ~-6 ~-3 ~3 ~6 ~-1 ~16 minecraft:water");
            DevGame.command(mc, "tp @s ~ ~ ~ 0 25");
        }), new DevAutoTest.Step("onto the water", 16, () -> {
            mc.field_1690.field_1894.method_23481(true);
            BoatWatch.mountWatch = true;
        }), new DevAutoTest.Step("becoming a boat", 12, () -> DevAutoTest.shot(mc, "60-water-boat-forming")), new DevAutoTest.Step("walking on water", 2, () -> {
            DevAutoTest.shot(mc, "60a-water-walking");
            AutoTestChecks.checkOnWater(mc, "walking on water");
            BoatWatch.discWatch = true;
            BoatWatch.eyeWatch = true;
        }), new DevAutoTest.Step("boat ride", 10, () -> {}), new DevAutoTest.Step("boat turn left", 12, () -> {
            AutoTestChecks.checkRiding(mc, "boat ride");
            mc.field_1690.field_1894.method_23481(false);
            mc.field_1690.field_1913.method_23481(true);
        }), new DevAutoTest.Step("boat back", 8, () -> {
            DevAutoTest.shot(mc, "60c-water-turning");
            mc.field_1690.field_1913.method_23481(false);
            mc.field_1690.field_1881.method_23481(true);
        }), new DevAutoTest.Step("boat turn right", 10, () -> {
            DevAutoTest.shot(mc, "60d-water-backward");
            mc.field_1690.field_1881.method_23481(false);
            mc.field_1690.field_1849.method_23481(true);
        }), new DevAutoTest.Step("stop on the water", 30, () -> mc.field_1690.field_1849.method_23481(false)), new DevAutoTest.Step("standing on water", 2, () -> {
            DevAutoTest.shot(mc, "60b-water-standing");
            AutoTestChecks.checkOnWater(mc, "in the boat");
            AutoTestChecks.checkRiding(mc, "in the boat");
            AutoTestChecks.checkBoatOverlap(mc);
        }), new DevAutoTest.Step("water in first-person", 8, () -> {
            mc.field_1690.method_31043(class_5498.field_26664);
            mc.field_1724.method_36457(65.0f);
        }), new DevAutoTest.Step("water boat in first-person", 2, () -> DevAutoTest.shot(mc, "61-water-first-person")), new DevAutoTest.Step("shift on the water", 3, () -> {
            mc.field_1690.method_31043(class_5498.field_26665);
            mc.field_1724.method_36457(25.0f);
            BoatWatch.discWatch = false;
            BoatWatch.eyeWatch = false;
            BoatWatch.reportBoatRide();
            mc.field_1690.field_1832.method_23481(true);
        }), new DevAutoTest.Step("shift released", 4, () -> mc.field_1690.field_1832.method_23481(false)), new DevAutoTest.Step("boat dissolving", 30, () -> DevAutoTest.shot(mc, "62-water-shift")), new DevAutoTest.Step("in the water", 2, () -> {
            PlayerForm form;
            DevAutoTest.shot(mc, "63-water-sunk");
            DevAutoTest.log("shift on the water: in water " + mc.field_1724.method_5799() + ", riding " + mc.field_1724.method_5765());
            if (!mc.field_1724.method_5799() || mc.field_1724.method_5765()) {
                DevAutoTest.fail("after Shift, the player should be in the water, out of the boat");
            }
            if ((form = Forms.get(mc.field_1724.method_5628())) != null && form.wanted().swarm()) {
                DevAutoTest.fail("Shift on the water should turn the power off");
            }
            AutoTestChecks.checkNoSwarmBoat(mc, "after Shift");
            AutoTestChecks.checkHeight(mc, 1.8f, "human in the water");
        }), new DevAutoTest.Step("power on in the water with V", 40, () -> DevAutoTest.press(KeyBindings.TOGGLE_FORM)), new DevAutoTest.Step("swarm in the water", 2, () -> {
            DevAutoTest.shot(mc, "63b-water-swarm-diving");
            PlayerForm form = Forms.get(mc.field_1724.method_5628());
            DevAutoTest.log("V in the water: swarm " + (form != null && form.wanted().swarm()) + ", in water " + mc.field_1724.method_5799() + ", seated " + WaterWalk.isSeated((class_1657)mc.field_1724));
            if (form == null || !form.wanted().swarm()) {
                DevAutoTest.fail("V in the water should turn the power on");
            }
            if (!mc.field_1724.method_5799() || WaterWalk.isSeated((class_1657)mc.field_1724)) {
                DevAutoTest.fail("the power turned on in the water should leave the swarm in the water");
            }
            AutoTestChecks.checkNoSwarmBoat(mc, "V in the water");
            DevAutoTest.press(KeyBindings.TOGGLE_FORM);
        }), new DevAutoTest.Step("power off in the water", 40, () -> {}), new DevAutoTest.Step("sneaking in the water", 3, () -> mc.field_1690.field_1832.method_23481(true)), new DevAutoTest.Step("shift right-click", 2, () -> class_304.method_1420((class_3675.class_306)KeyBindings.boundKey(mc.field_1690.field_1904))), new DevAutoTest.Step("power on in the water", 80, () -> mc.field_1690.field_1832.method_23481(false)), new DevAutoTest.Step("carried up", 2, () -> {
            DevAutoTest.shot(mc, "64-water-carried-up");
            AutoTestChecks.checkOnWater(mc, "carried up by the water");
        }), new DevAutoTest.Step("survival above the water", 5, () -> DevGame.command(mc, "gamemode survival")), new DevAutoTest.Step("fall onto the water", 90, () -> {
            waterHealth = AutoTestChecks.serverHealth(mc);
            LandingWatch.watchLanding(mc, "30", new Object[0]);
        }), new DevAutoTest.Step("after the fall onto the water", 2, () -> {
            AutoTestChecks.checkImpact(mc, -1.0f, -1.0f, "fall onto the water");
            AutoTestChecks.checkOnWater(mc, "after the fall onto the water");
            float health = AutoTestChecks.serverHealth(mc);
            DevAutoTest.log(String.format("fall onto the water: health %.1f -> %.1f", Float.valueOf(waterHealth), Float.valueOf(health)));
            if (health < waterHealth) {
                DevAutoTest.fail("the fall onto the water hurt");
            }
            DevGame.command(mc, "gamemode creative");
        }), new DevAutoTest.Step("drive to the bank", 70, () -> {
            BoatWatch.eyeWatch = true;
            BoatWatch.eyeMax = 0.0f;
            mc.field_1724.method_36456(-90.0f);
            if (mc.field_1724.method_5854() != null) {
                mc.field_1724.method_5854().method_36456(-90.0f);
                mc.field_1724.method_5854().field_5982 = -90.0f;
            }
            mc.field_1690.field_1894.method_23481(true);
        }), new DevAutoTest.Step("on the bank", 30, () -> {
            DevAutoTest.shot(mc, "65-water-ashore");
            BoatWatch.eyeWatch = false;
            BoatWatch.logEyes("getting ashore");
        }), new DevAutoTest.Step("standing on the bank", 2, () -> {
            mc.field_1690.field_1894.method_23481(false);
            DevAutoTest.shot(mc, "66-water-ashore-standing");
            class_746 player = mc.field_1724;
            DevAutoTest.log("ashore: in water " + player.method_5799() + ", riding " + player.method_5765() + ", on ground " + player.method_24828());
            if (player.method_5799() || player.method_5765() || !player.method_24828()) {
                DevAutoTest.fail("the player should be ashore, on foot");
            }
            AutoTestChecks.checkNoSwarmBoat(mc, "ashore");
            AutoTestChecks.checkHeight(mc, 1.8f, "standing on the bank");
        }), new DevAutoTest.Step("power off at the end", 40, () -> DevAutoTest.press(KeyBindings.TOGGLE_FORM)));
    }
}

