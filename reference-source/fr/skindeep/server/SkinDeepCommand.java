/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.brigadier.CommandDispatcher
 *  com.mojang.brigadier.arguments.ArgumentType
 *  com.mojang.brigadier.arguments.BoolArgumentType
 *  com.mojang.brigadier.arguments.StringArgumentType
 *  com.mojang.brigadier.builder.LiteralArgumentBuilder
 *  com.mojang.brigadier.builder.RequiredArgumentBuilder
 *  com.mojang.brigadier.context.CommandContext
 *  com.mojang.brigadier.exceptions.CommandSyntaxException
 *  com.mojang.brigadier.suggestion.SuggestionsBuilder
 *  net.minecraft.class_12090
 *  net.minecraft.class_124
 *  net.minecraft.class_1299
 *  net.minecraft.class_1937
 *  net.minecraft.class_2168
 *  net.minecraft.class_2170
 *  net.minecraft.class_2172
 *  net.minecraft.class_2186
 *  net.minecraft.class_2561
 *  net.minecraft.class_3222
 *  net.minecraft.class_5250
 *  net.minecraft.class_7923
 */
package fr.skindeep.server;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import fr.skindeep.ability.Ability;
import fr.skindeep.ability.AbilitySet;
import fr.skindeep.ability.SkillTree;
import fr.skindeep.power.MobTraits;
import fr.skindeep.server.AbilityRules;
import fr.skindeep.server.SkillProgress;
import java.util.Arrays;
import java.util.EnumSet;
import java.util.Set;
import java.util.TreeSet;
import java.util.function.Predicate;
import java.util.stream.Stream;
import net.minecraft.class_12090;
import net.minecraft.class_124;
import net.minecraft.class_1299;
import net.minecraft.class_1937;
import net.minecraft.class_2168;
import net.minecraft.class_2170;
import net.minecraft.class_2172;
import net.minecraft.class_2186;
import net.minecraft.class_2561;
import net.minecraft.class_3222;
import net.minecraft.class_5250;
import net.minecraft.class_7923;

public final class SkinDeepCommand {
    private SkinDeepCommand() {
    }

