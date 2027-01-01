/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1657
 *  net.minecraft.class_2960
 *  net.minecraft.class_3532
 *  net.minecraft.class_742
 *  org.jetbrains.annotations.Nullable
 */
package fr.skindeep.client.form;

import fr.skindeep.client.mob.MobLook;
import fr.skindeep.client.swarm.BodyFrame;
import fr.skindeep.client.swarm.MorphPhase;
import fr.skindeep.client.swarm.Shapeshift;
import fr.skindeep.client.swarm.Swarm;
import fr.skindeep.network.MobForm;
import net.minecraft.class_1657;
import net.minecraft.class_2960;
import net.minecraft.class_3532;
import net.minecraft.class_742;
import org.jetbrains.annotations.Nullable;

final class MobStages {
    private Stage stage = Stage.NONE;
    @Nullable
    private MobLook look;
    @Nullable
    private MobLook oldLook;
    @Nullable
    private Swarm swarm;
    private final Swarm.Motion motion = new Swarm.Motion();
    private float time;
    private float pinAt;
    private boolean lastVoxelFrame;
    private int failedSerial = Integer.MIN_VALUE;
    private int attempts;
    private float shadowBlend;
    private float shadowRadius = 0.5f;
    private float armVisibility = 1.0f;
    private float breakTime = -1.0f;

    MobStages() {
    }

    boolean active() {
        return this.stage != Stage.NONE;
    }

    boolean forming() {
        return this.stage == Stage.FORMING;
    }

    boolean idle() {
        return this.stage == Stage.NONE && this.oldLook == null;
    }

    boolean isSolid() {
        return this.stage == Stage.SOLID && this.look != null;
    }

    @Nullable
    MobLook look() {
        return this.stage == Stage.NONE ? null : this.look;
    }

    boolean lastVoxelFrame() {
        return this.lastVoxelFrame;
    }

    boolean busy(@Nullable MobForm want, @Nullable Swarm playerSwarm) {
        if (this.stage == Stage.FORMING) {
            return true;
        }
        if (this.stage == Stage.SOLID) {
            return want == null || this.look == null || !want.equals(this.look.form);
        }
        return want != null || playerSwarm != null && playerSwarm.shift != null;
    }

    float armVisibility() {
        return this.armVisibility;
    }

    float shadowRadius(float playerRadius) {
        return class_3532.method_16439((float)this.shadowBlend, (float)playerRadius, (float)this.shadowRadius);
    }

    @Nullable
    Swarm drawSwarm(@Nullable Swarm playerSwarm) {
        if (this.stage == Stage.FORMING || this.lastVoxelFrame) {
            return this.swarm;
        }
        return this.stage == Stage.SOLID ? null : playerSwarm;
    }

    BodyFrame drawFrame(BodyFrame playerBody) {
        return (this.stage == Stage.FORMING || this.lastVoxelFrame) && this.look != null ? this.look.frame : playerBody;
    }

    void follow(class_742 player) {
        if (this.look != null) {
            this.look.follow((class_1657)player);
        }
        if (this.oldLook != null) {
            this.oldLook.follow((class_1657)player);
        }
    }

    boolean appear(MobForm want, class_742 player) {
        MobLook created = MobLook.create(want, player.method_73183());
        if (created == null) {
            return false;
        }
        created.follow((class_1657)player);
        this.look = created;
        this.stage = Stage.SOLID;
        this.shadowRadius = created.shadowRadius();
        this.shadowBlend = 1.0f;
        this.armVisibility = 0.0f;
        return true;
    }

