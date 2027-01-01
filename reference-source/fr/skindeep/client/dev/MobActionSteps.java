/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1132
 *  net.minecraft.class_1294
 *  net.minecraft.class_1297
 *  net.minecraft.class_1309
 *  net.minecraft.class_1542
 *  net.minecraft.class_1657
 *  net.minecraft.class_1676
 *  net.minecraft.class_2246
 *  net.minecraft.class_2338
 *  net.minecraft.class_243
 *  net.minecraft.class_310
 *  net.minecraft.class_3222
 *  net.minecraft.class_3532
 *  net.minecraft.class_7923
 *  org.jetbrains.annotations.Nullable
 */
package fr.skindeep.client.dev;

import fr.skindeep.client.KeyBindings;
import fr.skindeep.client.dev.AutoTestChecks;
import fr.skindeep.client.dev.DevAutoTest;
import fr.skindeep.client.dev.DevGame;
import fr.skindeep.client.form.Forms;
import fr.skindeep.client.form.PlayerForm;
import fr.skindeep.network.PowerState;
import fr.skindeep.power.MobAction;
import fr.skindeep.power.MobActions;
import fr.skindeep.power.PowerHitbox;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.function.Supplier;
import net.minecraft.class_1132;
import net.minecraft.class_1294;
import net.minecraft.class_1297;
import net.minecraft.class_1309;
import net.minecraft.class_1542;
import net.minecraft.class_1657;
import net.minecraft.class_1676;
import net.minecraft.class_2246;
import net.minecraft.class_2338;
import net.minecraft.class_243;
import net.minecraft.class_310;
import net.minecraft.class_3222;
import net.minecraft.class_3532;
import net.minecraft.class_7923;
import org.jetbrains.annotations.Nullable;

final class MobActionSteps {
    private static final String HUSK = "minecraft:husk";
    private static final String[] SHOTS = new String[]{"small_fireball", "fireball", "wither_skull", "arrow", "trident", "llama_spit", "snowball", "potion", "splash_potion", "wind_charge", "shulker_bullet"};
    private static final Map<String, Integer> BASELINE = new HashMap<String, Integer>();
    private static String victim = "minecraft:husk";
    private static class_243 start;
    private static class_243 before;
    private static long clickTime;
    private static float health;

    private MobActionSteps() {
    }

