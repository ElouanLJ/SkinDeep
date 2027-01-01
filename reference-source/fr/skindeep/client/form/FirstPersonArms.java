/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1306
 *  net.minecraft.class_156
 *  net.minecraft.class_2960
 *  net.minecraft.class_310
 *  net.minecraft.class_742
 *  org.jetbrains.annotations.Nullable
 */
package fr.skindeep.client.form;

import fr.skindeep.client.form.Forms;
import fr.skindeep.client.form.PlayerForm;
import fr.skindeep.client.swarm.BodyCapture;
import fr.skindeep.client.swarm.BodyFrame;
import fr.skindeep.client.swarm.Flight;
import fr.skindeep.client.swarm.MorphPhase;
import fr.skindeep.client.swarm.RawQuads;
import fr.skindeep.client.swarm.Swarm;
import java.util.EnumMap;
import java.util.Map;
import net.minecraft.class_1306;
import net.minecraft.class_156;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_742;
import org.jetbrains.annotations.Nullable;

public final class FirstPersonArms {
    private static final float HAND_Y = 0.9f;
    private static final float SHOULDER_Y = 0.1f;
    private static final float MAX_FRAME_DT = 0.05f;
    private static final float HAND_IN_BODY = 0.37f;
    private static final float SHOULDER_IN_BODY = 0.75f;
    private static final float ARM_SHARE_OF_BODY = 0.4f;
    private static final Map<class_1306, Arm> ARMS = new EnumMap<class_1306, Arm>(class_1306.class);

    private FirstPersonArms() {
    }

    @Nullable
    public static ArmSwarm update(class_742 player, class_1306 side) {
        PlayerForm form = Forms.get(player.method_5628());
        if (form == null || !form.hidesModel()) {
            ARMS.clear();
            return null;
        }
        Arm arm = ARMS.computeIfAbsent(side, s -> new Arm());
        if (!arm.capture.captureArm(player, side, arm.quads)) {
            return null;
        }
        boolean layoutChanged = arm.body.update(arm.quads);
        if (arm.body.count == 0) {
            return null;
        }
        float visibility = form.armVisibility();
        if ((arm.swarm == null || layoutChanged) && visibility < 1.0f) {
            arm.swarm = new Swarm(arm.body);
            float mx = 0.0f;
            float my = 0.0f;
            float mz = 0.0f;
            for (int k = 0; k < arm.body.count; ++k) {
                mx += arm.body.cx[k];
                my += arm.body.cy[k];
                mz += arm.body.cz[k];
            }
            float n = arm.body.count;
            arm.swarm.gatherAt(mx / n, my / n, mz / n, 0.35f, Forms.clock());
        } else if (arm.swarm == null || layoutChanged) {
            arm.swarm = new Swarm(arm.body);
            if (form.phase() == MorphPhase.MORPH_IN) {
                arm.swarm.beginMorphIn(arm.body);
            } else if (form.phase() == MorphPhase.SWARM) {
                arm.swarm.beginMorphIn(arm.body, form.phaseTime());
            }
        }
        arm.swarm.step(FirstPersonArms.motion(arm, form, player, side), arm.body);
        Swarm body = form.swarm();
        if (body != null && body.impactActive()) {
            FirstPersonArms.applyImpact(arm, body, Forms.clock());
        }
        if (body != null) {
            FirstPersonArms.applyTransfer(arm, body, Forms.clock());
        }
        arm.swarm.toolArm().fadeWith(arm.swarm);
        return new ArmSwarm(arm.swarm, arm.body, arm.capture.skin());
    }

    private static void applyImpact(Arm arm, Swarm body, float time) {
        float u = time - body.impactTime();
        Swarm s = arm.swarm;
        for (int k = 0; k < s.size; ++k) {
            float inBody = 0.37f + arm.body.height(k) * 0.38f;
            if (inBody >= body.spillLevel() + (s.r3[k] - 0.5f) * 0.15f) continue;
            float back = body.splashReturnDelay(s.r2[k], s.r3[k]) + 0.35f;
            float t = u < back ? 1.0f - u / 0.08f : (u - back) / 0.3f;
            t = Math.max(0.0f, Math.min(1.0f, t));
            int n = k;
            s.scale[n] = s.scale[n] * (t * t * (3.0f - 2.0f * t));
        }
    }

    private static void applyTransfer(Arm arm, Swarm body, float time) {
        boolean leaving = body.flying();
        float sinceEnd = time - body.flightEndTime();
        if (!leaving && sinceEnd > 0.6f) {
            return;
        }
        Swarm s = arm.swarm;
        int k = 0;
        while (k < s.size) {
            float t;
            float fromHand = arm.body.height(k);
            if (leaving) {
                float leaveAt = body.flightStartTime() + Flight.departDelay(fromHand * 0.4f) + 0.06f * s.r0[k];
                t = 1.0f - (time - leaveAt) / 0.08f;
            } else {
                t = (sinceEnd - (1.0f - fromHand) * 0.2f) / 0.4f;
            }
            t = Math.max(0.0f, Math.min(1.0f, t));
            int n = k++;
            s.scale[n] = s.scale[n] * (t * t * (3.0f - 2.0f * t));
        }
    }

    public static void clear() {
        ARMS.clear();
    }

    @Nullable
    public static Swarm swarm(class_1306 side) {
        Arm arm = ARMS.get(side);
        return arm != null ? arm.swarm : null;
    }

    public static int lastVoxelCount() {
        return ARMS.values().stream().mapToInt(arm -> arm.swarm != null ? arm.swarm.size : 0).max().orElse(0);
    }

    private static Swarm.Motion motion(Arm arm, PlayerForm form, class_742 player, class_1306 side) {
        long now = class_156.method_648();
        float dt = arm.lastNanos == 0L ? 0.0f : Math.min(0.05f, (float)(now - arm.lastNanos) / 1.0E9f);
        arm.lastNanos = now;
        if (class_310.method_1551().method_1493()) {
            dt = 0.0f;
        }
        Swarm.Motion m = arm.motion;
        m.dt = dt;
        m.time = Forms.clock();
        m.phase = form.phase();
        m.phaseTime = form.phaseTime();
        m.moveZ = 0.0f;
        m.moveY = 0.0f;
        m.moveX = 0.0f;
        m.velZ = 0.0f;
        m.velY = 0.0f;
        m.velX = 0.0f;
        m.teleported = true;
        m.wake = 0.0f;
        m.airborne = !player.method_24828() && !player.method_5799() && !player.method_31549().field_7479;
        m.looseness = 0.25f;
        m.firstPerson = true;
        form.fillToolArm(m, side);
        float visibility = form.armVisibility();
        m.scale = visibility * visibility * (3.0f - 2.0f * visibility);
        if (visibility < 1.0f) {
            m.looseness = Math.max(m.looseness, 1.0f - visibility);
        }
        return m;
    }

    private static final class Arm {
        final BodyCapture capture = new BodyCapture();
        final RawQuads quads = new RawQuads();
        final BodyFrame body = new BodyFrame();
        final Swarm.Motion motion = new Swarm.Motion();
        Swarm swarm;
        long lastNanos;

        Arm() {
            this.body.setHeightRange(0.9f, 0.1f);
        }
    }

    public record ArmSwarm(Swarm swarm, BodyFrame body, class_2960 skin) {
    }
}

