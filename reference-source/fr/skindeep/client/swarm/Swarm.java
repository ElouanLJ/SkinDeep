/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_3532
 *  org.jetbrains.annotations.Nullable
 */
package fr.skindeep.client.swarm;

import fr.skindeep.client.disguise.BlockSkin;
import fr.skindeep.client.disguise.DisguiseShape;
import fr.skindeep.client.render.VoxelTypes;
import fr.skindeep.client.swarm.Blast;
import fr.skindeep.client.swarm.BlobBody;
import fr.skindeep.client.swarm.BlobPose;
import fr.skindeep.client.swarm.Blow;
import fr.skindeep.client.swarm.BoatHull;
import fr.skindeep.client.swarm.BodyFrame;
import fr.skindeep.client.swarm.CubeLayout;
import fr.skindeep.client.swarm.Flight;
import fr.skindeep.client.swarm.FlowField;
import fr.skindeep.client.swarm.GroundField;
import fr.skindeep.client.swarm.HardLanding;
import fr.skindeep.client.swarm.MorphPhase;
import fr.skindeep.client.swarm.Parting;
import fr.skindeep.client.swarm.Shapeshift;
import fr.skindeep.client.swarm.SmotherShell;
import fr.skindeep.client.swarm.ToolMotes;
import fr.skindeep.client.swarm.WingHull;
import fr.skindeep.client.swarm.WingPose;
import fr.skindeep.power.ArmTool;
import java.util.Arrays;
import net.minecraft.class_3532;
import org.jetbrains.annotations.Nullable;

public final class Swarm {
    private static final float TAU = (float)Math.PI * 2;
    private static final float QUARTER_TURN = 1.5707964f;
    public final int size;
    public final float[] px;
    public final float[] py;
    public final float[] pz;
    public final float[] vx;
    public final float[] vy;
    public final float[] vz;
    public final float[] tx;
    public final float[] ty;
    public final float[] tz;
    public final float[] cohesion;
    public final float[] holdUntil;
    public final float[] pin;
    public final float[] form;
    public final float[] scale;
    public final float[] spin;
    public final float[] spinX;
    public final float[] spinY;
    public final float[] spinZ;
    public final float[] spinRate;
    public final float[] activation;
    public final float[] r0;
    public final float[] r1;
    public final float[] r2;
    public final float[] r3;
    public final CubeLayout cubeLayout;
    public final float[] cubeShare;
    public final float[] blockShare;
    public final float[] blockFlush;
    public final float[] waterShare;
    private final BoatHull boat;
    private final float[] boatPlace = new float[3];
    public final float[] climbShare;
    private final BlobBody blob;
    private final float[] blobPlace = new float[3];
    public final float[] smotherShare;
    private final SmotherShell smother;
    private final float[] smotherPlace = new float[3];
    public final float[] wingShare;
    private final WingHull wing;
    private final float[] wingPlace = new float[3];
    @Nullable
    private Object[] elytraOf;
    private boolean[] elytraMaterial = new boolean[0];
    private final HardLanding landing;
    private final Parting parting;
    private final Blast blast;
    private final ToolMotes toolArm;
    @Nullable
    public Shapeshift shift;
    @Nullable
    private Flight flight;
    private float flightEndTime = -100.0f;
    private boolean spreading;
    private float flightStartTime;
    private static final float HEAD_TOP_SHARE = 0.85f;
    private float[] headLags = new float[0];
    private float lastLift;
    private static final float HEAD_FROM = 1.8f;

    public Swarm(BodyFrame body) {
        this(body, null, null);
    }

    Swarm(BodyFrame body, @Nullable Swarm from, @Nullable int[] source) {
        this.size = body.count;
        this.px = new float[this.size];
        this.py = new float[this.size];
        this.pz = new float[this.size];
        this.vx = new float[this.size];
        this.vy = new float[this.size];
        this.vz = new float[this.size];
        this.tx = new float[this.size];
        this.ty = new float[this.size];
        this.tz = new float[this.size];
        this.cohesion = new float[this.size];
        this.holdUntil = new float[this.size];
        this.pin = new float[this.size];
        this.form = new float[this.size];
        this.scale = new float[this.size];
        this.cubeShare = new float[this.size];
        this.blockShare = new float[this.size];
        this.blockFlush = new float[this.size];
        this.waterShare = new float[this.size];
        this.boat = new BoatHull(this.size);
        this.climbShare = new float[this.size];
        this.blob = new BlobBody(this.size);
        this.smotherShare = new float[this.size];
        this.smother = new SmotherShell(this.size);
        this.wingShare = new float[this.size];
        this.wing = new WingHull(this.size);
        this.landing = new HardLanding(this.size);
        this.parting = new Parting(this.size);
        this.blast = new Blast(this.size);
        this.toolArm = new ToolMotes(this.size);
        this.spin = new float[this.size];
        this.spinX = new float[this.size];
        this.spinY = new float[this.size];
        this.spinZ = new float[this.size];
        this.spinRate = new float[this.size];
        this.activation = new float[this.size];
        this.r0 = new float[this.size];
        this.r1 = new float[this.size];
        this.r2 = new float[this.size];
        this.r3 = new float[this.size];
        for (int k = 0; k < this.size; ++k) {
            this.r0[k] = Swarm.hash(k, 1);
            this.r1[k] = Swarm.hash(k, 2);
            this.r2[k] = Swarm.hash(k, 3);
            this.r3[k] = Swarm.hash(k, 4);
            float axisTheta = Swarm.hash(k, 5) * ((float)Math.PI * 2);
            float axisZ = Swarm.hash(k, 6) * 2.0f - 1.0f;
            float ring = (float)Math.sqrt(1.0f - axisZ * axisZ);
            this.spinX[k] = ring * class_3532.method_15362((double)axisTheta);
            this.spinY[k] = ring * class_3532.method_15374((double)axisTheta);
            this.spinZ[k] = axisZ;
            this.spinRate[k] = (4.0f + 9.0f * Swarm.hash(k, 7)) * (Swarm.hash(k, 8) < 0.5f ? -1.0f : 1.0f);
        }
        this.snapToBody(body);
        if (from != null && source != null) {
            this.inherit(from, source);
        }
        this.cubeLayout = new CubeLayout(body, this.size);
    }