    static List<DevAutoTest.Step> steps(class_310 mc) {
        ArrayList<DevAutoTest.Step> steps = new ArrayList<DevAutoTest.Step>();
        steps.add(new DevAutoTest.Step("mob actions", 40, () -> {
            start = mc.field_1724.method_73189();
            DevGame.command(mc, "item replace entity @s weapon.mainhand with minecraft:air");
            DevGame.command(mc, "tp @s ~ ~ ~-220 -90 0");
        }));
        steps.add(new DevAutoTest.Step("creative for the actions", 5, () -> {
            mc.field_1690.field_1832.method_23481(false);
            DevGame.command(mc, "gamemode creative");
            DevGame.command(mc, "difficulty easy");
            DevGame.gameRule(mc, "doMobSpawning", false);
        }));
        MobActionSteps.shoot(mc, steps, "blaze", null, MobAction.FIREBALLS, 16, 3, "small_fireball");
        MobActionSteps.shoot(mc, steps, "ghast", null, MobAction.GHAST_FIREBALL, 16, 1, "fireball");
        MobActionSteps.shoot(mc, steps, "wither", null, MobAction.WITHER_SKULL, 3, 1, "wither_skull");
        MobActionSteps.shoot(mc, steps, "skeleton", "bow", MobAction.ARROW, 3, 1, "arrow");
        MobActionSteps.shoot(mc, steps, "stray", "bow", MobAction.ARROW, 3, 1, "arrow");
        MobActionSteps.shoot(mc, steps, "bogged", "bow", MobAction.ARROW, 3, 1, "arrow");
        MobActionSteps.shoot(mc, steps, "pillager", "crossbow", MobAction.BOLT, 3, 1, "arrow");
        MobActionSteps.shoot(mc, steps, "drowned", "trident", MobAction.TRIDENT, 3, 1, "trident");
        MobActionSteps.shoot(mc, steps, "llama", null, MobAction.SPIT, 3, 1, "llama_spit");
        MobActionSteps.shoot(mc, steps, "snow_golem", null, MobAction.SNOWBALL, 3, 1, "snowball");
        MobActionSteps.shoot(mc, steps, "witch", null, MobAction.POTION, 3, 1, "potion", "splash_potion");
        MobActionSteps.shoot(mc, steps, "breeze", null, MobAction.WIND_CHARGE, 3, 1, "wind_charge");
        steps.addAll(MobActionSteps.imitate(mc, "shulker", null));
        steps.addAll(MobActionSteps.use(mc, "shulker", MobAction.BULLET, 5.0, 6, () -> {
            int shot = MobActionSteps.newShots(mc, "shulker_bullet");
            return shot >= 1 ? null : "no shulker bullet at the husk";
        }, true));
        steps.addAll(MobActionSteps.imitate(mc, "creeper", null));
        steps.addAll(MobActionSteps.use(mc, "creeper", MobAction.EXPLODE, 2.5, 40, () -> {
            PowerState state = PowerHitbox.stateOf((class_1657)mc.field_1724);
            PlayerForm form = Forms.get(mc.field_1724.method_5628());
            float torn = form != null ? form.lastBlastTorn() : 0.0f;
            DevAutoTest.log(String.format("creeper: husk health %.1f, still a mob %s, %.0f%% of the body blown off", Float.valueOf(MobActionSteps.huskHealth(mc)), state != null && state.mob() != null, Float.valueOf(torn * 100.0f)));
            DevAutoTest.shot(mc, "150-creeper-burst");
            if (MobActionSteps.huskHealth(mc) >= 20.0f) {
                return "the creeper's explosion did not hurt the husk";
            }
            if (state != null && state.mob() != null) {
                return "the creeper form did not end with its explosion";
            }
            if (torn < 0.5f) {
                return "the swarm was not blown apart by the creeper's explosion";
            }
            return null;
        }, false));
        steps.add(new DevAutoTest.Step("built up after the creeper", 90, () -> {
            int x = class_3532.method_15357((double)mc.field_1724.method_23317());
            int y = class_3532.method_15357((double)MobActionSteps.start.field_1351);
            int z = class_3532.method_15357((double)mc.field_1724.method_23321());
            DevGame.command(mc, String.format(Locale.ROOT, "fill %d %d %d %d %d %d minecraft:dirt", x - 7, y - 5, z - 7, x + 7, y - 2, z + 7));
            DevGame.command(mc, String.format(Locale.ROOT, "fill %d %d %d %d %d %d minecraft:grass_block", x - 7, y - 1, z - 7, x + 7, y - 1, z + 7));
            DevGame.command(mc, String.format(Locale.ROOT, "fill %d %d %d %d %d %d minecraft:air", x - 7, y, z - 7, x + 7, y + 4, z + 7));
            DevGame.command(mc, String.format(Locale.ROOT, "tp @s %d.5 %d %d.5 -90 0", x, y, z));
        }));
        MobActionSteps.attack(mc, steps, "warden", MobAction.SONIC_BOOM, 8.0, 45, 10.5f, "151-warden-boom");
        MobActionSteps.attack(mc, steps, "evoker", MobAction.FANGS, 5.0, 35, 19.5f, "152-evoker-fangs");
        steps.addAll(MobActionSteps.imitate(mc, "guardian", null));
        steps.addAll(MobActionSteps.use(mc, "guardian", MobAction.BEAM, 5.0, 50, () -> {
            DevAutoTest.shot(mc, "153-guardian-beam");
            return MobActionSteps.huskHealth(mc) < 16.0f ? null : "the guardian's beam did not hurt the husk";
        }, true));
        steps.addAll(MobActionSteps.imitate(mc, "elder_guardian", null));
        steps.addAll(MobActionSteps.use(mc, "elder_guardian", MobAction.BEAM, 5.0, 50, () -> MobActionSteps.huskHealth(mc) < 14.0f ? null : "the elder guardian's beam did not hurt the husk", true));
        MobActionSteps.attack(mc, steps, "ravager", MobAction.ROAR, 2.5, 5, 19.5f, null);
        MobActionSteps.attack(mc, steps, "goat", MobAction.RAM, 3.0, 16, 19.5f, null);
        steps.addAll(MobActionSteps.imitate(mc, "camel", null));
        steps.addAll(MobActionSteps.use(mc, "camel", MobAction.DASH, 0.0, 8, () -> {
            double moved = mc.field_1724.method_73189().method_1020(before).method_37267();
            DevAutoTest.log(String.format("camel dash: %.2f blocks", moved));
            return moved >= 2.0 ? null : "the camel form did not dash";
        }, false));
        steps.addAll(MobActionSteps.imitate(mc, "armadillo_or_skip", null));
        steps.addAll(MobActionSteps.imitate(mc, "pufferfish", null));
        steps.add(new DevAutoTest.Step("a pig for the pufferfish", 0, () -> {
            victim = "minecraft:pig";
        }));
        steps.addAll(MobActionSteps.use(mc, "pufferfish", MobAction.PUFF_UP, 0.35, 15, () -> {
            boolean posed = MobActionSteps.posed(mc);
            boolean poisoned = MobActionSteps.victimHas(mc, true);
            DevAutoTest.shot(mc, "155-pufferfish-puffed");
            DevAutoTest.log("pufferfish: puffed " + posed + ", pig poisoned " + poisoned);
            if (!posed) {
                return "the pufferfish form did not puff up";
            }
            return poisoned ? null : "the puffed-up pufferfish did not poison the pig touching it";
        }, false));
        steps.add(new DevAutoTest.Step("pufferfish deflates", 5, () -> DevAutoTest.press(mc.field_1690.field_1904)));
        steps.add(new DevAutoTest.Step("pufferfish deflated", 2, () -> {
            victim = HUSK;
            if (MobActionSteps.posed(mc)) {
                DevAutoTest.fail("the pufferfish form did not deflate on a second click");
            }
        }));
        steps.addAll(MobActionSteps.imitate(mc, "squid", null));
        steps.addAll(MobActionSteps.use(mc, "squid", MobAction.INK, 3.0, 5, () -> MobActionSteps.victimHas(mc, false) ? null : "the squid's ink did not blind the husk", false));
        steps.addAll(MobActionSteps.imitate(mc, "wandering_trader", null));
        steps.addAll(MobActionSteps.use(mc, "wandering_trader", MobAction.INVISIBILITY, 0.0, 5, () -> {
            class_3222 server = AutoTestChecks.serverPlayer(mc);
            return server != null && server.method_6059(class_1294.field_5905) ? null : "the wandering trader form did not drink invisibility";
        }, false));
        steps.add(new DevAutoTest.Step("visible again", 2, () -> DevGame.command(mc, "effect clear @s")));
        steps.addAll(MobActionSteps.imitate(mc, "chicken", null));
        steps.addAll(MobActionSteps.use(mc, "chicken", MobAction.LAY_EGG, 0.0, 5, () -> MobActionSteps.items(mc, "egg") >= 1 ? null : "the chicken form laid no egg", false));
        steps.addAll(MobActionSteps.imitate(mc, "sheep", null));
        steps.add(new DevAutoTest.Step("grass under the sheep", 3, () -> {
            DevGame.command(mc, "setblock ~ ~-1 ~ minecraft:grass_block");
            mc.field_1724.method_36457(90.0f);
        }));
        steps.addAll(MobActionSteps.use(mc, "sheep", MobAction.GRAZE, -1.0, 4, () -> {
            class_2338 below = mc.field_1724.method_24515().method_10074();
            return mc.field_1687.method_8320(below).method_27852(class_2246.field_10566) ? null : "the sheep form did not eat the grass under it";
        }, false));
        steps.addAll(MobActionSteps.imitate(mc, "sniffer", null));
        steps.add(new DevAutoTest.Step("grass under the sniffer", 3, () -> {
            DevGame.command(mc, "setblock ~ ~-1 ~ minecraft:grass_block");
            mc.field_1724.method_36457(90.0f);
        }));
        steps.addAll(MobActionSteps.use(mc, "sniffer", MobAction.DIG, -1.0, 50, () -> {
            DevAutoTest.shot(mc, "156-sniffer-seed");
            String held = class_7923.field_41178.method_10221((Object)mc.field_1724.method_6047().method_7909()).method_12832();
            boolean dug = MobActionSteps.items(mc, "torchflower_seeds", "pitcher_pod") >= 1 || held.equals("torchflower_seeds") || held.equals("pitcher_pod");
            DevAutoTest.log("sniffer: holds " + held);
            return dug ? null : "the sniffer form dug up no seed";
        }, false));
        steps.addAll(MobActionSteps.imitate(mc, "parrot", null));
        steps.addAll(MobActionSteps.use(mc, "parrot", MobAction.MIMIC, 0.0, 3, () -> null, false));
        steps.add(new DevAutoTest.Step("pool for the nautilus", 10, () -> {
            DevGame.command(mc, "fill ~-3 ~-3 ~-3 ~10 ~-1 ~3 minecraft:water");
            DevGame.command(mc, "tp @s ~ ~-3 ~ -90 0");
        }));
        steps.addAll(MobActionSteps.imitate(mc, "nautilus", null));
        steps.addAll(MobActionSteps.use(mc, "nautilus", MobAction.SWIM_DASH, 0.0, 6, () -> {
            double moved = mc.field_1724.method_73189().method_1020(before).method_37267();
            DevAutoTest.log(String.format("nautilus dash: %.2f blocks", moved));
            return moved >= 2.0 ? null : "the nautilus form did not dash under water";
        }, false));
        steps.add(new DevAutoTest.Step("pool filled", 5, () -> {
            DevGame.command(mc, String.format(Locale.ROOT, "fill %d %d %d %d %d %d minecraft:dirt", class_3532.method_15357((double)MobActionSteps.start.field_1352) - 8, class_3532.method_15357((double)MobActionSteps.start.field_1351) - 3, class_3532.method_15357((double)MobActionSteps.start.field_1350) - 228, class_3532.method_15357((double)MobActionSteps.start.field_1352) + 30, class_3532.method_15357((double)MobActionSteps.start.field_1351) - 2, class_3532.method_15357((double)MobActionSteps.start.field_1350) - 212));
            DevGame.command(mc, String.format(Locale.ROOT, "fill %d %d %d %d %d %d minecraft:grass_block", class_3532.method_15357((double)MobActionSteps.start.field_1352) - 8, class_3532.method_15357((double)MobActionSteps.start.field_1351) - 1, class_3532.method_15357((double)MobActionSteps.start.field_1350) - 228, class_3532.method_15357((double)MobActionSteps.start.field_1352) + 30, class_3532.method_15357((double)MobActionSteps.start.field_1351) - 1, class_3532.method_15357((double)MobActionSteps.start.field_1350) - 212));
            DevGame.command(mc, String.format(Locale.ROOT, "tp @s ~ %.2f ~", MobActionSteps.start.field_1351));
        }));
        steps.add(new DevAutoTest.Step("actions back to swarm", 40, () -> {
            mc.field_1690.field_1832.method_23481(false);
            DevAutoTest.press(KeyBindings.TOGGLE_FORM);
        }));
        steps.add(new DevAutoTest.Step("actions done", 2, () -> {
            DevGame.command(mc, "kill @e[type=!minecraft:player,distance=..60]");
            DevGame.command(mc, "difficulty peaceful");
            DevGame.gameRule(mc, "doMobSpawning", true);
            DevGame.command(mc, String.format(Locale.ROOT, "tp @s %.2f %.2f %.2f -90 0", MobActionSteps.start.field_1352, MobActionSteps.start.field_1351, MobActionSteps.start.field_1350));
        }));
        steps.add(new DevAutoTest.Step("back from the actions", 30, () -> {}));
        return steps;
    }

