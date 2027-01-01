/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1657
 *  net.minecraft.class_310
 *  net.minecraft.class_3532
 *  net.minecraft.class_5498
 */
package fr.skindeep.client.dev;

import fr.skindeep.client.KeyBindings;
import fr.skindeep.client.dev.AutoTestChecks;
import fr.skindeep.client.dev.DevAutoTest;
import fr.skindeep.client.dev.DevGame;
import fr.skindeep.client.form.Forms;
import fr.skindeep.client.form.PlayerForm;
import fr.skindeep.client.render.ShadowPass;
import fr.skindeep.power.PowerHitbox;
import java.util.List;
import java.util.Locale;
import net.minecraft.class_1657;
import net.minecraft.class_310;
import net.minecraft.class_3532;
import net.minecraft.class_5498;

final class ShapeSteps {
    private static float[] lookBefore;
    private static int lastStandIns;

    private ShapeSteps() {
    }

    static List<DevAutoTest.Step> trunk(class_310 mc) {
        return List.of(new DevAutoTest.Step("trunk", 10, () -> {
            mc.field_1724.method_36456(-90.0f);
            mc.field_1724.method_36457(15.0f);
            DevGame.command(mc, "fill ~2 ~1 ~ ~2 ~5 ~ minecraft:oak_log");
            DevGame.command(mc, "fill ~2 ~ ~ ~2 ~ ~ minecraft:air");
            DevGame.command(mc, "fill ~2 ~-1 ~ ~2 ~-1 ~ minecraft:oak_log");
            DevGame.command(mc, "item replace entity @s weapon.mainhand with minecraft:oak_log");
        }), new DevAutoTest.Step("cube in front of the trunk", 15, () -> mc.field_1690.field_1832.method_23481(true)), new DevAutoTest.Step("into the hollow", 15, () -> DevGame.command(mc, "tp @s ~2 ~ ~ -60 20")), new DevAutoTest.Step("disguise", 6, () -> DevAutoTest.press(KeyBindings.DISGUISE)), new DevAutoTest.Step("block wave", 9, () -> DevAutoTest.shot(mc, "21-block-wave")), new DevAutoTest.Step("block voxels", 6, () -> DevAutoTest.shot(mc, "22a-block-voxels")), new DevAutoTest.Step("solidification", 9, () -> DevAutoTest.shot(mc, "22b-block-solidification")), new DevAutoTest.Step("solid block", 2, () -> {
            DevAutoTest.shot(mc, "23-block-solid");
            PlayerForm form = Forms.get(mc.field_1724.method_5628());
            boolean solid = form != null && form.isSolidBlock();
            DevAutoTest.log("solid block: " + solid + (String)(form != null && form.disguise() != null ? ", " + String.valueOf(form.disguise().state()) + " at " + form.disguise().pos().method_23854() : ""));
            DevAutoTest.log(String.format("position %.3f %.3f %.3f", mc.field_1724.method_23317(), mc.field_1724.method_23318(), mc.field_1724.method_23321()));
            if (!solid) {
                DevAutoTest.fail("the disguise did not become a solid block");
            }
            ShapeSteps.checkShadow(form, 0.0f, "disguised as a block");
            AutoTestChecks.checkHeight(mc, 1.0f, "disguised");
            if (Math.abs(class_3532.method_15385((double)mc.field_1724.method_23317()) - 0.5) > 0.001 || Math.abs(class_3532.method_15385((double)mc.field_1724.method_23321()) - 0.5) > 0.001) {
                DevAutoTest.fail("the disguised player is not at the center of its cell");
            }
        }), new DevAutoTest.Step("block in first-person", 10, () -> mc.field_1690.method_31043(class_5498.field_26664)), new DevAutoTest.Step("block frame", 2, () -> DevAutoTest.shot(mc, "24-block-first-person")), new DevAutoTest.Step("block in F5", 10, () -> {
            mc.field_1690.method_31043(class_5498.field_26665);
            mc.field_1724.method_36457(5.0f);
        }), new DevAutoTest.Step("back to cube", 4, () -> DevAutoTest.press(KeyBindings.DISGUISE)), new DevAutoTest.Step("block coming apart", 20, () -> DevAutoTest.shot(mc, "25-block-back")), new DevAutoTest.Step("cube again", 2, () -> {
            DevAutoTest.shot(mc, "26-block-cube");
            AutoTestChecks.checkHeight(mc, 0.9f, "back to cube");
        }));
    }

