/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1657
 *  net.minecraft.class_2561
 *  net.minecraft.class_310
 *  net.minecraft.class_4185
 *  net.minecraft.class_433
 *  net.minecraft.class_437
 */
package fr.skindeep.client.dev;

import fr.skindeep.ability.Ability;
import fr.skindeep.ability.AbilitySet;
import fr.skindeep.client.ability.ClientAbilities;
import fr.skindeep.client.dev.DevAutoTest;
import fr.skindeep.client.dev.DevGame;
import fr.skindeep.client.gui.AbilityTreeScreen;
import java.util.List;
import net.minecraft.class_1657;
import net.minecraft.class_2561;
import net.minecraft.class_310;
import net.minecraft.class_4185;
import net.minecraft.class_433;
import net.minecraft.class_437;

final class AbilitySteps {
    private static int windowWidth;
    private static int windowHeight;

    private AbilitySteps() {
    }

    private static AbilityTreeScreen tree(class_310 minecraft) {
        return (AbilityTreeScreen)DevGame.screen(minecraft);
    }

    private static void checkLayout(class_310 minecraft, String when) {
        class_437 class_4372 = DevGame.screen(minecraft);
        if (!(class_4372 instanceof AbilityTreeScreen)) {
            DevAutoTest.fail("the abilities screen is not open (" + when + ")");
            return;
        }
        AbilityTreeScreen screen = (AbilityTreeScreen)class_4372;
        List<class_4185> widgets = screen.treeWidgets();
        int problems = 0;
        for (int i = 0; i < widgets.size(); ++i) {
            class_4185 a = widgets.get(i);
            if (a.method_46426() < 0 || a.method_46426() + a.method_25368() > screen.field_22789 || a.method_46427() + a.method_25364() > screen.field_22790 - 28) {
                ++problems;
            }
            for (int j = i + 1; j < widgets.size(); ++j) {
                class_4185 b = widgets.get(j);
                if (a.method_46426() >= b.method_46426() + b.method_25368() || b.method_46426() >= a.method_46426() + a.method_25368() || a.method_46427() >= b.method_46427() + b.method_25364() || b.method_46427() >= a.method_46427() + a.method_25364()) continue;
                ++problems;
            }
        }
        DevAutoTest.log("abilities tree, " + when + ": " + widgets.size() + " buttons on a " + screen.field_22789 + " x " + screen.field_22790 + " screen, " + problems + " out of place");
        if (problems > 0) {
            DevAutoTest.fail("abilities tree, " + when + ": buttons overlap or leave the room");
        }
    }

    static List<DevAutoTest.Step> steps(class_310 minecraft) {
        return List.of(new DevAutoTest.Step("abilities pause button", 20, () -> {
            if (!ClientAbilities.admin()) {
                DevAutoTest.fail("the server did not say the owner is an admin");
            }
            class_433 pause = new class_433(true);
            minecraft.method_1507((class_437)pause);
            String label = class_2561.method_43471((String)"skindeep.screen.abilities.button").getString();
            boolean found = pause.method_25396().stream().anyMatch(child -> {
                class_4185 button;
                return child instanceof class_4185 && (button = (class_4185)child).method_25369().getString().equals(label);
            });
            if (!found) {
                DevAutoTest.fail("no Skin Deep button in the pause menu");
            }
            minecraft.method_1507((class_437)new AbilityTreeScreen((class_437)pause));
        }), new DevAutoTest.Step("abilities tree", 10, () -> {
            DevAutoTest.shot(minecraft, "90-abilities-tree");
            AbilitySteps.checkLayout(minecraft, "folded");
            AbilitySteps.tree(minecraft).expandAll();
        }), new DevAutoTest.Step("abilities tree unfolded", 10, () -> {
            DevAutoTest.shot(minecraft, "90b-abilities-tree-unfolded");
            AbilitySteps.checkLayout(minecraft, "unfolded");
            windowWidth = minecraft.method_22683().method_4489();
            windowHeight = minecraft.method_22683().method_4506();
            DevGame.resizeWindow(minecraft, 760, 330);
        }), new DevAutoTest.Step("abilities tree in a short window", 10, () -> {
            DevAutoTest.shot(minecraft, "90c-abilities-tree-short");
            AbilitySteps.checkLayout(minecraft, "unfolded, short window");
            DevGame.resizeWindow(minecraft, windowWidth, windowHeight);
            AbilityTreeScreen.resetFolds();
        }), new DevAutoTest.Step("abilities tree closed", 10, () -> {
            ClientAbilities.sendRules(AbilitySet.ALL.with(Ability.CUBE, false), false);
            minecraft.method_1507(null);
        }), new DevAutoTest.Step("abilities rules sent", 20, () -> {
            if (ClientAbilities.rules().contains(Ability.CUBE)) {
                DevAutoTest.fail("the server did not send back the rules with the cube off");
            }
            if (!ClientAbilities.of((class_1657)minecraft.field_1724).contains(Ability.CUBE)) {
                DevAutoTest.fail("the owner lost the cube: admins are exempt");
            }
            ClientAbilities.sendRules(AbilitySet.ALL, false);
        }), new DevAutoTest.Step("abilities rules restored", 2, () -> {
            if (!ClientAbilities.rules().equals(AbilitySet.ALL)) {
                DevAutoTest.fail("the rules were not restored");
            }
            DevAutoTest.log("abilities: OK");
        }));
    }
}

