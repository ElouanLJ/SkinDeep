/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1041
 *  net.minecraft.class_1306
 *  net.minecraft.class_156
 *  net.minecraft.class_2960
 *  net.minecraft.class_310
 *  net.minecraft.class_3532
 *  net.minecraft.class_638
 *  net.minecraft.class_742
 *  org.jetbrains.annotations.Nullable
 */
package fr.skindeep.client.form;

import fr.skindeep.client.disguise.BlockSkin;
import fr.skindeep.client.disguise.DisguiseShape;
import fr.skindeep.client.form.FirstPersonArms;
import fr.skindeep.client.form.Forms;
import fr.skindeep.client.form.PlayerForm;
import fr.skindeep.client.swarm.BodyCapture;
import fr.skindeep.client.swarm.BodyFrame;
import fr.skindeep.client.swarm.MorphPhase;
import fr.skindeep.client.swarm.RawQuads;
import fr.skindeep.client.swarm.Swarm;
import fr.skindeep.network.Disguise;
import net.minecraft.class_1041;
import net.minecraft.class_1306;
import net.minecraft.class_156;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_3532;
import net.minecraft.class_638;
import net.minecraft.class_742;
import org.jetbrains.annotations.Nullable;

public final class FirstPersonCube {
    private static final float HAND_PASS_FOV = 70.0f;
    private static final float DEPTH = 0.3f;
    private static final int BANDS = 3;
    private static final long STALE_NANOS = 250000000L;
    private static final float MAX_FRAME_DT = 0.05f;
    private static final BodyCapture CAPTURE = new BodyCapture();
    private static final RawQuads QUADS = new RawQuads();
    private static final BodyFrame ARM = new BodyFrame();
    private static final BodyFrame FRAME = new BodyFrame();
    private static final Swarm.Motion MOTION = new Swarm.Motion();
    @Nullable
    private static Swarm swarm;
    @Nullable
    private static DisguiseShape disguiseShape;
    @Nullable
    private static Disguise shapeFor;
    private static float presence;
    private static long lastNanos;

    private FirstPersonCube() {
    }

    public static boolean hidesHands(@Nullable PlayerForm form) {
        return form != null && form.hidesModel() && form.wanted().cube();
    }

    @Nullable
    public static View update(class_742 player, @Nullable PlayerForm form) {
        long now = class_156.method_648();
        boolean stale = lastNanos == 0L || now - lastNanos > 250000000L;
        float dt = stale ? 0.0f : Math.min(0.05f, (float)(now - lastNanos) / 1.0E9f);
        lastNanos = now;
        if (class_310.method_1551().method_1493()) {
            dt = 0.0f;
        }
        boolean inCube = FirstPersonCube.hidesHands(form);
        class_1306 side = player.method_6068();
        if (inCube && swarm == null && !FirstPersonCube.enter(player, side)) {
            return null;
        }
        if (swarm == null) {
            return null;
        }
        if (inCube) {
            presence = 1.0f;
            FirstPersonCube.layoutFrame();
        } else {
            if (stale) {
                swarm = null;
                return null;
            }
            if ((presence -= dt / 0.3f) <= 0.0f) {
                swarm = null;
                return null;
            }
            FirstPersonCube.gatherTowardHand(side);
        }
        DisguiseShape disguise = FirstPersonCube.frameDisguise(player, form);
        Swarm.Motion m = FirstPersonCube.motion(dt);
        m.disguise = disguise;
        m.disguiseMovesVoxels = false;
        m.disguiseForming = form == null || form.disguiseForming();
        m.disguiseTime = form != null ? form.disguiseTime() : 0.0f;
        swarm.step(m, FRAME);
        return new View(swarm, FRAME, CAPTURE.skin(), disguise);
    }

    @Nullable
    private static DisguiseShape frameDisguise(class_742 player, @Nullable PlayerForm form) {
        DisguiseShape body;
        Disguise disguise = form != null ? form.disguise() : null;
        DisguiseShape disguiseShape = body = form != null ? form.disguiseShape() : null;
        if (disguise == null || body == null) {
            return null;
        }
        if (FirstPersonCube.disguiseShape == null || FirstPersonCube.disguiseShape.owner != swarm || !disguise.equals(shapeFor) || disguise.isFluid() && FirstPersonCube.disguiseShape.skin != body.skin) {
            BlockSkin skin = disguise.isFluid() ? body.skin : BlockSkin.of(disguise.state(), disguise.pos(), (class_638)player.method_73183());
            FirstPersonCube.disguiseShape = DisguiseShape.forFrame(swarm, skin, body);
            shapeFor = disguise;
        }
        return FirstPersonCube.disguiseShape;
    }

    public static void clear() {
        swarm = null;
        disguiseShape = null;
        shapeFor = null;
        lastNanos = 0L;
    }

