/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1922
 *  net.minecraft.class_2246
 *  net.minecraft.class_2248
 *  net.minecraft.class_2323
 *  net.minecraft.class_2338
 *  net.minecraft.class_2350
 *  net.minecraft.class_2350$class_2353
 *  net.minecraft.class_2382
 *  net.minecraft.class_2402
 *  net.minecraft.class_259
 *  net.minecraft.class_265
 *  net.minecraft.class_2680
 *  net.minecraft.class_2769
 *  net.minecraft.class_3481
 *  net.minecraft.class_3609
 *  net.minecraft.class_3610
 *  net.minecraft.class_3611
 *  net.minecraft.class_3612
 */
package fr.skindeep.power;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.class_1922;
import net.minecraft.class_2246;
import net.minecraft.class_2248;
import net.minecraft.class_2323;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_2382;
import net.minecraft.class_2402;
import net.minecraft.class_259;
import net.minecraft.class_265;
import net.minecraft.class_2680;
import net.minecraft.class_2769;
import net.minecraft.class_3481;
import net.minecraft.class_3609;
import net.minecraft.class_3610;
import net.minecraft.class_3611;
import net.minecraft.class_3612;

public final class FluidSpread {
    private static final int MAX_STEPS = 40;
    private static final int MAX_CELLS = 1500;
    private static final int MAX_DROP = 32;
    private final class_1922 level;
    private final Rules rules;
    private final class_3609 fluid;
    private final class_2338 source;
    private final Map<class_2338, class_3610> changed = new HashMap<class_2338, class_3610>();
    private final Map<class_2338, Integer> firstStep = new LinkedHashMap<class_2338, Integer>();
    private Set<class_2338> scheduled = new LinkedHashSet<class_2338>();
    private int step;

    private FluidSpread(class_1922 level, class_2338 source, Rules rules) {
        this.level = level;
        this.rules = rules;
        this.fluid = rules.fluid();
        this.source = source.method_10062();
    }

    public static List<Cell> predict(class_1922 level, class_2338 source, Rules rules) {
        FluidSpread spread = new FluidSpread(level, source, rules);
        spread.run();
        return spread.cells();
    }

    private void run() {
        this.set(this.source, this.fluid.method_15729(false));
        while (this.step < 40 && !this.scheduled.isEmpty() && this.changed.size() < 1500) {
            ++this.step;
            Set<class_2338> due = this.scheduled;
            this.scheduled = new LinkedHashSet<class_2338>();
            for (class_2338 pos : due) {
                this.tick(pos);
            }
        }
    }

    private List<Cell> cells() {
        ArrayList<Cell> cells = new ArrayList<Cell>();
        for (Map.Entry<class_2338, Integer> entry : this.firstStep.entrySet()) {
            class_3610 state = this.fluidAt(entry.getKey());
            if (!state.method_15772().method_15780((class_3611)this.fluid)) continue;
            cells.add(new Cell(entry.getKey(), state, entry.getValue()));
        }
        cells.sort(Comparator.comparingInt(Cell::step).thenComparingDouble(cell -> cell.pos().method_10262((class_2382)this.source)));
        return cells;
    }

    private class_2680 state(class_2338 pos) {
        class_3610 fluidState = this.changed.get(pos);
        if (fluidState == null) {
            return this.level.method_8320(pos);
        }
        return fluidState.method_15769() ? class_2246.field_10124.method_9564() : fluidState.method_15759();
    }

    private class_3610 fluidAt(class_2338 pos) {
        return this.state(pos).method_26227();
    }

    private void set(class_2338 pos, class_3610 state) {
        class_2338 cell = pos.method_10062();
        this.changed.put(cell, state);
        if (!state.method_15769()) {
            this.firstStep.putIfAbsent(cell, this.step);
        }
        this.scheduled.add(cell);
        for (class_2350 direction : class_2350.values()) {
            class_2338 neighbour = cell.method_10093(direction);
            if (!this.fluidAt(neighbour).method_15772().method_15780((class_3611)this.fluid)) continue;
            this.scheduled.add(neighbour);
        }
    }

