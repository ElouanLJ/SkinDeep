/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1297
 *  net.minecraft.class_1309
 *  net.minecraft.class_1657
 *  net.minecraft.class_238
 *  net.minecraft.class_239
 *  net.minecraft.class_239$class_240
 *  net.minecraft.class_243
 *  net.minecraft.class_2561
 *  net.minecraft.class_310
 *  net.minecraft.class_3965
 *  net.minecraft.class_746
 *  org.jetbrains.annotations.Nullable
 */
package fr.skindeep.client.power;

import fr.skindeep.client.Hud;
import fr.skindeep.network.MobActionPayload;
import fr.skindeep.network.MobForm;
import fr.skindeep.network.SkinDeepNetwork;
import fr.skindeep.power.MobAction;
import fr.skindeep.power.MobActions;
import fr.skindeep.power.MobPowers;
import java.util.EnumMap;
import java.util.Map;
import java.util.Optional;
import net.minecraft.class_1297;
import net.minecraft.class_1309;
import net.minecraft.class_1657;
import net.minecraft.class_238;
import net.minecraft.class_239;
import net.minecraft.class_243;
import net.minecraft.class_2561;
import net.minecraft.class_310;
import net.minecraft.class_3965;
import net.minecraft.class_746;
import org.jetbrains.annotations.Nullable;

final class MobActionInput {
    private static final double RAM_SPEED = 0.6;
    private static final double DASH_FORWARD = 1.0;
    private static final double DASH_UP = 0.5;
    private static final double SWIM_DASH = 1.2;
    private static final double INK_PUSH = 0.9;
    private static final int FUSE_GIVE_UP = 80;
    private final Map<MobAction, Long> lastUse = new EnumMap<MobAction, Long>(MobAction.class);
    private boolean pose;
    private long fuseStart = -1L;
    private int ramTicks;
    private class_243 ramDir = class_243.field_1353;
    private int serial = Integer.MIN_VALUE;

    MobActionInput() {
    }

    boolean pose() {
        return this.pose;
    }

    /*
     * Unable to fully structure code
     */
    boolean tryUse(class_746 player) {
        action = MobActions.allowed((class_1657)player);
        if (action == null) {
            return false;
        }
        if (this.fuseStart >= 0L) {
            return true;
        }
        now = player.method_73183().method_75260();
        last = this.lastUse.get((Object)action);
        v0 = skip = player.method_68878() != false && action.cooldown > 1200;
        if (last != null && now - last < (long)action.cooldown && !skip) {
            if (action.cooldown >= 200) {
                Hud.actionBar((class_1657)player, (class_2561)class_2561.method_43469((String)"skindeep.msg.mob_action_cooldown", (Object[])new Object[]{class_2561.method_43471((String)("skindeep.mob_action." + action.id())), ((long)action.cooldown - (now - last) + 19L) / 20L}));
            }
            return true;
        }
        target = player.method_33571();
        entityId = -1;
        switch (1.$SwitchMap$fr$skindeep$power$MobAction$Aim[action.aim.ordinal()]) {
            case 1: {
                spot = MobPowers.teleportSpot((class_1657)player, player.method_5745(action.range, 1.0f, false));
                if (spot == null) {
                    Hud.actionBar((class_1657)player, (class_2561)class_2561.method_43471((String)"skindeep.msg.teleport_nowhere"));
                    return true;
                }
                target = spot;
                break;
            }
            case 2: {
                hit = player.method_5745(action.range, 1.0f, false);
                if (!(hit instanceof class_3965)) ** GOTO lbl28
                block = (class_3965)hit;
                if (hit.method_17783() != class_239.class_240.field_1333) ** GOTO lbl30
lbl28:
                // 2 sources

                Hud.actionBar((class_1657)player, (class_2561)class_2561.method_43471((String)"skindeep.msg.mob_action_no_block"));
                return true;
lbl30:
                // 1 sources

                face = block.method_17780();
                target = block.method_17784().method_1023((double)face.method_10148() * 0.05, (double)face.method_10164() * 0.05, (double)face.method_10165() * 0.05);
                break;
            }
            case 3: {
                aimed = MobActionInput.aimedEntity(player, action.range);
                if (aimed == null) {
                    Hud.actionBar((class_1657)player, (class_2561)class_2561.method_43471((String)"skindeep.msg.mob_action_no_target"));
                    return true;
                }
                entityId = aimed.method_5628();
                break;
            }
        }
        if (!this.startOwnPart(player, action)) {
            return true;
        }
        this.lastUse.put(action, now);
        SkinDeepNetwork.sendToServer(new MobActionPayload(action.ordinal(), target, entityId));
        return true;
    }

