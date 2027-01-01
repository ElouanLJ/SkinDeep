/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1657
 */
package fr.skindeep.ability;

import fr.skindeep.ability.Ability;
import fr.skindeep.ability.AbilitySet;
import fr.skindeep.network.CarriedBlock;
import fr.skindeep.network.Disguise;
import fr.skindeep.network.PowerState;
import fr.skindeep.network.Transfer;
import fr.skindeep.power.ArmTool;
import fr.skindeep.server.PlayerAbilities;
import java.util.function.Function;
import net.minecraft.class_1657;

public final class Abilities {
    private static Function<class_1657, AbilitySet> clientLookup = player -> AbilitySet.ALL;

    private Abilities() {
    }

    public static void setClientLookup(Function<class_1657, AbilitySet> lookup) {
        clientLookup = lookup;
    }

    public static AbilitySet of(class_1657 player) {
        return player.method_73183().method_8608() ? clientLookup.apply(player) : PlayerAbilities.get(player);
    }

    public static boolean allows(class_1657 player, Ability ability) {
        return Abilities.of(player).usable(ability);
    }

    public static PowerState restrict(PowerState state, AbilitySet abilities) {
        CarriedBlock carry;
        Disguise disguise;
        if (!abilities.usable(Ability.SWARM)) {
            return PowerState.HUMAN;
        }
        Transfer transfer = state.transfer();
        if (transfer != null && !abilities.usable(transfer.passage() != null ? Ability.SQUEEZE : Ability.TRANSFER)) {
            transfer = null;
        }
        if ((disguise = state.disguise()) != null && !abilities.usable(disguise.isFluid() ? Ability.WATER_SOURCE : Ability.BLOCK)) {
            disguise = null;
        }
        if ((carry = state.carry()) != null && !abilities.usable(Abilities.carryAbility(carry))) {
            carry = null;
        }
        return new PowerState(state.swarm(), transfer, state.cube() && (abilities.usable(Ability.CUBE) || disguise != null), disguise, abilities.usable(Ability.MOB) ? state.mob() : null, state.boat() && abilities.usable(Ability.BOAT), state.climb() && abilities.usable(Ability.CLIMB), carry, abilities.usable(Ability.SMOTHER) ? state.smother() : -1, state.mobPose() && state.mob() != null && abilities.usable(Ability.MOB) && abilities.usable(Ability.MOB_SPECIAL), abilities.usable(Ability.TOOL_ARM) ? state.arm() : ArmTool.OFF);
    }

    public static Ability carryAbility(CarriedBlock carry) {
        return carry.isWater() ? Ability.CARRY_WATER : Ability.CARRY_BLOCK;
    }
}

