/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1132
 *  net.minecraft.class_1297
 *  net.minecraft.class_1308
 *  net.minecraft.class_1657
 *  net.minecraft.class_1937
 *  net.minecraft.class_243
 *  net.minecraft.class_310
 *  net.minecraft.class_3222
 *  net.minecraft.class_3532
 *  net.minecraft.class_5134
 *  net.minecraft.class_7923
 */
package fr.skindeep.client.dev;

import fr.skindeep.client.KeyBindings;
import fr.skindeep.client.dev.AutoTestChecks;
import fr.skindeep.client.dev.DevAutoTest;
import fr.skindeep.client.dev.DevGame;
import fr.skindeep.client.form.Forms;
import fr.skindeep.client.form.PlayerForm;
import fr.skindeep.network.PowerState;
import fr.skindeep.power.MobTraits;
import fr.skindeep.power.PowerHitbox;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.class_1132;
import net.minecraft.class_1297;
import net.minecraft.class_1308;
import net.minecraft.class_1657;
import net.minecraft.class_1937;
import net.minecraft.class_243;
import net.minecraft.class_310;
import net.minecraft.class_3222;
import net.minecraft.class_3532;
import net.minecraft.class_5134;
import net.minecraft.class_7923;

final class MobPowerSteps {
    private static class_243 start;
    private static class_243 before;
    private static float health;
    private static class_243 pool;
    private static double codSwim;

    private MobPowerSteps() {
    }

