/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1297
 *  net.minecraft.class_1299
 *  net.minecraft.class_1657
 *  net.minecraft.class_1690
 *  net.minecraft.class_1922
 *  net.minecraft.class_1937
 *  net.minecraft.class_3218
 *  net.minecraft.class_3222
 *  net.minecraft.class_3730
 *  org.jetbrains.annotations.Nullable
 */
package fr.skindeep.power;

import fr.skindeep.network.PowerState;
import fr.skindeep.power.PowerHitbox;
import fr.skindeep.power.WaterWalk;
import java.util.Collections;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.class_1297;
import net.minecraft.class_1299;
import net.minecraft.class_1657;
import net.minecraft.class_1690;
import net.minecraft.class_1922;
import net.minecraft.class_1937;
import net.minecraft.class_3218;
import net.minecraft.class_3222;
import net.minecraft.class_3730;
import org.jetbrains.annotations.Nullable;

public final class SwarmBoat {
    public static final double BOAT_BELOW_FEET = 0.366;
    private static final Map<UUID, class_1690> BOATS = new HashMap<UUID, class_1690>();
    private static final Set<class_1297> OWNED = Collections.newSetFromMap(new IdentityHashMap());

    private SwarmBoat() {
    }

    public static boolean isSwarmBoat(class_1297 entity) {
        PowerState powerState;
        if (!(entity instanceof class_1690)) {
            return false;
        }
        class_1690 boat = (class_1690)entity;
        if (!entity.method_73183().method_8608()) {
            return OWNED.contains(entity);
        }
        if (!boat.method_5701()) {
            return false;
        }
        class_1297 rider = boat.method_31483();
        if (rider == null) {
            return true;
        }
        if (rider instanceof class_1657) {
            class_1657 player = (class_1657)rider;
            powerState = PowerHitbox.stateOf(player);
        } else {
            powerState = null;
        }
        PowerState state = powerState;
        return state != null && state.swarm();
    }

    public static boolean rides(class_1657 player) {
        class_1297 vehicle = player.method_5854();
        return vehicle != null && SwarmBoat.isSwarmBoat(vehicle);
    }

    public static void onPlayerTickEnd(class_3222 player) {
        class_1690 boat = BOATS.get(player.method_5667());
        if (boat != null && (boat.method_31481() || player.method_5854() != boat)) {
            SwarmBoat.remove((class_1657)player);
            boat = null;
        }
        PowerState state = PowerHitbox.stateOf((class_1657)player);
        if (boat != null) {
            if (!WaterWalk.walksOnWater((class_1657)player)) {
                player.method_5848();
                SwarmBoat.remove((class_1657)player);
            } else if (state == null || !state.boat()) {
                double surface = WaterWalk.surfaceNear((class_1922)player.method_51469(), player.method_23317(), player.method_23318(), player.method_23321(), 2.0);
                if (Double.isNaN(surface)) {
                    surface = boat.method_23318() + 0.366;
                }
                player.method_5848();
                player.method_5814(player.method_23317(), surface, player.method_23321());
                WaterWalk.seat((class_1657)player);
                SwarmBoat.remove((class_1657)player);
            }
            return;
        }
        if (state != null && state.boat() && WaterWalk.isSeated((class_1657)player) && player.method_24828() && !player.method_5765()) {
            SwarmBoat.board(player);
        }
    }

    private static void board(class_3222 player) {
        class_3218 level = player.method_51469();
        class_1690 boat = SwarmBoat.newBoat((class_1937)level, player.method_23317(), player.method_23318() - 0.366, player.method_23321());
        if (boat == null) {
            return;
        }
        boat.method_36456(player.field_6283);
        boat.field_5982 = player.field_6283;
        boat.method_5803(true);
        if (level.method_20812((class_1297)boat, boat.method_5829()).iterator().hasNext()) {
            return;
        }
        if (!level.method_8649((class_1297)boat)) {
            return;
        }
        BOATS.put(player.method_5667(), boat);
        OWNED.add((class_1297)boat);
        WaterWalk.unseat((class_1657)player);
        boolean seated = player.method_5873((class_1297)boat, true, true);
        if (!seated) {
            SwarmBoat.remove((class_1657)player);
        }
    }

    @Nullable
    private static class_1690 newBoat(class_1937 level, double x, double y, double z) {
        class_1690 boat = (class_1690)class_1299.field_54410.method_5883(level, class_3730.field_16461);
        if (boat == null) {
            return null;
        }
        boat.method_5814(x, y, z);
        boat.field_6014 = x;
        boat.field_6036 = y;
        boat.field_5969 = z;
        boat.method_5684(true);
        return boat;
    }

    private static void remove(class_1657 player) {
        class_1690 boat = BOATS.remove(player.method_5667());
        if (boat == null) {
            return;
        }
        OWNED.remove(boat);
        boat.method_31472();
    }

    public static boolean mayMount(class_1297 rider, class_1297 vehicle) {
        class_1657 player;
        if (rider.method_73183().method_8608() || !OWNED.contains(vehicle)) {
            return true;
        }
        return rider instanceof class_1657 && BOATS.get((player = (class_1657)rider).method_5667()) == vehicle;
    }

    public static void onLogout(class_1657 player) {
        if (!BOATS.containsKey(player.method_5667())) {
            return;
        }
        player.method_5848();
        SwarmBoat.remove(player);
    }
}

