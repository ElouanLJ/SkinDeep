/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1132
 *  net.minecraft.class_1297
 *  net.minecraft.class_1308
 *  net.minecraft.class_1309
 *  net.minecraft.class_1657
 *  net.minecraft.class_243
 *  net.minecraft.class_310
 *  net.minecraft.class_3222
 *  net.minecraft.class_3532
 *  net.minecraft.class_437
 *  net.minecraft.class_490
 *  net.minecraft.class_5498
 *  net.minecraft.class_7923
 */
package fr.skindeep.client.dev;

import fr.skindeep.client.KeyBindings;
import fr.skindeep.client.ability.ClientAbilities;
import fr.skindeep.client.dev.AutoTestChecks;
import fr.skindeep.client.dev.DevAutoTest;
import fr.skindeep.client.dev.DevGame;
import fr.skindeep.client.form.Forms;
import fr.skindeep.client.form.PlayerForm;
import fr.skindeep.client.gui.FormsButton;
import fr.skindeep.client.gui.FormsScreen;
import fr.skindeep.client.power.LocalPower;
import fr.skindeep.client.swarm.Swarm;
import fr.skindeep.network.PowerState;
import fr.skindeep.power.PowerHitbox;
import fr.skindeep.power.SwarmSmother;
import fr.skindeep.server.SkillProgress;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.TreeSet;
import net.minecraft.class_1132;
import net.minecraft.class_1297;
import net.minecraft.class_1308;
import net.minecraft.class_1309;
import net.minecraft.class_1657;
import net.minecraft.class_243;
import net.minecraft.class_310;
import net.minecraft.class_3222;
import net.minecraft.class_3532;
import net.minecraft.class_437;
import net.minecraft.class_490;
import net.minecraft.class_5498;
import net.minecraft.class_7923;

final class SmotherSteps {
    private static final String COW = "minecraft:cow";
    private static final String HUSK = "minecraft:husk";
    private static class_243 start;
    private static int targetId;
    private static float cowHealth;
    private static float playerHealth;
    private static float maxSqueeze;
    private static int cowDeadAt;
    private static int ticks;
    private static boolean watching;

    private SmotherSteps() {
    }