    static List<DevAutoTest.Step> steps(class_310 mc) {
        ArrayList<DevAutoTest.Step> steps = new ArrayList<DevAutoTest.Step>();
        steps.add(new DevAutoTest.Step("mob powers", 40, () -> {
            start = mc.field_1724.method_73189();
            DevGame.command(mc, "item replace entity @s weapon.mainhand with minecraft:air");
            DevGame.command(mc, "tp @s ~ ~ ~160 -90 0");
        }));
        steps.add(new DevAutoTest.Step("survival for the powers", 5, () -> {
            mc.field_1690.field_1832.method_23481(false);
            DevGame.command(mc, "gamemode survival");
            DevGame.command(mc, "difficulty easy");
            DevGame.command(mc, "effect give @s minecraft:instant_health 1 5");
        }));
        steps.addAll(MobPowerSteps.imitate(mc, "enderman", "", 0.0f));
        steps.add(new DevAutoTest.Step("enderman speed", 2, () -> {
            MobPowerSteps.checkSpeed(mc, 0.9183673469387754, "enderman");
            mc.field_1724.method_36456(-90.0f);
            mc.field_1724.method_36457((float)Math.toDegrees(Math.atan2(mc.field_1724.method_5751(), 12.0)));
        }));
        steps.add(new DevAutoTest.Step("teleport", 8, () -> {
            before = mc.field_1724.method_73189();
            DevAutoTest.shot(mc, "130-enderman");
            DevAutoTest.press(mc.field_1690.field_1904);
        }));
        steps.add(new DevAutoTest.Step("teleported", 2, () -> {
            DevAutoTest.shot(mc, "131-enderman-teleported");
            double moved = mc.field_1724.method_73189().method_1020(before).method_37267();
            DevAutoTest.log(String.format("enderman teleport: %.2f blocks", moved));
            if (moved < 8.0) {
                DevAutoTest.fail("the enderman form did not teleport where it was looking");
            }
        }));
        steps.addAll(MobPowerSteps.imitate(mc, "cow", "", 0.0f));
        steps.add(new DevAutoTest.Step("cow speed", 2, () -> MobPowerSteps.checkSpeed(mc, 0.4081632653061225, "cow")));
        steps.add(new DevAutoTest.Step("husk near the cow", 60, () -> MobPowerSteps.summonHusk(mc)));
        steps.add(new DevAutoTest.Step("husk ignores the cow", 2, () -> {
            boolean targeted = MobPowerSteps.huskTargetsPlayer(mc);
            DevAutoTest.log("husk targets the cow: " + targeted);
            if (targeted) {
                DevAutoTest.fail("a husk went after the cow form");
            }
            DevGame.command(mc, "damage @e[type=minecraft:husk,limit=1,sort=nearest] 1 minecraft:player_attack by @s");
        }));
        steps.add(new DevAutoTest.Step("husk provoked", 40, () -> {}));
        steps.add(new DevAutoTest.Step("husk after the cow", 2, () -> {
            boolean targeted = MobPowerSteps.huskTargetsPlayer(mc);
            DevAutoTest.log("provoked husk targets the cow: " + targeted);
            if (!targeted) {
                DevAutoTest.fail("a husk hit by the cow form did not fight back");
            }
            DevGame.command(mc, "tp @e[type=minecraft:husk] ~ -300 ~");
        }));
        steps.addAll(MobPowerSteps.imitate(mc, "villager", "", 0.0f));
        steps.add(new DevAutoTest.Step("husk near the villager", 60, () -> MobPowerSteps.summonHusk(mc)));
        steps.add(new DevAutoTest.Step("husk chases the villager", 2, () -> {
            boolean targeted = MobPowerSteps.huskTargetsPlayer(mc);
            DevAutoTest.log("husk targets the villager: " + targeted);
            if (!targeted) {
                DevAutoTest.fail("a husk did not go after the villager form");
            }
            DevGame.command(mc, "tp @e[type=minecraft:husk] ~ -300 ~");
        }));
        steps.addAll(MobPowerSteps.imitate(mc, "bat", "", 1.0f));
        steps.add(new DevAutoTest.Step("bat takes off", 15, () -> {
            DevAutoTest.log("bat: may fly " + mc.field_1724.method_31549().field_7478);
            if (!mc.field_1724.method_31549().field_7478) {
                DevAutoTest.fail("the bat form may not fly");
            }
            before = mc.field_1724.method_73189();
            mc.field_1724.method_31549().field_7479 = true;
            mc.field_1724.method_7355();
            mc.field_1690.field_1903.method_23481(true);
        }));
        steps.add(new DevAutoTest.Step("bat flying", 30, () -> {
            mc.field_1690.field_1903.method_23481(false);
            DevAutoTest.shot(mc, "132-bat-flying");
            double rose = mc.field_1724.method_23318() - MobPowerSteps.before.field_1351;
            DevAutoTest.log(String.format("bat rose %.2f blocks", rose));
            if (rose < 1.5) {
                DevAutoTest.fail("the bat form did not fly up");
            }
            mc.field_1724.method_31549().field_7479 = false;
            mc.field_1724.method_7355();
        }));
        steps.addAll(MobPowerSteps.imitate(mc, "spider", "", 0.0f));
        steps.add(new DevAutoTest.Step("wall ahead", 5, () -> {
            DevGame.command(mc, "fill ~2 ~ ~-2 ~2 ~5 ~2 minecraft:stone");
            mc.field_1724.method_36456(-90.0f);
            mc.field_1724.method_36457(0.0f);
            before = mc.field_1724.method_73189();
            mc.field_1690.field_1894.method_23481(true);
        }));
        steps.add(new DevAutoTest.Step("spider climbing", 25, () -> DevAutoTest.shot(mc, "133-spider-climbing")));
        steps.add(new DevAutoTest.Step("spider on the wall", 2, () -> {
            mc.field_1690.field_1894.method_23481(false);
            double rose = mc.field_1724.method_23318() - MobPowerSteps.before.field_1351;
            class_3222 server = AutoTestChecks.serverPlayer(mc);
            DevAutoTest.log(String.format("spider rose %.2f blocks, fall distance %.2f", rose, server != null ? server.field_6017 : -1.0));
            if (rose < 2.0) {
                DevAutoTest.fail("the spider form did not climb the wall");
            }
        }));
        steps.add(new DevAutoTest.Step("off the wall", 30, () -> {
            DevGame.command(mc, String.format(Locale.ROOT, "tp @s %.2f %.2f %.2f -90 0", MobPowerSteps.before.field_1352, MobPowerSteps.before.field_1351, MobPowerSteps.before.field_1350));
            DevGame.command(mc, String.format(Locale.ROOT, "fill %d %d %d %d %d %d minecraft:air", class_3532.method_15357((double)MobPowerSteps.before.field_1352) + 2, class_3532.method_15357((double)MobPowerSteps.before.field_1351), class_3532.method_15357((double)MobPowerSteps.before.field_1350) - 2, class_3532.method_15357((double)MobPowerSteps.before.field_1352) + 2, class_3532.method_15357((double)MobPowerSteps.before.field_1351) + 5, class_3532.method_15357((double)MobPowerSteps.before.field_1350) + 2));
        }));
        steps.addAll(MobPowerSteps.imitate(mc, "blaze", "", 0.0f));
        steps.add(new DevAutoTest.Step("blaze in lava", 40, () -> {
            health = AutoTestChecks.serverHealth(mc);
            DevGame.command(mc, "setblock ~ ~ ~ minecraft:lava");
        }));
        steps.add(new DevAutoTest.Step("blaze unhurt", 5, () -> {
            DevAutoTest.shot(mc, "134-blaze-lava");
            float now = AutoTestChecks.serverHealth(mc);
            class_3222 server = AutoTestChecks.serverPlayer(mc);
            DevAutoTest.log(String.format("blaze in lava: health %.1f -> %.1f, fire immune %s/%s", Float.valueOf(health), Float.valueOf(now), mc.field_1724.method_5753(), server != null && server.method_5753()));
            if (!mc.field_1724.method_5753() || server == null || !server.method_5753()) {
                DevAutoTest.fail("the blaze form is not fire immune");
            }
            if (now < health - 0.01f) {
                DevAutoTest.fail("lava hurt the blaze form");
            }
            DevGame.command(mc, "fill ~-5 ~ ~-5 ~5 ~1 ~5 minecraft:air");
        }));
        steps.addAll(MobPowerSteps.imitate(mc, "cod", "", -0.4f));
        steps.add(new DevAutoTest.Step("cod breathes", 2, () -> {
            class_3222 server = AutoTestChecks.serverPlayer(mc);
            DevAutoTest.log("cod: breathes underwater " + mc.field_1724.method_6094() + "/" + (server != null && server.method_6094()));
            if (!mc.field_1724.method_6094() || server == null || !server.method_6094()) {
                DevAutoTest.fail("the cod form cannot breathe underwater");
            }
        }));
        steps.add(new DevAutoTest.Step("swim pool", 10, () -> {
            DevGame.command(mc, "fill ~-1 ~-4 ~-3 ~20 ~-1 ~3 minecraft:water");
            DevGame.command(mc, "tp @s ~ ~-3 ~ -90 0");
        }));
        steps.add(new DevAutoTest.Step("cod swims", 20, () -> {
            pool = mc.field_1724.method_73189();
            mc.field_1690.field_1894.method_23481(true);
        }));
        steps.add(new DevAutoTest.Step("cod swum", 2, () -> {
            mc.field_1690.field_1894.method_23481(false);
            codSwim = mc.field_1724.method_73189().method_1020(pool).method_37267();
            DevAutoTest.log(String.format("cod swam %.2f blocks in 20 ticks", codSwim));
            DevGame.command(mc, String.format(Locale.ROOT, "tp @s %.2f %.2f %.2f -90 0", MobPowerSteps.pool.field_1352, MobPowerSteps.pool.field_1351, MobPowerSteps.pool.field_1350));
        }));
        steps.addAll(MobPowerSteps.imitate(mc, "dolphin", "", 0.0f));
        steps.add(new DevAutoTest.Step("dolphin swims", 20, () -> {
            DevGame.command(mc, String.format(Locale.ROOT, "tp @s %.2f %.2f %.2f -90 0", MobPowerSteps.pool.field_1352, MobPowerSteps.pool.field_1351, MobPowerSteps.pool.field_1350));
            mc.field_1690.field_1894.method_23481(true);
        }));
        steps.add(new DevAutoTest.Step("dolphin swum", 2, () -> {
            mc.field_1690.field_1894.method_23481(false);
            DevAutoTest.shot(mc, "135-dolphin-swimming");
            double swum = mc.field_1724.method_73189().method_1020(pool).method_37267();
            class_3222 server = AutoTestChecks.serverPlayer(mc);
            DevAutoTest.log(String.format("dolphin swam %.2f blocks in 20 ticks (cod %.2f), air %d/%d (server %d/%d)", swum, codSwim, mc.field_1724.method_5669(), mc.field_1724.method_5748(), server != null ? server.method_5669() : -1, server != null ? server.method_5748() : -1));
            if (swum < codSwim * 1.25 || swum < 2.0) {
                DevAutoTest.fail("the dolphin form does not swim faster than the cod");
            }
            if (mc.field_1724.method_5748() < 4800 || server == null || server.method_5748() < 4800) {
                DevAutoTest.fail("the dolphin form does not hold its breath");
            }
            if (server == null || (double)server.method_5669() < (double)server.method_5748() * 0.8) {
                DevAutoTest.fail("the dolphin form starts with lungs nearly empty");
            }
            DevGame.command(mc, String.format(Locale.ROOT, "tp @s %.2f %.2f %.2f -90 0", MobPowerSteps.pool.field_1352, MobPowerSteps.pool.field_1351 + 3.0, MobPowerSteps.pool.field_1350));
            DevGame.command(mc, String.format(Locale.ROOT, "fill %d %d %d %d %d %d minecraft:dirt", class_3532.method_15357((double)MobPowerSteps.pool.field_1352) - 1, class_3532.method_15357((double)MobPowerSteps.pool.field_1351) - 1, class_3532.method_15357((double)MobPowerSteps.pool.field_1350) - 3, class_3532.method_15357((double)MobPowerSteps.pool.field_1352) + 20, class_3532.method_15357((double)MobPowerSteps.pool.field_1351) + 1, class_3532.method_15357((double)MobPowerSteps.pool.field_1350) + 3));
            DevGame.command(mc, String.format(Locale.ROOT, "fill %d %d %d %d %d %d minecraft:grass_block", class_3532.method_15357((double)MobPowerSteps.pool.field_1352) - 1, class_3532.method_15357((double)MobPowerSteps.pool.field_1351) + 2, class_3532.method_15357((double)MobPowerSteps.pool.field_1350) - 3, class_3532.method_15357((double)MobPowerSteps.pool.field_1352) + 20, class_3532.method_15357((double)MobPowerSteps.pool.field_1351) + 2, class_3532.method_15357((double)MobPowerSteps.pool.field_1350) + 3));
        }));
        steps.add(new DevAutoTest.Step("powers back to swarm", 40, () -> DevAutoTest.press(KeyBindings.TOGGLE_FORM)));
        steps.add(new DevAutoTest.Step("powers taken back", 2, () -> {
            MobPowerSteps.checkSpeed(mc, 1.0, "swarm");
            DevAutoTest.log("swarm: may fly " + mc.field_1724.method_31549().field_7478 + ", breathes underwater " + mc.field_1724.method_6094());
            if (mc.field_1724.method_31549().field_7478) {
                DevAutoTest.fail("flight kept after the mob form");
            }
            if (mc.field_1724.method_6094()) {
                DevAutoTest.fail("water breathing kept after the mob form");
            }
            if (mc.field_1724.method_5748() != 300 || mc.field_1724.method_5669() > 300) {
                DevAutoTest.fail("the dolphin's breath kept after the mob form");
            }
            DevGame.command(mc, "kill @e[type=!minecraft:player,distance=..30]");
            DevGame.command(mc, "gamemode creative");
            DevGame.command(mc, "difficulty peaceful");
            DevGame.command(mc, String.format(Locale.ROOT, "tp @s %.2f %.2f %.2f -90 0", MobPowerSteps.start.field_1352, MobPowerSteps.start.field_1351, MobPowerSteps.start.field_1350));
        }));
        steps.add(new DevAutoTest.Step("back from the powers", 30, () -> {}));
        return steps;
    }