    private static void shoot(class_310 mc, List<DevAutoTest.Step> steps, String type, @Nullable String item, MobAction action, int wait, int count, String ... ids) {
        steps.addAll(MobActionSteps.imitate(mc, type, item));
        steps.addAll(MobActionSteps.use(mc, type, action, -1.0, wait, () -> {
            int shot = MobActionSteps.newShots(mc, ids);
            DevAutoTest.log(String.format("%s: %d new %s", type, shot, String.join((CharSequence)"/", ids)));
            return shot >= count ? null : "the " + type + " form shot no " + ids[0];
        }, false));
    }

    private static void attack(class_310 mc, List<DevAutoTest.Step> steps, String type, MobAction action, double distance, int wait, float below, @Nullable String shot) {
        steps.addAll(MobActionSteps.imitate(mc, type, null));
        steps.addAll(MobActionSteps.use(mc, type, action, distance, wait, () -> {
            float left = MobActionSteps.huskHealth(mc);
            DevAutoTest.log(String.format("%s: husk health %.1f", type, Float.valueOf(left)));
            if (shot != null) {
                DevAutoTest.shot(mc, shot);
            }
            return left < below ? null : "the " + type + "'s " + action.id() + " did not hurt the husk";
        }, false));
    }

    private static List<DevAutoTest.Step> imitate(class_310 mc, String type, @Nullable String item) {
        if (type.equals("armadillo_or_skip")) {
            return MobActionSteps.armadillo(mc);
        }
        String id = "minecraft:" + type;
        return List.of(new DevAutoTest.Step("summon " + type, 6, () -> {
            DevGame.command(mc, "tp @e[type=!minecraft:player,distance=..40] ~ -300 ~");
            DevGame.command(mc, "item replace entity @s weapon.mainhand with minecraft:air");
            mc.field_1724.method_36456(-90.0f);
            mc.field_1724.method_36457(0.0f);
            double ahead = (double)(mc.field_1724.method_17681() / 2.0f) + 2.0;
            DevGame.command(mc, String.format(Locale.ROOT, "summon %s ~%.2f ~ ~ {NoAI:1b,Silent:1b,Rotation:[-90f,0f]}", id, ahead));
            if (item != null) {
                DevGame.command(mc, "item replace entity @e[type=" + id + ",limit=1,sort=nearest] weapon.mainhand with minecraft:" + item);
            }
        }), new DevAutoTest.Step("look at the " + type + " to take", 2, () -> {
            class_1297 target = MobActionSteps.nearest(mc, id);
            if (target == null) {
                DevAutoTest.fail("no " + type + " to imitate");
                return;
            }
            MobActionSteps.lookAt(mc, target.method_5829().method_1005());
            PowerState state = PowerHitbox.stateOf((class_1657)mc.field_1724);
            mc.field_1690.field_1832.method_23481(state != null && state.mob() != null);
        }), new DevAutoTest.Step("take the " + type, 2, () -> DevAutoTest.press(mc.field_1690.field_1904)), new DevAutoTest.Step(type + " taken", 70, () -> {
            mc.field_1690.field_1832.method_23481(false);
            DevGame.command(mc, "tp @e[type=" + id + "] ~ -300 ~");
        }), new DevAutoTest.Step(type + " form for its power", 2, () -> {
            String now;
            PlayerForm form = Forms.get(mc.field_1724.method_5628());
            PowerState state = PowerHitbox.stateOf((class_1657)mc.field_1724);
            String string = now = state != null && state.mob() != null ? MobAction.mobId(state.mob()) : "nothing";
            if (form == null || !form.isMobSolid() || !now.equals(type)) {
                DevAutoTest.fail("the player did not become a " + type + " (" + now + ")");
            }
            mc.field_1724.method_36456(-90.0f);
            mc.field_1724.method_36457(-15.0f);
        }));
    }

