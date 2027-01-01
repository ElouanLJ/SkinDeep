/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1657
 *  net.minecraft.class_310
 *  net.minecraft.class_437
 *  net.minecraft.class_490
 */
package fr.skindeep.client.dev;

import fr.skindeep.ability.Ability;
import fr.skindeep.ability.SkillTree;
import fr.skindeep.client.ability.ClientAbilities;
import fr.skindeep.client.dev.DevAutoTest;
import fr.skindeep.client.dev.DevGame;
import fr.skindeep.client.gui.SkillTreeButton;
import fr.skindeep.client.gui.SkillTreeScreen;
import java.util.List;
import java.util.Map;
import net.minecraft.class_1657;
import net.minecraft.class_310;
import net.minecraft.class_437;
import net.minecraft.class_490;

final class SkillSteps {
    private static boolean wasCreative;
    private static int levelBefore;

    private SkillSteps() {
    }

    private static SkillTreeScreen tree(class_310 minecraft) {
        class_437 class_4372 = DevGame.screen(minecraft);
        if (class_4372 instanceof SkillTreeScreen) {
            SkillTreeScreen screen = (SkillTreeScreen)class_4372;
            return screen;
        }
        DevAutoTest.fail("the skill tree screen is not open");
        return null;
    }

    private static void checkLayout(SkillTreeScreen screen, SkillTree.Branch tab) {
        Map<Ability, int[]> layout = screen.layoutForTest();
        int[] area = screen.areaForTest();
        int problems = 0;
        List<int[]> boxes = List.copyOf(layout.values());
        for (int i = 0; i < boxes.size(); ++i) {
            int[] a = boxes.get(i);
            if (a[0] < area[0] || a[1] < area[1] || a[0] + 22 > area[0] + area[2] || a[1] + 22 > area[1] + area[3]) {
                ++problems;
            }
            for (int j = i + 1; j < boxes.size(); ++j) {
                int[] b = boxes.get(j);
                if (Math.abs(a[0] - b[0]) >= 24 || Math.abs(a[1] - b[1]) >= 24) continue;
                ++problems;
            }
        }
        if (!layout.keySet().containsAll(tab.skills())) {
            ++problems;
        }
        DevAutoTest.log("skill tree, " + String.valueOf((Object)tab) + ": " + layout.size() + " skills in a " + area[2] + " x " + area[3] + " area, " + problems + " out of place");
        if (problems > 0) {
            DevAutoTest.fail("skill tree, " + String.valueOf((Object)tab) + ": skills overlap, leave the area or are missing");
        }
    }

    private static int level(class_310 minecraft) {
        return minecraft.field_1724.field_7520;
    }

