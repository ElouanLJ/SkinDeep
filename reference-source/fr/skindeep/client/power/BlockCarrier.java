/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1297
 *  net.minecraft.class_1657
 *  net.minecraft.class_1922
 *  net.minecraft.class_2338
 *  net.minecraft.class_2374
 *  net.minecraft.class_239
 *  net.minecraft.class_239$class_240
 *  net.minecraft.class_243
 *  net.minecraft.class_2561
 *  net.minecraft.class_2680
 *  net.minecraft.class_3959
 *  net.minecraft.class_3959$class_242
 *  net.minecraft.class_3959$class_3960
 *  net.minecraft.class_3965
 *  net.minecraft.class_638
 *  net.minecraft.class_746
 *  org.jetbrains.annotations.Nullable
 */
package fr.skindeep.client.power;

import fr.skindeep.ability.Abilities;
import fr.skindeep.ability.Ability;
import fr.skindeep.ability.AbilitySet;
import fr.skindeep.client.Hud;
import fr.skindeep.client.KeyBindings;
import fr.skindeep.client.ability.ClientAbilities;
import fr.skindeep.client.disguise.BlockSkin;
import fr.skindeep.client.disguise.FluidSkin;
import fr.skindeep.client.form.CarriedBlocks;
import fr.skindeep.client.swarm.BlockSwarm;
import fr.skindeep.network.CarriedBlock;
import fr.skindeep.network.SkinDeepNetwork;
import fr.skindeep.power.BlockLift;
import fr.skindeep.power.WaterLift;
import java.util.List;
import net.minecraft.class_1297;
import net.minecraft.class_1657;
import net.minecraft.class_1922;
import net.minecraft.class_2338;
import net.minecraft.class_2374;
import net.minecraft.class_239;
import net.minecraft.class_243;
import net.minecraft.class_2561;
import net.minecraft.class_2680;
import net.minecraft.class_3959;
import net.minecraft.class_3965;
import net.minecraft.class_638;
import net.minecraft.class_746;
import org.jetbrains.annotations.Nullable;

public final class BlockCarrier {
    private static final int USE_REPEAT_GUARD = 8;
    private static final int POUR_TICKS = 6;
    private Stage stage = Stage.IDLE;
    @Nullable
    private CarriedBlock carry;
    private int serial;
    private int waitTicks;
    private int carryTicks;
    @Nullable
    private Preview preview;
    @Nullable
    private class_2680 previewState;
    private int waterAmount = 4;

    @Nullable
    CarriedBlock active() {
        return this.carry;
    }

    boolean busy() {
        return this.stage != Stage.IDLE;
    }

    void press(class_746 player, boolean ready) {
        switch (this.stage.ordinal()) {
            case 0: {
                if (!ready) {
                    Hud.actionBar((class_1657)player, (class_2561)class_2561.method_43471((String)"skindeep.msg.carry_needs_swarm"));
                    break;
                }
                if (!SkinDeepNetwork.serverHasMod()) {
                    Hud.actionBar((class_1657)player, (class_2561)class_2561.method_43471((String)"skindeep.msg.carry_no_server"));
                    break;
                }
                this.stage = Stage.AIMING;
                Hud.actionBar((class_1657)player, (class_2561)class_2561.method_43469((String)"skindeep.msg.carry_aim", (Object[])new Object[]{KeyBindings.CARRY.method_16007()}));
                break;
            }
            case 1: {
                this.stage = Stage.IDLE;
                break;
            }
            case 3: {
                this.setDown(player);
                break;
            }
        }
    }

    boolean use(class_746 player) {
        return switch (this.stage.ordinal()) {
            default -> throw new MatchException(null, null);
            case 0 -> false;
            case 1 -> {
                this.lift(player);
                yield true;
            }
            case 3 -> {
                if (this.carryTicks >= 8) {
                    this.setDown(player);
                }
                yield true;
            }
            case 2, 4 -> true;
        };
    }

    boolean cancel(class_746 player) {
        switch (this.stage.ordinal()) {
            case 0: {
                return false;
            }
            case 1: {
                this.stage = Stage.IDLE;
                break;
            }
            case 3: {
                this.putBack(player);
                break;
            }
        }
        return true;
    }

