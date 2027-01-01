/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1297
 *  net.minecraft.class_1304
 *  net.minecraft.class_1671
 *  net.minecraft.class_1799
 *  net.minecraft.class_238
 *  net.minecraft.class_243
 *  net.minecraft.class_3532
 *  net.minecraft.class_4050
 *  net.minecraft.class_742
 *  net.minecraft.class_9334
 */
package fr.skindeep.client.form;

import fr.skindeep.client.form.AscensionStages;
import fr.skindeep.client.swarm.Swarm;
import fr.skindeep.client.swarm.WingPose;
import net.minecraft.class_1297;
import net.minecraft.class_1304;
import net.minecraft.class_1671;
import net.minecraft.class_1799;
import net.minecraft.class_238;
import net.minecraft.class_243;
import net.minecraft.class_3532;
import net.minecraft.class_4050;
import net.minecraft.class_742;
import net.minecraft.class_9334;

public final class WingStages {
    private static final float SHOULDER_HEIGHT = 1.25f;
    private static final float BACK_DEPTH = 0.13f;
    private final WingPose pose = new WingPose();
    private float blend;
    private float spread = 0.06f;
    private float airWeight;
    private float glideWeight;
    private float bank;
    private float fingers;
    private float tuck;
    private float flare;
    private float lastYaw = Float.NaN;
    private float flareHold;
    private float beatAge = Float.MAX_VALUE;
    private float beatStrength;
    private boolean beatWave;
    private boolean wasGliding;
    private int lastRocket = -1;

    public void update(class_742 player, boolean swarmOn, boolean bodyFree, float partialTick, float dt, float time, float velX, float velZ, AscensionStages ascension) {
        float beatWeight;
        boolean want = swarmOn && bodyFree && WingStages.wearsElytra(player) && WingStages.poseAllows(player);
        this.blend = want ? Math.min(1.0f, this.blend + dt / 1.3f) : Math.max(0.0f, this.blend - dt / 0.35f);
        this.blend = Math.min(this.blend, ascension.wingAllowance());
        boolean gliding = player.method_6128();
        boolean tookOff = gliding && !this.wasGliding;
        boolean landed = this.wasGliding && !gliding;
        this.wasGliding = gliding;
        float yaw = player.method_5705(partialTick);
        float turn = Float.isNaN(this.lastYaw) || dt <= 0.0f ? 0.0f : class_3532.method_15393((float)(yaw - this.lastYaw)) / dt;
        this.lastYaw = yaw;
        if (this.blend <= 0.0f) {
            this.spread = 0.06f;
            this.flareHold = 0.0f;
            this.flare = 0.0f;
            this.tuck = 0.0f;
            this.fingers = 0.0f;
            this.bank = 0.0f;
            this.beatAge = Float.MAX_VALUE;
            return;
        }
        this.backFrame(player, partialTick, velX, velZ);
        boolean airborne = !gliding && !player.method_24828() && !player.method_5765();
        float ease = 1.0f - (float)Math.exp(-dt * 3.5f);
        this.airWeight += ((airborne ? 1.0f : 0.0f) - this.airWeight) * ease;
        this.glideWeight += ((gliding ? 1.0f : 0.0f) - this.glideWeight) * ease;
        float goal = gliding ? 1.0f : (airborne ? 0.45f : 0.06f);
        float held = ascension.wingSpread();
        if (held >= 0.0f) {
            goal = held;
        }
        this.spread += (goal - this.spread) * (held >= 0.0f ? 1.0f - (float)Math.exp(-dt * 3.5f * 0.5f) : ease);
        if (tookOff) {
            this.beat(1.15f, false);
        }
        if (gliding && this.rocketBoost(player)) {
            this.beat(1.0f, true);
        }
        if (ascension.beatNow(dt)) {
            this.beat(1.15f, true);
        }
        this.beatAge += dt;
        float beatProgress = this.beatAge / 0.6f;
        float f = beatWeight = beatProgress < 1.0f ? 1.0f - WingStages.smooth(class_3532.method_15363((float)((beatProgress - 0.6f) / 0.4f), (float)0.0f, (float)1.0f)) : 0.0f;
        if (gliding && WingStages.groundAhead(player) || landed && !player.method_5799()) {
            this.flareHold = 0.3f;
        }
        this.flareHold = Math.max(0.0f, this.flareHold - dt);
        this.flare = this.flareHold > 0.0f ? Math.min(1.0f, this.flare + dt / 0.12f) : Math.max(0.0f, this.flare - dt / 0.5f);
        float pitch = player.method_5695(partialTick);
        float poseEase = 1.0f - (float)Math.exp(-dt * 6.0f);
        float climb = this.glideWeight * class_3532.method_15363((float)((-pitch - 5.0f) / 30.0f), (float)0.0f, (float)1.0f);
        this.fingers += (Math.max(climb, this.flare * 0.8f) - this.fingers) * poseEase;
        float bankGoal = class_3532.method_15363((float)(turn / 140.0f), (float)-1.0f, (float)1.0f) * 0.45f * Math.max(this.glideWeight, 0.5f * this.airWeight);
        this.bank += (bankGoal - this.bank) * poseEase;
        float dive = this.glideWeight * class_3532.method_15363((float)((pitch - 25.0f) / 35.0f), (float)0.0f, (float)1.0f);
        this.tuck += (dive - this.tuck) * poseEase;
        float rest = 1.0f - Math.max(this.airWeight, this.glideWeight);
        float calm = 1.0f - beatWeight;
        this.pose.spread = Math.max(this.spread, Math.max(beatWeight, this.flare));
        this.pose.flap = calm * (rest * 0.035f * class_3532.method_15374((double)(time * 1.2f)) + this.airWeight * 0.32f * class_3532.method_15374((double)(time * 6.5f)) + this.glideWeight * 0.07f * class_3532.method_15374((double)(time * 1.5f))) + WingStages.beatStroke(beatProgress) * this.beatStrength;
        this.pose.bank = this.bank * calm * (1.0f - this.flare);
        this.pose.fingers = this.fingers;
        this.pose.tuck = this.tuck * calm * (1.0f - this.flare);
        this.pose.flare = this.flare;
        this.pose.gliding = this.glideWeight;
        float waveAge = this.beatAge - 0.132f;
        if (this.beatWave && waveAge >= 0.0f && waveAge < 0.64000005f) {
            this.pose.waveFront = waveAge / 0.4f * 1.3f - 0.15f;
            this.pose.wave = 1.0f * class_3532.method_15363((float)(1.4f - this.pose.waveFront), (float)0.0f, (float)1.0f);
        } else {
            this.pose.wave = 0.0f;
        }
    }

