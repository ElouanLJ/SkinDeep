/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1657
 *  net.minecraft.class_3222
 *  org.jetbrains.annotations.Nullable
 */
package fr.skindeep.server;

import fr.skindeep.ability.Abilities;
import fr.skindeep.network.PlayerPowerPayload;
import fr.skindeep.network.PowerState;
import fr.skindeep.network.PowerStatePayload;
import fr.skindeep.network.SkinDeepNetwork;
import fr.skindeep.power.BlockLift;
import fr.skindeep.power.MobPowers;
import fr.skindeep.power.SwarmSmother;
import fr.skindeep.power.ToolArm;
import fr.skindeep.server.PlayerAbilities;
import fr.skindeep.server.SkillProgress;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.class_1657;
import net.minecraft.class_3222;
import org.jetbrains.annotations.Nullable;

public final class ServerPowerStates {
    private static final Map<UUID, PowerState> STATES = new ConcurrentHashMap<UUID, PowerState>();

    private ServerPowerStates() {
    }

    public static void onPowerState(class_3222 player, PowerStatePayload payload) {
        ServerPowerStates.update(player, ServerPowerStates.allowed(player, payload.state()));
    }

    public static void enforce(class_3222 player) {
        PowerState state = STATES.get(player.method_5667());
        if (state == null) {
            return;
        }
        PowerState allowed = ServerPowerStates.allowed(player, state);
        if (!allowed.equals(state)) {
            ServerPowerStates.update(player, allowed);
        }
    }

    private static PowerState allowed(class_3222 player, PowerState state) {
        return SkillProgress.restrictForm(player, Abilities.restrict(state, PlayerAbilities.get((class_1657)player)));
    }

    private static void update(class_3222 player, PowerState state) {
        PowerState previous = STATES.put(player.method_5667(), state);
        if (previous == null || previous.changesSize(state)) {
            player.method_18382();
        }
        BlockLift.onState(player, state);
        ToolArm.updateSword(player);
        SkinDeepNetwork.sendToLevel(player, new PlayerPowerPayload(player.method_5628(), state), false);
    }

    @Nullable
    public static PowerState get(class_1657 player) {
        return STATES.get(player.method_5667());
    }

    public static void onStartTracking(class_3222 watcher, class_3222 target) {
        PowerState state = STATES.get(target.method_5667());
        if (state != null) {
            SkinDeepNetwork.sendToPlayer(watcher, new PlayerPowerPayload(target.method_5628(), state));
        }
    }

    public static void onLoggedOut(class_3222 player) {
        MobPowers.onLoggedOut(player);
        SwarmSmother.onLoggedOut((class_1657)player);
        ToolArm.onLoggedOut(player);
        STATES.remove(player.method_5667());
    }
}