    boolean wheel(class_746 player, int notches) {
        if (this.stage != Stage.AIMING || notches == 0 || BlockCarrier.aimedWater(player) == null) {
            return false;
        }
        this.waterAmount = Math.max(1, Math.min(16, this.waterAmount + notches));
        Hud.actionBar((class_1657)player, (class_2561)class_2561.method_43469((String)"skindeep.msg.carry_water_amount", (Object[])new Object[]{this.waterAmount, 16}));
        return true;
    }

    @Nullable
    Preview preview(class_746 player) {
        if (this.stage != Stage.AIMING) {
            return null;
        }
        class_638 level = (class_638)player.method_73183();
        class_2338 water = BlockCarrier.aimedWater(player);
        if (water != null) {
            List<class_2338> cells = WaterLift.select((class_1922)level, water, this.waterAmount);
            if (this.preview == null || !this.preview.cells().equals(cells)) {
                this.preview = new Preview(water, FluidSkin.ofWater(level, water, cells, 2400), player.method_7294() && level.method_8505((class_1297)player, water) && Abilities.allows((class_1657)player, Ability.CARRY_WATER), cells);
                this.previewState = null;
            }
            return this.preview;
        }
        class_3965 hit = BlockCarrier.aimed(player);
        if (hit == null) {
            return null;
        }
        class_2338 pos = hit.method_17777();
        class_2680 state = level.method_8320(pos);
        if (this.preview == null || !this.preview.pos().equals((Object)pos) || !this.preview.cells().isEmpty() || state != this.previewState) {
            this.preview = new Preview(pos, BlockSkin.whole(state, pos, level), BlockCarrier.allowed(player, pos, state), List.of());
            this.previewState = state;
        }
        return this.preview;
    }

    void dropIfLost(class_746 player, AbilitySet abilities) {
        if (this.stage == Stage.AIMING && !abilities.usable(Ability.CARRY_BLOCK) && !abilities.usable(Ability.CARRY_WATER)) {
            this.stage = Stage.IDLE;
        } else if (!(this.carry == null || this.stage != Stage.LIFTING && this.stage != Stage.CARRYING || abilities.usable(Abilities.carryAbility(this.carry)))) {
            this.putBack(player);
        }
    }

    void tick(class_746 player, boolean ready, boolean keep) {
        if (this.stage == Stage.AIMING && !ready) {
            this.stage = Stage.IDLE;
        }
        if (this.carry == null) {
            return;
        }
        if (!player.method_5805()) {
            this.reset();
            return;
        }
        if (!keep && this.stage == Stage.CARRYING) {
            this.putBack(player);
        }
        switch (this.stage.ordinal()) {
            case 2: {
                if (!player.method_73183().method_8320(this.carry.origin()).equals((Object)this.carry.state())) {
                    this.stage = Stage.CARRYING;
                    this.carryTicks = 0;
                    Hud.actionBar((class_1657)player, (class_2561)(this.carry.isWater() ? class_2561.method_43469((String)"skindeep.msg.carry_water_on", (Object[])new Object[]{this.carry.amount(), KeyBindings.CARRY.method_16007()}) : class_2561.method_43469((String)"skindeep.msg.carry_on", (Object[])new Object[]{this.carry.state().method_26204().method_9518(), KeyBindings.CARRY.method_16007()})));
                    break;
                }
                if (++this.waitTicks <= 40) break;
                Hud.actionBar((class_1657)player, (class_2561)class_2561.method_43471((String)"skindeep.msg.carry_refused"));
                this.reset();
                break;
            }
            case 3: {
                ++this.carryTicks;
                break;
            }
            case 4: {
                if (!this.carry.landed()) {
                    if (!CarriedBlocks.settled(player.method_5628(), this.carry.serial())) break;
                    this.carry = this.carry.asLanded();
                    this.waitTicks = 0;
                    break;
                }
                if (!(this.carry.isWater() ? ++this.waitTicks > 6 : !player.method_73183().method_8320(this.carry.target()).method_26215() || ++this.waitTicks > 40)) break;
                this.reset();
                break;
            }
        }
    }

    void reset() {
        this.stage = Stage.IDLE;
        this.carry = null;
        this.preview = null;
        this.previewState = null;
    }