    private static List<DevAutoTest.Step> imitate(class_310 mc, String type, String nbt, float up) {
        String id = "minecraft:" + type;
        return List.of(new DevAutoTest.Step("summon " + type, 6, () -> {
            mc.field_1724.method_36456(-90.0f);
            DevGame.command(mc, String.format(Locale.ROOT, "summon %s ~2.5 ~%.2f ~ {NoAI:1b,Silent:1b,Rotation:[-90f,0f]%s}", id, Float.valueOf(Math.max(0.0f, up)), nbt));
        }), new DevAutoTest.Step("look at the " + type, 2, () -> {
            class_1297 target = MobPowerSteps.nearest(mc, id);
            if (target == null) {
                DevAutoTest.fail("no " + type + " to imitate");
                return;
            }
            class_243 to = target.method_5829().method_1005().method_1020(mc.field_1724.method_33571());
            mc.field_1724.method_36456((float)Math.toDegrees(class_3532.method_15349((double)(-to.field_1352), (double)to.field_1350)));
            mc.field_1724.method_36457((float)Math.toDegrees(-class_3532.method_15349((double)to.field_1351, (double)to.method_37267())));
            PowerState state = PowerHitbox.stateOf((class_1657)mc.field_1724);
            mc.field_1690.field_1832.method_23481(state != null && state.mob() != null);
        }), new DevAutoTest.Step("click on the " + type, 2, () -> {
            DevAutoTest.log("target: " + String.valueOf(mc.field_1765));
            DevAutoTest.press(mc.field_1690.field_1904);
        }), new DevAutoTest.Step(type + " removed", 45, () -> {
            mc.field_1690.field_1832.method_23481(false);
            DevGame.command(mc, "tp @e[type=" + id + "] ~ -300 ~");
        }), new DevAutoTest.Step(type + " form", 2, () -> {
            PowerState state;
            PlayerForm form = Forms.get(mc.field_1724.method_5628());
            if (form == null || !form.isMobSolid()) {
                DevAutoTest.fail("the player did not become a " + type);
            }
            DevAutoTest.log(type + " traits: " + String.valueOf((state = PowerHitbox.stateOf((class_1657)mc.field_1724)) != null && state.mob() != null ? MobTraits.of(state.mob().type(), (class_1937)mc.field_1687) : null));
        }));
    }

