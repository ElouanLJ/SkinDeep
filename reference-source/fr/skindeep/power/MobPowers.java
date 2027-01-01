/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1297
 *  net.minecraft.class_1322
 *  net.minecraft.class_1322$class_1323
 *  net.minecraft.class_1324
 *  net.minecraft.class_1656
 *  net.minecraft.class_1657
 *  net.minecraft.class_2338
 *  net.minecraft.class_2350
 *  net.minecraft.class_2374
 *  net.minecraft.class_238
 *  net.minecraft.class_239
 *  net.minecraft.class_239$class_240
 *  net.minecraft.class_2394
 *  net.minecraft.class_2398
 *  net.minecraft.class_243
 *  net.minecraft.class_2960
 *  net.minecraft.class_3218
 *  net.minecraft.class_3222
 *  net.minecraft.class_3417
 *  net.minecraft.class_3419
 *  net.minecraft.class_3959
 *  net.minecraft.class_3959$class_242
 *  net.minecraft.class_3959$class_3960
 *  net.minecraft.class_3965
 *  net.minecraft.class_5134
 *  org.jetbrains.annotations.Nullable
 */
package fr.skindeep.power;

import fr.skindeep.SkinDeep;
import fr.skindeep.ability.Abilities;
import fr.skindeep.ability.Ability;
import fr.skindeep.network.PowerState;
import fr.skindeep.power.MobActions;
import fr.skindeep.power.MobTraits;
import fr.skindeep.power.PowerHitbox;
import java.util.Collections;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import net.minecraft.class_1297;
import net.minecraft.class_1322;
import net.minecraft.class_1324;
import net.minecraft.class_1656;
import net.minecraft.class_1657;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_2374;
import net.minecraft.class_238;
import net.minecraft.class_239;
import net.minecraft.class_2394;
import net.minecraft.class_2398;
import net.minecraft.class_243;
import net.minecraft.class_2960;
import net.minecraft.class_3218;
import net.minecraft.class_3222;
import net.minecraft.class_3417;
import net.minecraft.class_3419;
import net.minecraft.class_3959;
import net.minecraft.class_3965;
import net.minecraft.class_5134;
import org.jetbrains.annotations.Nullable;

public final class MobPowers {
    public static final double TELEPORT_RANGE = 32.0;
    public static final int TELEPORT_COOLDOWN = 10;
    public static final float BASE_FLYING_SPEED = 0.05f;
    public static final double FLUTTER_DRAG = 0.6;
    private static final double FLOOR_SEARCH = 8.0;
    private static final Map<class_1657, Integer> LAST_MAX_AIR = new WeakHashMap<class_1657, Integer>();
    private static final Set<class_1657> FLIGHT_GRANTED = Collections.newSetFromMap(new WeakHashMap());

    private MobPowers() {
    }

    @Nullable
    public static MobTraits traits(class_1657 player) {
        PowerState state = PowerHitbox.stateOf(player);
        if (state == null || !state.swarm() || state.mob() == null || player.method_7325()) {
            return null;
        }
        return MobTraits.of(state.mob().type(), player.method_73183());
    }

    @Nullable
    public static MobTraits allowedTraits(class_1657 player, Ability ability) {
        MobTraits traits = MobPowers.traits(player);
        return traits != null && Abilities.allows(player, ability) ? traits : null;
    }

    public static boolean fireImmune(Object entity) {
        if (!(entity instanceof class_1657)) {
            return false;
        }
        class_1657 player = (class_1657)entity;
        MobTraits traits = MobPowers.allowedTraits(player, Ability.MOB_RESIST);
        return traits != null && traits.fireImmune();
    }

    public static boolean breathesUnderwater(Object entity) {
        if (!(entity instanceof class_1657)) {
            return false;
        }
        class_1657 player = (class_1657)entity;
        MobTraits traits = MobPowers.allowedTraits(player, Ability.MOB_SWIM);
        return traits != null && traits.breathesWater();
    }

    public static boolean climbsWall(Object entity) {
        class_1657 player;
        block3: {
            block2: {
                if (!(entity instanceof class_1657)) break block2;
                player = (class_1657)entity;
                if (player.field_5976) break block3;
            }
            return false;
        }
        MobTraits traits = MobPowers.allowedTraits(player, Ability.MOB_CLIMB);
        return traits != null && traits.climbs();
    }

