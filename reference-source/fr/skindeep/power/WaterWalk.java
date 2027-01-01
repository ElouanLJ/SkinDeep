/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1297
 *  net.minecraft.class_1657
 *  net.minecraft.class_1922
 *  net.minecraft.class_2338
 *  net.minecraft.class_2338$class_2339
 *  net.minecraft.class_243
 *  net.minecraft.class_259
 *  net.minecraft.class_265
 *  net.minecraft.class_2680
 *  net.minecraft.class_3486
 *  net.minecraft.class_3610
 *  net.minecraft.class_3726
 *  net.minecraft.class_3727
 *  org.jetbrains.annotations.Nullable
 */
package fr.skindeep.power;

import fr.skindeep.ability.Abilities;
import fr.skindeep.ability.Ability;
import fr.skindeep.network.PowerState;
import fr.skindeep.power.Hitbox;
import fr.skindeep.power.PowerHitbox;
import java.util.Collections;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.class_1297;
import net.minecraft.class_1657;
import net.minecraft.class_1922;
import net.minecraft.class_2338;
import net.minecraft.class_243;
import net.minecraft.class_259;
import net.minecraft.class_265;
import net.minecraft.class_2680;
import net.minecraft.class_3486;
import net.minecraft.class_3610;
import net.minecraft.class_3726;
import net.minecraft.class_3727;
import org.jetbrains.annotations.Nullable;

public final class WaterWalk {
    public static final double RISE_SPEED = 0.16;
    public static final double BOAT_FLOAT_DEPTH = 0.366;
    public static final double PASSENGER_BELOW_BOAT = 0.4125;
    public static final float SEATED_EYE_HEIGHT = 0.8415f;
    public static final Hitbox BOAT_HITBOX = new Hitbox(0.6f, 0.9f, 0.8415f);
    public static final double BOAT_REACH = 2.0;
    private static final Map<class_1657, Boolean> SEATED_CLIENT = Collections.synchronizedMap(new WeakHashMap());
    private static final Map<class_1657, Boolean> SEATED_SERVER = Collections.synchronizedMap(new WeakHashMap());
    private static final Map<class_1657, Boolean> DIVE_CLIENT = Collections.synchronizedMap(new WeakHashMap());
    private static final Map<class_1657, Boolean> DIVE_SERVER = Collections.synchronizedMap(new WeakHashMap());
    private static final ConcurrentHashMap<Integer, class_265> SURFACES = new ConcurrentHashMap();

    private static Map<class_1657, Boolean> seated(class_1657 player) {
        return player.method_73183().method_8608() ? SEATED_CLIENT : SEATED_SERVER;
    }

    private static Map<class_1657, Boolean> dive(class_1657 player) {
        return player.method_73183().method_8608() ? DIVE_CLIENT : DIVE_SERVER;
    }

    private WaterWalk() {
    }

    public static boolean walksOnWater(class_1657 player) {
        return WaterWalk.mayWalkOnWater(player) && WaterWalk.dive(player).get(player) != Boolean.TRUE;
    }

    private static boolean mayWalkOnWater(class_1657 player) {
        if (player.method_7325()) {
            return false;
        }
        PowerState state = PowerHitbox.stateOf(player);
        return state != null && state.swarm() && state.mob() == null && state.disguise() == null && state.transfer() == null && !state.climb() && Abilities.allows(player, Ability.BOAT);
    }

    @Nullable
    public static class_265 surfaceShape(class_2680 state, class_1922 level, class_2338 pos, class_3726 context, class_265 own) {
        class_3727 entityContext;
        class_1297 class_12972;
        if (!(context instanceof class_3727) || !((class_12972 = (entityContext = (class_3727)context).method_32480()) instanceof class_1657)) {
            return null;
        }
        class_1657 player = (class_1657)class_12972;
        class_3610 fluid = state.method_26227();
        if (fluid.method_15769() || !fluid.method_15767(class_3486.field_15517)) {
            return null;
        }
        if (!WaterWalk.walksOnWater(player)) {
            return null;
        }
        float height = fluid.method_15763(level, pos);
        if (height <= 0.0f) {
            return null;
        }
        class_265 surface = SURFACES.computeIfAbsent(Math.round(height * 144.0f), h -> class_259.method_1081((double)0.0, (double)0.0, (double)0.0, (double)1.0, (double)((double)h.intValue() / 144.0), (double)1.0));
        if (!context.method_16192(surface, pos, false)) {
            return null;
        }
        return own.method_1110() ? surface : class_259.method_1084((class_265)own, (class_265)surface);
    }