    static List<DevAutoTest.Step> mobs(class_310 mc) {
        return List.of(new DevAutoTest.Step("to an open spot", 10, () -> DevGame.command(mc, "tp @s ~-12 ~ ~-12 -90 20")), new DevAutoTest.Step("standing up", 25, () -> mc.field_1690.field_1832.method_23481(false)), new DevAutoTest.Step("cow", 25, () -> {
            mc.field_1724.method_36456(-90.0f);
            mc.field_1724.method_36457(25.0f);
            DevGame.command(mc, "item replace entity @s weapon.mainhand with minecraft:air");
            DevGame.command(mc, "summon minecraft:cow ~2.5 ~ ~ {NoAI:1b,Rotation:[-90f,0f]}");
        }), new DevAutoTest.Step("click on the cow", 2, () -> {
            DevAutoTest.log("target: " + String.valueOf(mc.field_1765));
            DevAutoTest.press(mc.field_1690.field_1904);
        }), new DevAutoTest.Step("cow removed", 4, () -> DevGame.command(mc, "tp @e[type=minecraft:cow] ~ -300 ~")), new DevAutoTest.Step("flight to the cow", 12, () -> DevAutoTest.shot(mc, "27-mob-flight")), new DevAutoTest.Step("pinning", 16, () -> DevAutoTest.shot(mc, "28-mob-pinning")), new DevAutoTest.Step("cow", 2, () -> {
            DevAutoTest.shot(mc, "29-mob-cow");
            PlayerForm form = Forms.get(mc.field_1724.method_5628());
            if (form == null || !form.isMobSolid()) {
                DevAutoTest.fail("the player did not become a cow");
            }
            ShapeSteps.checkShadow(form, 0.7f, "as a cow");
            AutoTestChecks.checkHeight(mc, 1.4f, "as a cow");
            DevAutoTest.log("pose: " + String.valueOf(mc.field_1724.method_18376()) + ", eyes " + mc.field_1724.method_5751());
        }), new DevAutoTest.Step("cow low sun", 20, () -> ShapeSteps.lowSun(mc, true)), new DevAutoTest.Step("cow shadow", 2, () -> {
            if (ShadowPass.packInUse()) {
                DevAutoTest.shot(mc, "29b-mob-cow-shadow");
            }
            ShapeSteps.lowSun(mc, false);
        }), new DevAutoTest.Step("cow walking", 10, () -> mc.field_1690.field_1894.method_23481(true)), new DevAutoTest.Step("cow steps", 2, () -> {
            DevAutoTest.shot(mc, "30-cow-walk");
            mc.field_1690.field_1894.method_23481(false);
        }), new DevAutoTest.Step("cow in first-person", 15, () -> {
            mc.field_1690.method_31043(class_5498.field_26664);
            DevGame.hideGui(mc, false);
            mc.field_1724.method_36457(10.0f);
        }), new DevAutoTest.Step("cow eyes", 2, () -> {
            DevAutoTest.shot(mc, "31-cow-first-person");
            DevAutoTest.log(String.format("camera %.2f above the feet", DevGame.cameraPosition((class_310)mc).field_1351 - mc.field_1724.method_23318()));
        }), new DevAutoTest.Step("chicken", 25, () -> {
            mc.field_1690.method_31043(class_5498.field_26665);
            DevGame.hideGui(mc, true);
            mc.field_1724.method_36457(30.0f);
            DevGame.command(mc, "summon minecraft:chicken ~2 ~ ~ {NoAI:1b,Rotation:[-90f,0f]}");
        }), new DevAutoTest.Step("click on the chicken", 2, () -> {
            DevAutoTest.log("target: " + String.valueOf(mc.field_1765));
            DevAutoTest.press(mc.field_1690.field_1904);
        }), new DevAutoTest.Step("chicken removed", 8, () -> DevGame.command(mc, "tp @e[type=minecraft:chicken] ~ -300 ~")), new DevAutoTest.Step("cow coming apart", 10, () -> DevAutoTest.shot(mc, "32-cow-to-chicken")), new DevAutoTest.Step("to the chicken", 26, () -> DevAutoTest.shot(mc, "33-to-chicken")), new DevAutoTest.Step("chicken", 2, () -> {
            DevAutoTest.shot(mc, "34-chicken");
            PlayerForm form = Forms.get(mc.field_1724.method_5628());
            if (form == null || !form.isMobSolid()) {
                DevAutoTest.fail("the player did not become a chicken");
            }
            AutoTestChecks.checkHeight(mc, 0.7f, "as a chicken");
        }), new DevAutoTest.Step("back to swarm", 10, () -> DevAutoTest.press(KeyBindings.TOGGLE_FORM)), new DevAutoTest.Step("chicken coming apart", 25, () -> DevAutoTest.shot(mc, "35-chicken-back")), new DevAutoTest.Step("swarm again", 2, () -> {
            DevAutoTest.shot(mc, "36-swarm");
            AutoTestChecks.checkHeight(mc, 1.8f, "back to swarm");
            if (PowerHitbox.forcedPose((class_1657)mc.field_1724) != null) {
                DevAutoTest.fail("pose still forced after the mob");
            }
        }), new DevAutoTest.Step("swarm low sun", 20, () -> ShapeSteps.lowSun(mc, true)), new DevAutoTest.Step("swarm shadow", 2, () -> {
            if (ShadowPass.packInUse()) {
                DevAutoTest.shot(mc, "36b-swarm-shadow");
            }
            ShapeSteps.lowSun(mc, false);
        }));
    }

