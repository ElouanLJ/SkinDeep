/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1282
 *  net.minecraft.class_1306
 *  net.minecraft.class_1657
 *  net.minecraft.class_243
 *  net.minecraft.class_2960
 *  net.minecraft.class_3532
 *  net.minecraft.class_638
 *  net.minecraft.class_742
 *  org.jetbrains.annotations.Nullable
 */
package fr.skindeep.client.form;

import fr.skindeep.ability.Abilities;
import fr.skindeep.ability.Ability;
import fr.skindeep.ability.AbilitySet;
import fr.skindeep.client.disguise.DisguiseShape;
import fr.skindeep.client.disguise.FluidSurface;
import fr.skindeep.client.form.AscensionStages;
import fr.skindeep.client.form.CameraGlide;
import fr.skindeep.client.form.ClimbStages;
import fr.skindeep.client.form.DisguiseStages;
import fr.skindeep.client.form.Forms;
import fr.skindeep.client.form.GroundSense;
import fr.skindeep.client.form.GroundTracker;
import fr.skindeep.client.form.HitReactions;
import fr.skindeep.client.form.MobStages;
import fr.skindeep.client.form.PartingSense;
import fr.skindeep.client.form.SmotherStages;
import fr.skindeep.client.form.ToolArmStages;
import fr.skindeep.client.form.TransferStages;
import fr.skindeep.client.form.WaterStages;
import fr.skindeep.client.form.WingStages;
import fr.skindeep.client.mob.MobLook;
import fr.skindeep.client.swarm.BlobPose;
import fr.skindeep.client.swarm.BodyCapture;
import fr.skindeep.client.swarm.BodyFrame;
import fr.skindeep.client.swarm.MorphPhase;
import fr.skindeep.client.swarm.RawQuads;
import fr.skindeep.client.swarm.Shapeshift;
import fr.skindeep.client.swarm.Swarm;
import fr.skindeep.network.Disguise;
import fr.skindeep.network.PowerState;
import fr.skindeep.power.ArmTool;
import fr.skindeep.power.MobAction;
import net.minecraft.class_1282;
import net.minecraft.class_1306;
import net.minecraft.class_1657;
import net.minecraft.class_243;
import net.minecraft.class_2960;
import net.minecraft.class_3532;
import net.minecraft.class_638;
import net.minecraft.class_742;
import org.jetbrains.annotations.Nullable;

public final class PlayerForm {
    private static final double TELEPORT_DISTANCE = 6.0;
    private PowerState wanted = PowerState.HUMAN;
    private MorphPhase phase = MorphPhase.HUMAN;
    private float phaseTime;
    private boolean finishedThisFrame;
    private final BodyCapture capture = new BodyCapture();
    private final RawQuads quads = new RawQuads();
    private final BodyFrame body = new BodyFrame();
    private final Swarm.Motion motion = new Swarm.Motion();
    @Nullable
    private Swarm swarm;
    private boolean hasAnchor;
    private double anchorX;
    private double anchorY;
    private double anchorZ;
    @Nullable
    private class_243 burstAt;
    private float burstTime;
    private static final float BURST_WAIT = 3.0f;
    private static final double CREEPER_BURST_REACH = 1.5;
    private static final float ARM_SPILL = 0.25f;
    private float velX;
    private float velY;
    private float velZ;
    private float cubeBlend;
    private float glideBlend;
    private final DisguiseStages disguise = new DisguiseStages();
    private final MobStages mob = new MobStages();
    private final TransferStages transfer = new TransferStages();
    private final WaterStages water = new WaterStages();
    private final ClimbStages climb = new ClimbStages();
    private final SmotherStages smother = new SmotherStages();
    private final PartingSense parting = new PartingSense();
    private final HitReactions hits = new HitReactions();
    private final GroundSense floor = new GroundSense();
    private final WingStages wings = new WingStages();
    private final AscensionStages ascension = new AscensionStages();
    private final ToolArmStages toolArm = new ToolArmStages();
    private boolean fresh = true;
    private final GroundTracker ground = new GroundTracker();
    private float lastImpact = -1.0f;

    public void setWanted(PowerState state) {
        this.wanted = state;
    }

    public PowerState wanted() {
        return this.wanted;
    }

    public boolean hidesModel() {
        return this.phase != MorphPhase.HUMAN;
    }