    public static float swimSpeed(Object entity, float speed) {
        if (!(entity instanceof class_1657)) {
            return speed;
        }
        class_1657 player = (class_1657)entity;
        MobTraits traits = MobPowers.allowedTraits(player, Ability.MOB_SWIM);
        return traits != null ? speed * traits.swimSpeed() : speed;
    }

    public static int maxAir(Object entity, int air) {
        class_1657 player;
        block3: {
            block2: {
                if (!(entity instanceof class_1657)) break block2;
                player = (class_1657)entity;
                if (player.field_6012 != 0) break block3;
            }
            return air;
        }
        MobTraits traits = MobPowers.allowedTraits(player, Ability.MOB_SWIM);
        return traits != null ? Math.max(air, traits.maxAir()) : air;
    }

    public static float fallMultiplier(Object entity, float multiplier) {
        if (!(entity instanceof class_1657)) {
            return multiplier;
        }
        class_1657 player = (class_1657)entity;
        MobTraits traits = MobPowers.allowedTraits(player, Ability.MOB_RESIST);
        return traits != null && traits.fallImmune() ? 0.0f : multiplier;
    }

    public static void onPlayerTickStart(class_1657 player) {
        MobTraits traits = MobPowers.traits(player);
        if (traits == null) {
            return;
        }
        if (traits.climbs() && player.field_5976 && Abilities.allows(player, Ability.MOB_CLIMB)) {
            player.method_38785();
        }
        if (traits.flutters() && player.method_7340() && !player.method_24828() && !player.method_31549().field_7479 && Abilities.allows(player, Ability.MOB_FLIGHT)) {
            class_243 motion = player.method_18798();
            if (motion.field_1351 < 0.0) {
                player.method_18799(motion.method_18805(1.0, 0.6, 1.0));
            }
            player.method_38785();
        }
    }

    public static void onServerTick(class_3222 player) {
        MobTraits traits = MobPowers.traits((class_1657)player);
        MobTraits move = traits != null && Abilities.allows((class_1657)player, Ability.MOB_SPEED) ? traits : null;
        MobPowers.setModifier(player.method_5996(class_5134.field_23719), "mob_speed", move != null ? (double)(move.speed() - 1.0f) : 0.0, true);
        MobPowers.setModifier(player.method_5996(class_5134.field_47761), "mob_step", move != null ? (double)(move.stepHeight() - 0.6f) : 0.0, false);
        MobPowers.setModifier(player.method_5996(class_5134.field_23728), "mob_jump", move != null ? (double)(move.jumpStrength() - 0.42f) : 0.0, false);
        int maxAir = player.method_5748();
        Integer lastMax = LAST_MAX_AIR.put((class_1657)player, maxAir);
        if (lastMax != null && lastMax != maxAir && lastMax > 0) {
            player.method_5855((int)Math.round((double)Math.max(player.method_5669(), 0) * (double)maxAir / (double)lastMax.intValue()));
        }
        if (player.method_5669() > maxAir) {
            player.method_5855(maxAir);
        }
        boolean ownFlight = player.method_68878() || player.method_7325();
        MobTraits fly = traits != null && traits.flies() && !ownFlight && Abilities.allows((class_1657)player, Ability.MOB_FLIGHT) ? traits : null;
        class_1656 abilities = player.method_31549();
        if (fly != null) {
            float speed = 0.05f * fly.flySpeed();
            if (!abilities.field_7478 || abilities.method_7252() != speed) {
                abilities.field_7478 = true;
                abilities.method_7248(speed);
                FLIGHT_GRANTED.add((class_1657)player);
                player.method_7355();
            }
        } else if (FLIGHT_GRANTED.remove(player)) {
            MobPowers.takeFlightBack(player);
        }
    }

    public static void onLoggedOut(class_3222 player) {
        if (FLIGHT_GRANTED.remove(player)) {
            MobPowers.takeFlightBack(player);
        }
        MobActions.onLoggedOut(player);
    }

