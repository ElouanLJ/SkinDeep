/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1922
 *  net.minecraft.class_1937
 *  net.minecraft.class_2246
 *  net.minecraft.class_2248
 *  net.minecraft.class_2338
 *  net.minecraft.class_2350
 *  net.minecraft.class_2382
 *  net.minecraft.class_2404
 *  net.minecraft.class_243
 *  net.minecraft.class_2680
 *  net.minecraft.class_3218
 *  net.minecraft.class_3222
 *  net.minecraft.class_3417
 *  net.minecraft.class_3419
 *  net.minecraft.class_3610
 *  net.minecraft.class_3611
 *  net.minecraft.class_3612
 *  org.jetbrains.annotations.Nullable
 */
package fr.skindeep.power;

import fr.skindeep.power.BuildGuard;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.PriorityQueue;
import net.minecraft.class_1922;
import net.minecraft.class_1937;
import net.minecraft.class_2246;
import net.minecraft.class_2248;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_2382;
import net.minecraft.class_2404;
import net.minecraft.class_243;
import net.minecraft.class_2680;
import net.minecraft.class_3218;
import net.minecraft.class_3222;
import net.minecraft.class_3417;
import net.minecraft.class_3419;
import net.minecraft.class_3610;
import net.minecraft.class_3611;
import net.minecraft.class_3612;
import org.jetbrains.annotations.Nullable;

public final class WaterLift {
    public static final int MAX_CELLS = 16;
    public static final int DEFAULT_CELLS = 4;
    private static final int SELECT_RADIUS = 8;
    private static final int POUR_RADIUS = 6;
    private static final int POUR_DROP = 32;

    private WaterLift() {
    }

    public static boolean isSource(class_1922 level, class_2338 pos) {
        class_2680 state = level.method_8320(pos);
        class_3610 fluid = state.method_26227();
        return state.method_26204() instanceof class_2404 && fluid.method_15771() && fluid.method_15772().method_15780((class_3611)class_3612.field_15910);
    }

    public static List<class_2338> select(class_1922 level, class_2338 start, int amount) {
        ArrayList<class_2338> taken = new ArrayList<class_2338>();
        if (!WaterLift.isSource(level, start)) {
            return taken;
        }
        Comparator<class_2338> order = Comparator.comparingInt(p -> -p.method_10264()).thenComparingDouble(p -> p.method_10262((class_2382)start));
        PriorityQueue<class_2338> frontier = new PriorityQueue<class_2338>(order);
        HashSet<class_2338> seen = new HashSet<class_2338>();
        frontier.add(start);
        seen.add(start);
        while (!frontier.isEmpty() && taken.size() < amount) {
            class_2338 pos = frontier.poll();
            taken.add(pos);
            for (class_2350 direction : class_2350.values()) {
                class_2338 next = pos.method_10093(direction);
                if (next.method_10262((class_2382)start) > 64.0 || !seen.add(next) || !WaterLift.isSource(level, next)) continue;
                frontier.add(next);
            }
        }
        return taken;
    }

    public static List<class_2338> pourCells(class_1937 level, class_2338 start, int amount) {
        ArrayList<class_2338> cells = new ArrayList<class_2338>();
        if (!WaterLift.fillable(level, start)) {
            return cells;
        }
        class_2338 bottom = start;
        for (int i = 0; i < 32 && WaterLift.fillable(level, bottom.method_10074()); ++i) {
            bottom = bottom.method_10074();
        }
        class_2338 from = bottom;
        Comparator<class_2338> order = Comparator.comparingInt(class_2382::method_10264).thenComparingDouble(p -> (double)(p.method_10263() - from.method_10263()) * (double)(p.method_10263() - from.method_10263()) + (double)(p.method_10260() - from.method_10260()) * (double)(p.method_10260() - from.method_10260()));
        PriorityQueue<class_2338> frontier = new PriorityQueue<class_2338>(order);
        HashSet<class_2338> seen = new HashSet<class_2338>();
        frontier.add(from);
        seen.add(from);
        while (!frontier.isEmpty() && cells.size() < amount) {
            class_2338 pos = frontier.poll();
            cells.add(pos);
            for (class_2350 direction : class_2350.values()) {
                int dz;
                class_2338 next = pos.method_10093(direction);
                int dx = next.method_10263() - from.method_10263();
                if (dx * dx + (dz = next.method_10260() - from.method_10260()) * dz > 36 || next.method_10264() < from.method_10264() - 6 || !seen.add(next) || !WaterLift.fillable(level, next)) continue;
                frontier.add(next);
            }
        }
        return cells;
    }

    public static boolean fillable(class_1937 level, class_2338 pos) {
        if (!level.method_24794(pos)) {
            return false;
        }
        class_2680 state = level.method_8320(pos);
        if (state.method_26215()) {
            return true;
        }
        class_3610 fluid = state.method_26227();
        if (state.method_26204() instanceof class_2404) {
            return !fluid.method_15771() && fluid.method_15772().method_15780((class_3611)class_3612.field_15910);
        }
        return fluid.method_15769() && state.method_26188((class_3611)class_3612.field_15910);
    }

    static List<class_2338> lift(class_3222 player, List<class_2338> cells, double reach) {
        class_3218 level = player.method_51469();
        ArrayList<class_2338> taken = new ArrayList<class_2338>();
        for (class_2338 pos : cells) {
            if (taken.size() >= 16) break;
            if (!level.method_8477(pos) || !WaterLift.isSource((class_1922)level, pos) || player.method_33571().method_1025(class_243.method_24953((class_2382)pos)) > reach * reach || !BuildGuard.mayTake(player, pos, level.method_8320(pos))) continue;
            taken.add(pos.method_10062());
        }
        for (class_2338 pos : taken) {
            level.method_8652(pos, class_2246.field_10124.method_9564(), 3);
        }
        if (!taken.isEmpty()) {
            level.method_8396(null, (class_2338)taken.get(0), class_3417.field_15126, class_3419.field_15245, 1.0f, 0.8f);
        }
        return taken;
    }

    static int pour(class_3218 level, class_2338 start, int amount, @Nullable class_3222 player) {
        List<class_2338> cells = WaterLift.pourCells((class_1937)level, start, amount);
        class_2680 water = class_3612.field_15910.method_15729(false).method_15759();
        int poured = 0;
        for (class_2338 pos : cells) {
            class_2680 here = level.method_8320(pos);
            if (player != null && !BuildGuard.mayPut(player, pos)) continue;
            level.method_8652(pos, water, 3);
            if (player != null && !BuildGuard.keepPlaced(player, pos, water)) {
                level.method_8652(pos, here, 3);
                continue;
            }
            if (!here.method_26215() && !(here.method_26204() instanceof class_2404)) {
                class_2248.method_9497((class_2680)here, (class_1937)level, (class_2338)pos);
            }
            if (poured++ != 0) continue;
            level.method_8396(null, pos, class_3417.field_14834, class_3419.field_15245, 1.0f, 0.8f);
        }
        return poured;
    }
}