    private static List<DevAutoTest.Step> use(class_310 mc, String type, MobAction action, double target, int wait, Supplier<String> check, boolean aimAtHusk) {
        ArrayList<DevAutoTest.Step> steps = new ArrayList<DevAutoTest.Step>();
        steps.add(new DevAutoTest.Step("ready the " + type + "'s power", 6, () -> {
            if (target >= 0.0) {
                mc.field_1724.method_36456(-90.0f);
                mc.field_1724.method_36457(0.0f);
            }
            if (target > 0.0) {
                double ahead = (double)(mc.field_1724.method_17681() / 2.0f) + target;
                DevGame.command(mc, String.format(Locale.ROOT, "summon %s ~%.2f ~ ~ {NoAI:1b,Silent:1b,PersistenceRequired:1b}", victim, ahead));
            }
        }));
        steps.add(new DevAutoTest.Step(type + ": " + action.id(), wait, () -> {
            String[] husk;
            if (aimAtHusk && (husk = MobActionSteps.nearest(mc, victim)) != null) {
                MobActionSteps.lookAt(mc, husk.method_5829().method_1005());
            }
            before = mc.field_1724.method_73189();
            for (String id : SHOTS) {
                BASELINE.put(id, MobActionSteps.owned(mc, id));
            }
            class_3222 server = AutoTestChecks.serverPlayer(mc);
            clickTime = server != null ? server.method_51469().method_75260() : 0L;
            PlayerForm form = Forms.get(mc.field_1724.method_5628());
            DevAutoTest.log(String.format("%s: power %s (server %s), solid %s, busy %s, hand %s", new Object[]{type, MobActions.allowed((class_1657)mc.field_1724), server != null ? MobActionSteps.onServer(mc, null, MobActions::allowed) : null, form != null && form.isMobSolid(), form != null && form.mobBusy(), mc.field_1724.method_6047()}));
            DevAutoTest.press(mc.field_1690.field_1904);
        }));
        steps.add(new DevAutoTest.Step(type + " " + action.id() + " checked", 2, () -> {
            class_3222 server = AutoTestChecks.serverPlayer(mc);
            Long used = server != null ? MobActions.usedAt((class_1657)server, action) : null;
            DevAutoTest.log(type + ": " + action.id() + " used at " + used + " (clicked at " + clickTime + ")");
            if (used == null || used < clickTime) {
                DevAutoTest.fail("the server did not take the " + type + "'s " + action.id());
                return;
            }
            String problem = (String)check.get();
            if (problem != null) {
                DevAutoTest.fail(problem);
            }
        }));
        return steps;
    }