    private void inherit(Swarm from, int[] source) {
        for (int k = 0; k < this.size; ++k) {
            int s = source[k];
            this.px[k] = class_3532.method_16439((float)from.pin[s], (float)from.px[s], (float)from.tx[s]);
            this.py[k] = class_3532.method_16439((float)from.pin[s], (float)from.py[s], (float)from.ty[s]);
            this.pz[k] = class_3532.method_16439((float)from.pin[s], (float)from.pz[s], (float)from.tz[s]);
            this.vx[k] = from.vx[s];
            this.vy[k] = from.vy[s];
            this.vz[k] = from.vz[s];
            this.cohesion[k] = Math.min(from.cohesion[s], 0.15f);
            this.holdUntil[k] = from.holdUntil[s];
            this.pin[k] = 0.0f;
            this.form[k] = Math.max(from.form[s], 1.0f - from.pin[s]);
            this.scale[k] = from.scale[s];
            this.spin[k] = from.spin[s];
            this.spinX[k] = from.spinX[s];
            this.spinY[k] = from.spinY[s];
            this.spinZ[k] = from.spinZ[s];
            this.spinRate[k] = from.spinRate[s];
            this.r0[k] = from.r0[s];
            this.r1[k] = from.r1[s];
            this.r2[k] = from.r2[s];
            this.r3[k] = from.r3[s];
            this.activation[k] = -1.0f;
        }
    }

    static Swarm continued(BodyFrame body, Swarm from, int[] source, boolean[] same) {
        Swarm s = new Swarm(body);
        for (int k = 0; k < s.size; ++k) {
            int o = source[k];
            s.px[k] = from.px[o];
            s.py[k] = from.py[o];
            s.pz[k] = from.pz[o];
            s.vx[k] = from.vx[o];
            s.vy[k] = from.vy[o];
            s.vz[k] = from.vz[o];
            s.tx[k] = from.tx[o];
            s.ty[k] = from.ty[o];
            s.tz[k] = from.tz[o];
            s.cohesion[k] = from.cohesion[o];
            s.holdUntil[k] = from.holdUntil[o];
            s.pin[k] = from.pin[o];
            s.form[k] = from.form[o];
            s.scale[k] = from.scale[o];
            s.activation[k] = from.activation[o];
            s.cubeShare[k] = from.cubeShare[o];
            s.blockShare[k] = from.blockShare[o];
            s.blockFlush[k] = from.blockFlush[o];
            s.climbShare[k] = from.climbShare[o];
            s.smotherShare[k] = from.smotherShare[o];
            s.spin[k] = from.spin[o];
            if (!same[k]) continue;
            s.spinX[k] = from.spinX[o];
            s.spinY[k] = from.spinY[o];
            s.spinZ[k] = from.spinZ[o];
            s.spinRate[k] = from.spinRate[o];
            s.r0[k] = from.r0[o];
            s.r1[k] = from.r1[o];
            s.r2[k] = from.r2[o];
            s.r3[k] = from.r3[o];
        }
        s.flightEndTime = from.flightEndTime;
        s.flightStartTime = from.flightStartTime;
        s.landing.continueFrom(from.landing, source);
        return s;
    }

    public boolean waterActive() {
        return this.boat.active();
    }

    public float boatYaw() {
        return this.boat.yaw();
    }

    public boolean onPaddle(int k) {
        return this.boat.onPaddle(k);
    }

    public float boatSpacing() {
        return this.boat.spacing();
    }

    public float boatFloor(int k) {
        return this.boat.floor(k);
    }

    public boolean climbActive() {
        return this.blob.active();
    }

    public boolean smotherActive() {
        return this.smother.active();
    }

    public float climbSpacing() {
        return this.blob.spacing();
    }

    public void climbFrame(int k, float[] out) {
        System.arraycopy(this.blob.frames, k * 9, out, 0, 9);
    }

    public void headLag(BodyFrame body, float[] out) {
        float x = 0.0f;
        float z = 0.0f;
        int n = 0;
        if (this.headLags.length < this.size) {
            this.headLags = new float[this.size];
        }
        for (int k = 0; k < this.size && k < body.count; ++k) {
            if (body.cy[k] < 1.8f || this.wingShare[k] > 0.0f) continue;
            x += this.px[k] - this.tx[k];
            z += this.pz[k] - this.tz[k];
            this.headLags[n++] = this.py[k] - this.ty[k];
        }
        if (n == 0) {
            out[2] = 0.0f;
            out[1] = 0.0f;
            out[0] = 0.0f;
            return;
        }
        Arrays.sort(this.headLags, 0, n);
        out[0] = x / (float)n;
        out[1] = this.headLags[Math.min(n - 1, (int)((float)n * 0.85f))];
        out[2] = z / (float)n;
    }