    private static void takeFlightBack(class_3222 player) {
        class_1656 abilities = player.method_31549();
        if (!player.method_68878() && !player.method_7325()) {
            abilities.field_7478 = false;
            abilities.field_7479 = false;
        }
        abilities.method_7248(0.05f);
        player.method_7355();
    }

    static void setModifier(@Nullable class_1324 attribute, String name, double amount, boolean multiply) {
        double was;
        if (attribute == null) {
            return;
        }
        class_2960 id = SkinDeep.id(name);
        class_1322 current = attribute.method_6199(id);
        if (Math.abs(amount) < 1.0E-4) {
            if (current != null) {
                attribute.method_6200(id);
            }
            return;
        }
        double d = was = current != null ? current.comp_2449() : Double.NaN;
        if (Math.abs(was - amount) < 1.0E-4) {
            return;
        }
        if (current != null) {
            attribute.method_6200(id);
        }
        attribute.method_26835(new class_1322(id, amount, multiply ? class_1322.class_1323.field_6331 : class_1322.class_1323.field_6328));
    }

    public static boolean teleports(class_1657 player) {
        MobTraits traits = MobPowers.allowedTraits(player, Ability.MOB_SPECIAL);
        return traits != null && traits.teleports();
    }

    @Nullable
    public static class_243 teleportSpot(class_1657 player, class_239 hit) {
        class_243 feet;
        class_3965 block;
        block8: {
            block7: {
                if (!(hit instanceof class_3965)) break block7;
                block = (class_3965)hit;
                if (hit.method_17783() != class_239.class_240.field_1333) break block8;
            }
            return null;
        }
        class_243 at = block.method_17784();
        class_2350 face = block.method_17780();
        double width = player.method_17681();
        double height = player.method_17682();
        if (face == class_2350.field_11036) {
            feet = at;
        } else {
            class_243 start = face == class_2350.field_11033 ? at.method_1023(0.0, height + 0.01, 0.0) : at.method_1031((double)face.method_10148() * (width / 2.0 + 0.05), 0.0, (double)face.method_10165() * (width / 2.0 + 0.05));
            class_3965 floor = player.method_73183().method_17742(new class_3959(start, start.method_1023(0.0, 8.0, 0.0), class_3959.class_3960.field_17558, class_3959.class_242.field_1348, (class_1297)player));
            if (floor.method_17783() == class_239.class_240.field_1333) {
                return null;
            }
            feet = floor.method_17784();
        }
        if (MobPowers.fitsAt(player, feet)) {
            return feet;
        }
        class_243 centered = new class_243(Math.floor(feet.field_1352) + 0.5, feet.field_1351, Math.floor(feet.field_1350) + 0.5);
        return MobPowers.fitsAt(player, centered) ? centered : null;
    }

    private static boolean fitsAt(class_1657 player, class_243 feet) {
        class_238 box = player.method_5829().method_997(feet.method_1020(player.method_73189()));
        return player.method_73183().method_8587((class_1297)player, box.method_1011(1.0E-7));
    }

    static boolean teleport(class_3222 player, class_243 to) {
        if (!MobPowers.teleports((class_1657)player) || to.method_1022(player.method_33571()) > 33.5 || !player.method_51469().method_22340(class_2338.method_49638((class_2374)to)) || !MobPowers.fitsAt((class_1657)player, to)) {
            return false;
        }
        class_243 from = player.method_73189();
        MobPowers.burst(player.method_51469(), (class_1657)player, from);
        player.field_13987.method_14363(to.field_1352, to.field_1351, to.field_1350, player.method_36454(), player.method_36455());
        player.method_38785();
        MobPowers.burst(player.method_51469(), (class_1657)player, to);
        return true;
    }

    private static void burst(class_3218 level, class_1657 player, class_243 at) {
        double width = player.method_17681();
        double height = player.method_17682();
        level.method_43128(null, at.field_1352, at.field_1351, at.field_1350, class_3417.field_14879, class_3419.field_15248, 1.0f, 1.0f);
        level.method_65096((class_2394)class_2398.field_11214, at.field_1352, at.field_1351 + height / 2.0, at.field_1350, 40, width / 2.0, height / 2.0, width / 2.0, 0.4);
    }
}

