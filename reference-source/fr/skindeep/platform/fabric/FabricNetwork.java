/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry
 *  net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking
 *  net.minecraft.class_3222
 *  net.minecraft.class_8710
 *  net.minecraft.class_8710$class_9154
 *  net.minecraft.class_9129
 *  net.minecraft.class_9139
 */
package fr.skindeep.platform.fabric;

import fr.skindeep.network.AbilityRulesPayload;
import fr.skindeep.network.BuySkillPayload;
import fr.skindeep.network.EditAbilityRulesPayload;
import fr.skindeep.network.MobActionPayload;
import fr.skindeep.network.ModPayload;
import fr.skindeep.network.PlayerAbilitiesPayload;
import fr.skindeep.network.PlayerPowerPayload;
import fr.skindeep.network.PowerStatePayload;
import fr.skindeep.network.SkillsPayload;
import fr.skindeep.network.SkinDeepNetwork;
import fr.skindeep.network.TransferArrivalPayload;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.class_3222;
import net.minecraft.class_8710;
import net.minecraft.class_9129;
import net.minecraft.class_9139;

final class FabricNetwork {
    private FabricNetwork() {
    }

    static void register() {
        FabricNetwork.toServer(PowerStatePayload.TYPE, PowerStatePayload.STREAM_CODEC);
        FabricNetwork.toServer(TransferArrivalPayload.TYPE, TransferArrivalPayload.STREAM_CODEC);
        FabricNetwork.toServer(EditAbilityRulesPayload.TYPE, EditAbilityRulesPayload.STREAM_CODEC);
        FabricNetwork.toServer(MobActionPayload.TYPE, MobActionPayload.STREAM_CODEC);
        PayloadTypeRegistry.playS2C().register(PlayerPowerPayload.TYPE, PlayerPowerPayload.STREAM_CODEC);
        PayloadTypeRegistry.playS2C().register(PlayerAbilitiesPayload.TYPE, PlayerAbilitiesPayload.STREAM_CODEC);
        PayloadTypeRegistry.playS2C().register(AbilityRulesPayload.TYPE, AbilityRulesPayload.STREAM_CODEC);
        FabricNetwork.toServer(BuySkillPayload.TYPE, BuySkillPayload.STREAM_CODEC);
        PayloadTypeRegistry.playS2C().register(SkillsPayload.TYPE, SkillsPayload.STREAM_CODEC);
        SkinDeepNetwork.setTransport(new Transport());
    }

    private static <T extends class_8710> void toServer(class_8710.class_9154<T> type, class_9139<class_9129, T> codec) {
        PayloadTypeRegistry.playC2S().register(type, codec);
        ServerPlayNetworking.registerGlobalReceiver(type, (payload, context) -> SkinDeepNetwork.handle(context.player(), (ModPayload)payload));
    }

    private static final class Transport
    implements SkinDeepNetwork.Transport {
        private Transport() {
        }

        @Override
        public boolean hasMod(class_3222 player) {
            return ServerPlayNetworking.canSend((class_3222)player, PlayerPowerPayload.TYPE);
        }

        @Override
        public void send(class_3222 player, ModPayload payload) {
            ServerPlayNetworking.send((class_3222)player, (class_8710)((class_8710)payload));
        }
    }
}