    public boolean wingsActive() {
        return this.wing.active();
    }

    public boolean wingLook(int k) {
        return this.wing.looksLikeFeather(k);
    }

    public int wingPatchFrom(int k) {
        return this.wing.patchFrom(k);
    }

    public int wingPatchTo(int k) {
        return this.wing.patchTo(k);
    }

    public int wingPatchMain(int k) {
        return this.wing.patchMain(k);
    }

    public float wingSplit(int k) {
        return this.wing.split(k);
    }

    public void wingPatchOffset(int k, int place, float[] out) {
        this.wing.patchOffset(k, place, out);
    }

    public void wingPlaceFrame(int k, int place, float[] out) {
        this.wing.placeFrame(k, place, out);
    }

    public int wingColor(int place) {
        return this.wing.color(place);
    }

    public float wingGlow(int k, int place) {
        return this.wing.glow(k, place);
    }

    public boolean wingHot(int k) {
        return this.wing.hot(k);
    }

    public void wingFrame(int k, float[] out) {
        System.arraycopy(this.wing.frames, k * 9, out, 0, 9);
    }

    public ToolMotes toolArm() {
        return this.toolArm;
    }

    public void snapToBody(BodyFrame body) {
        for (int k = 0; k < this.size; ++k) {
            this.px[k] = this.tx[k] = body.cx[k];
            this.py[k] = this.ty[k] = body.cy[k];
            this.pz[k] = this.tz[k] = body.cz[k];
            this.vz[k] = 0.0f;
            this.vy[k] = 0.0f;
            this.vx[k] = 0.0f;
            this.cohesion[k] = 1.0f;
            this.holdUntil[k] = 0.0f;
            this.pin[k] = 1.0f;
            this.form[k] = 0.0f;
            this.spin[k] = 0.0f;
            this.scale[k] = 1.0f;
            this.activation[k] = -1.0f;
        }
    }

    public void beginMorphIn(BodyFrame body) {
        this.beginMorphIn(body, 0.0f);
    }

    public void beginMorphIn(BodyFrame body, float startTime) {
        for (int k = 0; k < this.size; ++k) {
            this.activation[k] = startTime + body.height(k) * 0.5f + this.r0[k] * 0.12f;
        }
    }

    public void gatherAt(float x, float y, float z, float spread, float time) {
        for (int k = 0; k < this.size; ++k) {
            this.px[k] = x + (this.r0[k] - 0.5f) * spread;
            this.py[k] = y + (this.r1[k] - 0.5f) * spread;
            this.pz[k] = z + (this.r2[k] - 0.5f) * spread;
            this.vz[k] = 0.0f;
            this.vy[k] = 0.0f;
            this.vx[k] = 0.0f;
            this.pin[k] = 0.0f;
            this.form[k] = 1.0f;
            this.cohesion[k] = 0.2f;
            this.holdUntil[k] = time + 0.03f + 0.2f * this.r3[k];
            this.activation[k] = -1.0f;
        }
    }

    public void onJump(float time) {
        for (int k = 0; k < this.size; ++k) {
            if (this.pin[k] > 0.5f || this.waterShare[k] > 0.5f || this.climbShare[k] > 0.5f || this.smotherShare[k] > 0.5f) continue;
            this.cohesion[k] = Math.min(this.cohesion[k], 0.3f + 0.5f * this.r1[k] * this.r1[k]);
            this.holdUntil[k] = time + 0.04f + 0.18f * this.r2[k];
            int n = k;
            this.vx[n] = this.vx[n] + (this.r0[k] - 0.5f) * 0.8f;
            int n2 = k;
            this.vy[n2] = this.vy[n2] + (this.r3[k] - 0.3f) * 0.6f;
            int n3 = k;
            this.vz[n3] = this.vz[n3] + (this.r2[k] - 0.5f) * 0.8f;
        }
    }

    public void onLand(BodyFrame body, float time, float impact) {
        for (int k = 0; k < this.size; ++k) {
            if (this.pin[k] > 0.5f || this.waterShare[k] > 0.5f || this.climbShare[k] > 0.5f || this.smotherShare[k] > 0.5f) continue;
            float h = body.height(k);
            this.holdUntil[k] = time + h * 0.22f + 0.05f * this.r0[k];
            this.cohesion[k] = Math.min(this.cohesion[k], 0.5f - 0.3f * impact * (1.0f - h));
            if (!(h < 0.4f)) continue;
            float radial = (float)Math.sqrt(this.px[k] * this.px[k] + this.pz[k] * this.pz[k]) + 0.001f;
            float push = impact * 3.0f * (1.0f - h / 0.4f) * (0.5f + this.r1[k]);
            int n = k;
            this.vx[n] = this.vx[n] + this.px[k] / radial * push;
            int n2 = k;
            this.vz[n2] = this.vz[n2] + this.pz[k] / radial * push;
            int n3 = k;
            this.vy[n3] = this.vy[n3] + impact * 1.4f * this.r2[k];
        }
    }

    public void onImpact(BodyFrame body, float time, float strength, float fallSpeed) {
        this.landing.begin(this, body, time, strength, fallSpeed);
    }

