/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1297
 *  net.minecraft.class_1657
 *  net.minecraft.class_1799
 *  net.minecraft.class_1922
 *  net.minecraft.class_1935
 *  net.minecraft.class_1936
 *  net.minecraft.class_1937
 *  net.minecraft.class_2246
 *  net.minecraft.class_2248
 *  net.minecraft.class_2338
 *  net.minecraft.class_2374
 *  net.minecraft.class_2382
 *  net.minecraft.class_239$class_240
 *  net.minecraft.class_2404
 *  net.minecraft.class_243
 *  net.minecraft.class_2464
 *  net.minecraft.class_2498
 *  net.minecraft.class_2680
 *  net.minecraft.class_2741
 *  net.minecraft.class_2769
 *  net.minecraft.class_3218
 *  net.minecraft.class_3222
 *  net.minecraft.class_3419
 *  net.minecraft.class_3726
 *  net.minecraft.class_3959
 *  net.minecraft.class_3959$class_242
 *  net.minecraft.class_3959$class_3960
 *  net.minecraft.class_3965
 *  net.minecraft.class_4538
 *  org.jetbrains.annotations.Nullable
 */
package fr.skindeep.power;

import fr.skindeep.network.CarriedBlock;
import fr.skindeep.network.PowerState;
import fr.skindeep.power.BuildGuard;
import fr.skindeep.power.WaterLift;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.class_1297;
import net.minecraft.class_1657;
import net.minecraft.class_1799;
import net.minecraft.class_1922;
import net.minecraft.class_1935;
import net.minecraft.class_1936;
import net.minecraft.class_1937;
import net.minecraft.class_2246;
import net.minecraft.class_2248;
import net.minecraft.class_2338;
import net.minecraft.class_2374;
import net.minecraft.class_2382;
import net.minecraft.class_239;
import net.minecraft.class_2404;
import net.minecraft.class_243;
import net.minecraft.class_2464;
import net.minecraft.class_2498;
import net.minecraft.class_2680;
import net.minecraft.class_2741;
import net.minecraft.class_2769;
import net.minecraft.class_3218;
import net.minecraft.class_3222;
import net.minecraft.class_3419;
import net.minecraft.class_3726;
import net.minecraft.class_3959;
import net.minecraft.class_3965;
import net.minecraft.class_4538;
import org.jetbrains.annotations.Nullable;

public final class BlockLift {
    public static final double REACH = 32.0;
    public static final float MIN_DISTANCE = 2.5f;
    private static final double SERVER_MARGIN = 3.0;
    private static final Map<UUID, Lifted> LIFTED = new ConcurrentHashMap<UUID, Lifted>();

    private BlockLift() {
    }

    public static boolean liftable(class_1922 level, class_2338 pos, class_2680 state) {
        return !state.method_26215() && !state.method_31709() && state.method_26217() == class_2464.field_11458 && state.method_26214(level, pos) >= 0.0f && state.method_26227().method_15769() && !(state.method_26204() instanceof class_2404) && !state.method_28498((class_2769)class_2741.field_12533) && !state.method_28498((class_2769)class_2741.field_12483);
    }

    public static class_2338 homeCell(class_1657 player, float distance, float partialTick) {
        class_243 eye = player.method_5836(partialTick);
        class_243 end = eye.method_1019(player.method_5828(partialTick).method_1021((double)distance));
        class_3965 hit = player.method_73183().method_17742(new class_3959(eye, end, class_3959.class_3960.field_17559, class_3959.class_242.field_1348, (class_1297)player));
        if (hit.method_17783() == class_239.class_240.field_1332) {
            return hit.method_17777().method_10093(hit.method_17780());
        }
        return class_2338.method_49638((class_2374)end);
    }

    public static class_243 homePoint(class_1657 player, float distance, float margin, float partialTick) {
        class_243 eye = player.method_5836(partialTick);
        class_243 look = player.method_5828(partialTick);
        class_243 end = eye.method_1019(look.method_1021((double)distance));
        class_3965 hit = player.method_73183().method_17742(new class_3959(eye, end, class_3959.class_3960.field_17559, class_3959.class_242.field_1348, (class_1297)player));
        if (hit.method_17783() != class_239.class_240.field_1332) {
            return end;
        }
        double reach = Math.max(1.0, hit.method_17784().method_1022(eye) - (double)margin);
        return eye.method_1019(look.method_1021(reach));
    }

    public static float carryDistance(class_1657 player, class_2338 pos) {
        return (float)Math.max(2.5, Math.min(32.0, player.method_33571().method_1022(class_243.method_24953((class_2382)pos))));
    }

    public static boolean canSet(class_1937 level, class_2338 pos, class_2680 state) {
        if (!level.method_24794(pos) || !level.method_8320(pos).method_45474()) {
            return false;
        }
        return state.method_26184((class_4538)level, pos) && level.method_8628(state, pos, class_3726.method_16194());
    }

    public static class_2680 setState(class_1937 level, class_2338 pos, class_2680 state) {
        return class_2248.method_9510((class_2680)state, (class_1936)level, (class_2338)pos);
    }

