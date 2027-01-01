/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_3532
 *  net.minecraft.class_4050
 *  net.minecraft.class_742
 */
package fr.skindeep.client.form;

import fr.skindeep.client.form.WingStages;
import net.minecraft.class_3532;
import net.minecraft.class_4050;
import net.minecraft.class_742;

public final class AscensionStages {
    private boolean wore;
    private boolean known;
    private float age = -1.0f;
    private float fade = 1.0f;
    private boolean cut;
    private double centerX;
    private double centerY;
    private double centerZ;
    private float hover;

    public void update(class_742 player, boolean swarmOn, boolean bodyFree, boolean settled, float dt, double anchorX, double anchorY, double anchorZ) {
        boolean wears = WingStages.wearsElytra(player);
        if (!this.known) {
            this.wore = wears;
            this.known = true;
        }
        boolean putOn = wears && !this.wore;
        this.wore = wears;
        if (this.age < 0.0f) {
            if (putOn && swarmOn && bodyFree && settled && AscensionStages.canStart(player)) {
                this.age = 0.0f;
                this.fade = 1.0f;
                this.cut = false;
                this.hover = 0.0f;
                this.centerX = anchorX;
                this.centerY = anchorY;
                this.centerZ = anchorZ;
            }
            return;
        }
        this.age += dt;
        this.hover += dt;
        if (!(this.cut || wears && swarmOn && bodyFree && !this.actedOn(player, anchorX, anchorZ))) {
            this.cut = true;
        }
        if (this.cut) {
            this.fade = Math.max(0.0f, this.fade - dt / 0.6f);
        }
        if (this.age >= 9.0f || this.fade <= 0.0f) {
            this.age = -1.0f;
        }
    }

    private boolean actedOn(class_742 player, double anchorX, double anchorZ) {
        double dx = anchorX - this.centerX;
        double dz = anchorZ - this.centerZ;
        return dx * dx + dz * dz > (double)0.09f || !player.method_24828() || player.method_18276() || AscensionStages.swinging(player) && this.age > 0.5f;
    }

    private static boolean swinging(class_742 player) {
        return player.field_6252;
    }

    public void interrupt() {
        if (this.age >= 0.0f) {
            this.cut = true;
        }
    }

    private static boolean canStart(class_742 player) {
        return player.method_24828() && !player.method_5799() && !player.method_5765() && player.method_18376() == class_4050.field_18076 && !player.method_6128() && !player.method_7325();
    }

    public boolean active() {
        return this.age >= 0.0f;
    }

    public boolean holdsPlayer() {
        return this.age >= 0.0f && !this.cut && this.age < 7.8f;
    }

    public float age() {
        return this.age;
    }

    public double centerX() {
        return this.centerX;
    }

    public double centerY() {
        return this.centerY;
    }

    public double centerZ() {
        return this.centerZ;
    }

    private float envelope(float from, float to, float outFrom, float outTo) {
        if (this.age < 0.0f) {
            return 0.0f;
        }
        float in = AscensionStages.smooth(class_3532.method_15363((float)((this.age - from) / (to - from)), (float)0.0f, (float)1.0f));
        float out = 1.0f - AscensionStages.smooth(class_3532.method_15363((float)((this.age - outFrom) / (outTo - outFrom)), (float)0.0f, (float)1.0f));
        return in * out * this.fade;
    }

    public float darkness() {
        return this.envelope(0.0f, 1.6f, 6.8f, 9.0f);
    }

    public float clouds() {
        return this.envelope(0.0f, 2.0f, 6.6f, 9.0f);
    }

    public float holeOpen() {
        return this.envelope(1.5f, 2.8f, 6.3f, 7.9f);
    }

    public float beam() {
        return this.envelope(1.9f, 2.8f, 6.4f, 7.9f);
    }

    public float beamReach() {
        if (this.age < 0.0f) {
            return 0.0f;
        }
        return AscensionStages.smooth(class_3532.method_15363((float)((this.age - 1.9f) / 0.9f), (float)0.0f, (float)1.0f));
    }

    public float lift() {
        if (this.age < 0.0f) {
            return 0.0f;
        }
        float up = AscensionStages.smoother(class_3532.method_15363((float)((this.age - 2.6f) / 2.2000003f), (float)0.0f, (float)1.0f));
        float down = AscensionStages.smoother(class_3532.method_15363((float)((this.age - 6.2f) / 1.6000004f), (float)0.0f, (float)1.0f));
        float height = up * (1.0f - down);
        float bob = 0.06f * class_3532.method_15374((double)(this.hover * 1.6f)) * height;
        return (2.6f * height + bob) * this.fade;
    }

    public float halo() {
        return this.envelope(3.2f, 4.6f, 7.6f, 8.6f);
    }

    public float haloAge() {
        return this.age - 3.2f;
    }

    public float wingAllowance() {
        if (this.age < 0.0f || this.cut) {
            return 1.0f;
        }
        return AscensionStages.smooth(class_3532.method_15363((float)((this.age - 4.4f) / 1.5999999f), (float)0.0f, (float)1.0f));
    }

    public float elytraScale() {
        if (this.age < 0.0f || this.cut) {
            return 1.0f;
        }
        return AscensionStages.smooth(class_3532.method_15363((float)((this.age - 4.4f) / 0.8f), (float)0.0f, (float)1.0f));
    }

    public float wingSpread() {
        if (this.age < 0.0f || this.cut || this.age < 4.4f) {
            return -1.0f;
        }
        if (this.age < 7.8f) {
            return 1.0f;
        }
        return -1.0f;
    }

    public boolean beatNow(float dt) {
        return this.age >= 0.0f && !this.cut && this.age >= 5.9f && this.age - dt < 5.9f;
    }

    public float armVisibility() {
        if (this.age < 0.0f) {
            return 1.0f;
        }
        float out = AscensionStages.smooth(class_3532.method_15363((float)(this.age / 0.4f), (float)0.0f, (float)1.0f));
        float back = AscensionStages.smooth(class_3532.method_15363((float)((this.age - 7.8f) / 0.5f), (float)0.0f, (float)1.0f));
        return 1.0f - out * (1.0f - back) * this.fade;
    }

    private static float smooth(float t) {
        return t * t * (3.0f - 2.0f * t);
    }

    private static float smoother(float t) {
        return t * t * t * (t * (t * 6.0f - 15.0f) + 10.0f);
    }
}