    private void tick(class_2338 pos) {
        class_3610 next;
        class_3610 current = this.fluidAt(pos);
        if (!current.method_15772().method_15780((class_3611)this.fluid)) {
            return;
        }
        if (!current.method_15771() && !(next = this.newLiquid(pos, this.state(pos))).equals((Object)current)) {
            this.set(pos, next);
            current = next;
        }
        this.spread(pos, current);
    }

    private void spread(class_2338 pos, class_3610 state) {
        if (state.method_15769()) {
            return;
        }
        class_2680 here = this.state(pos);
        class_2338 below = pos.method_10074();
        class_2680 belowState = this.state(below);
        class_3610 belowNew = this.newLiquid(below, belowState);
        if (below.method_10264() >= this.source.method_10264() - 32 && this.canSpreadTo(pos, here, class_2350.field_11033, below, belowState, belowNew.method_15772())) {
            this.spreadTo(below, belowState, belowNew);
            if (this.sourceNeighbourCount(pos) >= 3) {
                this.spreadToSides(pos, state, here);
            }
        } else if (state.method_15771() || !this.isHole(pos, here, below, belowState)) {
            this.spreadToSides(pos, state, here);
        }
    }

    private void spreadToSides(class_2338 pos, class_3610 state, class_2680 here) {
        int amount;
        int n = amount = (Boolean)state.method_11654((class_2769)class_3609.field_15902) != false ? 7 : state.method_15761() - this.rules.dropOff();
        if (amount <= 0) {
            return;
        }
        for (Map.Entry<class_2350, class_3610> entry : this.spreadDirections(pos, here).entrySet()) {
            class_2338 next = pos.method_10093(entry.getKey());
            class_2680 nextState = this.state(next);
            if (!this.canSpreadTo(pos, here, entry.getKey(), next, nextState, entry.getValue().method_15772())) continue;
            this.spreadTo(next, nextState, entry.getValue());
        }
    }

    private void spreadTo(class_2338 pos, class_2680 state, class_3610 fluidState) {
        if (state.method_26204() instanceof class_2402) {
            return;
        }
        this.set(pos, fluidState);
    }

    private Map<class_2350, class_3610> spreadDirections(class_2338 pos, class_2680 here) {
        int lowest = 1000;
        EnumMap<class_2350, class_3610> result = new EnumMap<class_2350, class_3610>(class_2350.class);
        for (class_2350 direction : class_2350.class_2353.field_11062) {
            int distance;
            class_3610 nextNew;
            class_2680 nextState;
            class_2338 next;
            if (!this.canPassThrough(pos, here, direction, next = pos.method_10093(direction), nextState = this.state(next), (nextNew = this.newLiquid(next, nextState)).method_15772())) continue;
            int n = distance = this.isHole(next, nextState, next.method_10074(), this.state(next.method_10074())) ? 0 : this.slopeDistance(next, 1, direction.method_10153(), nextState);
            if (distance < lowest) {
                result.clear();
            }
            if (distance > lowest) continue;
            result.put(direction, nextNew);
            lowest = distance;
        }
        return result;
    }

    private int slopeDistance(class_2338 pos, int distance, class_2350 from, class_2680 here) {
        int lowest = 1000;
        for (class_2350 direction : class_2350.class_2353.field_11062) {
            class_2680 nextState;
            class_2338 next;
            if (direction == from || !this.canPassThrough(pos, here, direction, next = pos.method_10093(direction), nextState = this.state(next), this.fluid.method_15750())) continue;
            if (this.isHole(next, nextState, next.method_10074(), this.state(next.method_10074()))) {
                return distance;
            }
            if (distance >= this.rules.slopeFindDistance()) continue;
            lowest = Math.min(lowest, this.slopeDistance(next, distance + 1, direction.method_10153(), nextState));
        }
        return lowest;
    }

