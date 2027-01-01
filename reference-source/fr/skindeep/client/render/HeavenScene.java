/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_243
 *  net.minecraft.class_3532
 */
package fr.skindeep.client.render;

import fr.skindeep.client.form.AscensionStages;
import net.minecraft.class_243;
import net.minecraft.class_3532;

public final class HeavenScene {
    public double centerX;
    public double centerY;
    public double centerZ;
    public float darkness;
    public float clouds;
    public float hole;
    public float beam;
    public float beamReach;
    public float viewerDark;
    public double haloX;
    public double haloY;
    public double haloZ;
    public float halo;
    public float time;
    private boolean set;
    private float weight;

    public void clear() {
        this.set = false;
        this.weight = 0.0f;
    }

    public boolean present() {
        return this.set;
    }

    public void offer(AscensionStages a, double haloX, double haloY, double haloZ, class_243 camera, float time) {
        if (!a.active()) {
            return;
        }
        double dx = camera.field_1352 - a.centerX();
        double dy = camera.field_1351 - a.centerY();
        double dz = camera.field_1350 - a.centerZ();
        float distance = (float)Math.sqrt(dx * dx + dy * dy + dz * dz);
        float near = 1.0f - class_3532.method_15363((float)((distance - 40.0f) / 70.0f), (float)0.0f, (float)1.0f);
        float clouds = a.clouds();
        float w = Math.max(clouds, a.beam()) * (0.25f + near);
        if (this.set && w <= this.weight) {
            return;
        }
        this.set = true;
        this.weight = w;
        this.centerX = a.centerX();
        this.centerY = a.centerY();
        this.centerZ = a.centerZ();
        this.darkness = a.darkness();
        this.clouds = clouds;
        this.hole = a.holeOpen();
        this.beam = a.beam();
        this.beamReach = a.beamReach();
        this.viewerDark = near * near * (3.0f - 2.0f * near);
        this.haloX = haloX;
        this.haloY = haloY;
        this.haloZ = haloZ;
        this.halo = a.halo();
        this.time = time;
    }
}

