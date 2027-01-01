/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_243
 *  net.minecraft.class_2960
 *  net.minecraft.class_3532
 *  net.minecraft.class_4588
 *  net.minecraft.class_4608
 */
package fr.skindeep.client.render;

import fr.skindeep.SkinDeep;
import fr.skindeep.client.form.AscensionStages;
import fr.skindeep.client.render.DrawTarget;
import fr.skindeep.client.render.VoxelMesher;
import fr.skindeep.client.render.VoxelTypes;
import net.minecraft.class_243;
import net.minecraft.class_2960;
import net.minecraft.class_3532;
import net.minecraft.class_4588;
import net.minecraft.class_4608;

public final class HaloRenderer {
    private static final class_2960 WHITE = SkinDeep.id("textures/misc/white.png");
    private static final float HEAD_TOP = 1.92f;
    private static final float TILT = 0.18f;
    public static final float HALO_ABOVE_FEET = 2.2f;
    private static final float HALO_ALONG = 0.034f;
    private static final float HALO_ACROSS = 0.022f;
    private static final float HALO_THROUGH = 0.03f;
    private static final float SPARK_DROP = 9.0f;
    private static final float SPARK_TIME = 1.1f;
    private static final float MOTE = 0.02f;
    private final VoxelMesher mesh = new VoxelMesher();
    private final float[] axes = new float[9];

    public void draw(AscensionStages a, double anchorX, double anchorY, double anchorZ, float yawDegrees, class_243 camera, float time, DrawTarget target) {
        float beam;
        if (!a.active()) {
            return;
        }
        this.mesh.inWorld();
        float halo = a.halo();
        if (halo > 0.0f) {
            this.drawHalo(a, halo, (float)(anchorX - camera.field_1352), (float)(anchorY + (double)a.lift() - camera.field_1351), (float)(anchorZ - camera.field_1350), yawDegrees * ((float)Math.PI / 180), time, target);
        }
        if ((beam = a.beam()) > 0.01f) {
            this.drawMotes(a, beam, (float)(a.centerX() - camera.field_1352), (float)(a.centerY() - camera.field_1351), (float)(a.centerZ() - camera.field_1350), time, target);
        }
    }

    private void drawHalo(AscensionStages a, float presence, float ox, float oy, float oz, float yaw, float time, DrawTarget target) {
        class_4588 solid = target.buffer(VoxelTypes.entityCutoutNoCull(WHITE));
        int n = 44;
        float spin = time * 0.12f * ((float)Math.PI * 2);
        float fx = -class_3532.method_15374((double)yaw);
        float fz = class_3532.method_15362((double)yaw);
        float ux = -fx * class_3532.method_15374((double)0.18f);
        float uy = class_3532.method_15362((double)0.18f);
        float uz = -fz * class_3532.method_15374((double)0.18f);
        float rx = -fz;
        float rz = fx;
        float px = fx * class_3532.method_15362((double)0.18f);
        float py = class_3532.method_15374((double)0.18f);
        float pz = fz * class_3532.method_15362((double)0.18f);
        float cy = oy + 2.2f;
        float age = a.haloAge();
        for (int pass = 0; pass < 2; ++pass) {
            class_4588 out = pass == 0 ? solid : target.buffer(VoxelTypes.glow(WHITE));
            for (int i = 0; i < n; ++i) {
                float angle = (float)i * ((float)Math.PI * 2) / (float)n + spin;
                float c = class_3532.method_15362((double)angle);
                float s = class_3532.method_15374((double)angle);
                float hx = ox + (rx * c + px * s) * 0.3f;
                float hy = cy + py * s * 0.3f;
                float hz = oz + (rz * c + pz * s) * 0.3f;
                float tx = -rx * s + px * c;
                float ty = py * c;
                float tz = -rz * s + pz * c;
                float delay = HaloRenderer.hash(i * 7 + 3) * 0.8f;
                float t = class_3532.method_15363((float)((age - delay) / 1.1f), (float)0.0f, (float)1.0f);
                if (t <= 0.0f) continue;
                float arrive = HaloRenderer.smooth(t);
                float from = 1.0f - arrive;
                float swirl = from * from * 3.5f;
                float sc = class_3532.method_15362((double)(angle + swirl));
                float ss = class_3532.method_15374((double)(angle + swirl));
                float wide = 1.0f + from * 5.0f;
                float x = class_3532.method_16439((float)arrive, (float)(ox + (rx * sc + px * ss) * 0.3f * wide), (float)hx);
                float y = hy + from * from * 9.0f;
                float z = class_3532.method_16439((float)arrive, (float)(oz + (rz * sc + pz * ss) * 0.3f * wide), (float)hz);
                float size = class_3532.method_16439((float)arrive, (float)0.55f, (float)1.0f) * presence;
                float glow = (1.0f - arrive) * 0.6f + 0.55f + 0.2f * class_3532.method_15374((double)(time * 3.0f + (float)i * 0.7f));
                float grow = pass == 0 ? 1.0f : 2.1f;
                this.axes[0] = tx * 0.034f * size * grow;
                this.axes[1] = ty * 0.034f * size * grow;
                this.axes[2] = tz * 0.034f * size * grow;
                this.axes[3] = ux * 0.022f * size * grow;
                this.axes[4] = uy * 0.022f * size * grow;
                this.axes[5] = uz * 0.022f * size * grow;
                float nx = rx * c + px * s;
                float ny = py * s;
                float nz = rz * c + pz * s;
                this.axes[6] = nx * 0.03f * size * grow;
                this.axes[7] = ny * 0.03f * size * grow;
                this.axes[8] = nz * 0.03f * size * grow;
                this.mesh.layoutFree(x, y, z, this.axes);
                int color = pass == 0 ? HaloRenderer.mix(16773846, 16761404, arrive) : HaloRenderer.scaled(16761404, Math.min(1.0f, glow) * 0.4f * presence);
                this.mesh.emitCube(out, 0.5f, 0.5f, 0xFF000000 | color, class_4608.field_21444, 0xF000F0);
            }
        }
    }