    static List<DevAutoTest.Step> steps(class_310 mc) {
        ArrayList<DevAutoTest.Step> steps = new ArrayList<DevAutoTest.Step>();
        steps.add(new DevAutoTest.Step("smother", 40, () -> {
            start = mc.field_1724.method_73189();
            DevGame.command(mc, "item replace entity @s weapon.mainhand with minecraft:air");
            DevGame.command(mc, "tp @s ~ ~ ~200 -90 0");
        }));
        steps.add(new DevAutoTest.Step("survival for smothering", 5, () -> {
            mc.field_1690.field_1832.method_23481(false);
            DevGame.command(mc, "gamemode survival");
            DevGame.command(mc, "difficulty easy");
            DevGame.command(mc, "effect give @s minecraft:instant_health 1 5");
        }));
        steps.add(new DevAutoTest.Step("summon the cow to smother", 10, () -> {
            mc.field_1724.method_36456(-90.0f);
            mc.field_1690.method_31043(class_5498.field_26665);
            DevGame.command(mc, "summon minecraft:cow ~2.5 ~ ~ {NoAI:1b,Silent:1b,Rotation:[-90f,0f]}");
        }));
        steps.addAll(SmotherSteps.grab(mc, COW, "cow"));
        for (int i = 0; i < 7; ++i) {
            String name = String.format(Locale.ROOT, "140-smother-pour-%02d", i);
            steps.add(new DevAutoTest.Step("smother pour " + i, 2, () -> DevAutoTest.shot(mc, name)));
        }
        steps.add(new DevAutoTest.Step("smothering the cow", 2, () -> {
            SmotherSteps.checkGrip(mc, COW, "cow");
            mc.field_1724.method_36456(0.0f);
            mc.field_1724.method_36457(25.0f);
        }));
        steps.add(new DevAutoTest.Step("cow wrapped", 10, () -> {
            DevAutoTest.shot(mc, "141-smother-wrapped");
            SmotherSteps.checkWrapped(mc, "the cow");
            cowHealth = SmotherSteps.health(mc, targetId);
            maxSqueeze = 0.0f;
        }));
        steps.add(new DevAutoTest.Step("cow smothered", 1, () -> {
            ticks = 0;
            cowDeadAt = -1;
        }));
        steps.add(new DevAutoTest.Step("cow choking", 280, () -> {
            watching = true;
        }));
        steps.add(new DevAutoTest.Step("cow dead", 2, () -> {
            class_3222 server;
            watching = false;
            DevAutoTest.log(String.format(Locale.ROOT, "cow dead after %d ticks, largest squeeze %.2f, smothering %d", cowDeadAt, Float.valueOf(maxSqueeze), LocalPower.smothering()));
            if (cowDeadAt < 0) {
                DevAutoTest.fail("the smothered cow did not die");
            }
            if (maxSqueeze < 0.9f) {
                DevAutoTest.fail("the shell did not squeeze at the bites");
            }
            if (LocalPower.smothering() >= 0) {
                DevAutoTest.fail("the swarm still holds a dead cow");
            }
            boolean learned = (server = AutoTestChecks.serverPlayer(mc)) != null && (Boolean)mc.method_1576().method_5385(() -> SkillProgress.INSTANCE.forms(server).contains(COW)).join() != false;
            DevAutoTest.log("cow form learned on the server: " + learned);
            if (!learned) {
                DevAutoTest.fail("smothering the cow to death did not teach its form");
            }
        }));
        steps.add(new DevAutoTest.Step("standing up from the cow", 40, () -> DevAutoTest.shot(mc, "144-smother-standing-up")));
        steps.add(new DevAutoTest.Step("stood up from the cow", 2, () -> {
            SmotherSteps.checkReleased(mc, "after the cow");
            mc.field_1690.method_31043(class_5498.field_26664);
        }));
        steps.add(new DevAutoTest.Step("summon the husk to smother", 10, () -> {
            mc.field_1724.method_36456(-90.0f);
            DevGame.command(mc, "summon minecraft:husk ~2.5 ~ ~ {PersistenceRequired:1b,Silent:1b,Rotation:[90f,0f]}");
        }));
        steps.addAll(SmotherSteps.grab(mc, HUSK, "husk"));
        steps.add(new DevAutoTest.Step("the swarm on the husk", 15, () -> {}));
        steps.add(new DevAutoTest.Step("smothering the husk", 80, () -> {
            SmotherSteps.checkGrip(mc, HUSK, "husk");
            playerHealth = mc.field_1724.method_6032();
            mc.field_1724.method_36457(70.0f);
        }));
        steps.add(new DevAutoTest.Step("husk held", 2, () -> {
            DevAutoTest.shot(mc, "145-smother-husk-first-person");
            DevAutoTest.log("smothering the husk after 80 ticks: " + LocalPower.smothering());
            if (LocalPower.smothering() != targetId) {
                DevAutoTest.fail("the swarm let the husk go on its own");
            }
            SmotherSteps.checkWrapped(mc, "the husk");
            boolean targeted = SmotherSteps.targets(mc, targetId);
            DevAutoTest.log(String.format(Locale.ROOT, "held husk targets the player: %s, player health %.1f -> %.1f", targeted, Float.valueOf(playerHealth), Float.valueOf(mc.field_1724.method_6032())));
            if (targeted) {
                DevAutoTest.fail("a smothered husk went after the player");
            }
            if (mc.field_1724.method_6032() < playerHealth) {
                DevAutoTest.fail("a smothered husk hurt the player");
            }
            DevAutoTest.press(mc.field_1690.field_1886);
        }));
        steps.add(new DevAutoTest.Step("husk let go", 40, () -> {
            DevAutoTest.log("smothering after the left click: " + LocalPower.smothering());
            if (LocalPower.smothering() >= 0) {
                DevAutoTest.fail("a left click did not let the husk go");
            }
        }));
        steps.addAll(SmotherSteps.learnedForms(mc));
        steps.add(new DevAutoTest.Step("stood up from the husk", 2, () -> {
            SmotherSteps.checkReleased(mc, "after the husk");
            DevGame.command(mc, "kill @e[type=!minecraft:player,distance=..30]");
            DevGame.command(mc, "gamemode creative");
            DevGame.command(mc, "difficulty peaceful");
            DevGame.command(mc, String.format(Locale.ROOT, "tp @s %.2f %.2f %.2f -90 0", SmotherSteps.start.field_1352, SmotherSteps.start.field_1351, SmotherSteps.start.field_1350));
        }));
        steps.add(new DevAutoTest.Step("back from smothering", 30, () -> {}));
        return steps;
    }