    public static void register(CommandDispatcher<class_2168> dispatcher) {
        dispatcher.register((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)class_2170.method_9247((String)"skindeep").requires((Predicate)class_2170.method_71774((class_12090)class_2170.field_31839))).then(((LiteralArgumentBuilder)class_2170.method_9247((String)"abilities").executes(context -> SkinDeepCommand.list((class_2168)context.getSource()))).then(class_2170.method_9244((String)"ability", (ArgumentType)StringArgumentType.word()).suggests((context, builder) -> class_2172.method_9264(Arrays.stream(Ability.values()).map(Ability::id), (SuggestionsBuilder)builder)).then(class_2170.method_9244((String)"enabled", (ArgumentType)BoolArgumentType.bool()).executes(SkinDeepCommand::set))))).then(((LiteralArgumentBuilder)class_2170.method_9247((String)"skilltree").executes(context -> SkinDeepCommand.skillTree((class_2168)context.getSource()))).then(class_2170.method_9244((String)"enabled", (ArgumentType)BoolArgumentType.bool()).executes(SkinDeepCommand::setSkillTree)))).then(class_2170.method_9247((String)"skills").then(((RequiredArgumentBuilder)((RequiredArgumentBuilder)class_2170.method_9244((String)"player", (ArgumentType)class_2186.method_9305()).executes(context -> SkinDeepCommand.skills((class_2168)context.getSource(), class_2186.method_9315((CommandContext)context, (String)"player")))).then(class_2170.method_9247((String)"grant").then(SkinDeepCommand.skillArgument(true)))).then(class_2170.method_9247((String)"revoke").then(SkinDeepCommand.skillArgument(false)))))).then(class_2170.method_9247((String)"forms").then(((RequiredArgumentBuilder)((RequiredArgumentBuilder)class_2170.method_9244((String)"player", (ArgumentType)class_2186.method_9305()).executes(context -> SkinDeepCommand.forms((class_2168)context.getSource(), class_2186.method_9315((CommandContext)context, (String)"player")))).then(class_2170.method_9247((String)"learn").then(SkinDeepCommand.formArgument(true)))).then(class_2170.method_9247((String)"forget").then(SkinDeepCommand.formArgument(false))))));
    }

    private static RequiredArgumentBuilder<class_2168, String> formArgument(boolean learn) {
        return (RequiredArgumentBuilder)class_2170.method_9244((String)"mob", (ArgumentType)StringArgumentType.greedyString()).suggests((context, builder) -> class_2172.method_9264(Stream.concat(Stream.of("all"), class_7923.field_41177.method_10220().filter(type -> MobTraits.imitable(type, (class_1937)((class_2168)context.getSource()).method_9225())).map(SkillProgress::formId)), (SuggestionsBuilder)builder)).executes(context -> SkinDeepCommand.changeForms((CommandContext<class_2168>)context, learn));
    }

    private static int forms(class_2168 source, class_3222 player) {
        Set<String> forms = SkillProgress.INSTANCE.forms(player);
        source.method_9226(() -> class_2561.method_43469((String)"skindeep.command.forms.list", (Object[])new Object[]{player.method_5476(), forms.size(), String.join((CharSequence)", ", forms)}), false);
        return 1;
    }

    private static int changeForms(CommandContext<class_2168> context, boolean learn) throws CommandSyntaxException {
        Set<Object> ids;
        class_2168 source = (class_2168)context.getSource();
        class_3222 player = class_2186.method_9315(context, (String)"player");
        String id = StringArgumentType.getString(context, (String)"mob").trim();
        if (id.equals("all")) {
            ids = new TreeSet<String>();
            class_7923.field_41177.method_10220().filter(type -> MobTraits.imitable(type, (class_1937)source.method_9225())).forEach(type -> ids.add(SkillProgress.formId(type)));
        } else {
            Object full = id.contains(":") ? id : "minecraft:" + id;
            class_1299 type2 = class_7923.field_41177.method_10220().filter(arg_0 -> SkinDeepCommand.lambda$changeForms$11((String)full, arg_0)).findFirst().orElse(null);
            if (learn ? type2 == null : type2 == null && !SkillProgress.INSTANCE.forms(player).contains(full)) {
                source.method_9213((class_2561)class_2561.method_43469((String)"skindeep.command.forms.unknown", (Object[])new Object[]{id}));
                return 0;
            }
            if (learn && !MobTraits.imitable(type2, (class_1937)source.method_9225())) {
                source.method_9213((class_2561)class_2561.method_43469((String)"skindeep.command.forms.not_a_mob", (Object[])new Object[]{id}));
                return 0;
            }
            ids = Set.of(full);
        }
        if (learn) {
            SkillProgress.INSTANCE.learn(player, ids);
        } else {
            SkillProgress.INSTANCE.forget(player, id.equals("all") ? null : ids);
        }
        class_5250 what = id.equals("all") ? class_2561.method_43471((String)"skindeep.command.forms.all") : class_2561.method_43470((String)((String)ids.iterator().next()));
        source.method_9226(() -> SkinDeepCommand.lambda$changeForms$12(learn, (class_2561)what, player), true);
        return 1;
    }

    private static RequiredArgumentBuilder<class_2168, String> skillArgument(boolean grant) {
        return (RequiredArgumentBuilder)class_2170.method_9244((String)"skill", (ArgumentType)StringArgumentType.word()).suggests((context, builder) -> class_2172.method_9264(Stream.concat(Stream.of("all"), SkillTree.skills().stream().map(Ability::id)), (SuggestionsBuilder)builder)).executes(context -> SkinDeepCommand.changeSkills((CommandContext<class_2168>)context, grant));
    }

    private static int skillTree(class_2168 source) {
        boolean on = AbilityRules.INSTANCE.skillTree(source.method_9211());
        source.method_9226(() -> class_2561.method_43471((String)(on ? "skindeep.command.skilltree.is_on" : "skindeep.command.skilltree.is_off")), false);
        return 1;
    }

    private static int setSkillTree(CommandContext<class_2168> context) {
        class_2168 source = (class_2168)context.getSource();
        boolean enabled = BoolArgumentType.getBool(context, (String)"enabled");
        AbilityRules.INSTANCE.set(source.method_9211(), AbilityRules.INSTANCE.rules(source.method_9211()), enabled);
        source.method_9226(() -> class_2561.method_43471((String)(enabled ? "skindeep.command.skilltree.on" : "skindeep.command.skilltree.off")), true);
        return 1;
    }

    private static int skills(class_2168 source, class_3222 player) {
        Set<Ability> owned = SkillProgress.INSTANCE.owned(player);
        class_5250 text = class_2561.method_43469((String)"skindeep.command.skills.header", (Object[])new Object[]{player.method_5476(), owned.size(), SkillTree.skills().size()});
        for (Ability skill : SkillTree.skills()) {
            boolean has = owned.contains((Object)skill);
            text.method_10852((class_2561)class_2561.method_43470((String)("\n  " + (has ? "+ " : "- "))).method_27692(has ? class_124.field_1065 : class_124.field_1080)).method_10852((class_2561)class_2561.method_43471((String)skill.nameKey()).method_27692(has ? class_124.field_1065 : class_124.field_1080)).method_10852((class_2561)class_2561.method_43470((String)(" (" + skill.id() + ", " + SkillTree.cost(skill, owned) + ")")).method_27692(class_124.field_1063));
        }
        source.method_9226(() -> text, false);
        return 1;
    }

    private static int changeSkills(CommandContext<class_2168> context, boolean grant) throws CommandSyntaxException {
        class_2168 source = (class_2168)context.getSource();
        class_3222 player = class_2186.method_9315(context, (String)"player");
        String id = StringArgumentType.getString(context, (String)"skill");
        EnumSet<Ability> skills = EnumSet.noneOf(Ability.class);
        if (id.equals("all")) {
            skills.addAll(SkillTree.skills());
        } else {
            Ability skill = Ability.byId(id);
            if (skill == null || !SkillTree.isSkill(skill)) {
                source.method_9213((class_2561)class_2561.method_43469((String)"skindeep.command.skills.unknown", (Object[])new Object[]{id}));
                return 0;
            }
            skills.add(skill);
        }
        if (grant) {
            SkillProgress.INSTANCE.grant(player, skills);
        } else {
            SkillProgress.INSTANCE.revoke(player, skills);
        }
        class_5250 what = id.equals("all") ? class_2561.method_43471((String)"skindeep.command.skills.all") : class_2561.method_43471((String)((Ability)((Object)skills.iterator().next())).nameKey());
        source.method_9226(() -> SkinDeepCommand.lambda$changeSkills$18(grant, (class_2561)what, player), true);
        return 1;
    }

    private static int list(class_2168 source) {
        AbilitySet rules = AbilityRules.INSTANCE.rules(source.method_9211());
        class_5250 text = class_2561.method_43471((String)"skindeep.command.abilities.header");
        for (Ability ability : Ability.values()) {
            boolean on = rules.contains(ability);
            class_124 color = !on ? class_124.field_1061 : (rules.usable(ability) ? class_124.field_1060 : class_124.field_1080);
            text.method_10852((class_2561)class_2561.method_43470((String)("\n" + "  ".repeat(ability.depth()) + (on ? "+ " : "- "))).method_27692(color)).method_10852((class_2561)class_2561.method_43471((String)ability.nameKey()).method_27692(color)).method_10852((class_2561)class_2561.method_43470((String)(" (" + ability.id() + ")")).method_27692(class_124.field_1063));
        }
        source.method_9226(() -> text, false);
        return 1;
    }

    private static int set(CommandContext<class_2168> context) {
        class_2168 source = (class_2168)context.getSource();
        String id = StringArgumentType.getString(context, (String)"ability");
        Ability ability = Ability.byId(id);
        if (ability == null) {
            source.method_9213((class_2561)class_2561.method_43469((String)"skindeep.command.abilities.unknown", (Object[])new Object[]{id}));
            return 0;
        }
        boolean enabled = BoolArgumentType.getBool(context, (String)"enabled");
        AbilityRules.INSTANCE.set(source.method_9211(), AbilityRules.INSTANCE.rules(source.method_9211()).with(ability, enabled));
        source.method_9226(() -> class_2561.method_43469((String)(enabled ? "skindeep.command.abilities.on" : "skindeep.command.abilities.off"), (Object[])new Object[]{class_2561.method_43471((String)ability.nameKey())}), true);
        return 1;
    }

    private static /* synthetic */ class_2561 lambda$changeSkills$18(boolean grant, class_2561 what, class_3222 player) {
        return class_2561.method_43469((String)(grant ? "skindeep.command.skills.granted" : "skindeep.command.skills.revoked"), (Object[])new Object[]{what, player.method_5476()});
    }

    private static /* synthetic */ class_2561 lambda$changeForms$12(boolean learn, class_2561 what, class_3222 player) {
        return class_2561.method_43469((String)(learn ? "skindeep.command.forms.learned" : "skindeep.command.forms.forgotten"), (Object[])new Object[]{what, player.method_5476()});
    }

    private static /* synthetic */ boolean lambda$changeForms$11(String full, class_1299 t) {
        return SkillProgress.formId(t).equals(full);
    }
}

