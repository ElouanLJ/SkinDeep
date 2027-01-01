/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1297
 *  net.minecraft.class_1941
 *  net.minecraft.class_2350
 *  net.minecraft.class_238
 *  net.minecraft.class_3532
 *  net.minecraft.class_742
 *  org.jetbrains.annotations.Nullable
 */
package fr.skindeep.client.form;

import fr.skindeep.client.form.BlobMotion;
import fr.skindeep.client.swarm.BlobPose;
import fr.skindeep.client.swarm.SurfacePath;
import fr.skindeep.client.swarm.Swarm;
import fr.skindeep.network.PowerState;
import fr.skindeep.power.SurfaceContact;
import fr.skindeep.power.WallClimb;
import net.minecraft.class_1297;
import net.minecraft.class_1941;
import net.minecraft.class_2350;
import net.minecraft.class_238;
import net.minecraft.class_3532;
import net.minecraft.class_742;
import org.jetbrains.annotations.Nullable;

final class ClimbStages {
    private static final double PROBE_GAP = 0.08;
    private static final float PATH_LENGTH = 0.5f;
    private final SurfacePath path = new SurfacePath(0.5f);
    private final SurfaceContact.Patch patch = new SurfaceContact.Patch();
    private final BlobMotion motion = new BlobMotion();
    @Nullable
    private class_2350 face;
    @Nullable
    private BlobPose pose;
    private float blend;
    private float sink;
    private boolean forming;
    private float yaw;

    ClimbStages() {
    }

    void update(class_742 player, PowerState wanted, float partialTick, float dt, float time, double anchorX, double anchorY, double anchorZ, boolean teleported) {
        float goal;
        boolean climbing;
        boolean bl = climbing = WallClimb.isClimbing(wanted) && !player.method_7325();
        if (teleported) {
            this.path.clear();
            this.motion.reset();
        }
        if (climbing) {
            double floor;
            class_238 box = player.method_5829().method_989(anchorX - player.method_23317(), anchorY - player.method_23318(), anchorZ - player.method_23321());
            class_2350 found = SurfaceContact.find((class_1941)player.method_73183(), (class_1297)player, box, this.face, 0.08, this.patch);
            float sinkGoal = 0.0f;
            if ((found == null ? this.face : found) == class_2350.field_11036 && !Double.isNaN(floor = SurfaceContact.floorWithin((class_1941)player.method_73183(), (class_1297)player, box, 2.1))) {
                sinkGoal = (float)class_3532.method_15350((double)((box.field_1322 - floor) * 0.5), (double)0.0, (double)0.4);
            }
            this.sink += (sinkGoal - this.sink) * (1.0f - (float)Math.exp(-dt * 10.0f));
            if (found == class_2350.field_11036) {
                this.face = found;
                this.path.push((box.field_1323 + box.field_1320) * 0.5, this.patch.plane - (double)this.sink, (box.field_1321 + box.field_1324) * 0.5, 0.0f, 1.0f, 0.0f);
            } else if (found != null) {
                this.face = found;
                this.path.push(this.patch.x, this.patch.y, this.patch.z, found.method_10148(), found.method_10164(), found.method_10165());
            } else if (this.face != null) {
                double half = (box.field_1320 - box.field_1323) * 0.5;
                this.path.push((box.field_1323 + box.field_1320) * 0.5 - (double)this.face.method_10148() * half, (box.field_1322 + box.field_1325) * 0.5 - (double)this.face.method_10164() * half - (double)(this.face == class_2350.field_11036 ? this.sink : 0.0f), (box.field_1321 + box.field_1324) * 0.5 - (double)this.face.method_10165() * half, this.face.method_10148(), this.face.method_10164(), this.face.method_10165());
            }
        }
        float f = goal = climbing && !this.path.isEmpty() ? 1.0f : 0.0f;
        if (goal != this.blend) {
            this.forming = goal > this.blend;
        }
        this.blend += class_3532.method_15363((float)(goal - this.blend), (float)(-dt / 0.7f), (float)(dt / 0.7f));
        this.path.ease(dt, 120.0f);
        this.yaw = class_3532.method_17821((float)partialTick, (float)player.field_6259, (float)player.field_6241) * ((float)Math.PI / 180);
        if (climbing && !this.path.isEmpty()) {
            this.pose = this.motion.update(player.method_73183(), (class_1297)player, this.path, anchorX, anchorY, anchorZ, this.yaw, dt, time);
        }
        if (this.blend <= 0.0f && !climbing) {
            this.path.clear();
            this.motion.reset();
            this.face = null;
            this.pose = null;
        }
    }

    void fill(Swarm.Motion m, boolean reassembling) {
        m.climb = reassembling ? 0.0f : this.blend;
        m.climbForming = this.forming;
        m.blob = this.blend > 0.0f ? this.pose : null;
        m.climbYaw = this.yaw;
    }

    float blend() {
        return this.blend;
    }

    @Nullable
    BlobPose pose() {
        return this.pose;
    }
}