    public boolean isIdle() {
        return this.phase == MorphPhase.HUMAN && !this.wanted.swarm() && this.wanted.transfer() == null && this.mob.idle();
    }

    public boolean isMobSolid() {
        return this.mob.isSolid();
    }

    @Nullable
    public MobLook mobLook() {
        return this.mob.look();
    }

    public boolean mobBusy() {
        return this.mob.busy(this.wanted.mob(), this.swarm);
    }

    public float armVisibility() {
        return Math.min(Math.min(Math.min(this.mob.armVisibility(), this.hits.armVisibility(Forms.clock())), Math.min(1.0f - this.water.blend(), Math.min(1.0f - this.climb.blend(), 1.0f - this.smother.blend()))), this.ascension.armVisibility());
    }

    public boolean showsHeldItems() {
        return this.phase != MorphPhase.HUMAN && !this.mob.active() && this.armVisibility() > 0.5f && this.cubeBlend < 0.5f && this.disguise.idle() && this.wanted.disguise() == null && (this.swarm == null || !this.swarm.flying());
    }

    public float shadowRadius(float playerRadius) {
        float squeeze = this.swarm != null ? this.transfer.shadowScale(this.swarm, Forms.clock()) : 1.0f;
        return this.mob.shadowRadius(playerRadius) * this.disguise.shadowScale() * squeeze;
    }

    @Nullable
    public Swarm drawSwarm() {
        return this.mob.drawSwarm(this.swarm);
    }

    public BodyFrame drawFrame() {
        return this.mob.drawFrame(this.body);
    }

    public MorphPhase phase() {
        return this.phase;
    }

    public float phaseTime() {
        return this.phaseTime;
    }

    public boolean isSolidBlock() {
        return this.disguise.isSolidBlock();
    }

    @Nullable
    public FluidSurface fluidSurface() {
        return this.disguise.surface();
    }

    public boolean fluidInTerrain() {
        return this.disguise.inTerrain();
    }

    @Nullable
    public Disguise disguise() {
        return this.disguise.disguise();
    }

    @Nullable
    public DisguiseShape disguiseShape() {
        return this.disguise.shape();
    }

    public boolean disguiseForming() {
        return this.disguise.forming();
    }

    public float disguiseTime() {
        return this.disguise.time();
    }

    public float cubeBlend() {
        return this.cubeBlend;
    }

    public boolean transferStarted(int serial) {
        return this.transfer.started(serial);
    }

    @Nullable
    public class_243 cameraShift(class_243 feet) {
        class_243 shift = this.swarm != null ? this.transfer.cameraShift(this.swarm, Forms.clock(), feet) : null;
        float lift = this.ascension.lift();
        if (lift == 0.0f) {
            return shift;
        }
        return shift != null ? shift.method_1031(0.0, (double)lift, 0.0) : new class_243(0.0, (double)lift, 0.0);
    }

    public void headLag(float[] out) {
        if (this.swarm != null) {
            this.swarm.headLag(this.body, out);
        } else {
            out[2] = 0.0f;
            out[1] = 0.0f;
            out[0] = 0.0f;
        }
    }

    public AscensionStages ascension() {
        return this.ascension;
    }

    @Nullable
    public CameraGlide cameraGlide() {
        return this.swarm != null ? this.transfer.cameraGlide(this.swarm, Forms.clock()) : null;
    }

    public boolean transferLanded() {
        return this.swarm != null && this.swarm.flightLanded(Forms.clock());
    }

    @Nullable
    public Swarm swarm() {
        return this.swarm;
    }

    public BodyFrame body() {
        return this.body;
    }

    public class_2960 skin() {
        return this.capture.skin();
    }

    public double anchorX() {
        return this.anchorX;
    }

    public double anchorY() {
        return this.anchorY;
    }

    public double anchorZ() {
        return this.anchorZ;
    }

    public float lastImpact() {
        return this.lastImpact;
    }

    public boolean isVisible() {
        return this.drawSwarm() != null && (this.phase != MorphPhase.HUMAN || this.finishedThisFrame);
    }

    public void tick(class_742 player) {
        this.ground.tick(player);
        this.mob.follow(player);
    }

