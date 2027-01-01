/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.jetbrains.annotations.Nullable
 */
package fr.skindeep.ability;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import org.jetbrains.annotations.Nullable;

public enum Ability {
    MOD("mod", null),
    SWARM("swarm", MOD),
    FORMS("forms", SWARM),
    CUBE("cube", FORMS),
    BOAT("boat", FORMS),
    BLOCK("block", FORMS),
    WATER_SOURCE("water_source", FORMS),
    MOB("mob", FORMS),
    MOB_SPEED("mob_speed", MOB),
    MOB_FLIGHT("mob_flight", MOB),
    MOB_CLIMB("mob_climb", MOB),
    MOB_SWIM("mob_swim", MOB),
    MOB_RESIST("mob_resist", MOB),
    MOB_SPECIAL("mob_special", MOB),
    MOB_DISGUISE("mob_disguise", MOB),
    WINGS("wings", FORMS),
    ASCENSION("ascension", WINGS),
    MOVEMENT("movement", SWARM),
    TRANSFER("transfer", MOVEMENT),
    SQUEEZE("squeeze", MOVEMENT),
    CLIMB("climb", MOVEMENT),
    WORLD("world", SWARM),
    CARRY_BLOCK("carry_block", WORLD),
    CARRY_WATER("carry_water", WORLD),
    SMOTHER("smother", WORLD),
    TOOL_ARM("tool_arm", WORLD),
    PROTECTION("protection", SWARM),
    PROJECTILES("projectiles", PROTECTION),
    FALLS("falls", PROTECTION),
    EXPLOSIONS("explosions", PROTECTION);

    private final String id;
    @Nullable
    private final Ability parent;
    @Nullable
    private Ability requires;
    private final List<Ability> children = new ArrayList<Ability>();

    private Ability(String id, Ability parent) {
        this.id = id;
        this.parent = parent;
    }

    public String id() {
        return this.id;
    }

    @Nullable
    public Ability parent() {
        return this.parent;
    }

    @Nullable
    public Ability requires() {
        return this.requires;
    }

    public List<Ability> children() {
        return Collections.unmodifiableList(this.children);
    }

    public int depth() {
        return this.parent == null ? 0 : this.parent.depth() + 1;
    }

    public String nameKey() {
        return "skindeep.ability." + this.id;
    }

    public String descriptionKey() {
        return "skindeep.ability." + this.id + ".desc";
    }

    @Nullable
    public static Ability byId(String id) {
        for (Ability ability : Ability.values()) {
            if (!ability.id.equals(id)) continue;
            return ability;
        }
        return null;
    }

    static {
        for (Ability ability : Ability.values()) {
            if (ability.parent == null) continue;
            ability.parent.children.add(ability);
        }
    }
}