    private static boolean enter(class_742 player, class_1306 side) {
        if (!CAPTURE.captureArm(player, side, QUADS)) {
            return false;
        }
        ARM.update(QUADS);
        if (FirstPersonCube.ARM.count == 0) {
            return false;
        }
        FRAME.resize(FirstPersonCube.ARM.count);
        System.arraycopy(FirstPersonCube.ARM.texU, 0, FirstPersonCube.FRAME.texU, 0, FirstPersonCube.ARM.count);
        System.arraycopy(FirstPersonCube.ARM.texV, 0, FirstPersonCube.FRAME.texV, 0, FirstPersonCube.ARM.count);
        FirstPersonCube.layoutFrame();
        swarm = new Swarm(FRAME);
        float sideSign = side == class_1306.field_6183 ? 1.0f : -1.0f;
        swarm.gatherAt(0.45f * sideSign, -0.45f, -0.6f, 0.15f, Forms.clock());
        FirstPersonArms.clear();
        presence = 1.0f;
        return true;
    }

    private static void layoutFrame() {
        int count = FirstPersonCube.FRAME.count;
        class_1041 window = class_310.method_1551().method_22683();
        float aspect = (float)window.method_4489() / (float)Math.max(1, window.method_4506());
        float halfHeight = 0.3f * (float)Math.tan(Math.toRadians(70.0) * 0.5);
        float halfWidth = halfHeight * aspect;
        float edge = 12.0f * (halfWidth + halfHeight) / (float)Math.max(1, count);
        for (int k = 0; k < count; ++k) {
            float y;
            float x;
            float rh;
            float inset;
            float rw;
            int band = k % 3;
            float along = class_3532.method_22450((float)((float)(k / 3) * 0.618034f + (float)band * 0.31f));
            float d = along * 4.0f * ((rw = halfWidth - (inset = ((float)band + 0.35f) * edge)) + (rh = halfHeight - inset));
            if (d < 2.0f * rw) {
                x = -rw + d;
                y = rh;
            } else {
                float f;
                d -= 2.0f * rw;
                if (f < 2.0f * rh) {
                    x = rw;
                    y = rh - d;
                } else {
                    float f2;
                    d -= 2.0f * rh;
                    if (f2 < 2.0f * rw) {
                        x = rw - d;
                        y = -rh;
                    } else {
                        x = -rw;
                        y = -rh + (d -= 2.0f * rw);
                    }
                }
            }
            float depth = 0.3f + (float)band * edge * 0.6f;
            float perspective = depth / 0.3f;
            FirstPersonCube.FRAME.cx[k] = x * perspective;
            FirstPersonCube.FRAME.cy[k] = y * perspective;
            FirstPersonCube.FRAME.cz[k] = -depth;
            FirstPersonCube.setAxes(k, edge);
        }
    }

    private static void gatherTowardHand(class_1306 side) {
        float sideSign = side == class_1306.field_6183 ? 1.0f : -1.0f;
        for (int k = 0; k < FirstPersonCube.FRAME.count; ++k) {
            FirstPersonCube.FRAME.cx[k] = 0.45f * sideSign + (FirstPersonCube.swarm.r0[k] - 0.5f) * 0.15f;
            FirstPersonCube.FRAME.cy[k] = -0.45f + (FirstPersonCube.swarm.r1[k] - 0.5f) * 0.15f;
            FirstPersonCube.FRAME.cz[k] = -0.6f + (FirstPersonCube.swarm.r2[k] - 0.5f) * 0.15f;
        }
    }

    private static void setAxes(int k, float edge) {
        FirstPersonCube.FRAME.ux[k] = edge;
        FirstPersonCube.FRAME.uy[k] = 0.0f;
        FirstPersonCube.FRAME.uz[k] = 0.0f;
        FirstPersonCube.FRAME.vx[k] = 0.0f;
        FirstPersonCube.FRAME.vy[k] = edge;
        FirstPersonCube.FRAME.vz[k] = 0.0f;
        FirstPersonCube.FRAME.nx[k] = 0.0f;
        FirstPersonCube.FRAME.ny[k] = 0.0f;
        FirstPersonCube.FRAME.nz[k] = edge;
    }

    private static Swarm.Motion motion(float dt) {
        Swarm.Motion m = MOTION;
        m.dt = dt;
        m.time = Forms.clock();
        m.phase = MorphPhase.SWARM;
        m.phaseTime = 0.0f;
        m.moveZ = 0.0f;
        m.moveY = 0.0f;
        m.moveX = 0.0f;
        m.velZ = 0.0f;
        m.velY = 0.0f;
        m.velX = 0.0f;
        m.teleported = true;
        m.looseness = 0.15f;
        m.scale = presence * presence * (3.0f - 2.0f * presence);
        return m;
    }

    public record View(Swarm swarm, BodyFrame frame, class_2960 skin, @Nullable DisguiseShape disguise) {
    }
}