    private static List<DevAutoTest.Step> armadillo(class_310 mc) {
        ArrayList<DevAutoTest.Step> steps = new ArrayList<DevAutoTest.Step>();
        steps.addAll(MobActionSteps.imitate(mc, "armadillo", null));
        steps.addAll(MobActionSteps.use(mc, "armadillo", MobAction.ROLL_UP, -1.0, 10, () -> {
            DevAutoTest.shot(mc, "154-armadillo-rolled");
            return MobActionSteps.posed(mc) ? null : "the armadillo form did not roll up";
        }, false));
        steps.add(new DevAutoTest.Step("armadillo hit", 25, () -> {
            DevGame.command(mc, "gamemode survival");
            DevGame.command(mc, "effect give @s minecraft:instant_health 1 5");
        }));
        steps.add(new DevAutoTest.Step("armadillo hit rolled up", 5, () -> {
            health = AutoTestChecks.serverHealth(mc);
            DevGame.command(mc, "damage @s 6 minecraft:generic");
        }));
        steps.add(new DevAutoTest.Step("armadillo unrolls", 5, () -> {
            float lost = health - AutoTestChecks.serverHealth(mc);
            DevAutoTest.log(String.format("armadillo rolled up: lost %.1f of a hit of 6", Float.valueOf(lost)));
            if (lost > 3.01f) {
                DevAutoTest.fail("the rolled-up armadillo form took the whole hit");
            }
            DevGame.command(mc, "gamemode creative");
            mc.field_1690.field_1894.method_23481(true);
        }));
        steps.add(new DevAutoTest.Step("armadillo unrolled", 2, () -> {
            mc.field_1690.field_1894.method_23481(false);
            if (MobActionSteps.posed(mc)) {
                DevAutoTest.fail("the armadillo form did not unroll when walking");
            }
        }));
        return steps;
    }

