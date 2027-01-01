/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1657
 *  net.minecraft.class_1690
 *  net.minecraft.class_1922
 *  net.minecraft.class_3532
 *  net.minecraft.class_742
 */
package fr.skindeep.client.form;

import fr.skindeep.client.form.BoatRowing;
import fr.skindeep.client.swarm.Swarm;
import fr.skindeep.power.SwarmBoat;
import fr.skindeep.power.WaterWalk;
import net.minecraft.class_1657;
import net.minecraft.class_1690;
import net.minecraft.class_1922;
import net.minecraft.class_3532;
import net.minecraft.class_742;

final class WaterStages {
    private float blend;
    private float surfaceY;
    private float yaw;
    private float base = -0.08f;
    private final BoatRowing rowing = new BoatRowing();

    WaterStages() {
    }

    void update(class_742 player, float partialTick, float dt, double anchorX, double anchorY, double anchorZ, float speed) {
        double surface;
        boolean seated = WaterWalk.isSeated((class_1657)player);
        boolean afloat = SwarmBoat.rides((class_1657)player) || player.method_5854() instanceof class_1690 && this.blend >= 1.0f;
        double d = surface = seated || afloat || this.blend > 0.0f ? WaterWalk.surfaceNear((class_1922)player.method_73183(), anchorX, anchorY, anchorZ, 2.0) : Double.NaN;
        if (!Double.isNaN(surface)) {
            this.surfaceY = (float)(surface - anchorY);
        }
        this.base = seated ? -0.08f : this.surfaceY - 0.08f;
        float goal = seated || afloat ? 1.0f : 0.0f;
        this.yaw = class_3532.method_17821((float)partialTick, (float)player.field_6220, (float)player.field_6283) * ((float)Math.PI / 180);
        this.blend += class_3532.method_15363((float)(goal - this.blend), (float)(-dt / 0.6f), (float)(dt / 0.6f));
        this.rowing.update(player, this.blend, speed, dt, anchorX, surface, anchorZ, this.yaw);
    }

    void fill(Swarm.Motion m) {
        m.water = this.blend;
        m.waterY = this.surfaceY;
        m.boatYaw = this.yaw;
        m.boatBase = this.base;
        m.rowPhase = this.rowing.phase();
    }

    float blend() {
        return this.blend;
    }

    float rowPhase() {
        return this.rowing.phase();
    }

    float surfaceY() {
        return this.surfaceY;
    }
}

