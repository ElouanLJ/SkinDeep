/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.fabricmc.api.ClientModInitializer
 *  net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents
 *  net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper
 *  net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents
 *  net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking
 *  net.minecraft.class_2960
 *  net.minecraft.class_304
 *  net.minecraft.class_304$class_11900
 *  net.minecraft.class_8710
 *  net.minecraft.class_8710$class_9154
 */
package fr.skindeep.platform.fabric;

import fr.skindeep.client.ClientEvents;
import fr.skindeep.client.KeyBindings;
import fr.skindeep.client.SkinDeepClient;
import fr.skindeep.network.AbilityRulesPayload;
import fr.skindeep.network.ModPayload;
import fr.skindeep.network.PlayerAbilitiesPayload;
import fr.skindeep.network.PlayerPowerPayload;
import fr.skindeep.network.PowerStatePayload;
import fr.skindeep.network.SkillsPayload;
import fr.skindeep.network.SkinDeepNetwork;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.class_2960;
import net.minecraft.class_304;
import net.minecraft.class_8710;

public final class SkinDeepFabricClient
implements ClientModInitializer {
    public void onInitializeClient() {
        class_304.class_11900.method_74698((class_2960)KeyBindings.CATEGORY.comp_4879());
        for (class_304 key : KeyBindings.ALL) {
            KeyBindingHelper.registerKeyBinding((class_304)key);
        }
        SkinDeepNetwork.setClientTransport(new ClientTransport());
        SkinDeepFabricClient.receive(PlayerPowerPayload.TYPE);
        SkinDeepFabricClient.receive(PlayerAbilitiesPayload.TYPE);
        SkinDeepFabricClient.receive(AbilityRulesPayload.TYPE);
        SkinDeepFabricClient.receive(SkillsPayload.TYPE);
        SkinDeepClient.init();
        ClientTickEvents.START_CLIENT_TICK.register(client -> ClientEvents.onClientTickStart());
        ClientTickEvents.END_CLIENT_TICK.register(client -> ClientEvents.onClientTickEnd());
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> ClientEvents.onLoggingOut());
    }

    private static <T extends class_8710> void receive(class_8710.class_9154<T> type) {
        ClientPlayNetworking.registerGlobalReceiver(type, (payload, context) -> SkinDeepNetwork.handle((ModPayload)payload));
    }

    private static final class ClientTransport
    implements SkinDeepNetwork.ClientTransport {
        private ClientTransport() {
        }

        @Override
        public boolean serverHasMod() {
            return ClientPlayNetworking.canSend(PowerStatePayload.TYPE);
        }

        @Override
        public void send(ModPayload payload) {
            ClientPlayNetworking.send((class_8710)((class_8710)payload));
        }
    }
}

