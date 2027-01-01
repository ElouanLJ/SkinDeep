/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1304
 *  net.minecraft.class_1753
 *  net.minecraft.class_1764
 *  net.minecraft.class_1799
 *  net.minecraft.class_1835
 *  net.minecraft.class_1937
 *  net.minecraft.class_2960
 *  net.minecraft.class_7923
 *  org.jetbrains.annotations.Nullable
 */
package fr.skindeep.power;

import fr.skindeep.network.MobForm;
import fr.skindeep.power.MobTraits;
import java.util.Locale;
import java.util.Map;
import net.minecraft.class_1304;
import net.minecraft.class_1753;
import net.minecraft.class_1764;
import net.minecraft.class_1799;
import net.minecraft.class_1835;
import net.minecraft.class_1937;
import net.minecraft.class_2960;
import net.minecraft.class_7923;
import org.jetbrains.annotations.Nullable;

public enum MobAction {
    TELEPORT(Aim.SPOT, 32.0, 10),
    FIREBALLS(Aim.LOOK, 0.0, 60),
    GHAST_FIREBALL(Aim.LOOK, 0.0, 40),
    WITHER_SKULL(Aim.LOOK, 0.0, 20),
    ARROW(Aim.LOOK, 0.0, 20),
    BOLT(Aim.LOOK, 0.0, 25),
    TRIDENT(Aim.LOOK, 0.0, 40),
    SPIT(Aim.LOOK, 0.0, 40),
    SNOWBALL(Aim.LOOK, 0.0, 20),
    POTION(Aim.LOOK, 0.0, 60),
    WIND_CHARGE(Aim.LOOK, 0.0, 10),
    BULLET(Aim.ENTITY, 32.0, 20),
    EXPLODE(Aim.NONE, 0.0, 40),
    SONIC_BOOM(Aim.LOOK, 0.0, 60),
    FANGS(Aim.LOOK, 0.0, 100),
    BEAM(Aim.ENTITY, 16.0, 60),
    ROAR(Aim.NONE, 0.0, 60),
    RAM(Aim.NONE, 0.0, 60),
    DASH(Aim.NONE, 0.0, 55),
    SWIM_DASH(Aim.NONE, 0.0, 40),
    ROLL_UP(Aim.NONE, 0.0, 10),
    PUFF_UP(Aim.NONE, 0.0, 10),
    INK(Aim.NONE, 0.0, 40),
    INVISIBILITY(Aim.NONE, 0.0, 1200),
    LAY_EGG(Aim.NONE, 0.0, 6000),
    GRAZE(Aim.BLOCK, 4.5, 40),
    DIG(Aim.BLOCK, 4.5, 9600),
    MIMIC(Aim.NONE, 0.0, 20);

    private static final MobAction[] VALUES;
    private static final Map<String, MobAction> BY_MOB;
    public final Aim aim;
    public final double range;
    public final int cooldown;

    private MobAction(Aim aim, double range, int cooldown) {
        this.aim = aim;
        this.range = range;
        this.cooldown = cooldown;
    }

    public String id() {
        return this.name().toLowerCase(Locale.ROOT);
    }

    public boolean toggles() {
        return this == ROLL_UP || this == PUFF_UP;
    }

    @Nullable
    public static MobAction byId(int id) {
        return id >= 0 && id < VALUES.length ? VALUES[id] : null;
    }

    @Nullable
    public static MobAction of(MobForm form, class_1937 level) {
        MobAction action;
        if (MobTraits.of(form.type(), level).teleports()) {
            return TELEPORT;
        }
        class_2960 id = class_7923.field_41177.method_10221(form.type());
        if (id != null && id.method_12836().equals("minecraft") && (action = BY_MOB.get(id.method_12832())) != null) {
            return action;
        }
        class_1799 held = MobAction.held(form);
        if (held.method_7909() instanceof class_1753) {
            return ARROW;
        }
        if (held.method_7909() instanceof class_1764) {
            return BOLT;
        }
        if (held.method_7909() instanceof class_1835) {
            return TRIDENT;
        }
        return null;
    }

    public static class_1799 held(MobForm form) {
        for (MobForm.Equipment item : form.equipment()) {
            if (item.slot() != class_1304.field_6173) continue;
            return item.stack();
        }
        return class_1799.field_8037;
    }

    public static String mobId(MobForm form) {
        class_2960 id = class_7923.field_41177.method_10221(form.type());
        return id != null && id.method_12836().equals("minecraft") ? id.method_12832() : "";
    }

    static {
        VALUES = MobAction.values();
        BY_MOB = Map.ofEntries(Map.entry("blaze", FIREBALLS), Map.entry("ghast", GHAST_FIREBALL), Map.entry("wither", WITHER_SKULL), Map.entry("llama", SPIT), Map.entry("trader_llama", SPIT), Map.entry("snow_golem", SNOWBALL), Map.entry("witch", POTION), Map.entry("breeze", WIND_CHARGE), Map.entry("shulker", BULLET), Map.entry("creeper", EXPLODE), Map.entry("warden", SONIC_BOOM), Map.entry("evoker", FANGS), Map.entry("guardian", BEAM), Map.entry("elder_guardian", BEAM), Map.entry("ravager", ROAR), Map.entry("goat", RAM), Map.entry("camel", DASH), Map.entry("camel_husk", DASH), Map.entry("nautilus", SWIM_DASH), Map.entry("zombie_nautilus", SWIM_DASH), Map.entry("armadillo", ROLL_UP), Map.entry("pufferfish", PUFF_UP), Map.entry("squid", INK), Map.entry("glow_squid", INK), Map.entry("wandering_trader", INVISIBILITY), Map.entry("chicken", LAY_EGG), Map.entry("sheep", GRAZE), Map.entry("sniffer", DIG), Map.entry("parrot", MIMIC));
    }

    public static enum Aim {
        NONE,
        LOOK,
        SPOT,
        BLOCK,
        ENTITY;

    }
}