    public boolean impactActive() {
        return this.landing.active;
    }

    public float impactTime() {
        return this.landing.time;
    }

    public float spillLevel() {
        return this.landing.spillLevel;
    }

    public float splashReturnDelay(float a, float b) {
        return this.landing.returnDelay(a, b);
    }

    public float firstPersonVisibility(int k, float eyeX, float eyeY, float eyeZ) {
        float ez;
        float ey;
        float ex;
        boolean flown = this.flight != null && this.flight.departed(k);
        float water = 0.0f;
        if (this.waterShare[k] > 0.0f) {
            ex = this.px[k] - eyeX;
            ey = this.py[k] - eyeY;
            ez = this.pz[k] - eyeZ;
            water = this.waterShare[k] * Swarm.smooth(class_3532.method_15363((float)(((float)Math.sqrt(ex * ex + ey * ey + ez * ez) - 0.15f) / 0.2f), (float)0.0f, (float)1.0f));
        }
        if (this.climbShare[k] > 0.0f) {
            ex = this.px[k] - eyeX;
            ey = this.py[k] - eyeY;
            ez = this.pz[k] - eyeZ;
            float near = this.blob.inPod(k) ? 0.25f : 0.55f;
            float fromEye = Swarm.smooth(class_3532.method_15363((float)(((float)Math.sqrt(ex * ex + ey * ey + ez * ez) - near) / 0.25f), (float)0.0f, (float)1.0f));
            water = Math.max(water, this.climbShare[k] * fromEye);
        }
        if (this.smotherShare[k] > 0.0f) {
            ex = this.px[k] - eyeX;
            ey = this.py[k] - eyeY;
            ez = this.pz[k] - eyeZ;
            float fromEye = Swarm.smooth(class_3532.method_15363((float)(((float)Math.sqrt(ex * ex + ey * ey + ez * ez) - 0.35f) / 0.3f), (float)0.0f, (float)1.0f));
            water = Math.max(water, this.smotherShare[k] * fromEye);
        }
        if (this.spreading && this.blockShare[k] > 0.0f) {
            ex = this.px[k] - eyeX;
            ey = this.py[k] - eyeY;
            ez = this.pz[k] - eyeZ;
            return Swarm.smooth(class_3532.method_15363((float)(((float)Math.sqrt(ex * ex + ey * ey + ez * ez) - 0.35f) / 0.4f), (float)0.0f, (float)1.0f));
        }
        if (!(flown || this.landing.active && this.landing.splashed[k] || this.blast.away(k))) {
            return water;
        }
        float dx = this.px[k] - this.tx[k];
        float dy = this.py[k] - this.ty[k];
        float dz = this.pz[k] - this.tz[k];
        float toBody = (float)Math.sqrt(dx * dx + dy * dy + dz * dz);
        if (flown) {
            toBody = Math.min(toBody, (float)Math.sqrt((dx += this.flight.destX) * dx + (dy += this.flight.destY) * dy + (dz += this.flight.destZ) * dz));
        }
        float fromBody = class_3532.method_15363((float)((toBody - 0.2f) / 0.35f), (float)0.0f, (float)1.0f);
        float ex2 = this.px[k] - eyeX;
        float ey2 = this.py[k] - eyeY;
        float ez2 = this.pz[k] - eyeZ;
        float fromEye = class_3532.method_15363((float)(((float)Math.sqrt(ex2 * ex2 + ey2 * ey2 + ez2 * ez2) - 0.5f) / 0.5f), (float)0.0f, (float)1.0f);
        return Math.max(water, Swarm.smooth(fromBody) * Swarm.smooth(fromEye));
    }

    static float smooth(float t) {
        return t * t * (3.0f - 2.0f * t);
    }

    public void beginFlight(BodyFrame body, float time, float dx, float dy, float dz, float hx, float hy, float hz) {
        this.flight = Flight.plan(this, body, time, dx, dy, dz, hx, hy, hz);
        this.flightStartTime = time;
    }

    public void beginSqueeze(BodyFrame body, float time, float dx, float dy, float dz, float[] holes, float dirX, float dirZ, float depth) {
        this.flight = Flight.squeeze(this, body, time, dx, dy, dz, holes, dirX, dirZ, depth);
        this.flightStartTime = time;
    }

    public void cancelFlight(float time) {
        if (this.flight == null) {
            return;
        }
        for (int k = 0; k < this.size; ++k) {
            if (!this.flight.departed(k)) continue;
            this.cohesion[k] = Math.min(this.cohesion[k], 0.25f);
            this.holdUntil[k] = time + 0.1f * this.r0[k];
        }
        this.flight = null;
    }

    public float cameraGlide(float time) {
        return this.flight != null ? this.flight.cameraGlide(time) : -1.0f;
    }

    public void cameraArc(float glide, float[] out) {
        if (this.flight != null) {
            this.flight.cameraArc(glide, out);
        } else {
            out[2] = 0.0f;
            out[1] = 0.0f;
            out[0] = 0.0f;
        }
    }

    public boolean squeezing() {
        return this.flight != null && this.flight.squeeze();
    }

    public boolean flying() {
        return this.flight != null;
    }

    public boolean flightLanded(float time) {
        return this.flight != null && this.flight.allLanded(time);
    }

    public float flightStartTime() {
        return this.flightStartTime;
    }

    public float flightEndTime() {
        return this.flightEndTime;
    }

