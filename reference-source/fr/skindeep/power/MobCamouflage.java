/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1297
 *  net.minecraft.class_1299
 *  net.minecraft.class_1308
 *  net.minecraft.class_1309
 *  net.minecraft.class_1352
 *  net.minecraft.class_1400
 *  net.minecraft.class_1657
 *  net.minecraft.class_1937
 *  net.minecraft.class_3218
 *  net.minecraft.class_4135
 *  net.minecraft.class_7260
 *  org.jetbrains.annotations.Nullable
 */
package fr.skindeep.power;

import fr.skindeep.ability.Ability;
import fr.skindeep.mixin.MobAccess;
import fr.skindeep.mixin.NearestAttackableTargetGoalAccess;
import fr.skindeep.network.PowerState;
import fr.skindeep.power.MobPowers;
import fr.skindeep.power.MobTraits;
import fr.skindeep.power.PowerHitbox;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;
import net.minecraft.class_1297;
import net.minecraft.class_1299;
import net.minecraft.class_1308;
import net.minecraft.class_1309;
import net.minecraft.class_1352;
import net.minecraft.class_1400;
import net.minecraft.class_1657;
import net.minecraft.class_1937;
import net.minecraft.class_3218;
import net.minecraft.class_4135;
import net.minecraft.class_7260;
import org.jetbrains.annotations.Nullable;

public final class MobCamouflage {
    public static final int PROVOKED_TICKS = 600;
    private static final Map<class_1309, Provocation> PROVOKED = new WeakHashMap<class_1309, Provocation>();
    private static final Map<class_1937, Map<class_1299<?>, class_1297>> SAMPLES = new WeakHashMap();

    private MobCamouflage() {
    }

    public static boolean hidesFrom(class_1309 attacker, class_1309 target) {
        class_1308 mob;
        class_1657 player;
        block7: {
            block6: {
                if (!(target instanceof class_1657)) break block6;
                player = (class_1657)target;
                if (!(attacker instanceof class_1308)) break block6;
                mob = (class_1308)attacker;
                if (!attacker.method_73183().method_8608()) break block7;
            }
            return false;
        }
        if (attacker instanceof class_7260) {
            return false;
        }
        MobTraits traits = MobPowers.allowedTraits(player, Ability.MOB_DISGUISE);
        if (traits == null) {
            return false;
        }
        Provocation provocation = PROVOKED.get(attacker);
        if (provocation != null && provocation.player().equals(player.method_5667()) && attacker.method_73183().method_75260() - provocation.time() < 600L) {
            return false;
        }
        return !MobCamouflage.hunts(mob, player, traits);
    }

    public static void onHurtBy(class_1309 victim, @Nullable class_1309 attacker) {
        if (attacker instanceof class_1657) {
            class_1657 player = (class_1657)attacker;
            if (!victim.method_73183().method_8608()) {
                PROVOKED.put(victim, new Provocation(player.method_5667(), victim.method_73183().method_75260()));
            }
        }
    }

    private static boolean hunts(class_1308 mob, class_1657 player, MobTraits traits) {
        class_1297 prey = null;
        for (class_4135 wrapped : ((MobAccess)mob).skindeep$targetSelector().method_35115()) {
            class_1400 goal;
            NearestAttackableTargetGoalAccess access;
            Class<? extends class_1297> hunted;
            class_1352 class_13522 = wrapped.method_19058();
            if (!(class_13522 instanceof class_1400) || class_1657.class.isAssignableFrom(hunted = (access = (NearestAttackableTargetGoalAccess)(goal = (class_1400)class_13522)).skindeep$targetType()) || !hunted.isAssignableFrom(traits.entityClass())) continue;
            if (prey == null) {
                prey = MobCamouflage.preyLike(player);
            }
            if (!(prey instanceof class_1309)) {
                return true;
            }
            class_1309 living = (class_1309)prey;
            try {
                if (!access.skindeep$targetConditions().method_18419((class_3218)mob.method_73183(), (class_1309)mob, living)) continue;
                return true;
            }
            catch (RuntimeException e) {
                return true;
            }
        }
        return false;
    }

    @Nullable
    private static class_1297 preyLike(class_1657 player) {
        PowerState state = PowerHitbox.stateOf(player);
        if (state == null || state.mob() == null) {
            return null;
        }
        class_1299<?> type = state.mob().type();
        class_1297 sample = SAMPLES.computeIfAbsent(player.method_73183(), level -> new HashMap()).computeIfAbsent(type, t -> MobTraits.sample(t, player.method_73183()));
        if (sample == null) {
            return null;
        }
        sample.method_5814(player.method_23317(), player.method_23318(), player.method_23321());
        sample.method_36456(player.method_36454());
        return sample;
    }

    private record Provocation(UUID player, long time) {
    }
}