    static List<DevAutoTest.Step> steps(class_310 minecraft) {
        return List.of(new DevAutoTest.Step("skill tree on", 20, () -> {
            wasCreative = minecraft.field_1724.method_68878();
            DevGame.command(minecraft, "skindeep skills @s revoke all");
            DevGame.command(minecraft, "experience set @s 0 levels");
            DevGame.command(minecraft, "gamemode survival");
            DevGame.command(minecraft, "skindeep skilltree true");
        }), new DevAutoTest.Step("skill tree locks everything", 10, () -> {
            if (!ClientAbilities.skillTreeApplies((class_1657)minecraft.field_1724)) {
                DevAutoTest.fail("the skill tree does not apply in survival");
            }
            if (ClientAbilities.of((class_1657)minecraft.field_1724).usable(Ability.SWARM)) {
                DevAutoTest.fail("the swarm is usable without its skill");
            }
            if (!ClientAbilities.owned().isEmpty()) {
                DevAutoTest.fail("skills owned after revoke all: " + String.valueOf(ClientAbilities.owned()));
            }
            minecraft.method_1507((class_437)new class_490((class_1657)minecraft.field_1724));
        }), new DevAutoTest.Step("skill tree button", 10, () -> {
            class_437 patt0$temp = DevGame.screen(minecraft);
            if (!(patt0$temp instanceof class_490)) {
                DevAutoTest.fail("the inventory is not open");
                return;
            }
            class_490 inventory = (class_490)patt0$temp;
            SkillTreeButton button = inventory.method_25396().stream().filter(child -> child instanceof SkillTreeButton).map(child -> (SkillTreeButton)((Object)((Object)child))).findFirst().orElse(null);
            DevAutoTest.shot(minecraft, "160-inventory-skills-button");
            if (button == null) {
                DevAutoTest.fail("no skill tree button in the inventory");
            } else {
                button.press();
            }
        }), new DevAutoTest.Step("skill tree without levels", 10, () -> {
            SkillTreeScreen screen = SkillSteps.tree(minecraft);
            if (screen == null) {
                return;
            }
            screen.showForTest(SkillTree.Branch.FORMS);
            DevAutoTest.shot(minecraft, "161-skills-no-levels");
            screen.holdForTest(Ability.SWARM);
            if (screen.holdProgress() >= 0.0f) {
                DevAutoTest.fail("a skill too expensive could be held");
            }
            screen.releaseForTest();
            DevGame.command(minecraft, "experience add @s 30 levels");
        }), new DevAutoTest.Step("skill tree hold", 12, () -> {
            SkillTreeScreen screen = SkillSteps.tree(minecraft);
            if (screen == null) {
                return;
            }
            levelBefore = SkillSteps.level(minecraft);
            DevAutoTest.log("level before buying: " + levelBefore);
            screen.holdForTest(Ability.SWARM);
            if (screen.holdProgress() < 0.0f) {
                DevAutoTest.fail("the swarm could not be held with " + levelBefore + " levels");
            }
        }), new DevAutoTest.Step("skill tree holding", 12, () -> {
            SkillTreeScreen screen = SkillSteps.tree(minecraft);
            if (screen == null) {
                return;
            }
            DevAutoTest.log("hold: " + screen.holdProgress());
            DevAutoTest.shot(minecraft, "162-skills-holding");
            if (screen.holdProgress() <= 0.2f) {
                DevAutoTest.fail("the hold does not fill up: " + screen.holdProgress());
            }
        }), new DevAutoTest.Step("skill tree burst", 20, () -> {
            DevAutoTest.shot(minecraft, "163-skills-bought");
            SkillTreeScreen screen = SkillSteps.tree(minecraft);
            if (screen != null) {
                screen.releaseForTest();
            }
        }), new DevAutoTest.Step("skill tree bought", 30, () -> {
            SkillTreeScreen screen;
            int cost = SkillTree.baseCost(Ability.SWARM);
            if (!ClientAbilities.owned().contains((Object)Ability.SWARM)) {
                DevAutoTest.fail("the server did not give the swarm");
            }
            if (SkillSteps.level(minecraft) != levelBefore - cost) {
                DevAutoTest.fail("levels: " + SkillSteps.level(minecraft) + ", expected " + (levelBefore - cost));
            }
            if (!ClientAbilities.of((class_1657)minecraft.field_1724).usable(Ability.SWARM)) {
                DevAutoTest.fail("the swarm is still not usable");
            }
            if (ClientAbilities.of((class_1657)minecraft.field_1724).usable(Ability.CUBE)) {
                DevAutoTest.fail("the cube is usable without its skill");
            }
            if ((screen = SkillSteps.tree(minecraft)) != null) {
                screen.holdForTest(Ability.CUBE);
            }
        }), new DevAutoTest.Step("skill tree second skill", 6, () -> {
            SkillTreeScreen screen = SkillSteps.tree(minecraft);
            if (screen != null) {
                screen.releaseForTest();
            }
        }), new DevAutoTest.Step("skill tree costs grow", 4, () -> {
            int transfer;
            int block;
            if (!ClientAbilities.owned().contains((Object)Ability.CUBE)) {
                DevAutoTest.fail("the cube was not bought");
            }
            if ((block = SkillTree.cost(Ability.BLOCK, ClientAbilities.owned())) != SkillTree.baseCost(Ability.BLOCK) + 2) {
                DevAutoTest.fail("the block costs " + block + " after the cube");
            }
            if ((transfer = SkillTree.cost(Ability.TRANSFER, ClientAbilities.owned())) != SkillTree.baseCost(Ability.TRANSFER)) {
                DevAutoTest.fail("another branch's skill costs more: " + transfer);
            }
            DevAutoTest.log("after the cube: block " + block + ", transfer " + transfer + ", level " + SkillSteps.level(minecraft));
            DevAutoTest.shot(minecraft, "164-skills-forms");
            ClientAbilities.buy(Ability.MOB_FLIGHT);
            levelBefore = SkillSteps.level(minecraft);
        }), new DevAutoTest.Step("skill tree refused", 4, () -> {
            SkillTreeScreen screen;
            if (ClientAbilities.owned().contains((Object)Ability.MOB_FLIGHT)) {
                DevAutoTest.fail("the server sold mob flight without the mob form");
            }
            if (SkillSteps.level(minecraft) != levelBefore) {
                DevAutoTest.fail("levels were taken for a refused skill");
            }
            if ((screen = SkillSteps.tree(minecraft)) == null) {
                return;
            }
            SkillSteps.checkLayout(screen, SkillTree.Branch.FORMS);
            screen.showForTest(SkillTree.Branch.MOB);
        }), new DevAutoTest.Step("skill tree mob tab", 4, () -> {
            SkillTreeScreen screen = SkillSteps.tree(minecraft);
            if (screen == null) {
                return;
            }
            DevAutoTest.shot(minecraft, "165-skills-mob");
            SkillSteps.checkLayout(screen, SkillTree.Branch.MOB);
            screen.showForTest(SkillTree.Branch.MOVEMENT);
        }), new DevAutoTest.Step("skill tree movement tab", 4, () -> {
            SkillTreeScreen screen = SkillSteps.tree(minecraft);
            if (screen == null) {
                return;
            }
            DevAutoTest.shot(minecraft, "166-skills-movement");
            SkillSteps.checkLayout(screen, SkillTree.Branch.MOVEMENT);
            screen.showForTest(SkillTree.Branch.WORLD);
        }), new DevAutoTest.Step("skill tree world tab", 4, () -> {
            SkillTreeScreen screen = SkillSteps.tree(minecraft);
            if (screen == null) {
                return;
            }
            SkillSteps.checkLayout(screen, SkillTree.Branch.WORLD);
            screen.showForTest(SkillTree.Branch.PROTECTION);
        }), new DevAutoTest.Step("skill tree protection tab", 20, () -> {
            SkillTreeScreen screen = SkillSteps.tree(minecraft);
            if (screen == null) {
                return;
            }
            SkillSteps.checkLayout(screen, SkillTree.Branch.PROTECTION);
            minecraft.method_1507(null);
            DevGame.command(minecraft, "gamemode creative");
        }), new DevAutoTest.Step("skill tree in creative", 20, () -> {
            if (ClientAbilities.skillTreeApplies((class_1657)minecraft.field_1724)) {
                DevAutoTest.fail("the skill tree holds in creative");
            }
            if (!ClientAbilities.of((class_1657)minecraft.field_1724).usable(Ability.MOB_FLIGHT)) {
                DevAutoTest.fail("abilities are still locked in creative");
            }
            DevGame.command(minecraft, "skindeep skills @s revoke all");
            DevGame.command(minecraft, "skindeep skilltree false");
            DevGame.command(minecraft, wasCreative ? "gamemode creative" : "gamemode survival");
        }), new DevAutoTest.Step("skill tree off", 10, () -> {
            if (ClientAbilities.skillTreeOn()) {
                DevAutoTest.fail("the skill tree is still on");
            }
            DevAutoTest.log("skill tree: OK");
        }));
    }
}

