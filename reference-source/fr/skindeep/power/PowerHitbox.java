/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1297
 *  net.minecraft.class_1657
 *  net.minecraft.class_4048
 *  net.minecraft.class_4050
 *  org.jetbrains.annotations.Nullable
 */
package fr.skindeep.power;

import fr.skindeep.network.PowerState;
import fr.skindeep.power.Hitbox;
import fr.skindeep.power.SwarmSmother;
import fr.skindeep.power.WallClimb;
import fr.skindeep.power.WaterWalk;
import fr.skindeep.server.ServerPowerStates;
import java.util.function.Function;
import net.minecraft.class_1297;
import net.minecraft.class_1657;
import net.minecraft.class_4048;
import net.minecraft.class_4050;
import org.jetbrains.annotations.Nullable;

public final class PowerHitbox {
    public static final float CUBE_SIZE = 0.9f;
    public static final float CUBE_EYE_HEIGHT = 0.75f;
    public static final Hitbox CUBE_HITBOX = new Hitbox(0.9f, 0.9f, 0.75f);
    public static final Hitbox BLOCK_HITBOX = new Hitbox(1.0f, 1.0f, 0.5f);
    private static Function<class_1657, PowerState> clientState = player -> null;

    private PowerHitbox() {
    }

    public static void setClientState(Function<class_1657, PowerState> lookup) {
        clientState = lookup;
    }

    @Nullable
    public static PowerState stateOf(class_1657 player) {
        return player.method_73183().method_8608() ? clientState.apply(player) : ServerPowerStates.get(player);
    }

    public static boolean hasRoomToUnfold(class_1657 player) {
        return player.method_73183().method_8587((class_1297)player, PowerHitbox.vanillaDimensions(player, class_4050.field_18081).method_30757(player.method_73189()).method_1011(1.0E-7));
    }

    public static class_4048 vanillaDimensions(class_1657 player, class_4050 pose) {
        return player.method_55694(pose);
    }

    public static boolean fits(class_1657 player, Hitbox hitbox) {
        return player.method_73183().method_8587((class_1297)player, hitbox.box(player.method_73189()).method_1011(1.0E-7));
    }

    @Nullable
    public static Hitbox forcedSize(class_1657 player) {
        PowerState state = PowerHitbox.stateOf(player);
        if (state == null) {
            return null;
        }
        if (state.mob() != null) {
            return state.mob().hitbox();
        }
        if (state.disguise() != null) {
            return BLOCK_HITBOX;
        }
        if (WallClimb.isClimbing(state) && !player.method_7325()) {
            return WallClimb.HITBOX;
        }
        Hitbox smother = SwarmSmother.hitbox(player);
        if (smother != null) {
            return smother;
        }
        if (state.cube()) {
            return CUBE_HITBOX;
        }
        if (WaterWalk.isSeated(player)) {
            return WaterWalk.BOAT_HITBOX;
        }
        return null;
    }

    @Nullable
    public static class_4050 forcedPose(class_1657 player) {
        PowerState state = PowerHitbox.stateOf(player);
        return state != null && (state.mob() != null || WallClimb.isClimbing(state)) ? class_4050.field_18076 : null;
    }
}