    private static boolean posed(class_310 mc) {
        PowerState state = PowerHitbox.stateOf((class_1657)mc.field_1724);
        class_3222 server = AutoTestChecks.serverPlayer(mc);
        PowerState onServer = server != null ? PowerHitbox.stateOf((class_1657)server) : null;
        return state != null && state.mobPose() && onServer != null && onServer.mobPose();
    }

    private static void lookAt(class_310 mc, class_243 at) {
        class_243 to = at.method_1020(mc.field_1724.method_33571());
        mc.field_1724.method_36456((float)Math.toDegrees(class_3532.method_15349((double)(-to.field_1352), (double)to.field_1350)));
        mc.field_1724.method_36457((float)Math.toDegrees(-class_3532.method_15349((double)to.field_1351, (double)to.method_37267())));
    }

    private static String path(class_1297 entity) {
        return class_7923.field_41177.method_10221((Object)entity.method_5864()).method_12832();
    }

    @Nullable
    private static class_1297 nearest(class_310 mc, String id) {
        class_1297 best = null;
        for (class_1297 entity : mc.field_1687.method_18112()) {
            if (!class_7923.field_41177.method_10221((Object)entity.method_5864()).toString().equals(id) || best != null && !(entity.method_5858((class_1297)mc.field_1724) < best.method_5858((class_1297)mc.field_1724))) continue;
            best = entity;
        }
        return best;
    }

