/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1297
 *  net.minecraft.class_1657
 *  net.minecraft.class_1690
 *  net.minecraft.class_1922
 *  net.minecraft.class_243
 *  net.minecraft.class_310
 *  net.minecraft.class_4184
 *  net.minecraft.class_746
 */
package fr.skindeep.client.power;

import fr.skindeep.client.form.Forms;
import fr.skindeep.client.form.PlayerForm;
import fr.skindeep.client.swarm.MorphPhase;
import fr.skindeep.mixin.client.CameraAccess;
import fr.skindeep.power.SwarmBoat;
import fr.skindeep.power.WaterWalk;
import net.minecraft.class_1297;
import net.minecraft.class_1657;
import net.minecraft.class_1690;
import net.minecraft.class_1922;
import net.minecraft.class_243;
import net.minecraft.class_310;
import net.minecraft.class_4184;
import net.minecraft.class_746;

public final class BoatRide {
    private static final int BLOCKED_TICKS = 3;
    private static final int COOLDOWN_TICKS = 20;
    private static boolean riding;
    private static boolean asked;
    private static int blocked;
    private static int cooldown;

    private BoatRide() {
    }

    public static boolean asked() {
        return asked;
    }

    static boolean wanted(class_746 player, boolean swarmForm) {
        asked = BoatRide.want(player, swarmForm);
        return asked;
    }

    private static boolean want(class_746 player, boolean swarmForm) {
        if (cooldown > 0) {
            --cooldown;
        }
        if (!swarmForm) {
            return false;
        }
        class_1297 class_12972 = player.method_5854();
        if (class_12972 instanceof class_1690) {
            class_1690 boat = (class_1690)class_12972;
            if (riding || SwarmBoat.isSwarmBoat((class_1297)boat)) {
                boolean forward = player.field_3913.method_20622();
                int n = blocked = boat.field_5976 && forward ? blocked + 1 : 0;
                if (blocked < 3) {
                    return true;
                }
                BoatRide.getOffAshore(player, boat);
                return false;
            }
        }
        blocked = 0;
        PlayerForm form = Forms.get(player.method_5628());
        return cooldown == 0 && WaterWalk.isSeated((class_1657)player) && player.method_24828() && !player.field_5976 && form != null && form.phase() == MorphPhase.SWARM && form.waterBlend() >= 1.0f;
    }

    private static void getOffAshore(class_746 player, class_1690 boat) {
        blocked = 0;
        cooldown = 20;
        double surface = WaterWalk.surfaceNear((class_1922)player.method_73183(), player.method_23317(), player.method_23318(), player.method_23321(), 2.0);
        if (Double.isNaN(surface)) {
            surface = boat.method_23318() + 0.366;
        }
        class_243 velocity = boat.method_18798();
        player.method_5848();
        player.method_5814(player.method_23317(), surface, player.method_23321());
        player.method_22862();
        WaterWalk.seat((class_1657)player);
        player.method_18800(velocity.field_1352, 0.0, velocity.field_1350);
        BoatRide.holdCamera(player);
        riding = false;
    }

    public static boolean boarded(class_746 player, class_1690 boat) {
        if (!asked || riding) {
            return false;
        }
        riding = true;
        boat.method_5803(true);
        float yaw = player.field_6283;
        class_243 step = new class_243(player.method_23317() - player.field_6014, 0.0, player.method_23321() - player.field_5969);
        if (step.method_1027() > 1.0) {
            step = class_243.field_1353;
        }
        boat.method_5814(player.method_23317(), player.method_23318() - 0.366, player.method_23321());
        boat.method_36456(yaw);
        boat.method_22862();
        boat.method_18800(step.field_1352, 0.0, step.field_1350);
        WaterWalk.unseat((class_1657)player);
        double xo = player.field_6014;
        double zo = player.field_5969;
        boat.method_24201((class_1297)player);
        player.field_6283 = player.field_6220 = yaw;
        player.field_6014 = xo;
        player.field_5969 = zo;
        player.field_6036 = player.field_5971 = player.method_23318();
        BoatRide.holdCamera(player);
        return true;
    }

    public static void afterTick(class_310 mc) {
        class_746 player = mc.field_1724;
        if (player != null && !player.method_5765()) {
            riding = false;
        }
    }

    public static boolean riding() {
        return riding;
    }

    private static void holdCamera(class_746 player) {
        class_4184 camera = class_310.method_1551().field_1773.method_19418();
        if (camera.method_19331() != player) {
            return;
        }
        CameraAccess eyes = (CameraAccess)camera;
        eyes.skindeep$setEyeHeight(player.method_5751());
        eyes.skindeep$setEyeHeightOld(player.method_5751());
    }
}

