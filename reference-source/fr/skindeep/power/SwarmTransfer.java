/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1297
 *  net.minecraft.class_1657
 *  net.minecraft.class_2350
 *  net.minecraft.class_239
 *  net.minecraft.class_239$class_240
 *  net.minecraft.class_243
 *  net.minecraft.class_3222
 *  net.minecraft.class_3959
 *  net.minecraft.class_3959$class_242
 *  net.minecraft.class_3959$class_3960
 *  net.minecraft.class_3965
 *  net.minecraft.class_4050
 *  org.jetbrains.annotations.Nullable
 */
package fr.skindeep.power;

import fr.skindeep.network.PowerState;
import fr.skindeep.network.Transfer;
import fr.skindeep.network.TransferArrivalPayload;
import fr.skindeep.power.Hitbox;
import fr.skindeep.power.SwarmSqueeze;
import fr.skindeep.server.ServerPowerStates;
import net.minecraft.class_1297;
import net.minecraft.class_1657;
import net.minecraft.class_2350;
import net.minecraft.class_239;
import net.minecraft.class_243;
import net.minecraft.class_3222;
import net.minecraft.class_3959;
import net.minecraft.class_3965;
import net.minecraft.class_4050;
import org.jetbrains.annotations.Nullable;

public final class SwarmTransfer {
    public static final double MAX_DISTANCE = 50.0;
    private static final double FLOOR_SEARCH = 6.0;
    private static final double WALL_MARGIN = 0.31;

    private SwarmTransfer() {
    }

    @Nullable
    public static class_243 findDestination(class_1657 player, float partialTick) {
        class_243 feet;
        class_3965 block;
        block8: {
            block7: {
                class_239 hit = player.method_5745(50.0, partialTick, false);
                if (!(hit instanceof class_3965)) break block7;
                block = (class_3965)hit;
                if (hit.method_17783() != class_239.class_240.field_1333) break block8;
            }
            return null;
        }
        class_243 at = block.method_17784();
        class_2350 face = block.method_17780();
        if (face == class_2350.field_11036) {
            feet = at;
        } else {
            class_243 start = face == class_2350.field_11033 ? at.method_1023(0.0, SwarmTransfer.standingHeight(player) + 0.01, 0.0) : at.method_1031((double)face.method_10148() * 0.31, 0.0, (double)face.method_10165() * 0.31);
            class_3965 floor = player.method_73183().method_17742(new class_3959(start, start.method_1023(0.0, 6.0, 0.0), class_3959.class_3960.field_17558, class_3959.class_242.field_1348, (class_1297)player));
            if (floor.method_17783() == class_239.class_240.field_1333) {
                return null;
            }
            feet = floor.method_17784();
        }
        if (SwarmTransfer.isValid(player, feet)) {
            return feet;
        }
        class_243 centered = new class_243(Math.floor(feet.field_1352) + 0.5, feet.field_1351, Math.floor(feet.field_1350) + 0.5);
        return SwarmTransfer.isValid(player, centered) ? centered : null;
    }

    public static boolean isValid(class_1657 player, class_243 feet) {
        if (feet.method_1022(player.method_33571()) > 51.0) {
            return false;
        }
        return player.method_73183().method_8587((class_1297)player, player.method_18377(class_4050.field_18076).method_30757(feet).method_1011(1.0E-7));
    }

    private static double standingHeight(class_1657 player) {
        return Hitbox.height(player.method_18377(class_4050.field_18076));
    }

    public static void onArrival(class_3222 player, TransferArrivalPayload payload) {
        PowerState state = ServerPowerStates.get((class_1657)player);
        Transfer wanted = state != null && state.swarm() ? state.transfer() : null;
        Transfer arrived = payload.transfer();
        if (wanted == null || wanted.serial() != arrived.serial() || wanted.pos().method_1025(arrived.pos()) > 1.0E-6) {
            return;
        }
        class_243 feet = wanted.pos();
        if (wanted.passage() != null ? !SwarmSqueeze.isValid(player, wanted) : !SwarmTransfer.isValid((class_1657)player, feet)) {
            return;
        }
        player.field_13987.method_14363(feet.field_1352, feet.field_1351, feet.field_1350, player.method_36454(), player.method_36455());
        player.method_38785();
    }
}

