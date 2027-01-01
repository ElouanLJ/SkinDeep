/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1297
 *  net.minecraft.class_1308
 *  net.minecraft.class_1309
 *  net.minecraft.class_1510
 *  net.minecraft.class_1528
 *  net.minecraft.class_1657
 *  net.minecraft.class_243
 *  net.minecraft.class_3222
 *  net.minecraft.class_5134
 *  net.minecraft.class_7260
 *  org.jetbrains.annotations.Nullable
 */
package fr.skindeep.power;

import fr.skindeep.ability.Abilities;
import fr.skindeep.ability.Ability;
import fr.skindeep.network.PowerState;
import fr.skindeep.power.Hitbox;
import fr.skindeep.power.MobPowers;
import fr.skindeep.power.PowerHitbox;
import fr.skindeep.server.SkillProgress;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.class_1297;
import net.minecraft.class_1308;
import net.minecraft.class_1309;
import net.minecraft.class_1510;
import net.minecraft.class_1528;
import net.minecraft.class_1657;
import net.minecraft.class_243;
import net.minecraft.class_3222;
import net.minecraft.class_5134;
import net.minecraft.class_7260;
import org.jetbrains.annotations.Nullable;

public final class SwarmSmother {
    public static final float DAMAGE = 2.0f;
    public static final int DAMAGE_INTERVAL = 40;
    public static final double SLOWDOWN = -0.8;
    public static final double GRAB_RANGE = 6.0;
    public static final double HOLD_RANGE = 4.0;
    public static final float MAX_HITBOX = 0.5f;
    public static final float EYE_ABOVE = 0.8f;
    public static final float MAX_EYE_HEIGHT = 3.0f;
    private static final Map<class_1657, Grip> GRIPS = new WeakHashMap<class_1657, Grip>();
    private static final Map<class_1309, class_1657> HELD = new WeakHashMap<class_1309, class_1657>();

    private SwarmSmother() {
    }

    public static boolean canSmother(@Nullable class_1297 entity) {
        class_1308 mob;
        return entity instanceof class_1308 && (mob = (class_1308)entity).method_5805() && !(mob instanceof class_1510) && !(mob instanceof class_1528) && !(mob instanceof class_7260);
    }

    public static boolean isSmothering(@Nullable PowerState state) {
        return state != null && state.swarm() && state.smother() >= 0 && state.mob() == null && state.disguise() == null && state.transfer() == null && !state.climb() && !state.cube() && state.carry() == null;
    }

    @Nullable
    public static class_1309 target(class_1657 player) {
        PowerState state = PowerHitbox.stateOf(player);
        if (!SwarmSmother.isSmothering(state) || player.method_7325()) {
            return null;
        }
        class_1297 entity = player.method_73183().method_8469(state.smother());
        return SwarmSmother.canSmother(entity) ? (class_1309)entity : null;
    }

    public static boolean holds(class_1657 player, class_1309 target) {
        return target.method_5805() && !target.method_31481() && target.method_73183() == player.method_73183() && target.method_73189().method_1025(player.method_73189()) <= 16.0;
    }

    @Nullable
    public static Hitbox hitbox(class_1657 player) {
        class_1309 target = SwarmSmother.target(player);
        if (target == null) {
            return null;
        }
        float side = Math.min(0.5f, Math.min(target.method_17681(), target.method_17682()));
        return new Hitbox(side, side, Math.min(target.method_17682() + 0.8f, 3.0f));
    }

    public static boolean noPush(Object entity) {
        class_1657 player;
        return entity instanceof class_1657 && SwarmSmother.isSmothering(PowerHitbox.stateOf(player = (class_1657)entity));
    }

    public static boolean disarmed(class_1309 attacker) {
        return !attacker.method_73183().method_8608() && HELD.containsKey(attacker);
    }

    public static void onServerTick(class_3222 player) {
        long held;
        class_1308 mob;
        Grip grip;
        class_1309 target = SwarmSmother.target((class_1657)player);
        if (!(target == null || SwarmSmother.holdsAllowed(player) && SwarmSmother.holds((class_1657)player, target))) {
            target = null;
        }
        if ((grip = GRIPS.get(player)) != null && grip.target() != target) {
            SwarmSmother.release((class_1657)player, grip.target());
            grip = null;
        }
        if (target == null) {
            return;
        }
        if (grip == null) {
            if (target.method_73189().method_1025(player.method_73189()) > 36.0) {
                return;
            }
            grip = new Grip(target, player.method_51469().method_75260());
            GRIPS.put((class_1657)player, grip);
            HELD.put(target, (class_1657)player);
        }
        MobPowers.setModifier(target.method_5996(class_5134.field_23719), "mob_smothered", -0.8, true);
        if (target instanceof class_1308 && (mob = (class_1308)target).method_5968() != null) {
            mob.method_5980(null);
        }
        if ((held = player.method_51469().method_75260() - grip.start()) > 0L && held % 40L == 0L) {
            SwarmSmother.bite(player, target);
        }
    }

    private static boolean holdsAllowed(class_3222 player) {
        return Abilities.allows((class_1657)player, Ability.SMOTHER);
    }

    private static void bite(class_3222 player, class_1309 target) {
        class_243 motion = target.method_18798();
        target.method_64397(player.method_51469(), player.method_48923().method_48802((class_1657)player), 2.0f);
        if (target.method_5805()) {
            target.method_18799(motion);
        } else {
            SkillProgress.onSmothered(player, target.method_5864());
        }
        if (target instanceof class_1308) {
            class_1308 mob = (class_1308)target;
            mob.method_5980(null);
        }
    }

    private static void release(class_1657 player, class_1309 target) {
        GRIPS.remove(player);
        if (HELD.get(target) == player) {
            HELD.remove(target);
            MobPowers.setModifier(target.method_5996(class_5134.field_23719), "mob_smothered", 0.0, true);
        }
    }

    public static void onLoggedOut(class_1657 player) {
        Grip grip = GRIPS.get(player);
        if (grip != null) {
            SwarmSmother.release(player, grip.target());
        }
    }

    private record Grip(class_1309 target, long start) {
    }
}

