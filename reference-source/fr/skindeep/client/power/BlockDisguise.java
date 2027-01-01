/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_12206
 *  net.minecraft.class_1268
 *  net.minecraft.class_1297
 *  net.minecraft.class_1657
 *  net.minecraft.class_1747
 *  net.minecraft.class_1750
 *  net.minecraft.class_1792
 *  net.minecraft.class_1799
 *  net.minecraft.class_1802
 *  net.minecraft.class_1922
 *  net.minecraft.class_1937
 *  net.minecraft.class_2248
 *  net.minecraft.class_2338
 *  net.minecraft.class_2350
 *  net.minecraft.class_238
 *  net.minecraft.class_2382
 *  net.minecraft.class_243
 *  net.minecraft.class_2464
 *  net.minecraft.class_2561
 *  net.minecraft.class_2680
 *  net.minecraft.class_3610
 *  net.minecraft.class_3612
 *  net.minecraft.class_3965
 *  net.minecraft.class_746
 *  org.jetbrains.annotations.Nullable
 */
package fr.skindeep.client.power;

import fr.skindeep.network.Disguise;
import net.minecraft.class_12206;
import net.minecraft.class_1268;
import net.minecraft.class_1297;
import net.minecraft.class_1657;
import net.minecraft.class_1747;
import net.minecraft.class_1750;
import net.minecraft.class_1792;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_1922;
import net.minecraft.class_1937;
import net.minecraft.class_2248;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_238;
import net.minecraft.class_2382;
import net.minecraft.class_243;
import net.minecraft.class_2464;
import net.minecraft.class_2561;
import net.minecraft.class_2680;
import net.minecraft.class_3610;
import net.minecraft.class_3612;
import net.minecraft.class_3965;
import net.minecraft.class_746;
import org.jetbrains.annotations.Nullable;

final class BlockDisguise {
    @Nullable
    private Disguise active;

    BlockDisguise() {
    }

    @Nullable
    Disguise active() {
        return this.active;
    }

    class_2561 tryStart(class_746 player) {
        class_1792 class_17922;
        if (BlockDisguise.holdsWaterBucket(player)) {
            return this.tryFluid(player);
        }
        class_1268 hand = class_1268.field_5808;
        class_1799 stack = player.method_6047();
        if (!(stack.method_7909() instanceof class_1747)) {
            hand = class_1268.field_5810;
            stack = player.method_6079();
        }
        if (!((class_17922 = stack.method_7909()) instanceof class_1747)) {
            return class_2561.method_43471((String)"skindeep.msg.disguise_need_block");
        }
        class_1747 item = (class_1747)class_17922;
        class_1937 level = player.method_73183();
        class_2338 cell = BlockDisguise.cellOf(player);
        if (!level.method_8320(cell).method_45474() || !level.method_8587((class_1297)player, new class_238(cell).method_1011(1.0E-7))) {
            return class_2561.method_43471((String)"skindeep.msg.disguise_no_room");
        }
        if (!BlockDisguise.onGround(level, cell)) {
            return class_2561.method_43471((String)"skindeep.msg.disguise_no_ground");
        }
        class_2680 state = BlockDisguise.chooseState(player, hand, stack, item.method_7711(), cell);
        if (state.method_26217() != class_2464.field_11458) {
            return class_2561.method_43471((String)"skindeep.msg.disguise_unusable");
        }
        this.active = new Disguise(cell, state);
        this.lock(player);
        return class_2561.method_43469((String)"skindeep.msg.disguise_on", (Object[])new Object[]{state.method_26204().method_9518()});
    }

    private class_2561 tryFluid(class_746 player) {
        class_1937 level = player.method_73183();
        class_2338 cell = BlockDisguise.cellOf(player);
        class_3610 source = class_3612.field_15910.method_15729(false);
        class_2680 here = level.method_8320(cell);
        if (!(here.method_26188(source.method_15772()) && here.method_26227().method_15769() && level.method_8587((class_1297)player, new class_238(cell).method_1011(1.0E-7)))) {
            return class_2561.method_43471((String)"skindeep.msg.disguise_no_room");
        }
        if (BlockDisguise.evaporates(level, cell)) {
            return class_2561.method_43471((String)"skindeep.msg.fluid_evaporates");
        }
        if (!BlockDisguise.onGround(level, cell)) {
            return class_2561.method_43471((String)"skindeep.msg.disguise_no_ground");
        }
        class_2680 water = source.method_15759();
        this.active = new Disguise(cell, water);
        this.lock(player);
        return class_2561.method_43469((String)"skindeep.msg.fluid_on", (Object[])new Object[]{water.method_26204().method_9518()});
    }

    static boolean holdsWaterBucket(class_746 player) {
        return player.method_6047().method_31574(class_1802.field_8705) || player.method_6079().method_31574(class_1802.field_8705);
    }

    private static boolean evaporates(class_1937 level, class_2338 pos) {
        return (Boolean)level.method_75728().method_75697(class_12206.field_63755, pos);
    }

    private static class_2338 cellOf(class_746 player) {
        return class_2338.method_49637((double)player.method_23317(), (double)(player.method_23318() + (double)0.45f), (double)player.method_23321());
    }

    private static boolean onGround(class_1937 level, class_2338 cell) {
        class_2338 below = cell.method_10074();
        return !level.method_8320(below).method_26220((class_1922)level, below).method_1110();
    }

    void forget() {
        this.active = null;
    }

    void stop(class_746 player) {
        if (this.active == null) {
            return;
        }
        this.active = null;
        player.method_5875(false);
    }

    void lock(class_746 player) {
        if (this.active == null) {
            return;
        }
        class_243 foot = class_243.method_24955((class_2382)this.active.pos());
        player.method_33574(foot);
        player.method_18799(class_243.field_1353);
        player.method_38785();
        player.method_5875(true);
    }

    private static class_2680 chooseState(class_746 player, class_1268 hand, class_1799 stack, class_2248 block, class_2338 cell) {
        class_1937 level = player.method_73183();
        for (class_2350 direction : class_2350.values()) {
            class_2680 neighbour = level.method_8320(cell.method_10093(direction));
            if (!neighbour.method_27852(block)) continue;
            return neighbour;
        }
        class_3965 hit = new class_3965(class_243.method_24953((class_2382)cell), class_2350.field_11036, cell, false);
        class_2680 placed = block.method_9605(new class_1750((class_1657)player, hand, stack, hit));
        return placed != null ? placed : block.method_9564();
    }
}