    private static List<DevAutoTest.Step> learnedForms(class_310 mc) {
        return List.of(new DevAutoTest.Step("forms: skill tree on", 15, () -> {
            DevGame.command(mc, "kill @e[type=minecraft:husk,distance=..30]");
            DevGame.command(mc, "skindeep skilltree true");
            DevGame.command(mc, "skindeep skills @s grant all");
            mc.field_1724.method_36456(-90.0f);
            DevGame.command(mc, "summon minecraft:husk ~2.5 ~ ~ {NoAI:1b,Silent:1b,PersistenceRequired:1b,Rotation:[90f,0f]}");
        }), new DevAutoTest.Step("forms: tree known to the client", 2, () -> {
            DevAutoTest.log("skill tree applies: " + ClientAbilities.skillTreeApplies((class_1657)mc.field_1724) + ", forms learned: " + String.valueOf(ClientAbilities.forms()));
            if (!ClientAbilities.skillTreeApplies((class_1657)mc.field_1724)) {
                DevAutoTest.fail("the skill tree does not apply in survival");
            }
            if (!ClientAbilities.forms().contains(COW)) {
                DevAutoTest.fail("the client does not know the cow form was learned");
            }
            SmotherSteps.aimAt(mc, HUSK);
        }), new DevAutoTest.Step("forms: click on the husk", 30, () -> DevAutoTest.press(mc.field_1690.field_1904)), new DevAutoTest.Step("forms: husk refused", 2, () -> {
            PowerState state = PowerHitbox.stateOf((class_1657)mc.field_1724);
            DevAutoTest.log("after a click on the husk: " + String.valueOf(state != null ? state.mob() : null));
            if (state != null && state.mob() != null) {
                DevAutoTest.fail("the husk form was taken without smothering one to death");
            }
            DevGame.command(mc, "kill @e[type=minecraft:husk,distance=..30]");
            DevGame.command(mc, "difficulty peaceful");
            mc.field_1724.method_36456(-90.0f);
            DevGame.command(mc, "summon minecraft:cow ~2.5 ~ ~ {NoAI:1b,Silent:1b,Rotation:[-90f,0f]}");
        }), new DevAutoTest.Step("forms: look at the cow", 6, () -> SmotherSteps.aimAt(mc, COW)), new DevAutoTest.Step("forms: click on the cow", 50, () -> DevAutoTest.press(mc.field_1690.field_1904)), new DevAutoTest.Step("forms: cow taken", 2, () -> {
            DevAutoTest.shot(mc, "146-smother-learned-cow");
            PlayerForm form = Forms.get(mc.field_1724.method_5628());
            PowerState state = PowerHitbox.stateOf((class_1657)mc.field_1724);
            DevAutoTest.log("after a click on the cow: " + String.valueOf(state != null ? state.mob() : null));
            if (form == null || !form.isMobSolid()) {
                DevAutoTest.fail("the cow form, learned by smothering, was refused");
            }
            DevAutoTest.press(KeyBindings.TOGGLE_FORM);
        }), new DevAutoTest.Step("forms: back to the swarm", 40, () -> {
            DevGame.command(mc, "kill @e[type=minecraft:cow,distance=..30]");
            for (String mob : new String[]{"cow", "chicken", "blaze", "enderman", "sheep", "bat", "wandering_trader"}) {
                DevGame.command(mc, "skindeep forms @s learn " + mob);
            }
        }), new DevAutoTest.Step("forms: power off", 40, () -> DevAutoTest.press(KeyBindings.TOGGLE_FORM)), new DevAutoTest.Step("forms: human again", 50, () -> {
            PowerState state = PowerHitbox.stateOf((class_1657)mc.field_1724);
            DevAutoTest.log("power after V: " + (state != null && state.swarm()));
            if (state != null && state.swarm()) {
                DevAutoTest.fail("V did not turn the power off before the forms screen");
            }
            mc.field_1690.method_31043(class_5498.field_26665);
            mc.field_1724.method_36457(10.0f);
            class_310 minecraft = mc;
            minecraft.method_1507((class_437)new class_490((class_1657)mc.field_1724));
        }), new DevAutoTest.Step("forms: inventory button", 10, () -> {
            class_437 patt0$temp = DevGame.screen(mc);
            if (!(patt0$temp instanceof class_490)) {
                DevAutoTest.fail("the inventory is not open");
                return;
            }
            class_490 inventory = (class_490)patt0$temp;
            FormsButton button = inventory.method_25396().stream().filter(child -> child instanceof FormsButton).map(child -> (FormsButton)((Object)((Object)child))).findFirst().orElse(null);
            DevAutoTest.shot(mc, "147-inventory-forms-button");
            if (button == null) {
                DevAutoTest.fail("no forms button in the inventory");
            } else {
                button.press();
            }
        }), new DevAutoTest.Step("forms: screen", 10, () -> {
            class_437 patt0$temp = DevGame.screen(mc);
            if (!(patt0$temp instanceof FormsScreen)) {
                DevAutoTest.fail("the forms screen did not open");
                return;
            }
            FormsScreen screen = (FormsScreen)patt0$temp;
            DevAutoTest.shot(mc, "148-forms-screen");
            List<String> forms = screen.formsForTest();
            DevAutoTest.log("forms on the screen: " + String.valueOf(forms));
            if (forms.isEmpty() || !forms.get(0).isEmpty()) {
                DevAutoTest.fail("the plain swarm is not the first card");
            }
            if (!forms.contains(COW) || !forms.contains("minecraft:blaze")) {
                DevAutoTest.fail("a learned form is missing from the screen");
            }
            if (forms.contains(HUSK)) {
                DevAutoTest.fail("the husk, never smothered to death, is on the forms screen");
            }
            screen.searchForTest("cow");
        }), new DevAutoTest.Step("forms: searched", 4, () -> {
            int[] at;
            class_437 patt0$temp = DevGame.screen(mc);
            if (!(patt0$temp instanceof FormsScreen)) {
                DevAutoTest.fail("the forms screen closed while searching");
                return;
            }
            FormsScreen screen = (FormsScreen)patt0$temp;
            DevAutoTest.shot(mc, "148b-forms-search");
            List<String> forms = screen.formsForTest();
            DevAutoTest.log("forms kept by the search \"cow\": " + String.valueOf(forms));
            if (!forms.equals(List.of(COW))) {
                DevAutoTest.fail("the search \"cow\" did not keep the cow alone");
            }
            if ((at = screen.cardCenterForTest(COW)) == null) {
                DevAutoTest.fail("the cow's card is not shown");
            } else {
                DevGame.click(screen, at[0], at[1]);
            }
            if (DevGame.screen(mc) != null) {
                DevAutoTest.fail("choosing a form did not close the screen");
            }
        }), new DevAutoTest.Step("forms: cow from the screen", 80, () -> {}), new DevAutoTest.Step("forms: cow chosen", 2, () -> {
            DevAutoTest.shot(mc, "149-forms-cow-chosen");
            PlayerForm form = Forms.get(mc.field_1724.method_5628());
            PowerState state = PowerHitbox.stateOf((class_1657)mc.field_1724);
            DevAutoTest.log("after choosing the cow: " + String.valueOf(state != null ? state.mob() : null) + ", still waiting: " + String.valueOf(LocalPower.pendingForm()));
            if (form == null || !form.isMobSolid() || state == null || state.mob() == null || !class_7923.field_41177.method_10221(state.mob().type()).toString().equals(COW)) {
                DevAutoTest.fail("choosing the cow on the forms screen, power off, did not make the player a cow");
            }
            DevAutoTest.press(KeyBindings.TOGGLE_FORM);
        }), new DevAutoTest.Step("forms: learn all", 40, () -> {
            DevGame.command(mc, "skindeep forms @s forget all");
            DevGame.command(mc, "skindeep forms @s learn all");
            DevGame.command(mc, "skindeep forms @s learn experience_orb");
        }), new DevAutoTest.Step("forms: done", 40, () -> {
            class_3222 server = AutoTestChecks.serverPlayer(mc);
            Set all = server == null ? Set.of() : (Set)mc.method_1576().method_5385(() -> new TreeSet<String>(SkillProgress.INSTANCE.forms(server))).join();
            DevAutoTest.log("forms after learn all: " + all.size() + " " + String.valueOf(all));
            if (!all.contains(COW) || !all.contains("minecraft:blaze")) {
                DevAutoTest.fail("learn all did not give every mob");
            }
            for (String notMob : new String[]{"minecraft:experience_orb", "minecraft:end_crystal", "minecraft:eye_of_ender", "minecraft:arrow", "minecraft:item", "minecraft:player", "minecraft:ender_dragon"}) {
                if (!all.contains(notMob)) continue;
                DevAutoTest.fail("learn all gave a form that is not a mob: " + notMob);
            }
            DevGame.command(mc, "skindeep forms @s forget all");
            DevGame.command(mc, "skindeep skilltree false");
        }));
    }

