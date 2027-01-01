/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1922
 *  net.minecraft.class_1937
 *  net.minecraft.class_2338
 *  net.minecraft.class_2338$class_2339
 *  net.minecraft.class_2350$class_2351
 *  net.minecraft.class_265
 *  net.minecraft.class_2680
 *  net.minecraft.class_3532
 *  net.minecraft.class_3610
 */
package fr.skindeep.client.form;

import fr.skindeep.client.swarm.GroundField;
import fr.skindeep.client.swarm.Swarm;
import net.minecraft.class_1922;
import net.minecraft.class_1937;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_265;
import net.minecraft.class_2680;
import net.minecraft.class_3532;
import net.minecraft.class_3610;

final class GroundSense {
    private static final int ABOVE = 1;
    private static final int BELOW = 8;
    private final GroundField field = new GroundField();
    private boolean sampled;
    private long sampledTick;

    GroundSense() {
    }

    void update(class_1937 level, double anchorX, double anchorY, double anchorZ, boolean needed) {
        if (!needed) {
            this.sampled = false;
            return;
        }
        long tick = level.method_75260();
        if (this.sampled && tick == this.sampledTick) {
            return;
        }
        this.sample(level, anchorX, anchorY, anchorZ);
        this.sampled = true;
        this.sampledTick = tick;
    }

    void fill(Swarm.Motion m) {
        m.ground = this.sampled ? this.field : null;
    }

    private void sample(class_1937 level, double anchorX, double anchorY, double anchorZ) {
        int cx = class_3532.method_15357((double)anchorX);
        int cz = class_3532.method_15357((double)anchorZ);
        int feet = class_3532.method_15357((double)anchorY);
        this.field.begin(cx, cz);
        class_2338.class_2339 pos = new class_2338.class_2339();
        for (int row = 0; row < 13; ++row) {
            for (int column = 0; column < 13; ++column) {
                int x = cx - 6 + column;
                int z = cz - 6 + row;
                float top = feet - 8;
                for (int y = feet + 1; y >= feet - 8; --y) {
                    pos.method_10103(x, y, z);
                    class_2680 state = level.method_8320((class_2338)pos);
                    class_265 shape = state.method_26220((class_1922)level, (class_2338)pos);
                    if (!shape.method_1110()) {
                        top = (float)y + (float)shape.method_1105(class_2350.class_2351.field_11052);
                        break;
                    }
                    class_3610 fluid = state.method_26227();
                    if (fluid.method_15769()) continue;
                    top = (float)y + fluid.method_15763((class_1922)level, (class_2338)pos);
                    break;
                }
                this.field.set(column, row, top);
            }
        }
        this.field.finish();
    }
}