    private static void summonHusk(class_310 mc) {
        DevGame.command(mc, "summon minecraft:husk ~6 ~ ~ {PersistenceRequired:1b,Silent:1b}");
    }

    private static boolean huskTargetsPlayer(class_310 mc) {
        class_1132 server = mc.method_1576();
        class_3222 player = AutoTestChecks.serverPlayer(mc);
        if (server == null || player == null) {
            return false;
        }
        return (Boolean)server.method_5385(() -> {
            for (class_1308 mob : player.method_51469().method_8390(class_1308.class, player.method_5829().method_1014(20.0), e -> class_7923.field_41177.method_10221((Object)e.method_5864()).method_12832().equals("husk"))) {
                if (mob.method_5968() != player) continue;
                return true;
            }
            return false;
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

    private static void checkSpeed(class_310 mc, double expected, String when) {
        double clamped = class_3532.method_15350((double)expected, (double)0.3f, (double)2.0);
        double client = mc.field_1724.method_45325(class_5134.field_23719) / 0.1;
        class_3222 server = AutoTestChecks.serverPlayer(mc);
        double onServer = server != null ? server.method_45325(class_5134.field_23719) / 0.1 : -1.0;
        DevAutoTest.log(String.format("%s: speed x%.3f (server x%.3f), expected x%.3f", when, client, onServer, clamped));
        if (Math.abs(client - clamped) > 0.02 || Math.abs(onServer - clamped) > 0.02) {
            DevAutoTest.fail(when + ": wrong walking speed");
        }
    }
}

