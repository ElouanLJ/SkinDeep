/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_2540
 */
package fr.skindeep.ability;

import fr.skindeep.ability.Ability;
import java.util.Collection;
import java.util.EnumSet;
import java.util.List;
import java.util.function.Predicate;
import net.minecraft.class_2540;

public final class AbilitySet {
    public static final AbilitySet ALL = new AbilitySet(EnumSet.allOf(Ability.class));
    private final EnumSet<Ability> abilities;

    private AbilitySet(EnumSet<Ability> abilities) {
        this.abilities = abilities;
    }

    public static AbilitySet of(Collection<Ability> abilities) {
        return abilities.isEmpty() ? new AbilitySet(EnumSet.noneOf(Ability.class)) : new AbilitySet(EnumSet.copyOf(abilities));
    }

    public static AbilitySet allBut(Collection<Ability> denied) {
        EnumSet<Ability> set = EnumSet.allOf(Ability.class);
        set.removeAll(denied);
        return new AbilitySet(set);
    }

    public static AbilitySet filter(Predicate<Ability> allowed) {
        EnumSet<Ability> set = EnumSet.noneOf(Ability.class);
        for (Ability ability : Ability.values()) {
            if (!allowed.test(ability)) continue;
            set.add(ability);
        }
        return new AbilitySet(set);
    }

    public boolean contains(Ability ability) {
        return this.abilities.contains((Object)ability);
    }

    public boolean usable(Ability ability) {
        for (Ability a = ability; a != null; a = a.parent()) {
            if (!this.abilities.contains((Object)a)) {
                return false;
            }
            if (a.requires() == null || this.usable(a.requires())) continue;
            return false;
        }
        return true;
    }

    public AbilitySet usableOnly() {
        return AbilitySet.filter(this::usable);
    }

    public AbilitySet with(Ability ability, boolean on) {
        EnumSet<Ability> set = EnumSet.copyOf(this.abilities);
        if (on) {
            set.add(ability);
        } else {
            set.remove((Object)ability);
        }
        return new AbilitySet(set);
    }

    public AbilitySet and(AbilitySet other) {
        return AbilitySet.filter(a -> this.contains((Ability)((Object)a)) && other.contains((Ability)((Object)a)));
    }

    public List<Ability> missing() {
        return EnumSet.complementOf(this.abilities).stream().toList();
    }

    public void write(class_2540 buf) {
        List<Ability> missing = this.missing();
        buf.method_10804(missing.size());
        for (Ability ability : missing) {
            buf.method_10814(ability.id());
        }
    }

    public static AbilitySet read(class_2540 buf) {
        int count = buf.method_10816();
        EnumSet<Ability> denied = EnumSet.noneOf(Ability.class);
        for (int i = 0; i < count; ++i) {
            Ability ability = Ability.byId(buf.method_19772());
            if (ability == null) continue;
            denied.add(ability);
        }
        return AbilitySet.allBut(denied);
    }

    /*
     * Enabled force condition propagation
     * Lifted jumps to return sites
     */
    public boolean equals(Object o) {
        if (!(o instanceof AbilitySet)) return false;
        AbilitySet other = (AbilitySet)o;
        if (!this.abilities.equals(other.abilities)) return false;
        return true;
    }

    public int hashCode() {
        return this.abilities.hashCode();
    }

    public String toString() {
        return "AbilitySet" + String.valueOf(this.abilities);
    }
}

