/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1657
 *  net.minecraft.class_243
 *  net.minecraft.class_2561
 *  net.minecraft.class_746
 *  org.jetbrains.annotations.Nullable
 */
package fr.skindeep.client.power;

import fr.skindeep.client.Hud;
import fr.skindeep.client.KeyBindings;
import fr.skindeep.client.form.Forms;
import fr.skindeep.client.form.PlayerForm;
import fr.skindeep.network.SkinDeepNetwork;
import fr.skindeep.network.Transfer;
import fr.skindeep.network.TransferArrivalPayload;
import fr.skindeep.power.SwarmSqueeze;
import fr.skindeep.power.SwarmTransfer;
import net.minecraft.class_1657;
import net.minecraft.class_243;
import net.minecraft.class_2561;
import net.minecraft.class_746;
import org.jetbrains.annotations.Nullable;

final class TransferAim {
    private Stage stage = Stage.IDLE;
    @Nullable
    private Transfer traveling;
    private boolean arrivalSent;
    private int waitTicks;
    private int serial;

    TransferAim() {
    }

    boolean aiming() {
        return this.stage == Stage.AIMING;
    }

    boolean traveling() {
        return this.stage == Stage.TRAVELING;
    }

    @Nullable
    Transfer active() {
        return this.traveling;
    }

    void press(class_746 player, boolean ready) {
        switch (this.stage.ordinal()) {
            case 0: {
                if (!ready) {
                    Hud.actionBar((class_1657)player, (class_2561)class_2561.method_43471((String)"skindeep.msg.transfer_needs_swarm"));
                    break;
                }
                if (!TransferAim.serverHasMod()) {
                    Hud.actionBar((class_1657)player, (class_2561)class_2561.method_43471((String)"skindeep.msg.transfer_no_server"));
                    break;
                }
                this.stage = Stage.AIMING;
                Hud.actionBar((class_1657)player, (class_2561)class_2561.method_43469((String)"skindeep.msg.transfer_aim", (Object[])new Object[]{KeyBindings.TRANSFER.method_16007()}));
                break;
            }
            case 1: {
                class_243 target = SwarmTransfer.findDestination((class_1657)player, 1.0f);
                if (!ready) {
                    this.stage = Stage.IDLE;
                    break;
                }
                if (target == null) {
                    Hud.actionBar((class_1657)player, (class_2561)class_2561.method_43471((String)"skindeep.msg.transfer_no_target"));
                    break;
                }
                this.traveling = new Transfer(target.field_1352, target.field_1351, target.field_1350, ++this.serial);
                this.arrivalSent = false;
                this.waitTicks = 0;
                this.stage = Stage.TRAVELING;
                break;
            }
        }
    }

    void squeeze(SwarmSqueeze.Squeeze squeeze) {
        if (this.stage == Stage.TRAVELING) {
            return;
        }
        class_243 feet = squeeze.feet();
        this.traveling = new Transfer(feet.field_1352, feet.field_1351, feet.field_1350, ++this.serial, squeeze.passage());
        this.arrivalSent = false;
        this.waitTicks = 0;
        this.stage = Stage.TRAVELING;
    }

    boolean cancelAim() {
        if (this.stage != Stage.AIMING) {
            return false;
        }
        this.stage = Stage.IDLE;
        return true;
    }

    @Nullable
    class_243 preview(class_746 player, float partialTick) {
        return this.stage == Stage.AIMING ? SwarmTransfer.findDestination((class_1657)player, partialTick) : null;
    }

    void tick(class_746 player, boolean ready) {
        if (this.stage == Stage.AIMING && !ready) {
            this.stage = Stage.IDLE;
        }
        if (this.stage != Stage.TRAVELING || this.traveling == null) {
            return;
        }
        player.method_18800(0.0, Math.min(0.0, player.method_18798().field_1351), 0.0);
        PlayerForm form = Forms.get(player.method_5628());
        if (!this.arrivalSent) {
            if (form != null && form.transferLanded()) {
                SkinDeepNetwork.sendToServer(new TransferArrivalPayload(this.traveling));
                this.arrivalSent = true;
                this.waitTicks = 0;
            } else if (!(form != null && form.transferStarted(this.traveling.serial()) || ++this.waitTicks <= 60)) {
                this.cancel();
            }
            return;
        }
        if (player.method_73189().method_1025(this.traveling.pos()) < 0.25) {
            this.stage = Stage.IDLE;
            this.traveling = null;
        } else if (++this.waitTicks > 60) {
            Hud.actionBar((class_1657)player, (class_2561)class_2561.method_43471((String)"skindeep.msg.transfer_no_target"));
            this.cancel();
        }
    }

    void cancel() {
        this.stage = Stage.IDLE;
        this.traveling = null;
    }

    private static boolean serverHasMod() {
        return SkinDeepNetwork.serverHasMod();
    }

    private static enum Stage {
        IDLE,
        AIMING,
        TRAVELING;

    }
}