    private void drawMotes(AscensionStages a, float beam, float ox, float oy, float oz, float time, DrawTarget target) {
        class_4588 out = target.buffer(VoxelTypes.glow(WHITE));
        float top = 26.0f;
        float lit = top * (1.0f - a.beamReach());
        for (int i = 0; i < 90; ++i) {
            float size;
            float h0 = HaloRenderer.hash(i * 13 + 1);
            float h1 = HaloRenderer.hash(i * 13 + 2);
            float h2 = HaloRenderer.hash(i * 13 + 5);
            float h3 = HaloRenderer.hash(i * 13 + 9);
            float height = (h0 * h0 * top * 0.7f + time * (0.25f + 0.35f * h1)) % top;
            if (height < lit) continue;
            float radius = 2.4f * (0.15f + 0.8f * (float)Math.sqrt(h2)) * (1.0f + height / top * 1.2f);
            float angle = h3 * ((float)Math.PI * 2) + time * (0.15f + 0.2f * h1) * (h0 < 0.5f ? 1.0f : -1.0f);
            float twinkle = 0.5f + 0.5f * class_3532.method_15374((double)(time * (2.0f + 3.0f * h2) + (float)i));
            float edge = class_3532.method_15363((float)((top - height) / 3.0f), (float)0.0f, (float)1.0f) * class_3532.method_15363((float)(height / 0.4f), (float)0.0f, (float)1.0f);
            float brightness = beam * edge * (0.25f + 0.75f * twinkle * twinkle);
            if (brightness < 0.02f) continue;
            this.axes[0] = size = 0.02f * (0.6f + 0.8f * h1);
            this.axes[1] = 0.0f;
            this.axes[2] = 0.0f;
            this.axes[3] = 0.0f;
            this.axes[4] = size;
            this.axes[5] = 0.0f;
            this.axes[6] = 0.0f;
            this.axes[7] = 0.0f;
            this.axes[8] = size;
            this.mesh.layoutFree(ox + class_3532.method_15362((double)angle) * radius, oy + height, oz + class_3532.method_15374((double)angle) * radius, this.axes);
            this.mesh.emitCube(out, 0.5f, 0.5f, 0xFF000000 | HaloRenderer.scaled(16773846, brightness), class_4608.field_21444, 0xF000F0);
        }
    }

    private static float hash(int i) {
        int h = i * 668265261;
        h ^= h >>> 15;
        h *= -2048144789;
        h ^= h >>> 13;
        return (float)(h & 0xFFFFFF) / 1.6777216E7f;
    }

    private static float smooth(float t) {
        return t * t * (3.0f - 2.0f * t);
    }

    private static int mix(int a, int b, float t) {
        int r = Math.round(class_3532.method_16439((float)t, (float)(a >> 16 & 0xFF), (float)(b >> 16 & 0xFF)));
        int g = Math.round(class_3532.method_16439((float)t, (float)(a >> 8 & 0xFF), (float)(b >> 8 & 0xFF)));
        int bl = Math.round(class_3532.method_16439((float)t, (float)(a & 0xFF), (float)(b & 0xFF)));
        return r << 16 | g << 8 | bl;
    }

    private static int scaled(int rgb, float brightness) {
        int r = Math.round((float)(rgb >> 16 & 0xFF) * brightness);
        int g = Math.round((float)(rgb >> 8 & 0xFF) * brightness);
        int b = Math.round((float)(rgb & 0xFF) * brightness);
        return Math.min(255, r) << 16 | Math.min(255, g) << 8 | Math.min(255, b);
    }
}

