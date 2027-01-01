/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1282
 *  net.minecraft.class_1657
 *  net.minecraft.class_8103
 *  org.jetbrains.annotations.Nullable
 */
package fr.skindeep.power;

import fr.skindeep.ability.Abilities;
import fr.skindeep.ability.Ability;
import fr.skindeep.network.PowerState;
import fr.skindeep.power.PowerHitbox;
import net.minecraft.class_1282;
import net.minecraft.class_1657;
import net.minecraft.class_8103;
import org.jetbrains.annotations.Nullable;

public final class FallCushion {
    public static final float DAMAGE_FACTOR = 0.5f;
    public static final float MIN_HEALTH = 1.0f;

    private FallCushion() {
    }

    public static float fallMultiplier(Object entity, float multiplier) {
        return FallCushion.cushioned(entity, Ability.FALLS) != null ? multiplier * 0.5f : multiplier;
    }

    public static float capDamage(Object entity, class_1282 source, float damage) {
        Ability ability;
        Ability ability2 = source.method_48789(class_8103.field_42250) ? Ability.FALLS : (ability = source.method_48789(class_8103.field_42249) ? Ability.EXPLOSIONS : null);
        if (ability == null) {
            return damage;
        }
        class_1657 player = FallCushion.cushioned(entity, ability);
        if (player == null) {
            return damage;
        }
        float survivable = Math.max(0.0f, player.method_6032() + player.method_6067() - 1.0f);
        return Math.min(damage, survivable);
    }

    @Nullable
    private static class_1657 cushioned(Object entity, Ability protection) {
        if (!(entity instanceof class_1657)) {
            return null;
        }
        class_1657 player = (class_1657)entity;
        PowerState state = PowerHitbox.stateOf(player);
        return state != null && state.swarm() && Abilities.allows(player, protection) ? player : null;
    }
}

