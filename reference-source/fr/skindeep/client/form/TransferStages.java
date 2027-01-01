/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1306
 *  net.minecraft.class_2350$class_2351
 *  net.minecraft.class_238
 *  net.minecraft.class_243
 *  net.minecraft.class_3532
 *  net.minecraft.class_638
 *  net.minecraft.class_742
 *  org.jetbrains.annotations.Nullable
 */
package fr.skindeep.client.form;

import fr.skindeep.client.disguise.SeeThrough;
import fr.skindeep.client.form.CameraGlide;
import fr.skindeep.client.swarm.BodyFrame;
import fr.skindeep.client.swarm.Swarm;
import fr.skindeep.network.Passage;
import fr.skindeep.network.Transfer;
import net.minecraft.class_1306;
import net.minecraft.class_2350;
import net.minecraft.class_238;
import net.minecraft.class_243;
import net.minecraft.class_3532;
import net.minecraft.class_638;
import net.minecraft.class_742;
import org.jetbrains.annotations.Nullable;

final class TransferStages {
    private static final float HAND_HEIGHT = 0.75f;
    private static final float HAND_SIDE = 0.37f;
    private int started = -1;
    @Nullable
    private class_243 from;
    @Nullable
    private class_243 to;
    private boolean squeeze;
    private final float[] arc = new float[3];
    private float transferEnd = -100.0f;

    TransferStages() {
    }

    boolean started(int serial) {
        return this.started == serial;
    }

    void update(@Nullable Transfer want, Swarm swarm, BodyFrame body, class_742 player, double anchorX, double anchorY, double anchorZ, float time, boolean canStart) {
        if (want == null) {
            if (swarm.flying()) {
                swarm.cancelFlight(time);
            }
            this.started = -1;
            if (this.from != null) {
                this.transferEnd = time;
            }
            this.to = null;
            this.from = null;
            this.squeeze = false;
            return;
        }
        if (want.serial() == this.started || !canStart) {
            return;
        }
        this.started = want.serial();
        this.from = new class_243(anchorX, anchorY, anchorZ);
        this.to = want.pos();
        boolean bl = this.squeeze = want.passage() != null;
        if (this.squeeze) {
            TransferStages.startSqueeze(want, want.passage(), swarm, body, player, anchorX, anchorY, anchorZ, time);
            return;
        }
        float yaw = player.field_6283 * ((float)Math.PI / 180);
        float side = player.method_6068() == class_1306.field_6183 ? 0.37f : -0.37f;
        float hx = -class_3532.method_15362((double)yaw) * side;
        float hz = -class_3532.method_15374((double)yaw) * side;
        swarm.beginFlight(body, time, (float)(want.x() - anchorX), (float)(want.y() - anchorY), (float)(want.z() - anchorZ), hx, 0.75f, hz);
    }

    @Nullable
    class_243 cameraShift(Swarm swarm, float time, class_243 feet) {
        float glide = swarm.cameraGlide(time);
        if (this.from == null || this.to == null || glide < 0.0f) {
            return null;
        }
        swarm.cameraArc(glide, this.arc);
        return this.to.method_1020(this.from).method_1021((double)glide).method_1031((double)this.arc[0], (double)this.arc[1], (double)this.arc[2]).method_1020(feet.method_1020(this.from));
    }

    @Nullable
    CameraGlide cameraGlide(Swarm swarm, float time) {
        float glide = swarm.cameraGlide(time);
        if (!this.squeeze || this.from == null || this.to == null || glide < 0.0f) {
            return null;
        }
        return new CameraGlide(this.to.method_1020(this.from), glide);
    }

    float shadowScale(Swarm swarm, float time) {
        if (this.from != null) {
            float glide = swarm.cameraGlide(time);
            return glide >= 0.0f ? 1.0f - glide : 0.0f;
        }
        float back = (time - this.transferEnd) / 0.3f;
        if (back >= 1.0f) {
            return 1.0f;
        }
        back = Math.max(0.0f, back);
        return back * back * (3.0f - 2.0f * back);
    }

    private static void startSqueeze(Transfer want, Passage through, Swarm swarm, BodyFrame body, class_742 player, double anchorX, double anchorY, double anchorZ, float time) {
        float depth;
        class_2350.class_2351 axis = through.dir().method_10166();
        int layer = class_3532.method_15357((double)axis.method_10172(through.x(), through.y(), through.z()));
        class_238 box = player.method_5829();
        float[] holes = SeeThrough.holes((class_638)player.method_73183(), axis, layer, box, 0.45);
        if (holes != null && holes.length > 0) {
            int along;
            int sign = through.dir().method_10171().method_10181();
            double front = sign > 0 ? axis.method_10172(box.field_1320, box.field_1325, box.field_1324) : axis.method_10172(box.field_1323, box.field_1322, box.field_1321);
            double end = sign > 0 ? (double)(layer + 1) : (double)layer;
            float middle = (float)((front + end) * 0.5);
            depth = (float)Math.abs(end - front) * 0.5f;
            for (int h = along = axis == class_2350.class_2351.field_11048 ? 0 : 2; h < holes.length; h += 3) {
                holes[h] = middle;
            }
        } else {
            holes = new float[]{(float)through.x(), (float)through.y(), (float)through.z()};
            depth = through.depth();
        }
        for (int h = 0; h < holes.length; h += 3) {
            int n = h;
            holes[n] = holes[n] - (float)anchorX;
            int n2 = h + 1;
            holes[n2] = holes[n2] - (float)anchorY;
            int n3 = h + 2;
            holes[n3] = holes[n3] - (float)anchorZ;
        }
        swarm.beginSqueeze(body, time, (float)(want.x() - anchorX), (float)(want.y() - anchorY), (float)(want.z() - anchorZ), holes, through.dir().method_10148(), through.dir().method_10165(), depth);
    }
}