    private boolean startOwnPart(class_746 player, MobAction action) {
        class_243 look = player.method_5720();
        class_243 flat = new class_243(look.field_1352, 0.0, look.field_1350);
        flat = flat.method_1027() > 1.0E-6 ? flat.method_1029() : class_243.field_1353;
        switch (action) {
            case DASH: {
                if (!player.method_24828()) {
                    return false;
                }
                player.method_18800(flat.field_1352 * 1.0, 0.5, flat.field_1350 * 1.0);
                break;
            }
            case SWIM_DASH: {
                if (!player.method_5799()) {
                    Hud.actionBar((class_1657)player, (class_2561)class_2561.method_43471((String)"skindeep.msg.mob_action_needs_water"));
                    return false;
                }
                player.method_18799(look.method_1021(1.2));
                break;
            }
            case INK: {
                if (!player.method_5799()) break;
                player.method_18799(player.method_18798().method_1019(look.method_1021(0.9)));
                break;
            }
            case RAM: {
                this.ramDir = flat;
                this.ramTicks = 14;
                break;
            }
            case ROLL_UP: 
            case PUFF_UP: {
                this.pose = !this.pose;
                break;
            }
            case EXPLODE: {
                this.pose = true;
                this.fuseStart = player.method_73183().method_75260();
                break;
            }
        }
        return true;
    }

    void tick(class_310 mc, class_746 player, @Nullable MobForm form) {
        int now;
        int n = now = form != null ? form.serial() : Integer.MIN_VALUE;
        if (now != this.serial) {
            this.serial = now;
            this.pose = false;
            this.fuseStart = -1L;
            this.ramTicks = 0;
        }
        if (form == null) {
            return;
        }
        if (this.ramTicks > 0) {
            --this.ramTicks;
            if (player.field_5976) {
                this.ramTicks = 0;
            } else {
                player.method_18800(this.ramDir.field_1352 * 0.6, player.method_18798().field_1351, this.ramDir.field_1350 * 0.6);
            }
        }
        if (this.pose && MobActions.allowed((class_1657)player) == MobAction.ROLL_UP && (mc.field_1690.field_1894.method_1434() || mc.field_1690.field_1881.method_1434() || mc.field_1690.field_1913.method_1434() || mc.field_1690.field_1849.method_1434() || mc.field_1690.field_1903.method_1434())) {
            this.pose = false;
            SkinDeepNetwork.sendToServer(new MobActionPayload(MobAction.ROLL_UP.ordinal(), player.method_33571(), -1));
        }
        if (this.fuseStart >= 0L && player.method_73183().method_75260() - this.fuseStart > 80L) {
            this.fuseStart = -1L;
            this.pose = false;
        }
    }

    boolean exploded(class_746 player, class_243 at) {
        if (this.fuseStart < 0L || player.method_73189().method_1022(at) > 1.5) {
            return false;
        }
        this.fuseStart = -1L;
        this.pose = false;
        return true;
    }

    boolean ramming() {
        return this.ramTicks > 0;
    }

    @Nullable
    static class_1297 aimedEntity(class_746 player, double range) {
        class_243 from = player.method_33571();
        class_243 to = from.method_1019(player.method_5720().method_1021(range));
        class_239 block = player.method_5745(range, 1.0f, false);
        double reach = block.method_17783() == class_239.class_240.field_1333 ? range : block.method_17784().method_1022(from);
        class_1297 best = null;
        for (class_1297 entity : player.method_73183().method_8333((class_1297)player, new class_238(from, to).method_1014(1.0), e -> e instanceof class_1309 && e.method_5805() && !e.method_7325())) {
            double distance;
            Optional hit = entity.method_5829().method_1014(0.3).method_992(from, to);
            if (hit.isEmpty() || !((distance = ((class_243)hit.get()).method_1022(from)) <= reach)) continue;
            reach = distance;
            best = entity;
        }
        return best;
    }
}