    public void onBlow(float time, float hx, float hy, float hz, float dx, float dy, float dz, float strength) {
        Blow.strike(this, time, hx, hy, hz, dx, dy, dz, strength);
    }

    public void onBlast(BodyFrame body, float time, float ex, float ey, float ez, float strength) {
        this.blast.begin(this, body, time, ex, ey, ez, strength);
    }

    public boolean onTheGround() {
        return this.blast.active || this.landing.active;
    }

    public boolean blastActive() {
        return this.blast.active;
    }

    public boolean blastHoldsBody(float time) {
        return this.blast.holdsBody(time);
    }

    public float blastTornShare() {
        return this.blast.tornShare;
    }

    public float partingWidest() {
        return this.parting.widest;
    }

    public float partingClearance() {
        return this.parting.clearance;
    }

    public float partingSliceBlocked() {
        return this.parting.sliceVoxels < 20 ? -1.0f : (float)this.parting.sliceBlocked / (float)this.parting.sliceVoxels;
    }

    public boolean spreading() {
        return this.spreading;
    }

    public void step(Motion m, BodyFrame body) {
        float dt = m.dt;
        if (dt <= 0.0f) {
            return;
        }
        this.spreading = m.disguise != null && m.disguise.leavesBody;
        float lifted = m.lift - this.lastLift;
        this.lastLift = m.lift;
        if (lifted != 0.0f) {
            int k = 0;
            while (k < this.size) {
                int n = k++;
                this.py[n] = this.py[n] + lifted;
            }
        }
        float pinRelease = 1.0f - (float)Math.exp(-dt * 4.0f);
        float formEase = 1.0f - (float)Math.exp(-dt * 7.0f);
        Flight flight = this.flight;
        if (flight != null) {
            if (flight.reached() && flight.allLanded(m.time)) {
                flight = null;
                this.flight = null;
                this.flightEndTime = m.time;
            } else {
                flight.followAnchor(m.moveX, m.moveY, m.moveZ);
            }
        }
        this.landing.update(m.time);
        this.blast.update(m.time);
        boolean crashing = this.landing.crashing(m.time);
        this.boat.follow(this, body, m);
        this.blob.begin(body, m);
        this.smother.begin(body, m);
        this.wing.begin(body, m);
        this.parting.begin(m);
        this.toolArm.begin(body, m);
        Shapeshift shift = this.shift;
        if (shift != null && shift.fromIsStale()) {
            shift.abort();
        }
        for (int k = 0; k < this.size; ++k) {
            float lastX = this.tx[k];
            float lastY = this.ty[k];
            float lastZ = this.tz[k];
            float wasClimbing = this.climbShare[k];
            this.computeTarget(k, m, body);
            if (shift != null && !shift.finished()) {
                if (shift.holds(k, m.time)) {
                    this.holdOnOldLook(k, shift);
                    continue;
                }
                if (shift.takeLaunch(k)) {
                    this.launchFromOldLook(k, m.time, shift);
                }
            }
            if (m.phase != MorphPhase.MORPH_OUT && this.activation[k] >= 0.0f) {
                if (m.phaseTime < this.activation[k]) {
                    this.holdOnBody(k, m);
                    continue;
                }
                this.launch(k, m.time, body);
            }
            float pinGoal = m.phase == MorphPhase.MORPH_OUT ? this.morphOutPin(k, m.phaseTime, body) : 0.0f;
            this.pin[k] = pinGoal >= this.pin[k] ? pinGoal : this.pin[k] + (pinGoal - this.pin[k]) * pinRelease;
            float formGoal = m.phase == MorphPhase.MORPH_OUT ? 1.0f - pinGoal : 1.0f;
            this.form[k] = Math.min(this.form[k] + (formGoal - this.form[k]) * formEase, 1.0f - this.pin[k]);
            if (flight != null && flight.fly(this, k, m.time, dt)) {
                this.updateSpin(k, m, dt);
                continue;
            }
            this.blast.reach(this, k, m.time);
            if (this.blast.free(this, k, m.time)) {
                this.blast.flyFree(this, k, m, dt);
                this.updateSpin(k, m, dt);
                continue;
            }
            if (this.landing.free(this, k, m.time)) {
                this.landing.flyFree(this, k, m, dt);
                this.updateSpin(k, m, dt);
                continue;
            }
            this.updateCohesion(k, m, dt);
            float carried = Math.min(wasClimbing, this.climbShare[k]);
            if (carried > 0.0f) {
                this.carryAlong(k, m, carried, this.tx[k] - lastX, this.ty[k] - lastY, this.tz[k] - lastZ);
            }
            this.integrate(k, m, dt);
            this.boat.keepAfloat(this, k);
            this.landing.afterSpring(this, k, m, crashing, dt);
            this.updateSpin(k, m, dt);
        }
        if (shift != null) {
            shift.step(this, m);
            if (shift.finished()) {
                this.shift = null;
            }
        }
        this.recoverLost();
        this.toolArm.finish(this, body, m);
    }

    private void recoverLost() {
        for (int k = 0; k < this.size; ++k) {
            if (Float.isFinite(this.px[k] + this.py[k] + this.pz[k] + this.vx[k] + this.vy[k] + this.vz[k])) continue;
            boolean placed = Float.isFinite(this.tx[k] + this.ty[k] + this.tz[k]);
            this.px[k] = placed ? this.tx[k] : 0.0f;
            this.py[k] = placed ? this.ty[k] : 1.0f;
            this.pz[k] = placed ? this.tz[k] : 0.0f;
            this.vz[k] = 0.0f;
            this.vy[k] = 0.0f;
            this.vx[k] = 0.0f;
        }
    }

