/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1297
 *  net.minecraft.class_1690
 *  net.minecraft.class_2561
 *  net.minecraft.class_2664
 *  net.minecraft.class_2752
 *  net.minecraft.class_310
 *  net.minecraft.class_634
 *  net.minecraft.class_746
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.Unique
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package fr.skindeep.mixin.client;

import fr.skindeep.client.ClientEvents;
import fr.skindeep.client.power.BoatRide;
import net.minecraft.class_1297;
import net.minecraft.class_1690;
import net.minecraft.class_2561;
import net.minecraft.class_2664;
import net.minecraft.class_2752;
import net.minecraft.class_310;
import net.minecraft.class_634;
import net.minecraft.class_746;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={class_634.class})
public abstract class ClientPacketListenerMixin {
    @Unique
    private float skindeep$yRot;
    @Unique
    private float skindeep$yRotO;
    @Unique
    private float skindeep$yHeadRot;
    @Unique
    private float skindeep$yHeadRotO;
    @Unique
    private boolean skindeep$wasRiding;

    @Inject(method={"method_11080"}, at={@At(value="HEAD")})
    private void skindeep$rememberView(class_2752 packet, CallbackInfo ci) {
        class_746 player = class_310.method_1551().field_1724;
        if (player == null) {
            return;
        }
        this.skindeep$wasRiding = player.method_5765();
        this.skindeep$yRot = player.method_36454();
        this.skindeep$yRotO = player.field_5982;
        this.skindeep$yHeadRot = player.field_6241;
        this.skindeep$yHeadRotO = player.field_6259;
    }

    @Inject(method={"method_11124"}, at={@At(value="TAIL")})
    private void skindeep$explosion(class_2664 packet, CallbackInfo ci) {
        ClientEvents.onExplosion(packet.comp_2883().field_1352, packet.comp_2883().field_1351, packet.comp_2883().field_1350);
    }

    @Inject(method={"method_11080"}, at={@At(value="TAIL")})
    private void skindeep$keepView(class_2752 packet, CallbackInfo ci) {
        class_1690 boat;
        class_746 player;
        class_310 mc;
        block3: {
            block2: {
                class_1297 class_12972;
                mc = class_310.method_1551();
                player = mc.field_1724;
                if (player == null || this.skindeep$wasRiding || !((class_12972 = player.method_5854()) instanceof class_1690)) break block2;
                boat = (class_1690)class_12972;
                if (BoatRide.asked()) break block3;
            }
            return;
        }
        player.method_36456(this.skindeep$yRot);
        player.field_5982 = this.skindeep$yRotO;
        player.method_5847(this.skindeep$yHeadRot);
        player.field_6259 = this.skindeep$yHeadRotO;
        mc.field_1705.method_1758((class_2561)class_2561.method_43473(), false);
        BoatRide.boarded(player, boat);
    }
}

