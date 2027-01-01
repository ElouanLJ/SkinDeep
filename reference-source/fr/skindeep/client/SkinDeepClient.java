/*
 * Decompiled with CFR 0.152.
 */
package fr.skindeep.client;

import fr.skindeep.ability.Abilities;
import fr.skindeep.client.ability.ClientAbilities;
import fr.skindeep.client.form.Forms;
import fr.skindeep.network.AbilityRulesPayload;
import fr.skindeep.network.ModPayload;
import fr.skindeep.network.PlayerAbilitiesPayload;
import fr.skindeep.network.PlayerPowerPayload;
import fr.skindeep.network.SkillsPayload;
import fr.skindeep.network.SkinDeepNetwork;
import fr.skindeep.power.PowerHitbox;

public final class SkinDeepClient {
    private SkinDeepClient() {
    }

    public static void init() {
        SkinDeepNetwork.setClientReceiver(SkinDeepClient::receive);
        Abilities.setClientLookup(ClientAbilities::of);
        PowerHitbox.setClientState(player -> SkinDeepNetwork.serverHasMod() ? Forms.stateOf(player) : null);
    }

    private static void receive(ModPayload payload) {
        if (payload instanceof PlayerPowerPayload) {
            PlayerPowerPayload power = (PlayerPowerPayload)payload;
            Forms.setWanted(power.entityId(), power.state());
        } else if (payload instanceof PlayerAbilitiesPayload) {
            PlayerAbilitiesPayload abilities = (PlayerAbilitiesPayload)payload;
            ClientAbilities.onPlayerAbilities(abilities);
        } else if (payload instanceof AbilityRulesPayload) {
            AbilityRulesPayload rules = (AbilityRulesPayload)payload;
            ClientAbilities.onRules(rules);
        } else if (payload instanceof SkillsPayload) {
            SkillsPayload skills = (SkillsPayload)payload;
            ClientAbilities.onSkills(skills);
        }
    }
}

