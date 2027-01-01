/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.Gson
 *  com.google.gson.GsonBuilder
 *  com.google.gson.JsonArray
 *  com.google.gson.JsonElement
 *  com.google.gson.JsonObject
 *  net.minecraft.class_1299
 *  net.minecraft.class_2561
 *  net.minecraft.class_3222
 *  net.minecraft.class_5218
 *  net.minecraft.class_5250
 *  net.minecraft.class_7923
 *  net.minecraft.server.MinecraftServer
 *  org.jetbrains.annotations.Nullable
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 */
package fr.skindeep.server;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import fr.skindeep.ability.Ability;
import fr.skindeep.ability.AbilityGate;
import fr.skindeep.ability.SkillTree;
import fr.skindeep.network.BuySkillPayload;
import fr.skindeep.network.PowerState;
import fr.skindeep.network.SkillsPayload;
import fr.skindeep.network.SkinDeepNetwork;
import fr.skindeep.server.AbilityRules;
import fr.skindeep.server.PlayerAbilities;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.class_1299;
import net.minecraft.class_2561;
import net.minecraft.class_3222;
import net.minecraft.class_5218;
import net.minecraft.class_5250;
import net.minecraft.class_7923;
import net.minecraft.server.MinecraftServer;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class SkillProgress
implements AbilityGate {
    public static final SkillProgress INSTANCE = new SkillProgress();
    private static final Logger LOGGER = LoggerFactory.getLogger((String)"skindeep");
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final String FILE = "skindeep-skills.json";
    private MinecraftServer server;
    private final Map<UUID, Set<Ability>> owned = new HashMap<UUID, Set<Ability>>();
    private final Map<UUID, Set<String>> forms = new HashMap<UUID, Set<String>>();
    private final Map<UUID, SkillsPayload> sent = new ConcurrentHashMap<UUID, SkillsPayload>();

    private SkillProgress() {
    }

    public static boolean applies(class_3222 player) {
        return AbilityRules.INSTANCE.skillTree(AbilityRules.serverOf(player)) && !player.method_68878() && !player.method_7325();
    }

    @Override
    public boolean allows(class_3222 player, Ability ability) {
        if (!SkillTree.isSkill(ability) || !SkillProgress.applies(player)) {
            return true;
        }
        return this.owned(player).contains((Object)ability);
    }

    public Set<Ability> owned(class_3222 player) {
        this.load(AbilityRules.serverOf(player));
        return this.owned.computeIfAbsent(player.method_5667(), id -> EnumSet.noneOf(Ability.class));
    }

    public Set<String> forms(class_3222 player) {
        this.load(AbilityRules.serverOf(player));
        return this.forms.computeIfAbsent(player.method_5667(), id -> new TreeSet());
    }

    public static boolean mayImitate(class_3222 player, class_1299<?> type) {
        return !SkillProgress.applies(player) || INSTANCE.forms(player).contains(SkillProgress.formId(type));
    }

    public static PowerState restrictForm(class_3222 player, PowerState state) {
        if (state.mob() == null || SkillProgress.mayImitate(player, state.mob().type())) {
            return state;
        }
        return new PowerState(state.swarm(), state.transfer(), state.cube(), state.disguise(), null, state.boat(), state.climb(), state.carry(), state.smother(), false, state.arm());
    }

    public static String formId(class_1299<?> type) {
        return class_7923.field_41177.method_10221(type).toString();
    }

    public static void onSmothered(class_3222 player, class_1299<?> type) {
        if (!INSTANCE.learn(player, Set.of(SkillProgress.formId(type)))) {
            return;
        }
        LOGGER.info("{} learned the form of {}", (Object)player.method_5477().getString(), (Object)SkillProgress.formId(type));
        if (AbilityRules.INSTANCE.skillTree(AbilityRules.serverOf(player))) {
            class_5250 message = class_2561.method_43469((String)"skindeep.msg.form_learned", (Object[])new Object[]{type.method_5897()});
            player.method_7353((class_2561)message, true);
        }
    }

    public boolean learn(class_3222 player, Set<String> ids) {
        if (!this.forms(player).addAll(ids)) {
            return false;
        }
        this.changed(player);
        return true;
    }

    public void forget(class_3222 player, @Nullable Set<String> ids) {
        if (ids == null) {
            this.forms(player).clear();
        } else {
            this.forms(player).removeAll(ids);
        }
        this.changed(player);
    }

    public static void onBuy(class_3222 player, BuySkillPayload payload) {
        Ability skill = Ability.byId(payload.skill());
        String refused = INSTANCE.buy(player, skill);
        if (refused != null) {
            LOGGER.info("{} could not buy the skill {}: {}", new Object[]{player.method_5477().getString(), payload.skill(), refused});
            SkillProgress.INSTANCE.sent.remove(player.method_5667());
            SkillProgress.sync(player);
        }
    }

    private String buy(class_3222 player, Ability skill) {
        if (skill == null || !SkillTree.isSkill(skill)) {
            return "not a skill";
        }
        if (!SkillProgress.applies(player)) {
            return "the skill tree does not apply (off, or not in survival)";
        }
        Set<Ability> owned = this.owned(player);
        if (!SkillTree.buyable(skill, owned)) {
            return "already owned, or a skill it needs is missing";
        }
        MinecraftServer server = AbilityRules.serverOf(player);
        if (!AbilityRules.isAdmin(player) && !AbilityRules.INSTANCE.rules(server).usable(skill)) {
            return "turned off by the admins";
        }
        int cost = SkillTree.cost(skill, owned);
        if (player.field_7520 < cost) {
            return "needs " + cost + " levels, has " + player.field_7520;
        }
        player.method_7316(-cost);
        owned.add(skill);
        LOGGER.info("{} bought the skill {} for {} levels", new Object[]{player.method_5477().getString(), skill.id(), cost});
        this.changed(player);
        return null;
    }

    public void grant(class_3222 player, Set<Ability> skills) {
        Set<Ability> owned = this.owned(player);
        Iterator<Ability> iterator = skills.iterator();
        while (iterator.hasNext()) {
            Ability skill;
            Ability s = skill = iterator.next();
            while (s != null) {
                owned.add(s);
                s = SkillTree.prerequisite(s);
            }
            if (skill.requires() == null || !SkillTree.isSkill(skill.requires())) continue;
            owned.add(skill.requires());
        }
        this.changed(player);
    }

    public void revoke(class_3222 player, Set<Ability> skills) {
        Set<Ability> owned = this.owned(player);
        owned.removeAll(skills);
        boolean removed = true;
        while (removed) {
            removed = owned.removeIf(skill -> SkillTree.missing(skill, owned) != null);
        }
        this.changed(player);
    }

    private void changed(class_3222 player) {
        this.save(AbilityRules.serverOf(player));
        PlayerAbilities.refresh(player);
    }

    public static void sync(class_3222 player) {
        SkillsPayload now = new SkillsPayload(AbilityRules.INSTANCE.skillTree(AbilityRules.serverOf(player)), SkillProgress.copy(INSTANCE.owned(player)), new TreeSet<String>(INSTANCE.forms(player)));
        if (now.equals(SkillProgress.INSTANCE.sent.get(player.method_5667()))) {
            return;
        }
        SkillProgress.INSTANCE.sent.put(player.method_5667(), now);
        SkinDeepNetwork.sendToPlayer(player, now);
    }

    private static Set<Ability> copy(Set<Ability> owned) {
        EnumSet<Ability> copy = EnumSet.noneOf(Ability.class);
        copy.addAll(owned);
        return copy;
    }

    public static void onLoggedOut(class_3222 player) {
        SkillProgress.INSTANCE.sent.remove(player.method_5667());
    }

    private void load(MinecraftServer server) {
        if (this.server == server) {
            return;
        }
        this.server = server;
        this.owned.clear();
        this.forms.clear();
        this.sent.clear();
        Path path = SkillProgress.path(server);
        if (!Files.isRegularFile(path, new LinkOption[0])) {
            return;
        }
        try {
            JsonObject players;
            JsonObject json = (JsonObject)GSON.fromJson(Files.readString(path, StandardCharsets.UTF_8), JsonObject.class);
            JsonObject jsonObject = players = json != null ? json.getAsJsonObject("players") : null;
            if (players == null) {
                return;
            }
            for (Map.Entry entry : players.entrySet()) {
                EnumSet<Ability> skills = EnumSet.noneOf(Ability.class);
                for (JsonElement id : ((JsonElement)entry.getValue()).getAsJsonArray()) {
                    Ability ability = Ability.byId(id.getAsString());
                    if (ability != null && SkillTree.isSkill(ability)) {
                        skills.add(ability);
                        continue;
                    }
                    LOGGER.warn("Unknown skill '{}' in {}", (Object)id.getAsString(), (Object)FILE);
                }
                this.owned.put(UUID.fromString((String)entry.getKey()), skills);
            }
            JsonObject mobs = json.getAsJsonObject("forms");
            if (mobs != null) {
                for (Map.Entry entry : mobs.entrySet()) {
                    TreeSet<String> learned = new TreeSet<String>();
                    for (JsonElement id : ((JsonElement)entry.getValue()).getAsJsonArray()) {
                        learned.add(id.getAsString());
                    }
                    this.forms.put(UUID.fromString((String)entry.getKey()), learned);
                }
            }
        }
        catch (IOException | RuntimeException e) {
            LOGGER.error("Could not read {}, every player starts with no skill", (Object)path, (Object)e);
        }
    }

    private void save(MinecraftServer server) {
        JsonObject players = new JsonObject();
        for (Map.Entry<UUID, Set<Ability>> entry : this.owned.entrySet()) {
            if (entry.getValue().isEmpty()) continue;
            JsonArray jsonArray = new JsonArray();
            for (Ability ability : (Set)entry.getValue()) {
                jsonArray.add(ability.id());
            }
            players.add(((UUID)entry.getKey()).toString(), (JsonElement)jsonArray);
        }
        JsonObject learned = new JsonObject();
        for (Map.Entry entry : this.forms.entrySet()) {
            if (((Set)entry.getValue()).isEmpty()) continue;
            JsonArray ids = new JsonArray();
            for (String id : (Set)entry.getValue()) {
                ids.add(id);
            }
            learned.add(((UUID)entry.getKey()).toString(), (JsonElement)ids);
        }
        JsonObject json = new JsonObject();
        json.add("players", (JsonElement)players);
        json.add("forms", (JsonElement)learned);
        try {
            Files.writeString(SkillProgress.path(server), (CharSequence)GSON.toJson((JsonElement)json), StandardCharsets.UTF_8, new OpenOption[0]);
        }
        catch (IOException iOException) {
            LOGGER.error("Could not save {}", (Object)FILE, (Object)iOException);
        }
    }

    private static Path path(MinecraftServer server) {
        return server.method_27050(class_5218.field_24188).resolve(FILE);
    }
}