    private void beat(float strength, boolean wave) {
        this.beatAge = 0.0f;
        this.beatStrength = strength;
        this.beatWave = wave;
    }

    private static float beatStroke(float p) {
        if (p >= 1.0f || p < 0.0f) {
            return 0.0f;
        }
        if (p < 0.22f) {
            return 0.55f * WingStages.smooth(p / 0.22f);
        }
        if (p < 0.5f) {
            return class_3532.method_16439((float)WingStages.smooth((p - 0.22f) / 0.28f), (float)0.55f, (float)-1.0f);
        }
        return class_3532.method_16439((float)WingStages.smooth((p - 0.5f) / 0.5f), (float)-1.0f, (float)0.0f);
    }

    private boolean rocketBoost(class_742 player) {
        boolean boosted = false;
        for (class_1671 rocket : player.method_73183().method_18467(class_1671.class, player.method_5829().method_1014(2.0))) {
            if (rocket.method_5628() <= this.lastRocket || rocket.field_6012 > 4 || rocket.method_5858((class_1297)player) > 4.0) continue;
            this.lastRocket = rocket.method_5628();
            boosted = true;
        }
        return boosted;
    }

    private static boolean groundAhead(class_742 player) {
        double mx = player.method_23317() - player.field_6014;
        double my = player.method_23318() - player.field_6036;
        double mz = player.method_23321() - player.field_5969;
        if (my > -0.02) {
            return false;
        }
        for (float ticks = 4.0f; ticks <= 8.0f; ticks += 4.0f) {
            class_238 ahead = player.method_5829().method_989(mx * (double)ticks, my * (double)ticks, mz * (double)ticks);
            if (player.method_73183().method_8587((class_1297)player, ahead)) continue;
            return true;
        }
        return false;
    }