    public void frame(class_742 player, float partialTick, float dt, float time) {
        boolean canStartMob;
        boolean wantSwarm;
        boolean teleported;
        this.finishedThisFrame = false;
        class_243 anchor = player.method_30950(partialTick);
        float moveX = 0.0f;
        float moveY = 0.0f;
        float moveZ = 0.0f;
        boolean bl = teleported = !this.hasAnchor;
        if (this.hasAnchor) {
            moveX = (float)(anchor.field_1352 - this.anchorX);
            moveY = (float)(anchor.field_1351 - this.anchorY);
            moveZ = (float)(anchor.field_1350 - this.anchorZ);
            teleported = (double)(moveX * moveX + moveY * moveY + moveZ * moveZ) > 36.0;
        }
        this.anchorX = anchor.field_1352;
        this.anchorY = anchor.field_1351;
        this.anchorZ = anchor.field_1350;
        this.hasAnchor = true;
        if (dt > 0.0f && !teleported) {
            float ease = 1.0f - (float)Math.exp(-dt * 10.0f);
            this.velX += (moveX / dt - this.velX) * ease;
            this.velY += (moveY / dt - this.velY) * ease;
            this.velZ += (moveZ / dt - this.velZ) * ease;
        }
        this.water.update(player, partialTick, dt, this.anchorX, this.anchorY, this.anchorZ, (float)Math.sqrt(this.velX * this.velX + this.velZ * this.velZ));
        this.climb.update(player, this.wanted, partialTick, dt, time, this.anchorX, this.anchorY, this.anchorZ, teleported);
        this.smother.update(player, partialTick, dt, time, this.anchorX, this.anchorY, this.anchorZ);
        this.parting.update(player, partialTick, this.anchorX, this.anchorY, this.anchorZ, time, this.phase != MorphPhase.HUMAN && !this.mob.active());
        float cubeGoal = this.wanted.cube() ? 1.0f : 0.0f;
        this.cubeBlend += class_3532.method_15363((float)(cubeGoal - this.cubeBlend), (float)(-dt / 0.35f), (float)(dt / 0.35f));
        this.glideBlend += ((player.method_6128() ? 1.0f : 0.0f) - this.glideBlend) * (1.0f - (float)Math.exp(-dt * 3.5f));
        boolean swarmOn = this.wanted.swarm() && this.phase != MorphPhase.HUMAN && this.phase != MorphPhase.MORPH_OUT;
        boolean bodyFree = !this.wanted.cube() && this.cubeBlend < 0.05f && this.wanted.disguise() == null && this.wanted.mob() == null && !this.mob.active() && this.wanted.transfer() == null && (this.swarm == null || !this.swarm.flying()) && !this.wanted.climb() && this.water.blend() < 0.02f && this.climb.blend() < 0.02f && this.smother.blend() < 0.02f;
        AbilitySet abilities = Abilities.of((class_1657)player);
        this.ascension.update(player, swarmOn && abilities.usable(Ability.ASCENSION), bodyFree, this.phase == MorphPhase.SWARM && this.swarm != null && this.swarm.shift == null, dt, this.anchorX, this.anchorY, this.anchorZ);
        this.wings.update(player, swarmOn && abilities.usable(Ability.WINGS), bodyFree, partialTick, dt, time, this.velX, this.velZ, this.ascension);
        boolean bl2 = wantSwarm = this.wanted.swarm() || this.wanted.transfer() != null || this.mob.active() || this.swarm != null && (this.swarm.shift != null || this.swarm.flying());
        if (this.phase == MorphPhase.HUMAN && !wantSwarm) {
            this.swarm = null;
            this.ground.clearPending();
            return;
        }
        if (!this.captureBody(player, partialTick, time)) {
            return;
        }
        if (this.fresh && this.phase == MorphPhase.HUMAN && this.wanted.mob() != null && this.mob.appear(this.wanted.mob(), player)) {
            this.swarm = new Swarm(this.body);
            this.phase = MorphPhase.SWARM;
            this.phaseTime = 0.0f;
        }
        this.fresh = false;
        this.advancePhase(wantSwarm, dt);
        if (this.swarm == null || this.finishedThisFrame) {
            return;
        }
        boolean settled = this.phase == MorphPhase.SWARM && this.disguise.idle() && this.swarm.shift == null;
        this.toolArm.update(player, this.wanted.arm(), !(!bodyFree || this.ascension.active() || this.phase != MorphPhase.SWARM || !this.disguise.idle() || this.swarm.shift != null && !this.swarm.shift.isEquipment() || this.swarm.blastActive() || this.swarm.impactActive() && this.swarm.spillLevel() > 0.25f), this.swarm.shift != null, dt);
        boolean bl3 = canStartMob = settled && !this.swarm.flying() && !this.swarm.toolArm().active();
        if (this.burstAt != null) {
            if (this.wanted.mob() == null || !this.mob.active()) {
                if (this.mob.isSolid()) {
                    this.swarm = this.mob.burst(this.body, time);
                }
                if (!this.mob.active()) {
                    this.hits.burst(player, this.swarm, this.body, this.burstAt, this.anchorX, this.anchorY, this.anchorZ, time);
                }
                this.burstAt = null;
            } else if (time - this.burstTime > 3.0f) {
                this.burstAt = null;
            }
        }
        this.swarm = this.mob.update(player, this.wanted.mob(), this.swarm, this.body, this.capture.skin(), canStartMob, partialTick, dt, time);
        Swarm active = this.drawSwarm();
        boolean jump = this.ground.takeJump();
        float landing = this.ground.takeLanding();
        float impact = this.ground.takeImpact();
        if (active != null && !this.mob.lastVoxelFrame()) {
            if (jump) {
                active.onJump(time);
            }
            if (impact >= 0.0f) {
                active.onImpact(this.drawFrame(), time, impact, this.velY);
                this.lastImpact = impact;
            } else if (landing >= 0.0f) {
                active.onLand(this.drawFrame(), time, landing);
            }
        }
        Swarm onGround = this.drawSwarm();
        this.floor.update(player.method_73183(), this.anchorX, this.anchorY, this.anchorZ, onGround != null && onGround.onTheGround());
        if (this.mob.forming()) {
            this.fillMotion(this.mob.flightMotion(), player, dt, time, moveX, moveY, moveZ, teleported);
            this.mob.stepFlight();
        } else if (!this.mob.active()) {
            this.disguise.update(player.method_5628(), this.wanted.disguise(), this.swarm, (class_638)player.method_73183(), dt);
            this.transfer.update(this.wanted.transfer(), this.swarm, this.body, player, this.anchorX, this.anchorY, this.anchorZ, time, settled && !this.mob.active());
            this.fillMotion(this.motion, player, dt, time, moveX, moveY, moveZ, teleported);
            this.swarm.step(this.motion, this.body);
        }
        this.mob.releaseOldLook(this.swarm);
    }

