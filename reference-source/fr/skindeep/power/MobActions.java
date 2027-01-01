/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.logging.LogUtils
 *  net.minecraft.class_1297
 *  net.minecraft.class_1309
 *  net.minecraft.class_1657
 *  net.minecraft.class_243
 *  net.minecraft.class_3218
 *  net.minecraft.class_3222
 *  net.minecraft.class_3414
 *  net.minecraft.class_3419
 *  org.jetbrains.annotations.Nullable
 *  org.slf4j.Logger
 */
package fr.skindeep.power;

import com.mojang.logging.LogUtils;
import fr.skindeep.ability.Abilities;
import fr.skindeep.ability.Ability;
import fr.skindeep.network.MobActionPayload;
import fr.skindeep.network.MobForm;
import fr.skindeep.network.PowerState;
import fr.skindeep.power.MobAction;
import fr.skindeep.power.MobKnacks;
import fr.skindeep.power.MobPowers;
import fr.skindeep.power.MobShots;
import fr.skindeep.power.MobStrikes;
import fr.skindeep.power.PowerHitbox;
import fr.skindeep.server.ServerPowerStates;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.class_1297;
import net.minecraft.class_1309;
import net.minecraft.class_1657;
import net.minecraft.class_243;
import net.minecraft.class_3218;
import net.minecraft.class_3222;
import net.minecraft.class_3414;
import net.minecraft.class_3419;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;

public final class MobActions {
    private static final Logger LOG = LogUtils.getLogger();
    public static final int RAM_TICKS = 14;
    private static final int CREATIVE_SKIP = 1200;
    private static final Map<UUID, Map<MobAction, Long>> LAST_USE = new ConcurrentHashMap<UUID, Map<MobAction, Long>>();
    private static final Map<UUID, List<Running>> TASKS = new ConcurrentHashMap<UUID, List<Running>>();

    private MobActions() {
    }

    @Nullable
    public static MobAction allowed(class_1657 player) {
        PowerState state = PowerHitbox.stateOf(player);
        if (state == null || !state.swarm() || state.mob() == null || player.method_7325()) {
            return null;
        }
        if (!Abilities.allows(player, Ability.MOB) || !Abilities.allows(player, Ability.MOB_SPECIAL)) {
            return null;
        }
        return MobAction.of(state.mob(), player.method_73183());
    }

    public static void onAction(class_3222 player, MobActionPayload payload) {
        boolean done;
        boolean skip;
        MobAction action = MobAction.byId(payload.action());
        PowerState state = ServerPowerStates.get((class_1657)player);
        if (action == null || state == null || state.mob() == null || MobActions.allowed((class_1657)player) != action) {
            return;
        }
        class_3218 level = player.method_51469();
        long now = level.method_75260();
        Map uses = LAST_USE.computeIfAbsent(player.method_5667(), u -> new EnumMap(MobAction.class));
        Long last = (Long)uses.get((Object)action);
        boolean bl = skip = player.method_68878() && action.cooldown > 1200;
        if (last != null && now - last < (long)action.cooldown && !skip) {
            return;
        }
        class_1297 target = null;
        if (!(action.aim != MobAction.Aim.ENTITY || (target = level.method_8469(payload.entityId())) instanceof class_1309 && target != player && target.method_5805() && !((double)target.method_5739((class_1297)player) > action.range + 2.0))) {
            return;
        }
        if ((action.aim == MobAction.Aim.SPOT || action.aim == MobAction.Aim.BLOCK) && payload.target().method_1022(player.method_33571()) > action.range + 1.5) {
            return;
        }
        try {
            done = switch (action) {
                case MobAction.TELEPORT -> MobPowers.teleport(player, payload.target());
                case MobAction.FIREBALLS, MobAction.GHAST_FIREBALL, MobAction.WITHER_SKULL, MobAction.ARROW, MobAction.BOLT, MobAction.TRIDENT, MobAction.SPIT, MobAction.SNOWBALL, MobAction.POTION, MobAction.WIND_CHARGE, MobAction.BULLET -> MobShots.fire(action, player, level, state.mob(), target);
                case MobAction.EXPLODE, MobAction.SONIC_BOOM, MobAction.FANGS, MobAction.BEAM, MobAction.ROAR, MobAction.RAM -> MobStrikes.strike(action, player, level, state.mob(), target);
                default -> MobKnacks.use(action, player, level, state, payload.target());
            };
        }
        catch (RuntimeException e) {
            LOG.warn("Skin Deep: the mob power {} failed for {}", new Object[]{action, player.method_5477().getString(), e});
            return;
        }
        if (done) {
            uses.put(action, now);
        }
    }

    static void start(class_3222 player, MobForm form, Task task) {
        TASKS.computeIfAbsent(player.method_5667(), u -> new ArrayList()).add(new Running(form.serial(), task));
    }

    public static void onServerTick(class_3222 player) {
        PowerState state = ServerPowerStates.get((class_1657)player);
        MobForm form = state != null && state.swarm() ? state.mob() : null;
        List<Running> tasks = TASKS.get(player.method_5667());
        if (tasks != null) {
            class_3218 level = player.method_51469();
            Iterator<Running> it = tasks.iterator();
            while (it.hasNext()) {
                Running running = it.next();
                if (form != null && form.serial() == running.serial && player.method_5805() && !running.task.tick(player, level, running.age++)) continue;
                it.remove();
            }
            if (tasks.isEmpty()) {
                TASKS.remove(player.method_5667());
            }
        }
        if (form != null && state.mobPose() && MobActions.allowed((class_1657)player) == MobAction.PUFF_UP) {
            MobKnacks.pufferSting(player);
        }
    }

    @Nullable
    public static Long usedAt(class_1657 player, MobAction action) {
        Map<MobAction, Long> uses = LAST_USE.get(player.method_5667());
        return uses != null ? uses.get((Object)action) : null;
    }

    public static void onLoggedOut(class_3222 player) {
        TASKS.remove(player.method_5667());
        LAST_USE.remove(player.method_5667());
    }

    public static float guardDamage(Object entity, float damage) {
        class_1657 player;
        if (!(entity instanceof class_1657) || (player = (class_1657)entity).method_73183().method_8608()) {
            return damage;
        }
        PowerState state = PowerHitbox.stateOf(player);
        if (state == null || !state.mobPose() || MobActions.allowed(player) != MobAction.ROLL_UP) {
            return damage;
        }
        return Math.max(0.0f, (damage - 1.0f) / 2.0f);
    }

    static class_243 muzzle(class_1657 player) {
        return player.method_33571().method_1019(player.method_5720().method_1021((double)player.method_17681() * 0.5 + 0.4));
    }

    static void sound(class_3218 level, class_243 at, class_3414 sound, float volume, float pitch) {
        level.method_43128(null, at.field_1352, at.field_1351, at.field_1350, sound, class_3419.field_15248, volume, pitch);
    }

    static void sound(class_3218 level, class_1657 player, class_3414 sound) {
        MobActions.sound(level, player.method_73189(), sound, 1.0f, 1.0f + (player.method_59922().method_43057() - player.method_59922().method_43057()) * 0.2f);
    }

    static void shove(class_1297 entity, double x, double y, double z) {
        entity.method_5762(x, y, z);
        entity.field_6037 = true;
    }

    private static final class Running {
        final int serial;
        final Task task;
        int age;

        Running(int serial, Task task) {
            this.serial = serial;
            this.task = task;
        }
    }

    @FunctionalInterface
    static interface Task {
        public boolean tick(class_3222 var1, class_3218 var2, int var3);
    }
}

