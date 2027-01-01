/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1297
 *  net.minecraft.class_1657
 *  net.minecraft.class_2244
 *  net.minecraft.class_2248
 *  net.minecraft.class_2380
 *  net.minecraft.class_2490
 *  net.minecraft.class_3486
 *  net.minecraft.class_3532
 *  net.minecraft.class_4622
 *  net.minecraft.class_5134
 *  net.minecraft.class_742
 */
package fr.skindeep.client.form;

import fr.skindeep.power.WallClimb;
import java.util.Arrays;
import net.minecraft.class_1297;
import net.minecraft.class_1657;
import net.minecraft.class_2244;
import net.minecraft.class_2248;
import net.minecraft.class_2380;
import net.minecraft.class_2490;
import net.minecraft.class_3486;
import net.minecraft.class_3532;
import net.minecraft.class_4622;
import net.minecraft.class_5134;
import net.minecraft.class_742;

final class GroundTracker {
    private static final float TELEPORT_DROP = 5.0f;
    private static final float GLIDE_FALL_SPEED = 0.5f;
    private static final float GLIDE_FALL_RESET = 1.0f;
    private static final float WALL_DAMAGE_PER_SPEED = 10.0f;
    private static final float WALL_DAMAGE_FREE = 3.0f;
    private static final int SPEED_HISTORY = 4;
    private static final double WALL_PROBE = 0.2;
    private boolean wasOnGround = true;
    private int airTicks;
    private float fallSpeed;
    private float fallHeight;
    private boolean pendingJump;
    private float pendingLanding = -1.0f;
    private float pendingImpact = -1.0f;
    private final float[] glideSpeeds = new float[4];
    private float glideDirX;
    private float glideDirZ;

    GroundTracker() {
    }

    void tick(class_742 player) {
        if (WallClimb.isClimbing((class_1657)player)) {
            this.wasOnGround = true;
            this.airTicks = 0;
            this.fallSpeed = 0.0f;
            this.fallHeight = 0.0f;
            this.forgetGlide();
            return;
        }
        float wall = this.wallCrash(player);
        if (wall > 0.0f) {
            this.pendingImpact = Math.max(this.pendingImpact, class_3532.method_15363((float)(wall / 20.0f), (float)0.0f, (float)1.0f));
        }
        boolean onGround = player.method_24828();
        float drop = (float)(player.field_6036 - player.method_23318());
        float verticalSpeed = -drop * 20.0f;
        if (onGround) {
            if (!this.wasOnGround && this.airTicks > 3) {
                this.pendingLanding = class_3532.method_15363((float)(this.fallSpeed / 14.0f), (float)0.15f, (float)1.0f);
                this.pendingImpact = GroundTracker.impactOf(player, this.fallHeight);
            }
            this.airTicks = 0;
            this.fallSpeed = 0.0f;
            this.fallHeight = 0.0f;
        } else {
            if (this.wasOnGround && verticalSpeed > 1.0f) {
                this.pendingJump = true;
            }
            ++this.airTicks;
            this.fallSpeed = Math.max(this.fallSpeed, -verticalSpeed);
            if (player.method_5799() || player.method_6101() || player.method_31549().field_7479 || player.method_5765() || drop > 5.0f) {
                this.fallHeight = 0.0f;
            } else if (player.method_6128() && drop < 0.5f) {
                this.fallHeight = 1.0f;
            } else if (drop > 0.0f) {
                this.fallHeight += drop;
            }
        }
        this.wasOnGround = onGround;
    }

    private float wallCrash(class_742 player) {
        boolean crashed;
        float dz;
        if (!player.method_6128()) {
            this.forgetGlide();
            return 0.0f;
        }
        float dx = (float)(player.method_23317() - player.field_6014);
        float speed = class_3532.method_15355((float)(dx * dx + (dz = (float)(player.method_23321() - player.field_5969)) * dz));
        if (speed > 5.0f) {
            this.forgetGlide();
            return 0.0f;
        }
        float fastest = 0.0f;
        for (float s : this.glideSpeeds) {
            fastest = Math.max(fastest, s);
        }
        System.arraycopy(this.glideSpeeds, 0, this.glideSpeeds, 1, 3);
        this.glideSpeeds[0] = speed;
        float damage = (fastest - speed) * 10.0f - 3.0f;
        boolean bl = crashed = damage > 0.0f && (this.glideDirX != 0.0f || this.glideDirZ != 0.0f) && !player.method_73183().method_8587((class_1297)player, player.method_5829().method_989((double)this.glideDirX * 0.2, 0.0, (double)this.glideDirZ * 0.2));
        if (speed > 0.05f) {
            this.glideDirX = dx / speed;
            this.glideDirZ = dz / speed;
        }
        if (!crashed) {
            return 0.0f;
        }
        Arrays.fill(this.glideSpeeds, 0.0f);
        return damage;
    }

    private void forgetGlide() {
        Arrays.fill(this.glideSpeeds, 0.0f);
        this.glideDirZ = 0.0f;
        this.glideDirX = 0.0f;
    }

    boolean takeJump() {
        boolean jump = this.pendingJump;
        this.pendingJump = false;
        return jump;
    }

    float takeLanding() {
        float landing = this.pendingLanding;
        this.pendingLanding = -1.0f;
        return landing;
    }

    float takeImpact() {
        float impact = this.pendingImpact;
        this.pendingImpact = -1.0f;
        return impact;
    }

    void clearPending() {
        this.pendingJump = false;
        this.pendingLanding = -1.0f;
        this.pendingImpact = -1.0f;
    }

    private static float impactOf(class_742 player, float height) {
        float multiplier;
        if (player.method_73183().method_8316(player.method_23312()).method_15767(class_3486.field_15517)) {
            return -1.0f;
        }
        float safe = (float)player.method_45325(class_5134.field_49079);
        float excess = height - safe;
        float energy = excess * (multiplier = (float)player.method_45325(class_5134.field_49077)) * GroundTracker.blockFactor(player.method_73183().method_8320(player.method_23312()).method_26204(), player);
        if (energy < 1.0f) {
            return -1.0f;
        }
        return class_3532.method_15363((float)(energy / 20.0f), (float)0.0f, (float)1.0f);
    }

    private static float blockFactor(class_2248 block, class_742 player) {
        if (block instanceof class_2490) {
            return player.method_21750() ? 1.0f : 0.0f;
        }
        if (block instanceof class_2380 || block instanceof class_4622) {
            return 0.2f;
        }
        if (block instanceof class_2244) {
            return 0.5f;
        }
        return 1.0f;
    }
}