    private void holdOnOldLook(int k, Shapeshift shift) {
        int s = shift.source[k];
        BodyFrame from = shift.from;
        this.px[k] = this.tx[k] = from.cx[s];
        this.py[k] = this.ty[k] = from.cy[s];
        this.pz[k] = this.tz[k] = from.cz[s];
        this.vz[k] = 0.0f;
        this.vy[k] = 0.0f;
        this.vx[k] = 0.0f;
        this.pin[k] = 1.0f;
        this.form[k] = 0.0f;
        this.spin[k] = 0.0f;
        this.cohesion[k] = 1.0f;
    }

    private void launchFromOldLook(int k, float time, Shapeshift shift) {
        int s = shift.source[k];
        BodyFrame from = shift.from;
        this.px[k] = from.cx[s];
        this.py[k] = from.cy[s];
        this.pz[k] = from.cz[s];
        this.pin[k] = 0.0f;
        this.burst(k, time, from.nx[s], from.ny[s], from.nz[s]);
    }

    private void burst(int k, float time, float nx, float ny, float nz) {
        float nLen = (float)Math.sqrt(nx * nx + ny * ny + nz * nz) + 1.0E-6f;
        float speed = 0.6f + 1.8f * this.r1[k];
        this.vx[k] = nx / nLen * speed;
        this.vy[k] = ny / nLen * speed + 0.4f * this.r2[k];
        this.vz[k] = nz / nLen * speed;
        this.cohesion[k] = 0.0f;
        this.holdUntil[k] = time + 0.08f + 0.3f * this.r3[k];
    }

    private void computeTarget(int k, Motion m, BodyFrame body) {
        float onMob;
        float onBlob;
        float onBoat;
        float share;
        float bx = body.cx[k];
        float by = body.cy[k];
        float bz = body.cz[k];
        this.cubeShare[k] = share = Swarm.smooth(class_3532.method_15363((float)(m.cube * 1.5f - this.r0[k] * 0.5f), (float)0.0f, (float)1.0f));
        if (share > 0.0f) {
            bx += (this.cubeLayout.x[k] - bx) * share;
            by += (0.45f + this.cubeLayout.y[k] - by) * share;
            bz += (this.cubeLayout.z[k] - bz) * share;
        }
        this.blockShare[k] = 0.0f;
        this.blockFlush[k] = 0.0f;
        if (m.disguise != null && m.disguise.isBlock(k, m.disguiseForming, m.disguiseTime)) {
            this.blockFlush[k] = m.disguise.flush(k, m.disguiseForming, m.disguiseTime);
            this.blockShare[k] = 1.0f;
        }
        if (this.blockShare[k] > 0.0f && m.disguiseMovesVoxels) {
            int texel = m.disguise.texelOf[k];
            BlockSkin block = m.disguise.skin;
            if (texel >= 0) {
                bx = block.x[texel] - block.nx[texel] * 0.5f;
                by = m.blockCenterY + block.y[texel] - block.ny[texel] * 0.5f;
                bz = block.z[texel] - block.nz[texel] * 0.5f;
            } else {
                bx = 0.0f;
                by = m.blockCenterY;
                bz = 0.0f;
            }
        }
        this.waterShare[k] = 0.0f;
        if (this.blockShare[k] <= 0.0f && (onBoat = this.boat.target(this, k, m, this.boatPlace)) > 0.0f) {
            bx += (this.boatPlace[0] - bx) * onBoat;
            by += (this.boatPlace[1] - by) * onBoat;
            bz += (this.boatPlace[2] - bz) * onBoat;
            this.waterShare[k] = onBoat;
        }
        this.climbShare[k] = 0.0f;
        if (this.blockShare[k] <= 0.0f && (onBlob = this.blob.target(this, k, m, body, this.blobPlace)) > 0.0f) {
            bx += (this.blobPlace[0] - bx) * onBlob;
            by += (this.blobPlace[1] - by) * onBlob;
            bz += (this.blobPlace[2] - bz) * onBlob;
            this.climbShare[k] = onBlob;
        }
        this.smotherShare[k] = 0.0f;
        if (this.blockShare[k] <= 0.0f && (onMob = this.smother.target(this, k, m, body, this.smotherPlace)) > 0.0f) {
            bx += (this.smotherPlace[0] - bx) * onMob;
            by += (this.smotherPlace[1] - by) * onMob;
            bz += (this.smotherPlace[2] - bz) * onMob;
            this.smotherShare[k] = onMob;
        }
        this.wingShare[k] = 0.0f;
        if (this.blockShare[k] <= 0.0f) {
            float onWing = this.wing.target(this, k, m, this.wingPlace);
            if (onWing > 0.0f) {
                bx += (this.wingPlace[0] - bx) * onWing;
                by += (this.wingPlace[1] - by) * onWing;
                bz += (this.wingPlace[2] - bz) * onWing;
                this.wingShare[k] = onWing;
            } else if (this.climbShare[k] <= 0.0f && this.waterShare[k] <= 0.0f && this.wing.stooping()) {
                this.wingPlace[0] = bx;
                this.wingPlace[1] = by;
                this.wingPlace[2] = bz;
                this.wing.stoop(this.wingPlace);
                bx = this.wingPlace[0];
                by = this.wingPlace[1];
                bz = this.wingPlace[2];
            }
        }
        this.tx[k] = bx;
        this.ty[k] = by;
        this.tz[k] = bz;
        this.scale[k] = m.scale;
        if (this.smotherShare[k] > 0.0f) {
            int n = k;
            this.scale[n] = this.scale[n] * (1.0f + (this.smother.cover() - 1.0f) * this.smotherShare[k]);
        }
        if (m.elytraScale < 1.0f && this.isElytra(k, body)) {
            int n = k;
            this.scale[n] = this.scale[n] * m.elytraScale;
        }
        if (this.blockShare[k] > 0.0f) {
            int n = k;
            this.scale[n] = this.scale[n] * m.disguise.size(k, m.disguiseForming, m.disguiseTime);
        }
        if (this.landing.active) {
            this.landing.applyTarget(this, k, m.time, body);
        }
        if (this.parting.active()) {
            this.parting.apply(this, k, m.time, this.climbShare[k] <= 0.0f && (this.flight == null || !this.flight.departed(k)));
        }
        if (this.flight != null && this.flight.aimsAtDestination(k, m.time)) {
            int n = k;
            this.tx[n] = this.tx[n] + this.flight.destX;
            int n2 = k;
            this.ty[n2] = this.ty[n2] + this.flight.destY;
            int n3 = k;
            this.tz[n3] = this.tz[n3] + this.flight.destZ;
        }
        int n = k;
        this.ty[n] = this.ty[n] + m.lift;
    }