    public static double surfaceBelow(class_1922 level, double x, double y, double z, double reach) {
        class_2338.class_2339 pos = new class_2338.class_2339();
        int top = (int)Math.floor(y + 0.01);
        int bottom = (int)Math.floor(y - reach);
        for (int by = top; by >= bottom; --by) {
            pos.method_10102(Math.floor(x), (double)by, Math.floor(z));
            class_3610 fluid = level.method_8316((class_2338)pos);
            if (!fluid.method_15769()) {
                if (!fluid.method_15767(class_3486.field_15517)) {
                    return Double.NaN;
                }
                double surface = (float)by + fluid.method_15763(level, (class_2338)pos);
                return surface <= y + 0.01 ? surface : Double.NaN;
            }
            if (level.method_8320((class_2338)pos).method_26220(level, (class_2338)pos).method_1110()) continue;
            return Double.NaN;
        }
        return Double.NaN;
    }

    public static boolean isSeated(class_1657 player) {
        return WaterWalk.seated(player).containsKey(player);
    }

    private static boolean wantsSeat(class_1657 player) {
        if (!WaterWalk.walksOnWater(player) || player.method_5799() || player.method_5765()) {
            return false;
        }
        PowerState state = PowerHitbox.stateOf(player);
        if (state.cube() || !Abilities.allows(player, Ability.BOAT)) {
            return false;
        }
        return !Double.isNaN(WaterWalk.surfaceBelow((class_1922)player.method_73183(), player.method_23317(), player.method_23318(), player.method_23321(), 2.0));
    }

    public static void seat(class_1657 player) {
        if (WaterWalk.isSeated(player)) {
            return;
        }
        WaterWalk.seated(player).put(player, Boolean.TRUE);
        player.method_18382();
    }

    public static void unseat(class_1657 player) {
        if (WaterWalk.seated(player).remove(player) != null) {
            player.method_18382();
        }
    }

    public static double surfaceNear(class_1922 level, double x, double y, double z, double reachDown) {
        class_2338.class_2339 pos = new class_2338.class_2339(Math.floor(x), Math.floor(y), Math.floor(z));
        if (!level.method_8316((class_2338)pos).method_15767(class_3486.field_15517)) {
            return WaterWalk.surfaceBelow(level, x, y, z, reachDown);
        }
        for (int i = 0; i < 4 && level.method_8316(pos.method_10084()).method_15767(class_3486.field_15517); ++i) {
            pos.method_10100(0, 1, 0);
        }
        return (float)pos.method_10264() + level.method_8316((class_2338)pos).method_15763(level, (class_2338)pos);
    }

    private static void updateSeat(class_1657 player) {
        boolean seated = WaterWalk.isSeated(player);
        boolean wanted = WaterWalk.wantsSeat(player);
        if (wanted == seated) {
            return;
        }
        if (wanted) {
            WaterWalk.seated(player).put(player, Boolean.TRUE);
        } else {
            WaterWalk.seated(player).remove(player);
            if (!PowerHitbox.hasRoomToUnfold(player)) {
                WaterWalk.seated(player).put(player, Boolean.TRUE);
                return;
            }
        }
        player.method_18382();
    }

    public static void onPlayerTickStart(class_1657 player) {
        WaterWalk.updateDive(player);
        WaterWalk.updateSeat(player);
        if (!(player.method_7340() && player.method_5799() && WaterWalk.walksOnWater(player))) {
            return;
        }
        class_243 motion = player.method_18798();
        if (motion.field_1351 < 0.16) {
            player.method_18800(motion.field_1352, 0.16, motion.field_1350);
        }
    }

    private static void updateDive(class_1657 player) {
        Map<class_1657, Boolean> dive = WaterWalk.dive(player);
        if (!WaterWalk.mayWalkOnWater(player)) {
            dive.remove(player);
            return;
        }
        Boolean diving = dive.get(player);
        if (diving == null) {
            dive.put(player, player.method_5799() && !player.method_5715());
        } else if (diving.booleanValue() && !player.method_5799() && (player.method_24828() || Double.isNaN(WaterWalk.surfaceBelow((class_1922)player.method_73183(), player.method_23317(), player.method_23318(), player.method_23321(), 2.0)))) {
            dive.put(player, Boolean.FALSE);
        }
    }

    public static float fallMultiplier(Object entity, float multiplier) {
        class_1657 player;
        if (!(entity instanceof class_1657) || !WaterWalk.walksOnWater(player = (class_1657)entity)) {
            return multiplier;
        }
        return player.method_73183().method_8316(player.method_23312()).method_15767(class_3486.field_15517) ? 0.0f : multiplier;
    }
}

