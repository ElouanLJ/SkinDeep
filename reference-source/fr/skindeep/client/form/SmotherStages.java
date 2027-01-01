/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1309
 *  net.minecraft.class_1657
 *  net.minecraft.class_243
 *  net.minecraft.class_3532
 *  net.minecraft.class_742
 */
package fr.skindeep.client.form;

import fr.skindeep.client.swarm.BodyCapture;
import fr.skindeep.client.swarm.BodyFrame;
import fr.skindeep.client.swarm.RawQuads;
import fr.skindeep.client.swarm.Swarm;
import fr.skindeep.power.SwarmSmother;
import net.minecraft.class_1309;
import net.minecraft.class_1657;
import net.minecraft.class_243;
import net.minecraft.class_3532;
import net.minecraft.class_742;

final class SmotherStages {
    private final BodyCapture capture = new BodyCapture();
    private final RawQuads raw = new RawQuads();
    private final BodyFrame frame = new BodyFrame();
    private int targetId = -1;
    private int layout;
    private boolean hasFrame;
    private float blend;
    private boolean forming;
    private float start;
    private float squeeze;
    private double mobX;
    private double mobY;
    private double mobZ;
    private float offsetX;
    private float offsetY;
    private float offsetZ;

    SmotherStages() {
    }

    void update(class_742 player, float partialTick, float dt, float time, double anchorX, double anchorY, double anchorZ) {
        float goal;
        class_1309 target = SwarmSmother.target((class_1657)player);
        if (target != null) {
            if (target.method_5628() != this.targetId) {
                this.targetId = target.method_5628();
                ++this.layout;
                this.hasFrame = false;
                this.start = time;
            }
            if (this.capture.captureEntity(target, partialTick, this.raw)) {
                if (this.frame.update(this.raw)) {
                    ++this.layout;
                }
                this.hasFrame = this.frame.count > 0;
            }
            class_243 feet = target.method_30950(partialTick);
            this.mobX = feet.field_1352;
            this.mobY = feet.field_1351;
            this.mobZ = feet.field_1350;
        }
        this.offsetX = (float)(this.mobX - anchorX);
        this.offsetY = (float)(this.mobY - anchorY);
        this.offsetZ = (float)(this.mobZ - anchorZ);
        float f = goal = target != null && this.hasFrame ? 1.0f : 0.0f;
        if (goal != this.blend) {
            this.forming = goal > this.blend;
        }
        this.blend += class_3532.method_15363((float)(goal - this.blend), (float)(-dt / 0.6f), (float)(dt / 0.6f));
        float f2 = this.squeeze = target != null ? SmotherStages.squeezeAt(time - this.start) : this.squeeze * (1.0f - class_3532.method_15363((float)(dt * 6.0f), (float)0.0f, (float)1.0f));
        if (this.blend <= 0.0f && target == null) {
            this.targetId = -1;
            this.hasFrame = false;
        }
    }

    private static float squeezeAt(float held) {
        float interval = 2.0f;
        if (held < interval - 0.5f) {
            return 0.0f;
        }
        float fromBite = Math.abs(held - (float)Math.round(held / interval) * interval);
        float t = class_3532.method_15363((float)(1.0f - fromBite / 0.25f), (float)0.0f, (float)1.0f);
        return t * t * (3.0f - 2.0f * t);
    }

    void fill(Swarm.Motion m, boolean reassembling) {
        m.smother = reassembling || !this.hasFrame ? 0.0f : this.blend;
        m.smotherForming = this.forming;
        m.smotherFrame = this.hasFrame ? this.frame : null;
        m.smotherLayout = this.layout;
        m.smotherX = this.offsetX;
        m.smotherY = this.offsetY;
        m.smotherZ = this.offsetZ;
        m.smotherSqueeze = this.squeeze;
    }

    float blend() {
        return this.blend;
    }

    float squeeze() {
        return this.squeeze;
    }
}

