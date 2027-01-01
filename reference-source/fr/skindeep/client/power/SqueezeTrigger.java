/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1297
 *  net.minecraft.class_1657
 *  net.minecraft.class_2350
 *  net.minecraft.class_310
 *  net.minecraft.class_3532
 *  net.minecraft.class_746
 *  org.jetbrains.annotations.Nullable
 */
package fr.skindeep.client.power;

import fr.skindeep.client.disguise.SeeThrough;
import fr.skindeep.power.SwarmSqueeze;
import net.minecraft.class_1297;
import net.minecraft.class_1657;
import net.minecraft.class_2350;
import net.minecraft.class_310;
import net.minecraft.class_3532;
import net.minecraft.class_746;
import org.jetbrains.annotations.Nullable;

final class SqueezeTrigger {
    private int pushTicks;
    @Nullable
    private class_2350 pushing;

    SqueezeTrigger() {
    }

    @Nullable
    SwarmSqueeze.Squeeze tick(class_310 mc, class_746 player, boolean ready) {
        class_2350 blocked;
        class_2350 class_23502 = blocked = ready && player.method_24828() ? SqueezeTrigger.blockedDirection(mc, player) : null;
        if (blocked == null || blocked != this.pushing) {
            this.pushing = blocked;
            this.pushTicks = 0;
            return null;
        }
        SeeThrough.warmUp();
        if (++this.pushTicks != 6) {
            return null;
        }
        return SwarmSqueeze.find((class_1657)player, blocked);
    }

    @Nullable
    private static class_2350 blockedDirection(class_310 mc, class_746 player) {
        float forward = (mc.field_1690.field_1894.method_1434() ? 1.0f : 0.0f) - (mc.field_1690.field_1881.method_1434() ? 1.0f : 0.0f);
        float strafe = (mc.field_1690.field_1913.method_1434() ? 1.0f : 0.0f) - (mc.field_1690.field_1849.method_1434() ? 1.0f : 0.0f);
        if (forward == 0.0f && strafe == 0.0f) {
            return null;
        }
        float yaw = player.method_36454() * ((float)Math.PI / 180);
        float sin = class_3532.method_15374((double)yaw);
        float cos = class_3532.method_15362((double)yaw);
        float mx = strafe * cos - forward * sin;
        float mz = forward * cos + strafe * sin;
        class_2350 alongX = mx > 0.0f ? class_2350.field_11034 : class_2350.field_11039;
        class_2350 alongZ = mz > 0.0f ? class_2350.field_11035 : class_2350.field_11043;
        boolean xFirst = Math.abs(mx) >= Math.abs(mz);
        class_2350 first = xFirst ? alongX : alongZ;
        class_2350 second = xFirst ? alongZ : alongX;
        float firstShare = Math.max(Math.abs(mx), Math.abs(mz));
        float secondShare = Math.min(Math.abs(mx), Math.abs(mz));
        if (SqueezeTrigger.stopped(player, first)) {
            return first;
        }
        if (secondShare > 0.3f * firstShare && SqueezeTrigger.stopped(player, second)) {
            return second;
        }
        return null;
    }

    private static boolean stopped(class_746 player, class_2350 dir) {
        double step = 0.06;
        return !player.method_73183().method_8587((class_1297)player, player.method_5829().method_989((double)dir.method_10148() * step, 0.0, (double)dir.method_10165() * step));
    }
}