    Swarm update(class_742 player, @Nullable MobForm want, Swarm playerSwarm, BodyFrame body, class_2960 skin, boolean canStart, float partialTick, float dt, float now) {
        if (this.lastVoxelFrame) {
            this.lastVoxelFrame = false;
            this.swarm = null;
        }
        switch (this.stage.ordinal()) {
            case 0: {
                if (want == null || want.serial() == this.failedSerial || !canStart) break;
                this.begin(player, want, playerSwarm, body, skin, partialTick, now, false);
                break;
            }
            case 1: {
                this.time += dt;
                break;
            }
            case 2: {
                if (want == null) {
                    playerSwarm = this.breakBack(body, skin, partialTick, now);
                    break;
                }
                if (want.equals(this.look.form) || want.serial() == this.failedSerial) break;
                this.begin(player, want, playerSwarm, body, skin, partialTick, now, true);
            }
        }
        if (this.stage == Stage.FORMING && this.look != null) {
            this.look.capture(partialTick);
        }
        if (this.oldLook != null && this.referencesOldLook(playerSwarm)) {
            this.oldLook.capture(partialTick);
        }
        float shadowGoal = this.stage != Stage.NONE ? 1.0f : 0.0f;
        this.shadowBlend += class_3532.method_15363((float)(shadowGoal - this.shadowBlend), (float)(-dt / 1.0f), (float)(dt / 1.0f));
        boolean armBack = this.stage == Stage.NONE && (this.breakTime < 0.0f || now - this.breakTime > 0.4f);
        float armGoal = armBack ? 1.0f : 0.0f;
        this.armVisibility += class_3532.method_15363((float)(armGoal - this.armVisibility), (float)(-dt / 0.3f), (float)(dt / 0.3f));
        return playerSwarm;
    }

    Swarm.Motion flightMotion() {
        return this.motion;
    }

    void stepFlight() {
        boolean pinning = this.time >= this.pinAt;
        this.motion.phase = pinning ? MorphPhase.MORPH_OUT : MorphPhase.SWARM;
        this.motion.phaseTime = pinning ? this.time - this.pinAt : this.time;
        this.motion.cube = 0.0f;
        this.motion.disguise = null;
        this.swarm.step(this.motion, this.look.frame);
        if (this.time >= this.pinAt + 1.0f) {
            this.stage = Stage.SOLID;
            this.lastVoxelFrame = true;
        }
    }

    void releaseOldLook(@Nullable Swarm playerSwarm) {
        if (this.oldLook != null && !this.referencesOldLook(playerSwarm)) {
            this.oldLook = null;
        }
    }

    private void begin(class_742 player, MobForm want, Swarm playerSwarm, BodyFrame body, class_2960 skin, float partialTick, float now, boolean fromMob) {
        MobLook created = MobLook.create(want, player.method_73183());
        if (created != null) {
            created.follow((class_1657)player);
        }
        if (created == null || !created.capture(partialTick)) {
            if (created == null || ++this.attempts > 120) {
                this.failedSerial = want.serial();
            }
            return;
        }
        this.attempts = 0;
        if (fromMob) {
            if (!this.look.capture(partialTick)) {
                return;
            }
            this.oldLook = this.look;
            this.swarm = Shapeshift.fromPinned(this.oldLook.frame, skin, created.frame, now);
            this.pinAt = 1.0f;
        } else {
            this.swarm = Shapeshift.fromSwarm(playerSwarm, body, skin, created.frame, now);
            this.pinAt = 0.5f;
        }
        this.look = created;
        this.shadowRadius = created.shadowRadius();
        this.stage = Stage.FORMING;
        this.time = 0.0f;
    }

    private Swarm breakBack(BodyFrame body, class_2960 skin, float partialTick, float now) {
        MobLook leaving = this.look;
        this.look = null;
        this.stage = Stage.NONE;
        this.breakTime = now;
        if (leaving != null && leaving.capture(partialTick)) {
            this.oldLook = leaving;
            return Shapeshift.fromPinned(leaving.frame, skin, body, now);
        }
        Swarm fresh = new Swarm(body);
        fresh.gatherAt(0.0f, 0.5f, 0.0f, 0.6f, now);
        return fresh;
    }

    Swarm burst(BodyFrame body, float now) {
        this.look = null;
        this.oldLook = null;
        this.stage = Stage.NONE;
        this.breakTime = now;
        Swarm fresh = new Swarm(body);
        fresh.gatherAt(0.0f, 0.5f, 0.0f, 0.6f, now);
        return fresh;
    }

    private boolean referencesOldLook(@Nullable Swarm playerSwarm) {
        if (this.oldLook == null) {
            return false;
        }
        BodyFrame frame = this.oldLook.frame;
        return this.swarm != null && this.swarm.shift != null && this.swarm.shift.from == frame || playerSwarm != null && playerSwarm.shift != null && playerSwarm.shift.from == frame;
    }

    private static enum Stage {
        NONE,
        FORMING,
        SOLID;

    }
}

