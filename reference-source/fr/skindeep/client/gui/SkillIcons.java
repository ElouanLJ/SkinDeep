/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1792
 *  net.minecraft.class_1799
 *  net.minecraft.class_1802
 *  net.minecraft.class_1935
 */
package fr.skindeep.client.gui;

import fr.skindeep.ability.Ability;
import fr.skindeep.ability.SkillTree;
import java.util.EnumMap;
import java.util.Map;
import net.minecraft.class_1792;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_1935;

final class SkillIcons {
    private static final Map<Ability, class_1799> SKILLS = new EnumMap<Ability, class_1799>(Ability.class);
    private static final Map<SkillTree.Branch, class_1799> BRANCHES = new EnumMap<SkillTree.Branch, class_1799>(SkillTree.Branch.class);

    private SkillIcons() {
    }

    private static void put(Ability ability, class_1792 item) {
        SKILLS.put(ability, new class_1799((class_1935)item));
    }

    static class_1799 of(Ability skill) {
        return SKILLS.getOrDefault((Object)skill, new class_1799((class_1935)class_1802.field_8529));
    }

    static class_1799 of(SkillTree.Branch branch) {
        return BRANCHES.get((Object)branch);
    }

    static {
        SkillIcons.put(Ability.CUBE, class_1802.field_8828);
        SkillIcons.put(Ability.BLOCK, class_1802.field_8270);
        SkillIcons.put(Ability.WATER_SOURCE, class_1802.field_8705);
        SkillIcons.put(Ability.BOAT, class_1802.field_8533);
        SkillIcons.put(Ability.WINGS, class_1802.field_8833);
        SkillIcons.put(Ability.ASCENSION, class_1802.field_8668);
        SkillIcons.put(Ability.MOB, class_1802.field_8681);
        SkillIcons.put(Ability.MOB_SPEED, class_1802.field_8479);
        SkillIcons.put(Ability.MOB_SWIM, class_1802.field_8846);
        SkillIcons.put(Ability.MOB_CLIMB, class_1802.field_8680);
        SkillIcons.put(Ability.MOB_RESIST, class_1802.field_8135);
        SkillIcons.put(Ability.MOB_DISGUISE, class_1802.field_17519);
        SkillIcons.put(Ability.MOB_FLIGHT, class_1802.field_8153);
        SkillIcons.put(Ability.MOB_SPECIAL, class_1802.field_8634);
        SkillIcons.put(Ability.SQUEEZE, class_1802.field_8076);
        SkillIcons.put(Ability.CLIMB, class_1802.field_17523);
        SkillIcons.put(Ability.TRANSFER, class_1802.field_8233);
        SkillIcons.put(Ability.CARRY_BLOCK, class_1802.field_8105);
        SkillIcons.put(Ability.CARRY_WATER, class_1802.field_8554);
        SkillIcons.put(Ability.SMOTHER, class_1802.field_17515);
        SkillIcons.put(Ability.TOOL_ARM, class_1802.field_8377);
        SkillIcons.put(Ability.FALLS, class_1802.field_17528);
        SkillIcons.put(Ability.PROJECTILES, class_1802.field_8107);
        SkillIcons.put(Ability.EXPLOSIONS, class_1802.field_8626);
        BRANCHES.put(SkillTree.Branch.FORMS, new class_1799((class_1935)class_1802.field_8694));
        BRANCHES.put(SkillTree.Branch.MOB, new class_1799((class_1935)class_1802.field_8470));
        BRANCHES.put(SkillTree.Branch.MOVEMENT, new class_1799((class_1935)class_1802.field_8370));
        BRANCHES.put(SkillTree.Branch.WORLD, new class_1799((class_1935)class_1802.field_8895));
        BRANCHES.put(SkillTree.Branch.PROTECTION, new class_1799((class_1935)class_1802.field_8255));
    }
}

