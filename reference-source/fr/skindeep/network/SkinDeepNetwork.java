/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_3222
 */
package fr.skindeep.network;

import fr.skindeep.network.BuySkillPayload;
import fr.skindeep.network.EditAbilityRulesPayload;
import fr.skindeep.network.MobActionPayload;
import fr.skindeep.network.ModPayload;
import fr.skindeep.network.PowerStatePayload;
import fr.skindeep.network.TransferArrivalPayload;
import fr.skindeep.power.MobActions;
import fr.skindeep.power.SwarmTransfer;
import fr.skindeep.server.AbilityRules;
import fr.skindeep.server.ServerPowerStates;
import fr.skindeep.server.SkillProgress;
import java.util.function.Consumer;
import net.minecraft.class_3222;

public final class SkinDeepNetwork {
    public static final String VERSION = "9";
    private static Transport transport;
    private static ClientTransport clientTransport;
    private static Consumer<ModPayload> clientReceiver;

    private SkinDeepNetwork() {
    }

    public static void setTransport(Transport loaderTransport) {
        transport = loaderTransport;
    }

    public static void setClientTransport(ClientTransport loaderTransport) {
        clientTransport = loaderTransport;
    }

    public static void setClientReceiver(Consumer<ModPayload> receiver) {
        clientReceiver = receiver;
    }

    public static boolean serverHasMod() {
        return clientTransport != null && clientTransport.serverHasMod();
    }

    public static void sendToServer(ModPayload payload) {
        if (SkinDeepNetwork.serverHasMod()) {
            clientTransport.send(payload);
        }
    }

    public static boolean hasMod(class_3222 player) {
        return transport != null && transport.hasMod(player);
    }

    public static void sendToPlayer(class_3222 player, ModPayload payload) {
        if (SkinDeepNetwork.hasMod(player)) {
            transport.send(player, payload);
        }
    }

    public static void sendToLevel(class_3222 about, ModPayload payload, boolean self) {
        for (class_3222 other : about.method_51469().method_18456()) {
            if (!self && other == about) continue;
            SkinDeepNetwork.sendToPlayer(other, payload);
        }
    }

    public static void handle(class_3222 player, ModPayload payload) {
        if (payload instanceof PowerStatePayload) {
            PowerStatePayload state = (PowerStatePayload)payload;
            ServerPowerStates.onPowerState(player, state);
        } else if (payload instanceof TransferArrivalPayload) {
            TransferArrivalPayload arrival = (TransferArrivalPayload)payload;
            SwarmTransfer.onArrival(player, arrival);
        } else if (payload instanceof EditAbilityRulesPayload) {
            EditAbilityRulesPayload edit = (EditAbilityRulesPayload)payload;
            AbilityRules.onEdit(player, edit);
        } else if (payload instanceof MobActionPayload) {
            MobActionPayload action = (MobActionPayload)payload;
            MobActions.onAction(player, action);
        } else if (payload instanceof BuySkillPayload) {
            BuySkillPayload buy = (BuySkillPayload)payload;
            SkillProgress.onBuy(player, buy);
        }
    }

    public static void handle(ModPayload payload) {
        clientReceiver.accept(payload);
    }

    static {
        clientReceiver = payload -> {};
    }

    public static interface Transport {
        public boolean hasMod(class_3222 var1);

        public void send(class_3222 var1, ModPayload var2);
    }

    public static interface ClientTransport {
        public boolean serverHasMod();

        public void send(ModPayload var1);
    }
}

