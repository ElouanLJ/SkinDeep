/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.Gson
 *  com.google.gson.GsonBuilder
 *  com.google.gson.JsonArray
 *  com.google.gson.JsonElement
 *  com.google.gson.JsonObject
 *  net.minecraft.class_12099
 *  net.minecraft.class_3222
 *  net.minecraft.class_5218
 *  net.minecraft.server.MinecraftServer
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
import fr.skindeep.ability.AbilitySet;
import fr.skindeep.network.EditAbilityRulesPayload;
import fr.skindeep.server.PlayerAbilities;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.util.ArrayList;
import net.minecraft.class_12099;
import net.minecraft.class_3222;
import net.minecraft.class_5218;
import net.minecraft.server.MinecraftServer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class AbilityRules
implements AbilityGate {
    public static final AbilityRules INSTANCE = new AbilityRules();
    private static final Logger LOGGER = LoggerFactory.getLogger((String)"skindeep");
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final String FILE = "skindeep-abilities.json";
    private MinecraftServer server;
    private AbilitySet rules = AbilitySet.ALL;
    private boolean skillTree = true;

    private AbilityRules() {
    }

    public static boolean isAdmin(class_3222 player) {
        MinecraftServer server = AbilityRules.serverOf(player);
        return player.method_75004().hasPermission(class_12099.field_63210) || server.method_19466(player.method_72498());
    }

    @Override
    public boolean allows(class_3222 player, Ability ability) {
        return AbilityRules.isAdmin(player) || this.rules(AbilityRules.serverOf(player)).contains(ability);
    }

    public AbilitySet rules(MinecraftServer server) {
        if (this.server != server) {
            this.load(server);
        }
        return this.rules;
    }

    public boolean skillTree(MinecraftServer server) {
        this.rules(server);
        return this.skillTree;
    }

    public void set(MinecraftServer server, AbilitySet newRules) {
        this.set(server, newRules, this.skillTree(server));
    }

    public void set(MinecraftServer server, AbilitySet newRules, boolean newSkillTree) {
        this.rules(server);
        if (newRules.equals(this.rules) && newSkillTree == this.skillTree) {
            return;
        }
        this.rules = newRules;
        this.skillTree = newSkillTree;
        this.save(server);
        PlayerAbilities.refreshAll(server);
    }

    public static void onEdit(class_3222 player, EditAbilityRulesPayload payload) {
        if (!AbilityRules.isAdmin(player)) {
            LOGGER.warn("{} tried to change the Skin Deep ability rules without permission", (Object)player.method_5477().getString());
            return;
        }
        INSTANCE.set(AbilityRules.serverOf(player), payload.rules(), payload.skillTree());
        LOGGER.info("{} changed the Skin Deep ability rules: off = {}, skill tree = {}", new Object[]{player.method_5477().getString(), AbilityRules.INSTANCE.rules.missing().stream().map(Ability::id).toList(), AbilityRules.INSTANCE.skillTree});
    }

    private void load(MinecraftServer server) {
        this.server = server;
        this.rules = AbilitySet.ALL;
        this.skillTree = true;
        Path path = AbilityRules.path(server);
        if (!Files.isRegularFile(path, new LinkOption[0])) {
            return;
        }
        try {
            JsonArray disabled;
            JsonObject json = (JsonObject)GSON.fromJson(Files.readString(path, StandardCharsets.UTF_8), JsonObject.class);
            if (json != null && json.has("skillTree")) {
                this.skillTree = json.get("skillTree").getAsBoolean();
            }
            ArrayList<Ability> off = new ArrayList<Ability>();
            JsonArray jsonArray = disabled = json != null ? json.getAsJsonArray("disabled") : null;
            if (disabled != null) {
                for (JsonElement id : disabled) {
                    Ability ability = Ability.byId(id.getAsString());
                    if (ability != null) {
                        off.add(ability);
                        continue;
                    }
                    LOGGER.warn("Unknown ability '{}' in {}", (Object)id.getAsString(), (Object)FILE);
                }
            }
            this.rules = AbilitySet.allBut(off);
        }
        catch (IOException | RuntimeException e) {
            LOGGER.error("Could not read {}, every ability stays on", (Object)path, (Object)e);
        }
    }

    private void save(MinecraftServer server) {
        JsonObject json = new JsonObject();
        JsonArray disabled = new JsonArray();
        for (Ability ability : this.rules.missing()) {
            disabled.add(ability.id());
        }
        json.add("disabled", (JsonElement)disabled);
        json.addProperty("skillTree", Boolean.valueOf(this.skillTree));
        try {
            Files.writeString(AbilityRules.path(server), (CharSequence)GSON.toJson((JsonElement)json), StandardCharsets.UTF_8, new OpenOption[0]);
        }
        catch (IOException e) {
            LOGGER.error("Could not save {}", (Object)FILE, (Object)e);
        }
    }

    private static Path path(MinecraftServer server) {
        return server.method_27050(class_5218.field_24188).resolve(FILE);
    }

    static MinecraftServer serverOf(class_3222 player) {
        return player.method_51469().method_8503();
    }
}