    private static void aimAt(class_310 mc, String id) {
        class_1297 target = SmotherSteps.nearest(mc, id);
        if (target == null) {
            DevAutoTest.fail("no " + id + " to look at");
            return;
        }
        class_243 to = target.method_5829().method_1005().method_1020(mc.field_1724.method_33571());
        mc.field_1724.method_36456((float)Math.toDegrees(class_3532.method_15349((double)(-to.field_1352), (double)to.field_1350)));
        mc.field_1724.method_36457((float)Math.toDegrees(-class_3532.method_15349((double)to.field_1351, (double)to.method_37267())));
    }

    static void track(class_310 mc) {
        if (!watching || mc.field_1724 == null) {
            return;
        }
        ++ticks;
        PlayerForm form = Forms.get(mc.field_1724.method_5628());
        if (form != null) {
            maxSqueeze = Math.max(maxSqueeze, form.smotherSqueeze());
        }
        if (ticks == 52) {
            DevAutoTest.shot(mc, "142-smother-squeeze");
        }
        if (ticks == 70) {
            float now = SmotherSteps.health(mc, targetId);
            DevAutoTest.log(String.format(Locale.ROOT, "cow health %.1f -> %.1f after 70 ticks", Float.valueOf(cowHealth), Float.valueOf(now)));
            if (now >= cowHealth) {
                DevAutoTest.fail("the smothered cow did not lose health");
            }
            if (cowHealth - now > 4.01f) {
                DevAutoTest.fail("the smothered cow lost health too fast");
            }
        }
        if (cowDeadAt < 0 && SmotherSteps.health(mc, targetId) <= 0.0f) {
            cowDeadAt = ticks;
            DevAutoTest.shot(mc, "143-smother-cow-dead");
        }
    }

