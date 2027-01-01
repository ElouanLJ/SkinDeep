/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1297
 *  net.minecraft.class_1657
 *  net.minecraft.class_243
 *  net.minecraft.class_4050
 *  org.jetbrains.annotations.Nullable
 */
package fr.skindeep.power;

import fr.skindeep.network.PowerState;
import fr.skindeep.power.Hitbox;
import fr.skindeep.power.PowerHitbox;
import net.minecraft.class_1297;
import net.minecraft.class_1657;
import net.minecraft.class_243;
import net.minecraft.class_4050;
import org.jetbrains.annotations.Nullable;

public final class WallClimb {
    public static final float SIZE = 0.6f;
    public static final float EYE_HEIGHT = 0.42f;
    public static final Hitbox HITBOX = new Hitbox(0.6f, 0.6f, 0.42f);

    private WallClimb() {
    }

    public static boolean isClimbing(class_1657 player) {
        if (player.method_7325()) {
            return false;
        }
        PowerState state = PowerHitbox.stateOf(player);
        return state != null && WallClimb.isClimbing(state);
    }

    public static boolean isClimbing(PowerState state) {
        return state.climb() && state.swarm() && state.mob() == null && state.disguise() == null && state.transfer() == null;
    }

    public static void onPlayerTickStart(class_1657 player) {
        if (WallClimb.isClimbing(player)) {
            player.method_38785();
        }
    }

    @Nullable
    public static class_243 standingSpot(class_1657 player) {
        class_243 feet = player.method_73189();
        if (WallClimb.roomAt(player, feet)) {
            return feet;
        }
        float crouching = Hitbox.height(PowerHitbox.vanillaDimensions(player, class_4050.field_18081));
        class_243 lowered = feet.method_1031(0.0, (double)(0.6f - crouching), 0.0);
        return WallClimb.roomAt(player, lowered) ? lowered : null;
    }

    private static boolean roomAt(class_1657 player, class_243 feet) {
        return player.method_73183().method_8587((class_1297)player, PowerHitbox.vanillaDimensions(player, class_4050.field_18081).method_30757(feet).method_1011(1.0E-7));
    }
}

