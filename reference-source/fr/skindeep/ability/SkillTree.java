/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.jetbrains.annotations.Nullable
 */
package fr.skindeep.ability;

import fr.skindeep.ability.Ability;
import java.util.ArrayList;
import java.util.Collection;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import org.jetbrains.annotations.Nullable;

public final class SkillTree {
    public static final int BRANCH_STEP = 2;
    public static final int MAX_COST = 30;
    private static final Map<Ability, Integer> BASE = new EnumMap<Ability, Integer>(Ability.class);

    private SkillTree() {
    }

    public static boolean isSkill(Ability ability) {
        return ability != Ability.MOD && ability.depth() != 2;
    }

    @Nullable
    public static Branch branchOf(Ability ability) {
        if (!SkillTree.isSkill(ability) || ability == Ability.SWARM) {
            return null;
        }
        for (Ability a = ability; a != null; a = a.parent()) {
            if (a == Ability.MOB) {
                return Branch.MOB;
            }
            if (a.depth() != 2) continue;
            for (Branch branch : Branch.values()) {
                if (branch.root != a) continue;
                return branch;
            }
        }
        return null;
    }

    @Nullable
    public static Ability prerequisite(Ability skill) {
        for (Ability a = skill.parent(); a != null; a = a.parent()) {
            if (!SkillTree.isSkill(a)) continue;
            return a;
        }
        return null;
    }

    public static List<Ability> next(Ability skill) {
        ArrayList<Ability> next = new ArrayList<Ability>();
        for (Ability child : skill.children()) {
            if (!SkillTree.isSkill(child) || SkillTree.prerequisite(child) != skill) continue;
            next.add(child);
        }
        return next;
    }

    public static int baseCost(Ability skill) {
        return BASE.getOrDefault((Object)skill, 10);
    }

    public static int cost(Ability skill, Collection<Ability> owned) {
        Branch branch = SkillTree.branchOf(skill);
        int bought = 0;
        if (branch != null) {
            for (Ability ability : owned) {
                if (ability == skill || SkillTree.branchOf(ability) != branch) continue;
                ++bought;
            }
        }
        return Math.min(30, SkillTree.baseCost(skill) + 2 * bought);
    }

    @Nullable
    public static Ability missing(Ability skill, Collection<Ability> owned) {
        Ability prerequisite = SkillTree.prerequisite(skill);
        if (prerequisite != null && !owned.contains((Object)prerequisite)) {
            return prerequisite;
        }
        Ability required = skill.requires();
        if (required != null && SkillTree.isSkill(required) && !owned.contains((Object)required)) {
            return required;
        }
        return null;
    }

    public static boolean buyable(Ability skill, Collection<Ability> owned) {
        return SkillTree.isSkill(skill) && !owned.contains((Object)skill) && SkillTree.missing(skill, owned) == null;
    }

    public static List<Ability> skills() {
        ArrayList<Ability> skills = new ArrayList<Ability>();
        for (Ability ability : Ability.values()) {
            if (!SkillTree.isSkill(ability)) continue;
            skills.add(ability);
        }
        return skills;
    }

    static {
        BASE.put(Ability.SWARM, 3);
        BASE.put(Ability.CUBE, 4);
        BASE.put(Ability.BOAT, 6);
        BASE.put(Ability.BLOCK, 6);
        BASE.put(Ability.WATER_SOURCE, 8);
        BASE.put(Ability.WINGS, 6);
        BASE.put(Ability.ASCENSION, 4);
        BASE.put(Ability.MOB, 10);
        BASE.put(Ability.MOB_SPEED, 5);
        BASE.put(Ability.MOB_SWIM, 6);
        BASE.put(Ability.MOB_CLIMB, 7);
        BASE.put(Ability.MOB_RESIST, 8);
        BASE.put(Ability.MOB_DISGUISE, 8);
        BASE.put(Ability.MOB_FLIGHT, 12);
        BASE.put(Ability.MOB_SPECIAL, 14);
        BASE.put(Ability.SQUEEZE, 5);
        BASE.put(Ability.CLIMB, 8);
        BASE.put(Ability.TRANSFER, 12);
        BASE.put(Ability.CARRY_BLOCK, 8);
        BASE.put(Ability.CARRY_WATER, 10);
        BASE.put(Ability.SMOTHER, 12);
        BASE.put(Ability.TOOL_ARM, 12);
        BASE.put(Ability.FALLS, 5);
        BASE.put(Ability.PROJECTILES, 10);
        BASE.put(Ability.EXPLOSIONS, 12);
    }

    public static enum Branch {
        FORMS(Ability.FORMS),
        MOB(Ability.MOB),
        MOVEMENT(Ability.MOVEMENT),
        WORLD(Ability.WORLD),
        PROTECTION(Ability.PROTECTION);

        public final Ability root;

        private Branch(Ability root) {
            this.root = root;
        }

        public List<Ability> tops() {
            if (this.root == Ability.MOB) {
                return List.of(Ability.MOB);
            }
            ArrayList<Ability> tops = new ArrayList<Ability>();
            for (Ability child : this.root.children()) {
                if (SkillTree.branchOf(child) != this) continue;
                tops.add(child);
            }
            return tops;
        }

        public List<Ability> skills() {
            ArrayList<Ability> skills = new ArrayList<Ability>();
            for (Ability ability : Ability.values()) {
                if (SkillTree.branchOf(ability) != this) continue;
                skills.add(ability);
            }
            return skills;
        }
    }
}