    private void lift(class_746 player) {
        class_2680 state;
        class_2338 water = BlockCarrier.aimedWater(player);
        if (water != null) {
            this.liftWater(player, water);
            return;
        }
        class_3965 hit = BlockCarrier.aimed(player);
        if (hit == null) {
            Hud.actionBar((class_1657)player, (class_2561)class_2561.method_43471((String)"skindeep.msg.carry_no_block"));
            return;
        }
        if (!ClientAbilities.check(player, Ability.CARRY_BLOCK)) {
            return;
        }
        class_2338 pos = hit.method_17777();
        if (!BlockCarrier.allowed(player, pos, state = player.method_73183().method_8320(pos))) {
            Hud.actionBar((class_1657)player, (class_2561)class_2561.method_43471((String)"skindeep.msg.carry_unusable"));
            return;
        }
        this.start(new CarriedBlock(pos.method_10062(), state, ++this.serial, BlockLift.carryDistance((class_1657)player, pos)));
    }

    private void liftWater(class_746 player, class_2338 water) {
        if (!ClientAbilities.check(player, Ability.CARRY_WATER)) {
            return;
        }
        List<class_2338> cells = WaterLift.select((class_1922)player.method_73183(), water, this.waterAmount);
        if (cells.isEmpty() || !player.method_7294() || !player.method_73183().method_8505((class_1297)player, water)) {
            Hud.actionBar((class_1657)player, (class_2561)class_2561.method_43471((String)"skindeep.msg.carry_unusable"));
            return;
        }
        this.start(CarriedBlock.water(player.method_73183().method_8320(water), ++this.serial, BlockLift.carryDistance((class_1657)player, water), cells));
    }

    private void start(CarriedBlock taken) {
        this.carry = taken;
        this.stage = Stage.LIFTING;
        this.waitTicks = 0;
        this.preview = null;
    }

    private void setDown(class_746 player) {
        if (this.carry.isWater()) {
            class_243 point = BlockLift.homePoint((class_1657)player, this.carry.distance(), BlockSwarm.dropRadius(this.carry.amount()) + 0.3f, 1.0f);
            class_2338 cell = class_2338.method_49638((class_2374)point);
            if (WaterLift.pourCells(player.method_73183(), cell, this.carry.amount()).isEmpty()) {
                Hud.actionBar((class_1657)player, (class_2561)class_2561.method_43471((String)"skindeep.msg.carry_no_room"));
                return;
            }
            this.settle(cell);
            return;
        }
        class_2338 cell = BlockLift.homeCell((class_1657)player, this.carry.distance(), 1.0f);
        if (!BlockLift.canSet(player.method_73183(), cell, this.carry.state())) {
            Hud.actionBar((class_1657)player, (class_2561)class_2561.method_43471((String)"skindeep.msg.carry_no_room"));
            return;
        }
        this.settle(cell);
    }

    private void settle(class_2338 cell) {
        this.carry = this.carry.settlingAt(cell);
        this.stage = Stage.SETTING;
        this.waitTicks = 0;
    }

    private void putBack(class_746 player) {
        this.settle(this.carry.origin());
        Hud.actionBar((class_1657)player, (class_2561)class_2561.method_43471((String)"skindeep.msg.carry_back"));
    }

    /*
     * Enabled force condition propagation
     * Lifted jumps to return sites
     */
    @Nullable
    private static class_3965 aimed(class_746 player) {
        class_239 hit = player.method_5745(32.0, 1.0f, false);
        if (!(hit instanceof class_3965)) return null;
        class_3965 block = (class_3965)hit;
        if (hit.method_17783() != class_239.class_240.field_1332) return null;
        class_3965 class_39652 = block;
        return class_39652;
    }

    @Nullable
    private static class_2338 aimedWater(class_746 player) {
        class_243 eye = player.method_33571();
        class_243 end = eye.method_1019(player.method_5828(1.0f).method_1021(32.0));
        class_3965 hit = player.method_73183().method_17742(new class_3959(eye, end, class_3959.class_3960.field_17559, class_3959.class_242.field_1345, (class_1297)player));
        if (hit.method_17783() != class_239.class_240.field_1332) {
            return null;
        }
        class_2338 pos = hit.method_17777();
        return WaterLift.isSource((class_1922)player.method_73183(), pos) ? pos : null;
    }

    private static boolean allowed(class_746 player, class_2338 pos, class_2680 state) {
        return player.method_7294() && player.method_73183().method_8505((class_1297)player, pos) && BlockLift.liftable((class_1922)player.method_73183(), pos, state) && Abilities.allows((class_1657)player, Ability.CARRY_BLOCK);
    }

    private static enum Stage {
        IDLE,
        AIMING,
        LIFTING,
        CARRYING,
        SETTING;

    }

    public record Preview(class_2338 pos, BlockSkin skin, boolean allowed, List<class_2338> cells) {
    }
}