    private class_3610 newLiquid(class_2338 pos, class_2680 here) {
        class_2338 above;
        class_2680 aboveState;
        class_3610 aboveFluid;
        int highest = 0;
        int sources = 0;
        for (class_2350 direction : class_2350.class_2353.field_11062) {
            class_2338 next = pos.method_10093(direction);
            class_2680 nextState = this.state(next);
            class_3610 nextFluid = nextState.method_26227();
            if (!nextFluid.method_15772().method_15780((class_3611)this.fluid) || !this.canPassThroughWall(direction, pos, here, next, nextState)) continue;
            if (nextFluid.method_15771()) {
                ++sources;
            }
            highest = Math.max(highest, nextFluid.method_15761());
        }
        if (this.rules.sourceConversion() && sources >= 2) {
            class_2680 belowState = this.state(pos.method_10074());
            class_3610 belowFluid = belowState.method_26227();
            if (belowState.method_51367() || this.isSourceOfThisFluid(belowFluid)) {
                return this.fluid.method_15729(false);
            }
        }
        if (!(aboveFluid = (aboveState = this.state(above = pos.method_10084())).method_26227()).method_15769() && aboveFluid.method_15772().method_15780((class_3611)this.fluid) && this.canPassThroughWall(class_2350.field_11036, pos, here, above, aboveState)) {
            return this.fluid.method_15728(8, true);
        }
        int amount = highest - this.rules.dropOff();
        return amount <= 0 ? class_3612.field_15906.method_15785() : this.fluid.method_15728(amount, false);
    }

    private boolean canSpreadTo(class_2338 from, class_2680 fromState, class_2350 direction, class_2338 to, class_2680 toState, class_3611 type) {
        return toState.method_26227().method_15764(this.level, to, type, direction) && this.canPassThroughWall(direction, from, fromState, to, toState) && this.canHoldFluid(to, toState, type);
    }

    private boolean canPassThrough(class_2338 from, class_2680 fromState, class_2350 direction, class_2338 to, class_2680 toState, class_3611 type) {
        return !this.isSourceOfThisFluid(toState.method_26227()) && this.canPassThroughWall(direction, from, fromState, to, toState) && this.canHoldFluid(to, toState, type);
    }

    private boolean isHole(class_2338 top, class_2680 topState, class_2338 bottom, class_2680 bottomState) {
        if (!this.canPassThroughWall(class_2350.field_11033, top, topState, bottom, bottomState)) {
            return false;
        }
        return bottomState.method_26227().method_15772().method_15780((class_3611)this.fluid) || this.canHoldFluid(bottom, bottomState, this.fluid.method_15750());
    }

    private int sourceNeighbourCount(class_2338 pos) {
        int count = 0;
        for (class_2350 direction : class_2350.class_2353.field_11062) {
            if (!this.isSourceOfThisFluid(this.fluidAt(pos.method_10093(direction)))) continue;
            ++count;
        }
        return count;
    }

    private boolean isSourceOfThisFluid(class_3610 state) {
        return state.method_15772().method_15780((class_3611)this.fluid) && state.method_15771();
    }

    private boolean canPassThroughWall(class_2350 direction, class_2338 from, class_2680 fromState, class_2338 to, class_2680 toState) {
        class_265 toShape;
        class_265 fromShape = fromState.method_26220(this.level, from);
        return !class_259.method_1080((class_265)fromShape, (class_265)(toShape = toState.method_26220(this.level, to)), (class_2350)direction);
    }

    private boolean canHoldFluid(class_2338 pos, class_2680 state, class_3611 type) {
        class_2248 class_22482 = state.method_26204();
        if (class_22482 instanceof class_2402) {
            class_2402 container = (class_2402)class_22482;
            return container.method_10310(null, this.level, pos, state, type);
        }
        if (state.method_26204() instanceof class_2323 || state.method_26164(class_3481.field_15500) || state.method_27852(class_2246.field_9983) || state.method_27852(class_2246.field_10424) || state.method_27852(class_2246.field_10422)) {
            return false;
        }
        if (state.method_27852(class_2246.field_10316) || state.method_27852(class_2246.field_10027) || state.method_27852(class_2246.field_10613) || state.method_27852(class_2246.field_10369)) {
            return false;
        }
        return !state.method_51366();
    }

    public record Rules(class_3609 fluid, int dropOff, int slopeFindDistance, boolean sourceConversion) {
        public static Rules water() {
            return new Rules(class_3612.field_15910, 1, 4, true);
        }
    }

    public record Cell(class_2338 pos, class_3610 state, int step) {
    }
}