    private static void lowSun(class_310 mc, boolean low) {
        if (!ShadowPass.packInUse()) {
            return;
        }
        DevGame.command(mc, low ? "time set 11500" : "time set noon");
        if (low) {
            lookBefore = new float[]{mc.field_1724.method_36454(), mc.field_1724.method_36455()};
            DevGame.command(mc, "tp @s ~ ~ ~ 180 35");
        } else if (lookBefore != null) {
            DevGame.command(mc, String.format(Locale.ROOT, "tp @s ~ ~ ~ %.1f %.1f", Float.valueOf(lookBefore[0]), Float.valueOf(lookBefore[1])));
            lookBefore = null;
        }
    }

    static List<DevAutoTest.Step> trapdoor(class_310 mc) {
        return List.of(new DevAutoTest.Step("trapdoor in hand", 10, () -> {
            mc.field_1724.method_36457(35.0f);
            DevGame.command(mc, "item replace entity @s weapon.mainhand with minecraft:oak_trapdoor");
            DevGame.command(mc, "item replace entity @s weapon.offhand with minecraft:torch");
        }), new DevAutoTest.Step("held items", 3, () -> mc.field_1690.method_31043(class_5498.field_26666)), new DevAutoTest.Step("held items seen", 2, () -> {
            DevAutoTest.shot(mc, "42z-held-items");
            mc.field_1690.method_31043(class_5498.field_26665);
            PlayerForm form = Forms.get(mc.field_1724.method_5628());
            boolean shown = form != null && form.showsHeldItems();
            DevAutoTest.log("held items shown as a swarm: " + shown);
            if (!shown) {
                DevAutoTest.fail("the items in hands are not drawn as a swarm");
            }
            DevGame.command(mc, "item replace entity @s weapon.offhand with minecraft:air");
        }), new DevAutoTest.Step("trapdoor disguise", 4, () -> DevAutoTest.press(KeyBindings.DISGUISE)), new DevAutoTest.Step("trapdoor wave", 5, () -> DevAutoTest.shot(mc, "43-trapdoor-wave")), new DevAutoTest.Step("trapdoor flight", 6, () -> DevAutoTest.shot(mc, "44-trapdoor-flight")), new DevAutoTest.Step("trapdoor voxels", 9, () -> DevAutoTest.shot(mc, "45-trapdoor-voxels")), new DevAutoTest.Step("trapdoor solidification", 9, () -> DevAutoTest.shot(mc, "46-trapdoor-solidification")), new DevAutoTest.Step("trapdoor solid", 2, () -> {
            DevAutoTest.shot(mc, "47-trapdoor-solid");
            PlayerForm form = Forms.get(mc.field_1724.method_5628());
            if (form == null || !form.isSolidBlock()) {
                DevAutoTest.fail("the trapdoor disguise did not become a solid block");
            }
            ShapeSteps.checkShadow(form, 0.0f, "disguised as a trapdoor");
        }), new DevAutoTest.Step("trapdoor back", 6, () -> DevAutoTest.press(KeyBindings.DISGUISE)), new DevAutoTest.Step("trapdoor peeling off", 8, () -> DevAutoTest.shot(mc, "48-trapdoor-back")), new DevAutoTest.Step("trapdoor gone", 30, () -> DevAutoTest.shot(mc, "49-trapdoor-back")), new DevAutoTest.Step("human", 40, () -> {
            DevGame.command(mc, "item replace entity @s weapon.mainhand with minecraft:air");
            DevAutoTest.press(KeyBindings.TOGGLE_FORM);
        }), new DevAutoTest.Step("human again", 2, () -> DevAutoTest.shot(mc, "37-human")));
    }

    private static void checkShadow(PlayerForm form, float expected, String as) {
        float radius = form != null ? form.shadowRadius(0.5f) : 0.5f;
        DevAutoTest.log(String.format(Locale.ROOT, "shadow %s: %.2f (expected %.2f)", as, Float.valueOf(radius), Float.valueOf(expected)));
        if (Math.abs(radius - expected) > 0.02f) {
            DevAutoTest.fail("the player's shadow " + as + " is not the right one");
        }
        int standIns = ShadowPass.standIns() - lastStandIns;
        lastStandIns = ShadowPass.standIns();
        if (ShadowPass.packInUse()) {
            DevAutoTest.log("shadow map " + as + ": " + standIns + " stand-ins drawn since the last check");
            if (standIns == 0) {
                DevAutoTest.fail("the shader pack's shadow map never drew what stands in for the player " + as);
            }
        }
    }
}

