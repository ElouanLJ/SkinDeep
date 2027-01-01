/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1657
 *  net.minecraft.class_3222
 *  net.minecraft.server.MinecraftServer
 *  org.jetbrains.annotations.Nullable
 */
package fr.skindeep.server;

import fr.skindeep.ability.Ability;
import fr.skindeep.ability.AbilityGate;
import fr.skindeep.ability.AbilitySet;
import fr.skindeep.network.AbilityRulesPayload;
import fr.skindeep.network.PlayerAbilitiesPayload;
import fr.skindeep.network.SkinDeepNetwork;
import fr.skindeep.server.AbilityRules;
import fr.skindeep.server.ServerPowerStates;
import fr.skindeep.server.SkillProgress;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import net.minecraft.class_1657;
import net.minecraft.class_3222;
import net.minecraft.server.MinecraftServer;
import org.jetbrains.annotations.Nullable;

public final class PlayerAbilities {
    public static final int POLL_TICKS = 10;
    private static final List<AbilityGate> GATES = new CopyOnWriteArrayList<SkillProgress>(List.of(AbilityRules.INSTANCE, SkillProgress.INSTANCE));
    private static final Map<UUID, Known> KNOWN = new ConcurrentHashMap<UUID, Known>();

    private PlayerAbilities() {
    }

    public static void addGate(AbilityGate gate) {
        GATES.add(gate);
    }

    public static AbilitySet get(class_1657 player) {
        Known known = KNOWN.get(player.method_5667());
        if (known != null) {
            return known.abilities;
        }
        if (!(player instanceof class_3222)) {
            return AbilitySet.ALL;
        }
        class_3222 serverPlayer = (class_3222)player;
        AbilitySet abilities = PlayerAbilities.compute(serverPlayer);
        KNOWN.put(player.method_5667(), new Known(abilities, false, null, false, false));
        return abilities;
    }

    public static void tick(class_3222 player) {
        if (player.field_6012 % 10 == 0 || !KNOWN.containsKey(player.method_5667())) {
            PlayerAbilities.refresh(player);
        }
    }

    public static void refresh(class_3222 player) {
        boolean rulesChanged;
        Known old = KNOWN.get(player.method_5667());
        AbilitySet abilities = PlayerAbilities.compute(player);
        AbilitySet rules = AbilityRules.INSTANCE.rules(AbilityRules.serverOf(player));
        boolean admin = AbilityRules.isAdmin(player);
        boolean skillTree = AbilityRules.INSTANCE.skillTree(AbilityRules.serverOf(player));
        SkillProgress.sync(player);
        boolean abilitiesChanged = old == null || !old.abilitiesSent || !abilities.equals(old.abilities);
        boolean bl = rulesChanged = old == null || !rules.equals(old.rulesSent) || admin != old.adminSent || skillTree != old.skillTreeSent;
        if (abilitiesChanged || rulesChanged) {
            KNOWN.put(player.method_5667(), new Known(abilities, true, rules, admin, skillTree));
        }
        if (abilitiesChanged) {
            SkinDeepNetwork.sendToLevel(player, new PlayerAbilitiesPayload(player.method_5628(), abilities), true);
        }
        ServerPowerStates.enforce(player);
        if (rulesChanged) {
            SkinDeepNetwork.sendToPlayer(player, new AbilityRulesPayload(rules, admin, skillTree));
        }
    }

    public static void refreshAll(MinecraftServer server) {
        for (class_3222 player : server.method_3760().method_14571()) {
            PlayerAbilities.refresh(player);
        }
    }

    public static void onStartTracking(class_3222 watcher, class_3222 target) {
        SkinDeepNetwork.sendToPlayer(watcher, new PlayerAbilitiesPayload(target.method_5628(), PlayerAbilities.get((class_1657)target)));
    }

    public static void onLoggedOut(class_3222 player) {
        KNOWN.remove(player.method_5667());
        SkillProgress.onLoggedOut(player);
    }

    private static AbilitySet compute(class_3222 player) {
        return AbilitySet.filter(ability -> {
            for (AbilityGate gate : GATES) {
                if (gate.allows(player, (Ability)((Object)ability))) continue;
                return false;
            }
            return true;
        }).usableOnly();
    }

    private record Known(AbilitySet abilities, boolean abilitiesSent, @Nullable AbilitySet rulesSent, boolean adminSent, boolean skillTreeSent) {
    }
}

