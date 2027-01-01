/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_310
 */
package fr.skindeep.client.dev;

import fr.skindeep.client.KeyBindings;
import fr.skindeep.client.dev.AutoTestChecks;
import fr.skindeep.client.dev.DevAutoTest;
import fr.skindeep.client.dev.DevGame;
import fr.skindeep.client.dev.FramePerf;
import fr.skindeep.client.form.Forms;
import fr.skindeep.client.form.PlayerForm;
import java.util.List;
import net.minecraft.class_310;

final class ArmorSteps {
    private static final int BENCH_TICKS = 100;
    private static int nakedVoxels;
    private static final String[] ARMOR;

    private ArmorSteps() {
    }

    static List<DevAutoTest.Step> steps(class_310 mc) {
        return List.of(new DevAutoTest.Step("bench setup", 20, () -> {
            mc.field_1690.method_42433().method_41748((Object)false);
            mc.field_1690.method_42524().method_41748((Object)260);
            mc.field_1724.method_36457(10.0f);
        }), new DevAutoTest.Step("bench human", 100, () -> FramePerf.start(1)), new DevAutoTest.Step("bench human end", 60, () -> {
            DevAutoTest.log("bench, human: " + FramePerf.stop());
            DevAutoTest.press(KeyBindings.TOGGLE_FORM);
        }), new DevAutoTest.Step("bench naked swarm", 100, () -> {
            nakedVoxels = AutoTestChecks.bodyCount(mc);
            FramePerf.start(1);
        }), new DevAutoTest.Step("bench naked swarm x2", 100, () -> {
            DevAutoTest.log("bench, naked swarm: " + FramePerf.stop());
            FramePerf.start(2);
        }), new DevAutoTest.Step("armor on", 2, () -> {
            DevAutoTest.log("bench, naked swarm drawn twice: " + FramePerf.stop());
            String[] slots = new String[]{"head", "chest", "legs", "feet"};
            for (int i = 0; i < slots.length; ++i) {
                DevGame.command(mc, "item replace entity @s armor." + slots[i] + " with minecraft:" + ARMOR[i]);
            }
        }), new DevAutoTest.Step("armor arriving", 25, () -> DevAutoTest.shot(mc, "50a-armor-on-swarm")), new DevAutoTest.Step("bench armored swarm", 100, () -> {
            DevAutoTest.shot(mc, "50b-armor-on-swarm");
            PlayerForm form = Forms.get(mc.field_1724.method_5628());
            int armored = AutoTestChecks.bodyCount(mc);
            int armorVoxels = 0;
            if (form != null) {
                for (int k = 0; k < form.body().count; ++k) {
                    if (form.body().material[k] == 0) continue;
                    ++armorVoxels;
                }
            }
            DevAutoTest.log("armor: naked " + nakedVoxels + " voxels, armored " + armored + " of which " + armorVoxels + " armor (" + (form != null ? form.body().hiddenByArmor : -1) + " pixels hidden under the armor)");
            if (armorVoxels == 0) {
                DevAutoTest.fail("the armor has no voxels");
            }
            if (form == null || form.body().hiddenByArmor <= 0) {
                DevAutoTest.fail("no skin pixel hidden under the armor");
            }
            if (form == null || !form.body().anyGlint) {
                DevAutoTest.fail("the enchanted helmet has no glint");
            }
            FramePerf.start(1);
        }), new DevAutoTest.Step("bench armored swarm x2", 100, () -> {
            DevAutoTest.log("bench, armored swarm: " + FramePerf.stop());
            FramePerf.start(2);
        }), new DevAutoTest.Step("bench end", 40, () -> {
            DevAutoTest.log("bench, armored swarm drawn twice: " + FramePerf.stop());
            mc.field_1690.method_42433().method_41748((Object)true);
            mc.field_1690.method_42524().method_41748((Object)120);
            DevAutoTest.press(KeyBindings.TOGGLE_FORM);
        }), new DevAutoTest.Step("armored human", 2, () -> DevAutoTest.shot(mc, "52-armor-human")), new DevAutoTest.Step("armored activation", 7, () -> DevAutoTest.press(KeyBindings.TOGGLE_FORM)), new DevAutoTest.Step("armored wave", 25, () -> DevAutoTest.shot(mc, "53-armor-wave")), new DevAutoTest.Step("armored swarm", 5, () -> DevAutoTest.shot(mc, "54-armor-swarm")), new DevAutoTest.Step("helmet off", 3, () -> DevGame.command(mc, "item replace entity @s armor.head with minecraft:air")), new DevAutoTest.Step("helmet leaving", 20, () -> DevAutoTest.shot(mc, "55a-helmet-off")), new DevAutoTest.Step("helmet gone", 2, () -> DevAutoTest.shot(mc, "55b-helmet-off")));
    }

    static {
        ARMOR = new String[]{"diamond_helmet[minecraft:enchantments={\"minecraft:protection\":1}]", "iron_chestplate[minecraft:trim={pattern:\"minecraft:coast\",material:\"minecraft:gold\"}]", "leather_leggings[minecraft:dyed_color=11546150]", "golden_boots"};
    }
}