    private boolean isElytra(int k, BodyFrame body) {
        int material;
        if (body.types == null) {
            return false;
        }
        if (this.elytraOf != body.types) {
            this.elytraOf = body.types;
            this.elytraMaterial = new boolean[body.types.length];
            for (int i = 0; i < body.types.length; ++i) {
                this.elytraMaterial[i] = VoxelTypes.isElytra(body.types[i]);
            }
        }
        return (material = body.material[k]) < this.elytraMaterial.length && this.elytraMaterial[material];
    }

    private void holdOnBody(int k, Motion m) {
        this.px[k] = this.tx[k];
        this.py[k] = this.ty[k];
        this.pz[k] = this.tz[k];
        this.vz[k] = 0.0f;
        this.vy[k] = 0.0f;
        this.vx[k] = 0.0f;
        this.pin[k] = 1.0f;
    }

    private void launch(int k, float time, BodyFrame body) {
        this.activation[k] = -1.0f;
        this.burst(k, time, body.nx[k], body.ny[k], body.nz[k]);
    }

    private float morphOutPin(int k, float phaseTime, BodyFrame body) {
        float start = body.height(k) * 0.45f + this.r0[k] * 0.1f;
        return Swarm.smooth(class_3532.method_15363((float)((phaseTime - start) / 0.4f), (float)0.0f, (float)1.0f));
    }

    private void updateCohesion(int k, Motion m, float dt) {
        float firm;
        float climbing;
        float rest = 1.0f;
        if (m.phase != MorphPhase.MORPH_OUT) {
            rest -= m.wake * (float)Math.pow(this.r2[k], 2.5) * 0.85f;
            if (m.airborne) {
                rest = Math.min(rest, 0.55f + 0.45f * this.r0[k]);
            }
            if (this.r3[k] > 0.965f) {
                rest = Math.min(rest, 0.55f);
            }
            rest -= m.looseness * (0.3f + 0.7f * this.r2[k]);
        }
        if (this.waterShare[k] > 0.5f) {
            rest = 1.0f;
        }
        if ((climbing = this.climbShare[k]) > 0.0f) {
            rest = class_3532.method_16439((float)climbing, (float)rest, (float)class_3532.method_16439((float)Math.abs(2.0f * climbing - 1.0f), (float)0.75f, (float)0.9f));
        }
        if ((firm = this.toolArm.firmness(k)) > 0.0f) {
            rest = Math.max(rest, class_3532.method_16439((float)firm, (float)rest, (float)0.97f));
        }
        if (this.blockShare[k] > 0.0f) {
            rest = class_3532.method_16439((float)this.blockFlush[k], (float)0.7f, (float)1.0f);
        }
        if (m.time < this.holdUntil[k]) {
            return;
        }
        float rate = 3.5f * (rest < this.cohesion[k] ? 3.0f : 1.0f);
        int n = k;
        this.cohesion[n] = this.cohesion[n] + (rest - this.cohesion[k]) * (1.0f - (float)Math.exp(-dt * rate));
    }

    private void carryAlong(int k, Motion m, float share, float dx, float dy, float dz) {
        float wx = dx + m.moveX;
        float wy = dy + m.moveY;
        float wz = dz + m.moveZ;
        if (m.teleported) {
            return;
        }
        int n = k;
        this.px[n] = this.px[n] + wx * share;
        int n2 = k;
        this.py[n2] = this.py[n2] + wy * share;
        int n3 = k;
        this.pz[n3] = this.pz[n3] + wz * share;
    }