    public static void onState(class_3222 player, PowerState state) {
        boolean set;
        CarriedBlock carry = state.carry();
        Lifted lifted = LIFTED.get(player.method_5667());
        if (lifted != null && (carry == null || carry.serial() != lifted.serial)) {
            if (!lifted.placed) {
                BlockLift.putBack(player, lifted);
            }
            LIFTED.remove(player.method_5667());
            lifted = null;
        }
        if (carry == null) {
            return;
        }
        if (lifted == null) {
            lifted = BlockLift.lift(player, carry, state.swarm());
            LIFTED.put(player.method_5667(), lifted);
        }
        if (lifted.state == null || lifted.placed || !carry.landed()) {
            return;
        }
        lifted.placed = true;
        class_2338 target = carry.target();
        if (lifted.water > 0) {
            int poured;
            boolean there = target != null && player.method_51469() == lifted.level && BlockLift.closeEnough(player, target);
            int n = poured = there ? WaterLift.pour(lifted.level, target, lifted.water, player) : 0;
            if (poured < lifted.water) {
                WaterLift.pour(lifted.level, lifted.origin, lifted.water - poured, null);
            }
            return;
        }
        boolean bl = set = target != null && player.method_51469() == lifted.level && BlockLift.closeEnough(player, target) && BlockLift.canSet((class_1937)lifted.level, target, lifted.state) && BuildGuard.mayPut(player, target) && BlockLift.putChecked(player, lifted.level, target, lifted.state);
        if (!set) {
            BlockLift.putBack(player, lifted);
        }
    }

    public static void onLogout(class_3222 player) {
        Lifted lifted = LIFTED.remove(player.method_5667());
        if (lifted != null && !lifted.placed) {
            BlockLift.putBack(player, lifted);
        }
    }

    private static Lifted lift(class_3222 player, CarriedBlock carry, boolean swarm) {
        boolean allowed;
        class_3218 level = player.method_51469();
        class_2338 pos = carry.origin();
        if (carry.isWater()) {
            List taken = swarm ? WaterLift.lift(player, carry.cells(), 35.0) : List.of();
            return new Lifted(carry.serial(), taken.isEmpty() ? null : carry.state(), pos, level, taken.size());
        }
        class_2680 here = level.method_8320(pos);
        boolean bl = allowed = swarm && here.equals((Object)carry.state()) && level.method_8477(pos) && BlockLift.closeEnough(player, pos) && BlockLift.liftable((class_1922)level, pos, here) && BuildGuard.mayTake(player, pos, here);
        if (!allowed) {
            return new Lifted(carry.serial(), null, pos, level, 0);
        }
        class_2498 sound = here.method_26231();
        level.method_8396(null, pos, sound.method_10596(), class_3419.field_15245, sound.method_10597() * 0.6f, sound.method_10599() * 1.2f);
        level.method_8652(pos, class_2246.field_10124.method_9564(), 3);
        return new Lifted(carry.serial(), here, pos, level, 0);
    }

    private static void putBack(class_3222 player, Lifted lifted) {
        if (lifted.state == null) {
            return;
        }
        lifted.placed = true;
        if (lifted.water > 0) {
            WaterLift.pour(lifted.level, lifted.origin, lifted.water, null);
            return;
        }
        if (BlockLift.canSet((class_1937)lifted.level, lifted.origin, lifted.state)) {
            BlockLift.put(lifted.level, lifted.origin, lifted.state);
        } else {
            class_2248.method_9577((class_1937)lifted.level, (class_2338)lifted.origin, (class_1799)new class_1799((class_1935)lifted.state.method_26204()));
        }
    }

    private static boolean putChecked(class_3222 player, class_3218 level, class_2338 pos, class_2680 state) {
        class_2680 replaced = level.method_8320(pos);
        BlockLift.put(level, pos, state);
        if (BuildGuard.keepPlaced(player, pos, level.method_8320(pos))) {
            return true;
        }
        level.method_8652(pos, replaced, 3);
        return false;
    }

    private static void put(class_3218 level, class_2338 pos, class_2680 state) {
        class_2680 placed = BlockLift.setState((class_1937)level, pos, state);
        level.method_8652(pos, placed, 3);
        class_2498 sound = placed.method_26231();
        level.method_8396(null, pos, sound.method_10598(), class_3419.field_15245, (sound.method_10597() + 1.0f) / 2.0f, sound.method_10599() * 0.8f);
    }

    private static boolean closeEnough(class_3222 player, class_2338 pos) {
        double reach = 35.0;
        return player.method_33571().method_1025(class_243.method_24953((class_2382)pos)) <= reach * reach;
    }

    private static final class Lifted {
        final int serial;
        @Nullable
        final class_2680 state;
        final class_2338 origin;
        final class_3218 level;
        final int water;
        boolean placed;

        Lifted(int serial, @Nullable class_2680 state, class_2338 origin, class_3218 level, int water) {
            this.serial = serial;
            this.state = state;
            this.origin = origin;
            this.level = level;
            this.water = water;
        }
    }
}