    private static List<DevAutoTest.Step> grab(class_310 mc, String id, String name) {
        return List.of(new DevAutoTest.Step("look at the " + name + " to smother", 2, () -> {
            class_1297 target = SmotherSteps.nearest(mc, id);
            if (target == null) {
                DevAutoTest.fail("no " + name + " to smother");
                return;
            }
            targetId = target.method_5628();
            class_243 to = target.method_5829().method_1005().method_1020(mc.field_1724.method_33571());
            mc.field_1724.method_36456((float)Math.toDegrees(class_3532.method_15349((double)(-to.field_1352), (double)to.field_1350)));
            mc.field_1724.method_36457((float)Math.toDegrees(-class_3532.method_15349((double)to.field_1351, (double)to.method_37267())));
        }), new DevAutoTest.Step("hold the attack on the " + name, 11, () -> {
            DevAutoTest.log("aimed at: " + String.valueOf(mc.field_1765));
            DevAutoTest.press(mc.field_1690.field_1886);
            mc.field_1690.field_1886.method_23481(true);
        }), new DevAutoTest.Step("attack released on the " + name, 1, () -> mc.field_1690.field_1886.method_23481(false)));
    }

    private static void checkGrip(class_310 mc, String id, String name) {
        class_3222 server;
        class_1297 target = mc.field_1687.method_8469(targetId);
        DevAutoTest.log(String.format(Locale.ROOT, "%s held: smothering %d (the %s is %d), player %.2f from it, hitbox %.2f", name, LocalPower.smothering(), name, targetId, target != null ? target.method_73189().method_1022(mc.field_1724.method_73189()) : -1.0, Float.valueOf(mc.field_1724.method_17682())));
        if (LocalPower.smothering() != targetId) {
            DevAutoTest.fail("holding the attack key on the " + name + " did not smother it");
        }
        if ((server = AutoTestChecks.serverPlayer(mc)) == null || SwarmSmother.target((class_1657)server) == null) {
            DevAutoTest.fail("the server does not know the " + name + " is smothered");
        }
        if (target == null || target.method_73189().method_1022(mc.field_1724.method_73189()) > 0.3) {
            DevAutoTest.fail("the player is not inside the " + name);
        }
        if (mc.field_1724.method_17682() > 0.501f) {
            DevAutoTest.fail("the player's hitbox did not shrink inside the " + name);
        }
    }