    private boolean captureBody(class_742 player, float partialTick, float time) {
        BodyFrame previous;
        if (!this.capture.capture(player, partialTick, this.quads)) {
            return this.swarm != null;
        }
        boolean layoutChanged = this.body.update(this.quads);
        BodyFrame bodyFrame = previous = layoutChanged ? this.body.takePrevious() : null;
        if (this.body.count == 0) {
            return false;
        }
        if (layoutChanged && this.swarm != null) {
            if (previous != null && PlayerForm.sameSkin(previous, this.body) && this.swarm.size == previous.count && (this.swarm.shift == null || this.swarm.shift.isEquipment()) && !this.swarm.flying() && !this.mob.active()) {
                this.swarm = Shapeshift.reequip(this.swarm, previous, this.capture.skin(), this.body, time);
            } else {
                this.swarm = new Swarm(this.body);
                if (this.phase == MorphPhase.MORPH_IN) {
                    this.swarm.beginMorphIn(this.body);
                }
            }
        }
        return true;
    }

    private static boolean sameSkin(BodyFrame a, BodyFrame b) {
        return a.types != null && b.types != null && a.types.length > 0 && b.types.length > 0 && a.types[0] == b.types[0];
    }

    private void advancePhase(boolean wantSwarm, float dt) {
        this.phaseTime += dt;
        switch (this.phase) {
            case HUMAN: {
                this.swarm = new Swarm(this.body);
                this.swarm.beginMorphIn(this.body);
                this.enter(MorphPhase.MORPH_IN);
                break;
            }
            case MORPH_IN: {
                if (!wantSwarm) {
                    this.enter(MorphPhase.MORPH_OUT);
                    break;
                }
                if (!(this.phaseTime >= 0.9f)) break;
                this.enter(MorphPhase.SWARM);
                break;
            }
            case SWARM: {
                if (wantSwarm) break;
                this.enter(MorphPhase.MORPH_OUT);
                break;
            }
            case MORPH_OUT: {
                if (wantSwarm) {
                    this.enter(MorphPhase.SWARM);
                    break;
                }
                if (!(this.phaseTime >= 1.0f)) break;
                this.enter(MorphPhase.HUMAN);
                this.finishedThisFrame = true;
            }
        }
    }

