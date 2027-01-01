/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1937
 *  net.minecraft.class_2394
 *  net.minecraft.class_2398
 *  net.minecraft.class_3417
 *  net.minecraft.class_3419
 *  net.minecraft.class_3532
 *  net.minecraft.class_5819
 *  net.minecraft.class_742
 */
package fr.skindeep.client.form;

import fr.skindeep.client.swarm.BoatLayout;
import net.minecraft.class_1937;
import net.minecraft.class_2394;
import net.minecraft.class_2398;
import net.minecraft.class_3417;
import net.minecraft.class_3419;
import net.minecraft.class_3532;
import net.minecraft.class_5819;
import net.minecraft.class_742;

final class BoatRowing {
    private static final float STROKE = 0.7853982f;
    private final class_5819 random = class_5819.method_43047();
    private final float[] blade = new float[3];
    private float phase;

    BoatRowing() {
    }

    float phase() {
        return this.phase;
    }

    void update(class_742 player, float boat, float speed, float dt, double x, double surfaceY, double z, float yaw) {
        if (boat > 0.0f && speed > 0.5f) {
            float before = this.phase;
            this.phase += dt * 7.85f * Math.min(1.0f, speed / 4.3f);
            if (boat >= 0.99f && before <= 0.7853982f && this.phase > 0.7853982f && !Double.isNaN(surfaceY)) {
                this.stroke(player.method_73183(), x, surfaceY, z, yaw);
            }
            if (this.phase >= (float)Math.PI * 2) {
                this.phase -= (float)Math.PI * 2;
            }
        } else if (this.phase > 0.0f) {
            this.phase = Math.min((float)Math.PI * 2, this.phase + dt * 7.85f * 0.5f);
            if (this.phase >= (float)Math.PI * 2) {
                this.phase = 0.0f;
            }
        }
    }

    private void stroke(class_1937 level, double x, double surfaceY, double z, float yaw) {
        float sin = class_3532.method_15374((double)yaw);
        float cos = class_3532.method_15362((double)yaw);
        for (int side = 0; side < 2; ++side) {
            BoatLayout.bladeCenter(side == 1, 0.7853982f, this.blade);
            double bx = x - (double)(this.blade[0] * sin) + (double)(this.blade[2] * cos);
            double bz = z + (double)(this.blade[0] * cos) + (double)(this.blade[2] * sin);
            level.method_8486(bx, surfaceY, bz, class_3417.field_15171, class_3419.field_15248, 1.0f, 0.8f + 0.4f * this.random.method_43057(), false);
            for (int i = 0; i < 6; ++i) {
                level.method_8406((class_2394)class_2398.field_11202, bx + (double)((this.random.method_43057() - 0.5f) * 0.3f), surfaceY + 0.05, bz + (double)((this.random.method_43057() - 0.5f) * 0.3f), (double)((this.random.method_43057() - 0.5f) * 0.1f), (double)(0.15f + 0.1f * this.random.method_43057()), (double)((this.random.method_43057() - 0.5f) * 0.1f));
            }
        }
    }
}

