/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1299
 *  net.minecraft.class_1657
 *  net.minecraft.class_2561
 *  net.minecraft.class_310
 *  net.minecraft.class_746
 *  net.minecraft.class_7923
 *  org.jetbrains.annotations.Nullable
 */
package fr.skindeep.client.ability;

import fr.skindeep.ability.Ability;
import fr.skindeep.ability.AbilitySet;
import fr.skindeep.ability.SkillTree;
import fr.skindeep.client.Hud;
import fr.skindeep.network.AbilityRulesPayload;
import fr.skindeep.network.BuySkillPayload;
import fr.skindeep.network.EditAbilityRulesPayload;
import fr.skindeep.network.PlayerAbilitiesPayload;
import fr.skindeep.network.SkillsPayload;
import fr.skindeep.network.SkinDeepNetwork;
import java.util.Collections;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.class_1299;
import net.minecraft.class_1657;
import net.minecraft.class_2561;
import net.minecraft.class_310;
import net.minecraft.class_746;
import net.minecraft.class_7923;
import org.jetbrains.annotations.Nullable;

public final class ClientAbilities {
    private static final Map<Integer, AbilitySet> PLAYERS = new ConcurrentHashMap<Integer, AbilitySet>();
    private static AbilitySet rules = AbilitySet.ALL;
    private static boolean admin;
    private static boolean skillTree;
    private static Set<Ability> owned;
    private static Set<String> forms;
    private static int skillsVersion;

    private ClientAbilities() {
    }

    public static AbilitySet of(class_1657 player) {
        if (!SkinDeepNetwork.serverHasMod()) {
            return AbilitySet.ALL;
        }
        return PLAYERS.getOrDefault(player.method_5628(), AbilitySet.ALL);
    }

    public static AbilitySet rules() {
        return rules;
    }

    public static boolean admin() {
        return admin && SkinDeepNetwork.serverHasMod();
    }

    public static boolean skillTreeOn() {
        return skillTree && SkinDeepNetwork.serverHasMod();
    }

    public static boolean skillTreeApplies(@Nullable class_1657 player) {
        return player != null && ClientAbilities.skillTreeOn() && !player.method_68878() && !player.method_7325();
    }

    public static Set<Ability> owned() {
        return Collections.unmodifiableSet(owned);
    }

    public static Set<String> forms() {
        return forms;
    }

    public static boolean mayImitate(@Nullable class_1657 player, class_1299<?> type) {
        return !ClientAbilities.skillTreeApplies(player) || forms.contains(class_7923.field_41177.method_10221(type).toString());
    }

    public static int skillsVersion() {
        return skillsVersion;
    }

    public static boolean allowedByRules(Ability skill) {
        return ClientAbilities.admin() || rules.usable(skill);
    }

    public static void onPlayerAbilities(PlayerAbilitiesPayload payload) {
        PLAYERS.put(payload.entityId(), payload.abilities());
    }

    public static void onRules(AbilityRulesPayload payload) {
        rules = payload.rules();
        admin = payload.admin();
        skillTree = payload.skillTree();
    }

    public static void onSkills(SkillsPayload payload) {
        skillTree = payload.enabled();
        owned = EnumSet.noneOf(Ability.class);
        owned.addAll(payload.owned());
        forms = Set.copyOf(payload.forms());
        ++skillsVersion;
    }

    public static void sendRules(AbilitySet newRules, boolean newSkillTree) {
        SkinDeepNetwork.sendToServer(new EditAbilityRulesPayload(newRules, newSkillTree));
    }

    public static void buy(Ability skill) {
        SkinDeepNetwork.sendToServer(new BuySkillPayload(skill.id()));
    }

    public static boolean check(@Nullable class_746 player, Ability ability) {
        if (player == null) {
            return false;
        }
        if (ClientAbilities.of((class_1657)player).usable(ability)) {
            return true;
        }
        Ability locked = ClientAbilities.lockedSkill(player, ability);
        Hud.actionBar((class_1657)player, (class_2561)(locked != null ? class_2561.method_43469((String)"skindeep.msg.ability_locked", (Object[])new Object[]{class_2561.method_43471((String)locked.nameKey())}) : class_2561.method_43469((String)"skindeep.msg.ability_unavailable", (Object[])new Object[]{class_2561.method_43471((String)ability.nameKey())})));
        return false;
    }

    @Nullable
    private static Ability lockedSkill(class_746 player, Ability ability) {
        if (!ClientAbilities.skillTreeApplies((class_1657)player)) {
            return null;
        }
        for (Ability a = ability; a != null; a = a.parent()) {
            if (!SkillTree.isSkill(a) || owned.contains((Object)a)) continue;
            Ability first = a;
            Ability p = SkillTree.prerequisite(a);
            while (p != null) {
                if (!owned.contains((Object)p)) {
                    first = p;
                }
                p = SkillTree.prerequisite(p);
            }
            return first;
        }
        return null;
    }

    public static void reset() {
        PLAYERS.clear();
        rules = AbilitySet.ALL;
        admin = false;
        skillTree = false;
        owned = EnumSet.noneOf(Ability.class);
        forms = Set.of();
        ++skillsVersion;
    }

    public static boolean showAdminButton(class_310 mc) {
        return mc.field_1724 != null && ClientAbilities.admin();
    }

    static {
        owned = EnumSet.noneOf(Ability.class);
        forms = Set.of();
    }
}