    private void enter(MorphPhase next) {
        this.phase = next;
        this.phaseTime = 0.0f;
    }

    private void fillMotion(Swarm.Motion m, class_742 player, float dt, float time, float moveX, float moveY, float moveZ, boolean teleported) {
        m.dt = dt;
        m.time = time;
        m.phase = this.phase;
        m.phaseTime = this.phaseTime;
        m.moveX = moveX;
        m.moveY = moveY;
        m.moveZ = moveZ;
        m.velX = this.velX;
        m.velY = this.velY;
        m.velZ = this.velZ;
        m.teleported = teleported;
        float horizontalSpeed = (float)Math.sqrt(this.velX * this.velX + this.velZ * this.velZ);
        m.wake = class_3532.method_15363((float)((horizontalSpeed - 2.5f) / 5.5f), (float)0.0f, (float)1.0f);
        m.airborne = !player.method_24828() && !player.method_5799() && !player.method_31549().field_7479;
        m.cube = this.phase == MorphPhase.MORPH_OUT ? 0.0f : this.cubeBlend;
        m.anchorX = this.anchorX;
        m.anchorY = this.anchorY;
        m.anchorZ = this.anchorZ;
        this.water.fill(m);
        this.climb.fill(m, this.phase == MorphPhase.MORPH_OUT);
        this.smother.fill(m, this.phase == MorphPhase.MORPH_OUT);
        this.disguise.fill(m);
        this.parting.fill(m);
        this.floor.fill(m);
        this.wings.fill(m);
        this.toolArm.fill(m);
        m.gliding = this.glideBlend;
        m.lift = this.ascension.lift();
        m.elytraScale = this.ascension.elytraScale();
    }

    void fillToolArm(Swarm.Motion m, class_1306 side) {
        this.toolArm.fill(m);
        if (side == class_1306.field_6182 != m.toolLeft) {
            m.tool = ArmTool.OFF;
        }
    }

    public float waterBlend() {
        return this.water.blend();
    }

    public float smotherBlend() {
        return this.smother.blend();
    }

    public float smotherSqueeze() {
        return this.smother.squeeze();
    }

    public float climbBlend() {
        return this.climb.blend();
    }

    @Nullable
    public BlobPose blobPose() {
        return this.climb.pose();
    }

    public int projectilesInReach() {
        return this.parting.projectiles();
    }

    public int strokesInProgress() {
        return this.parting.blades();
    }

    public void onDamaged(class_742 player, class_1282 source) {
        if (this.phase == MorphPhase.HUMAN || this.swarm == null || this.mob.active() || this.wanted.disguise() != null) {
            return;
        }
        this.hits.react(player, source, this.swarm, this.body, this.parting, this.anchorX, this.anchorY, this.anchorZ, Forms.clock());
    }

    public float lastBlastTorn() {
        return this.hits.lastTorn();
    }

    public boolean blownApart() {
        return this.swarm != null && this.swarm.blastHoldsBody(Forms.clock());
    }

    public void onExplosion(class_742 player, double x, double y, double z) {
        MobLook look;
        MobLook mobLook = look = this.mob.isSolid() ? this.mob.look() : null;
        if (look != null && MobAction.mobId(look.form).equals("creeper") && player.method_73189().method_1028(x, y, z) < 2.25) {
            this.burstAt = new class_243(x, y, z);
            this.burstTime = Forms.clock();
            return;
        }
        if (this.phase == MorphPhase.HUMAN || this.swarm == null || this.mob.active() || this.wanted.disguise() != null) {
            return;
        }
        this.hits.explosionAt(player, this.swarm, this.body, new class_243(x, y, z), this.anchorX, this.anchorY, this.anchorZ, Forms.clock());
    }

    public float waterSurfaceY() {
        return this.water.surfaceY();
    }

    public float rowPhase() {
        return this.water.rowPhase();
    }
}