    private static <T> T onServer(class_310 mc, T fallback, Function<class_3222, T> read) {
        class_1132 server = mc.method_1576();
        class_3222 player = AutoTestChecks.serverPlayer(mc);
        if (server == null || player == null) {
            return fallback;
        }
        return server.method_5385(() -> read.apply(player)).join();
    }

    private static int owned(class_310 mc, String ... ids) {
        Set<String> want = Set.of(ids);
        return MobActionSteps.onServer(mc, -1, p -> p.method_51469().method_8333((class_1297)p, p.method_5829().method_1014(96.0), e -> {
            class_1676 shot;
            return e instanceof class_1676 && (shot = (class_1676)e).method_24921() == p && want.contains(MobActionSteps.path(e));
        }).size());
    }

    private static int newShots(class_310 mc, String ... ids) {
        int shot = 0;
        for (String id : ids) {
            shot += MobActionSteps.owned(mc, id) - BASELINE.getOrDefault(id, 0);
        }
        return shot;
    }

    private static int items(class_310 mc, String ... ids) {
        Set<String> want = Set.of(ids);
        return MobActionSteps.onServer(mc, -1, p -> p.method_51469().method_8390(class_1542.class, p.method_5829().method_1014(6.0), e -> want.contains(class_7923.field_41178.method_10221((Object)e.method_6983().method_7909()).method_12832())).size());
    }

    private static float huskHealth(class_310 mc) {
        return MobActionSteps.onServer(mc, Float.valueOf(-1.0f), p -> {
            float found = 0.0f;
            double best = Double.MAX_VALUE;
            for (class_1309 husk : p.method_51469().method_8390(class_1309.class, p.method_5829().method_1014(30.0), e -> MobActionSteps.path((class_1297)e).equals("husk") && e.method_5805())) {
                double d = husk.method_5858((class_1297)p);
                if (!(d < best)) continue;
                best = d;
                found = husk.method_6032();
            }
            return Float.valueOf(found);
        }).floatValue();
    }

    private static boolean victimHas(class_310 mc, boolean poison) {
        String type = victim.substring(victim.indexOf(58) + 1);
        return MobActionSteps.onServer(mc, false, p -> {
            for (class_1309 husk : p.method_51469().method_8390(class_1309.class, p.method_5829().method_1014(8.0), e -> MobActionSteps.path((class_1297)e).equals(type))) {
                if (!husk.method_6059(poison ? class_1294.field_5899 : class_1294.field_5919)) continue;
                return true;
            }
            return false;
        });
    }
}