    private static void checkWrapped(class_310 mc, String what) {
        Swarm swarm;
        PlayerForm form = Forms.get(mc.field_1724.method_5628());
        Swarm swarm2 = swarm = form != null ? form.swarm() : null;
        if (swarm == null) {
            DevAutoTest.fail("no swarm while smothering " + what);
            return;
        }
        int on = 0;
        float far = 0.0f;
        for (int k = 0; k < swarm.size; ++k) {
            if (swarm.smotherShare[k] < 0.99f) continue;
            ++on;
            float dx = swarm.px[k] - swarm.tx[k];
            float dy = swarm.py[k] - swarm.ty[k];
            float dz = swarm.pz[k] - swarm.tz[k];
            far = Math.max(far, (float)Math.sqrt(dx * dx + dy * dy + dz * dz));
        }
        DevAutoTest.log(String.format(Locale.ROOT, "wrapped around %s: %d of %d voxels, farthest %.2f from its place, blend %.2f", what, on, swarm.size, Float.valueOf(far), Float.valueOf(form.smotherBlend())));
        if ((float)on < (float)swarm.size * 0.95f) {
            DevAutoTest.fail("the swarm is not wrapped around " + what);
        }
        if (far > 0.3f) {
            DevAutoTest.fail("voxels lag behind their place around " + what);
        }
    }

    private static void checkReleased(class_310 mc, String when) {
        PlayerForm form = Forms.get(mc.field_1724.method_5628());
        DevAutoTest.log(String.format(Locale.ROOT, "%s: smothering %d, hitbox %.2f, blend %.2f, no gravity %s", when, LocalPower.smothering(), Float.valueOf(mc.field_1724.method_17682()), Float.valueOf(form != null ? form.smotherBlend() : -1.0f), mc.field_1724.method_5740()));
        if (LocalPower.smothering() >= 0) {
            DevAutoTest.fail(when + ": still smothering");
        }
        if (mc.field_1724.method_17682() < 1.7f) {
            DevAutoTest.fail(when + ": the player did not stand up");
        }
        if (form == null || form.smotherBlend() > 0.0f) {
            DevAutoTest.fail(when + ": voxels left on the mob");
        }
        if (mc.field_1724.method_5740()) {
            DevAutoTest.fail(when + ": gravity not given back");
        }
    }

    private static float health(class_310 mc, int id) {
        class_1132 server = mc.method_1576();
        class_3222 player = AutoTestChecks.serverPlayer(mc);
        if (server == null || player == null) {
            return 0.0f;
        }
        return ((Float)server.method_5385(() -> {
            class_1309 living;
            class_1297 patt0$temp = player.method_51469().method_8469(id);
            return patt0$temp instanceof class_1309 && (living = (class_1309)patt0$temp).method_5805() ? Float.valueOf(living.method_6032()) : Float.valueOf(0.0f);
        }).join()).floatValue();
    }

    private static boolean targets(class_310 mc, int id) {
        class_1132 server = mc.method_1576();
        class_3222 player = AutoTestChecks.serverPlayer(mc);
        if (server == null || player == null) {
            return false;
        }
        return (Boolean)server.method_5385(() -> {
            class_1308 mob;
            class_1297 patt0$temp = player.method_51469().method_8469(id);
            return patt0$temp instanceof class_1308 && (mob = (class_1308)patt0$temp).method_5968() == player;
        }).join();
    }

    private static class_1297 nearest(class_310 mc, String id) {
        class_1297 best = null;
        for (class_1297 entity : mc.field_1687.method_18112()) {
            if (!class_7923.field_41177.method_10221((Object)entity.method_5864()).toString().equals(id) || best != null && !(entity.method_5858((class_1297)mc.field_1724) < best.method_5858((class_1297)mc.field_1724))) continue;
            best = entity;
        }
        return best;
    }
}

