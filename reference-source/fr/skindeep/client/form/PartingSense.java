/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1297
 *  net.minecraft.class_1306
 *  net.minecraft.class_1309
 *  net.minecraft.class_1671
 *  net.minecraft.class_1676
 *  net.minecraft.class_243
 *  net.minecraft.class_3532
 *  net.minecraft.class_5819
 *  net.minecraft.class_742
 */
package fr.skindeep.client.form;

import fr.skindeep.client.swarm.Swarm;
import fr.skindeep.power.ProjectilePass;
import java.util.Arrays;
import net.minecraft.class_1297;
import net.minecraft.class_1306;
import net.minecraft.class_1309;
import net.minecraft.class_1671;
import net.minecraft.class_1676;
import net.minecraft.class_243;
import net.minecraft.class_3532;
import net.minecraft.class_5819;
import net.minecraft.class_742;

final class PartingSense {
    private static final int MAX_BLADES = 4;
    private final float[] paths = new float[144];
    private int count;
    private int projectiles;
    private final class_5819 random = class_5819.method_43047();
    private final float[] bladeStart = new float[4];
    private final float[] blades = new float[36];
    private int nextBlade;

    PartingSense() {
        Arrays.fill(this.bladeStart, -100.0f);
    }

    void update(class_742 player, float partialTick, double anchorX, double anchorY, double anchorZ, float time, boolean enabled) {
        this.count = 0;
        this.projectiles = 0;
        if (!enabled) {
            return;
        }
        if (ProjectilePass.passesThrough((class_1297)player)) {
            this.addProjectiles(player, partialTick, anchorX, anchorY, anchorZ);
        }
        this.addBlades(time);
    }

    private static boolean boosting(class_1676 projectile, class_742 player) {
        class_1671 rocket;
        return projectile instanceof class_1671 && !(rocket = (class_1671)projectile).method_7477() && rocket.method_5858((class_1297)player) < 4.0;
    }

    private void addProjectiles(class_742 player, float partialTick, double anchorX, double anchorY, double anchorZ) {
        for (class_1676 projectile : player.method_73183().method_18467(class_1676.class, player.method_5829().method_1014(10.0))) {
            double along;
            double rz;
            double ry;
            double rx;
            double mz;
            double my;
            if (this.count >= 8) break;
            if (projectile.method_31481() || PartingSense.boosting(projectile, player)) continue;
            double mx = projectile.method_23317() - projectile.field_6014;
            double moved = Math.sqrt(mx * mx + (my = projectile.method_23318() - projectile.field_6036) * my + (mz = projectile.method_23321() - projectile.field_5969) * mz);
            if (moved < (double)0.05f) {
                if (projectile.field_6012 > 1) continue;
                class_243 velocity = projectile.method_18798();
                mx = velocity.field_1352;
                my = velocity.field_1351;
                mz = velocity.field_1350;
                moved = velocity.method_1033();
                if (moved < (double)0.05f) continue;
            }
            if ((rx = mx - (player.method_23317() - player.field_6014)) * rx + (ry = my - (player.method_23318() - player.field_6036)) * ry + (rz = mz - (player.method_23321() - player.field_5969)) * rz < (along = Math.max((double)0.05f, moved * 0.5)) * along) continue;
            class_243 at = projectile.method_30950(partialTick);
            float width = projectile.method_17681();
            int o = this.count * 12;
            this.paths[o + 0] = (float)(at.field_1352 - anchorX);
            this.paths[o + 1] = (float)(at.field_1351 + (double)projectile.method_17682() * 0.5 - anchorY);
            this.paths[o + 2] = (float)(at.field_1350 - anchorZ);
            this.paths[o + 3] = (float)(mx / moved);
            this.paths[o + 4] = (float)(my / moved);
            this.paths[o + 5] = (float)(mz / moved);
            this.paths[o + 6] = Math.max(0.45f, (float)moved * 20.0f * 0.1f);
            this.paths[o + 7] = 0.24f * Math.max(1.0f, width / 0.5f);
            this.paths[o + 11] = 0.0f;
            float reach = this.paths[o + 6] + 2.5f;
            if (!(class_3532.method_60677((float)this.paths[o + 0], (float)(this.paths[o + 1] - 1.0f), (float)this.paths[o + 2]) < reach * reach)) continue;
            ++this.count;
        }
        this.projectiles = this.count;
    }

    private void addBlades(float time) {
        float duration = 0.42f;
        for (int i = 0; i < 4; ++i) {
            float age = time - this.bladeStart[i];
            if (age < 0.0f || age > duration) continue;
            int b = i * 9;
            int o = this.count * 12;
            float travelled = age * 7.0f;
            for (int a = 0; a < 3; ++a) {
                this.paths[o + 0 + a] = this.blades[b + a] + this.blades[b + 3 + a] * travelled;
                this.paths[o + 3 + a] = this.blades[b + 3 + a];
                this.paths[o + 8 + a] = this.blades[b + 6 + a];
            }
            this.paths[o + 6] = 0.18f;
            this.paths[o + 7] = 0.16f;
            this.paths[o + 11] = 1.0f;
            ++this.count;
        }
    }

    void slash(class_742 victim, class_1309 attacker, float time) {
        float side;
        double fz;
        double fx = victim.method_23317() - attacker.method_23317();
        double flat = Math.sqrt(fx * fx + (fz = victim.method_23321() - attacker.method_23321()) * fz);
        if (flat < 0.001) {
            class_243 look = attacker.method_5720();
            fx = look.field_1352;
            fz = look.field_1350;
            flat = Math.sqrt(fx * fx + fz * fz) + 1.0E-6;
        }
        float ax = (float)(fx / flat);
        float az = (float)(fz / flat);
        float f = side = attacker.method_6068() == class_1306.field_6183 ? 1.0f : -1.0f;
        if (this.random.method_43057() < 0.3f) {
            side = -side;
        }
        float dx = az * side;
        float dy = 0.0f;
        float dz = -ax * side;
        float tilt = (this.random.method_43057() * 2.0f - 1.0f) * 0.7f;
        float c = class_3532.method_15362((double)tilt);
        float s = class_3532.method_15374((double)tilt);
        float up = az * dx - ax * dz;
        dy = up * s;
        float nx = -az * dy;
        float ny = az * (dx *= c) - ax * (dz *= c);
        float nz = ax * dy;
        float nLen = (float)Math.sqrt(nx * nx + ny * ny + nz * nz) + 1.0E-6f;
        float height = victim.method_17682();
        float y = class_3532.method_15363((float)((float)(attacker.method_23320() - victim.method_23318()) - 0.3f), (float)(0.35f * height), (float)(0.8f * height)) + (this.random.method_43057() - 0.5f) * 0.2f * height;
        int i = this.nextBlade;
        this.nextBlade = (this.nextBlade + 1) % 4;
        int b = i * 9;
        this.blades[b] = -dx * 0.7f;
        this.blades[b + 1] = y - dy * 0.7f;
        this.blades[b + 2] = -dz * 0.7f;
        this.blades[b + 3] = dx;
        this.blades[b + 4] = dy;
        this.blades[b + 5] = dz;
        this.blades[b + 6] = nx / nLen;
        this.blades[b + 7] = ny / nLen;
        this.blades[b + 8] = nz / nLen;
        this.bladeStart[i] = time;
    }

    void fill(Swarm.Motion m) {
        m.partings = this.paths;
        m.partingCount = this.count;
    }

    int projectiles() {
        return this.projectiles;
    }

    int blades() {
        return this.count - this.projectiles;
    }
}