    private static float smooth(float t) {
        return t * t * (3.0f - 2.0f * t);
    }

    public void fill(Swarm.Motion m) {
        m.wings = this.blend;
        m.wingPose = this.blend > 0.0f ? this.pose : null;
    }

    static boolean wearsElytra(class_742 player) {
        class_1799 chest = player.method_6118(class_1304.field_6174);
        return chest.method_57826(class_9334.field_54197);
    }

    private static boolean poseAllows(class_742 player) {
        class_4050 p = player.method_18376();
        return (p == class_4050.field_18076 || p == class_4050.field_18077) && !player.method_5799() && !player.method_6113() && !player.method_7325() && !player.method_5767();
    }

    private void backFrame(class_742 player, float partialTick, float velX, float velZ) {
        float yaw = class_3532.method_17821((float)partialTick, (float)player.field_6220, (float)player.field_6283) * ((float)Math.PI / 180);
        float sin = class_3532.method_15374((double)yaw);
        float cos = class_3532.method_15362((double)yaw);
        float fx = -sin;
        float fy = 0.0f;
        float fz = cos;
        float rx = -cos;
        float ry = 0.0f;
        float rz = -sin;
        float ux = 0.0f;
        float uy = 1.0f;
        float uz = 0.0f;
        if (player.method_6128() && !player.method_6123()) {
            float ticks = (float)player.method_6003() + partialTick;
            float ramp = class_3532.method_15363((float)(ticks * ticks / 100.0f), (float)0.0f, (float)1.0f);
            float tilt = ramp * (90.0f + player.method_5695(partialTick)) * ((float)Math.PI / 180);
            float tc = class_3532.method_15362((double)tilt);
            float ts = class_3532.method_15374((double)tilt);
            float nux = ux * tc + fx * ts;
            float nuy = uy * tc + fy * ts;
            float nuz = uz * tc + fz * ts;
            float nfx = fx * tc - ux * ts;
            float nfy = fy * tc - uy * ts;
            float nfz = fz * tc - uz * ts;
            ux = nux;
            uy = nuy;
            uz = nuz;
            fx = nfx;
            fy = nfy;
            fz = nfz;
            class_243 look = player.method_5828(partialTick);
            double along = velX * velX + velZ * velZ;
            double lookFlat = look.field_1352 * look.field_1352 + look.field_1350 * look.field_1350;
            if (along > 0.0 && lookFlat > 0.0) {
                double dot = class_3532.method_15350((double)(((double)velX * look.field_1352 + (double)velZ * look.field_1350) / Math.sqrt(along * lookFlat)), (double)-1.0, (double)1.0);
                double cross = (double)velX * look.field_1350 - (double)velZ * look.field_1352;
                float roll = (float)(Math.signum(cross) * Math.acos(dot));
                float rc = class_3532.method_15362((double)roll);
                float rs = class_3532.method_15374((double)roll);
                float bx = -fx;
                float by = -fy;
                float bz = -fz;
                float nrx = rx * rc - bx * rs;
                float nry = ry * rc - by * rs;
                float nrz = rz * rc - bz * rs;
                float nbx = rx * rs + bx * rc;
                float nby = ry * rs + by * rc;
                float nbz = rz * rs + bz * rc;
                rx = nrx;
                ry = nry;
                rz = nrz;
                fx = -nbx;
                fy = -nby;
                fz = -nbz;
            }
        }
        this.pose.rightX = rx;
        this.pose.rightY = ry;
        this.pose.rightZ = rz;
        this.pose.upX = ux;
        this.pose.upY = uy;
        this.pose.upZ = uz;
        this.pose.backX = -fx;
        this.pose.backY = -fy;
        this.pose.backZ = -fz;
        this.pose.rootX = ux * 1.25f - fx * 0.13f;
        this.pose.rootY = uy * 1.25f - fy * 0.13f;
        this.pose.rootZ = uz * 1.25f - fz * 0.13f;
    }
}

