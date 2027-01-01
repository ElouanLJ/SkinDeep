/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1920
 *  net.minecraft.class_2338
 *  net.minecraft.class_2350
 *  net.minecraft.class_243
 *  net.minecraft.class_2680
 *  net.minecraft.class_310
 *  net.minecraft.class_4587
 *  net.minecraft.class_4587$class_4665
 *  net.minecraft.class_4588
 *  net.minecraft.class_4608
 *  org.joml.Matrix3f
 *  org.joml.Matrix3fc
 *  org.joml.Matrix4f
 *  org.joml.Vector3f
 */
package fr.skindeep.client.render;

import fr.skindeep.client.disguise.FluidSurface;
import fr.skindeep.client.render.DrawTarget;
import fr.skindeep.client.render.TerrainOverlay;
import fr.skindeep.client.render.WorldView;
import fr.skindeep.client.render.mc26.BlockModels;
import fr.skindeep.network.Disguise;
import java.util.Arrays;
import net.minecraft.class_1920;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_243;
import net.minecraft.class_2680;
import net.minecraft.class_310;
import net.minecraft.class_4587;
import net.minecraft.class_4588;
import net.minecraft.class_4608;
import org.joml.Matrix3f;
import org.joml.Matrix3fc;
import org.joml.Matrix4f;
import org.joml.Vector3f;

public final class DisguiseBlockRenderer {
    private final Vector3f corner = new Vector3f();
    private final Vector3f normal = new Vector3f();
    private byte[] inTerrain = new byte[0];
    private static final byte UNKNOWN = 0;
    private static final byte TERRAIN = 1;
    private static final byte HERE = 2;
    private static final float TOWARD_CAMERA = 0.9995f;

    public void draw(Disguise disguise, class_243 camera, DrawTarget target) {
        class_310 mc = class_310.method_1551();
        if (mc.field_1687 == null) {
            return;
        }
        class_2680 state = disguise.state();
        class_2338 pos = disguise.pos();
        class_4587 pose = WorldView.newPoseStack();
        pose.method_22904((double)pos.method_10263() - camera.field_1352, (double)pos.method_10264() - camera.field_1351, (double)pos.method_10260() - camera.field_1350);
        BlockModels.tesselate((class_1920)mc.field_1687, state, pos, pose, target::buffer);
    }

    public void drawFluid(FluidSurface surface, int owner, class_2338 source, class_243 camera, DrawTarget target) {
        class_4587.class_4665 view = WorldView.rotation();
        Matrix4f pose = view != null ? view.method_23761() : null;
        Matrix3f normals = view != null ? view.method_23762() : null;
        float ox = (float)((double)source.method_10263() + 0.5 - camera.field_1352);
        float oy = (float)((double)source.method_10264() + 0.5 - camera.field_1351);
        float oz = (float)((double)source.method_10260() + 0.5 - camera.field_1350);
        int cells = surface.cells.size();
        if (this.inTerrain.length < cells) {
            this.inTerrain = new byte[cells];
        }
        Arrays.fill(this.inTerrain, 0, cells, (byte)0);
        class_4588 out = null;
        for (int f = 0; f < surface.faces; ++f) {
            int cell = surface.cellOf(f);
            if (this.inTerrain[cell] == 0) {
                int n = this.inTerrain[cell] = TerrainOverlay.drawsCell(owner, surface.cells.get(cell).pos()) ? 1 : 2;
            }
            if (this.inTerrain[cell] == 1) continue;
            class_2350 facing = surface.facing(f);
            int i0 = f * 4;
            if ((surface.x(i0) + ox) * (float)facing.method_10148() + (surface.y(i0) + oy) * (float)facing.method_10164() + (surface.z(i0) + oz) * (float)facing.method_10165() >= 0.0f) continue;
            if (out == null) {
                out = target.buffer(surface.renderType);
            }
            for (int n = 0; n < 4; ++n) {
                int i = f * 4 + n;
                this.corner.set(surface.x(i) + ox, surface.y(i) + oy, surface.z(i) + oz).mul(0.9995f);
                this.normal.set(0.0f, 1.0f, 0.0f);
                if (pose != null) {
                    pose.transformPosition(this.corner);
                    this.normal.mul((Matrix3fc)normals);
                }
                this.vertex(out, surface.color(i), surface.u(i), surface.v(i), surface.light(i));
            }
        }
    }

    private void vertex(class_4588 out, int color, float u, float v, int light) {
        out.method_23919(this.corner.x, this.corner.y, this.corner.z, color, u, v, class_4608.field_21444, light, this.normal.x, this.normal.y, this.normal.z);
    }
}