    private void integrate(int k, Motion m, float dt) {
        boolean departed;
        float c = this.cohesion[k];
        boolean bl = departed = this.flight != null && this.flight.departed(k);
        float inherit = departed ? 0.0f : (m.teleported ? 1.0f : 0.4f + 0.6f * c);
        inherit += (1.0f - inherit) * this.waterShare[k];
        float glide = Math.max(m.wingPose != null ? m.wingPose.gliding : 0.0f, m.gliding);
        if (!departed) {
            inherit += (1.0f - inherit) * 0.5f * Math.max(this.wingShare[k], glide);
        }
        if (!departed && m.phase == MorphPhase.MORPH_IN) {
            inherit += (1.0f - inherit) * glide;
        }
        int n = k;
        this.px[n] = this.px[n] - m.moveX * (1.0f - (inherit *= 1.0f - this.climbShare[k]));
        int n2 = k;
        this.py[n2] = this.py[n2] - m.moveY * (1.0f - inherit);
        int n3 = k;
        this.pz[n3] = this.pz[n3] - m.moveZ * (1.0f - inherit);
        float stiffness = class_3532.method_16439((float)(c * c), (float)7.0f, (float)260.0f) * (0.75f + 0.5f * this.r0[k]);
        float dampingRatio = 0.5f + 0.4f * c;
        float damping = 2.0f * (float)Math.sqrt(stiffness) * dampingRatio + (1.0f - c) * 1.4f;
        float flow = 3.2f * (1.0f - c);
        float t = m.time + this.r0[k] * 10.0f;
        float ax = stiffness * (this.tx[k] - this.px[k]) + flow * FlowField.x(this.py[k], this.pz[k], t);
        float ay = stiffness * (this.ty[k] - this.py[k]) + flow * FlowField.y(this.pz[k], this.px[k], t);
        float az = stiffness * (this.tz[k] - this.pz[k]) + flow * FlowField.z(this.px[k], this.py[k], t);
        float denominator = 1.0f + dt * damping + dt * dt * stiffness;
        this.vx[k] = (this.vx[k] + dt * ax) / denominator;
        this.vy[k] = (this.vy[k] + dt * ay) / denominator;
        this.vz[k] = (this.vz[k] + dt * az) / denominator;
        int n4 = k;
        this.px[n4] = this.px[n4] + this.vx[k] * dt;
        int n5 = k;
        this.py[n5] = this.py[n5] + this.vy[k] * dt;
        int n6 = k;
        this.pz[n6] = this.pz[n6] + this.vz[k] * dt;
    }

    private void updateSpin(int k, Motion m, float dt) {
        float aligned;
        float detach = Math.min(1.0f, (1.0f - this.cohesion[k]) * 1.5f);
        float angle = this.spin[k] + this.spinRate[k] * dt * detach;
        if ((angle += ((aligned = (float)Math.round(angle / 1.5707964f) * 1.5707964f) - angle) * (1.0f - (float)Math.exp(-dt * 6.0f * (1.0f - detach)))) > (float)Math.PI) {
            angle -= (float)Math.PI * 2;
        } else if (angle < (float)(-Math.PI)) {
            angle += (float)Math.PI * 2;
        }
        this.spin[k] = angle;
    }

    private static float hash(int k, int salt) {
        int h = k * -1640531535 + salt * -2048144777;
        h ^= h >>> 15;
        h *= 739982445;
        h ^= h >>> 12;
        h *= 695872825;
        h ^= h >>> 15;
        return (float)(h >>> 8) / 1.6777216E7f;
    }

    public static final class Motion {
        public float dt;
        public float time;
        public MorphPhase phase;
        public float phaseTime;
        public float moveX;
        public float moveY;
        public float moveZ;
        public float velX;
        public float velY;
        public float velZ;
        public boolean teleported;
        public float wake;
        public boolean airborne;
        public float cube;
        public float looseness;
        public float scale = 1.0f;
        @Nullable
        public DisguiseShape disguise;
        public boolean disguiseForming;
        public float disguiseTime;
        public float blockCenterY = 0.5f;
        public boolean disguiseMovesVoxels = true;
        public float water;
        public float waterY;
        public float boatYaw;
        public float boatBase = -0.08f;
        public float rowPhase;
        public float climb;
        public boolean climbForming;
        @Nullable
        public BlobPose blob;
        public float climbYaw;
        public float wings;
        @Nullable
        public WingPose wingPose;
        public float gliding;
        public float lift;
        public float elytraScale = 1.0f;
        public float smother;
        public boolean smotherForming;
        @Nullable
        public BodyFrame smotherFrame;
        public int smotherLayout;
        public float smotherX;
        public float smotherY;
        public float smotherZ;
        public float smotherSqueeze;
        public ArmTool tool = ArmTool.OFF;
        public float toolTime;
        public boolean toolHurry;
        public boolean toolLeft;
        public boolean firstPerson;
        public double anchorX;
        public double anchorY;
        public double anchorZ;
        @Nullable
        public GroundField ground;
        public float[] partings = new float[0];
        public int partingCount;
        public static final int PARTING_FLOATS = 12;
        public static final int PARTING_X = 0;
        public static final int PARTING_Y = 1;
        public static final int PARTING_Z = 2;
        public static final int PARTING_DX = 3;
        public static final int PARTING_DY = 4;
        public static final int PARTING_DZ = 5;
        public static final int PARTING_LEAD = 6;
        public static final int PARTING_WIDTH = 7;
        public static final int PARTING_NX = 8;
        public static final int PARTING_NY = 9;
        public static final int PARTING_NZ = 10;
        public static final int PARTING_KIND = 11;
    }
}

