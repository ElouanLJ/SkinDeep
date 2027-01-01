/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1297
 *  net.minecraft.class_1657
 */
package fr.skindeep.power;

import fr.skindeep.ability.Abilities;
import fr.skindeep.ability.Ability;
import fr.skindeep.network.PowerState;
import fr.skindeep.power.PowerHitbox;
import net.minecraft.class_1297;
import net.minecraft.class_1657;

public final class ProjectilePass {
    private ProjectilePass() {
    }

    public static boolean passesThrough(class_1297 target) {
        class_1657 player;
        if (!(target instanceof class_1657) || (player = (class_1657)target).method_7325()) {
            return false;
        }
        PowerState state = PowerHitbox.stateOf(player);
        return state != null && state.swarm() && state.mob() == null && state.disguise() == null && Abilities.allows(player, Ability.PROJECTILES);
    }
}

