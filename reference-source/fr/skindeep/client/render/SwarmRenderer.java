/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1059
 *  net.minecraft.class_1297
 *  net.minecraft.class_1921
 *  net.minecraft.class_243
 *  net.minecraft.class_2960
 *  net.minecraft.class_310
 *  net.minecraft.class_3532
 *  net.minecraft.class_4587$class_4665
 *  net.minecraft.class_4588
 *  net.minecraft.class_4608
 *  net.minecraft.class_742
 *  org.jetbrains.annotations.Nullable
 */
package fr.skindeep.client.render;

import fr.skindeep.SkinDeep;
import fr.skindeep.client.disguise.BlockSkin;
import fr.skindeep.client.disguise.DisguiseShape;
import fr.skindeep.client.disguise.TilePatches;
import fr.skindeep.client.form.PlayerForm;
import fr.skindeep.client.render.DrawTarget;
import fr.skindeep.client.render.ShaderWater;
import fr.skindeep.client.render.VoxelMesher;
import fr.skindeep.client.render.VoxelTypes;
import fr.skindeep.client.swarm.BlockSwarm;
import fr.skindeep.client.swarm.BodyFrame;
import fr.skindeep.client.swarm.Shapeshift;
import fr.skindeep.client.swarm.Swarm;
import fr.skindeep.client.swarm.ToolMotes;
import net.minecraft.class_1059;
import net.minecraft.class_1297;
import net.minecraft.class_1921;
import net.minecraft.class_243;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_3532;
import net.minecraft.class_4587;
import net.minecraft.class_4588;
import net.minecraft.class_4608;
import net.minecraft.class_742;
import org.jetbrains.annotations.Nullable;

public final class SwarmRenderer {
    public static final int FULL_BRIGHT = 0xF000F0;
    private static final float TOWARD_CAMERA = 0.9995f;
    private static final class_2960 WHITE = SkinDeep.id("textures/misc/white.png");
    private static final float WING_HALO = 1.25f;
    private final VoxelMesher mesh = new VoxelMesher();
    private final float[] offset = new float[3];
    private final float[] moteAxes = new float[9];
    private boolean splashOnly;
    private float eyeX;
    private float eyeY;
    private float eyeZ;

    public void draw(class_742 player, PlayerForm form, class_243 camera, float partialTick, DrawTarget target) {
        Swarm swarm = form.drawSwarm();
        if (swarm == null) {
            return;
        }
        int light = class_310.method_1551().method_1561().method_23839((class_1297)player, partialTick);
        this.mesh.inWorld();
        this.drawSwarm(swarm, form.drawFrame(), form.skin(), form.mobLook() != null ? null : form.disguiseShape(), true, light, SwarmRenderer.overlayOf(player), (float)(form.anchorX() - camera.field_1352), (float)(form.anchorY() - camera.field_1351), (float)(form.anchorZ() - camera.field_1350), target);
    }

    private static int overlayOf(class_742 player) {
        return class_4608.method_23625((int)class_4608.method_23210((float)0.0f), (int)class_4608.method_23212((player.field_6235 > 0 || player.field_6213 > 0 ? 1 : 0) != 0));
    }

    public void drawGhost(BodyFrame body, class_2960 skin, class_243 offset, DrawTarget target) {
        if (body.count == 0) {
            return;
        }
        this.mesh.inWorld();
        int materials = SwarmRenderer.materialCount(body);
        for (int material = 0; material < materials; ++material) {
            class_2960 texture = body.textures != null && material < body.textures.length ? body.textures[material] : skin;
            this.drawGhostPass(body, material, offset, target.buffer(VoxelTypes.entityTranslucent(texture)), -2136944385);
            this.drawGhostPass(body, material, offset, target.buffer(VoxelTypes.glow(texture)), -13606752);
        }
    }

    private void drawGhostPass(BodyFrame body, int material, class_243 offset, class_4588 out, int color) {
        float ox = (float)offset.field_1352;
        float oy = (float)offset.field_1351;
        float oz = (float)offset.field_1350;
        for (int k = 0; k < body.count; ++k) {
            if (body.material[k] != material) continue;
            this.mesh.layoutPixel(k, body, 0.425f, ox, oy, oz);
            this.mesh.emitCube(out, body.texU[k], body.texV[k], color, class_4608.field_21444, 0xF000F0);
        }
    }

    public void drawCarried(BlockSwarm s, int worldLight, class_243 camera, DrawTarget target, boolean shaderWater) {
        BlockSkin skin = s.skin;
        if (skin.count == 0) {
            return;
        }
        BlockSkin dest = s.destSkin;
        this.mesh.inWorld();
        this.mesh.towardCamera(0.9995f);
        class_4588 packWater = shaderWater && s.isWater() ? ShaderWater.begin(target) : null;
        class_4588 out = packWater != null ? packWater : target.buffer(skin.renderType);
        float ox = (float)(s.refX - camera.field_1352);
        float oy = (float)(s.refY - camera.field_1351);
        float oz = (float)(s.refZ - camera.field_1350);
        boolean settling = s.settling();
        for (int k = 0; k < s.size; ++k) {
            int light;
            float pin = s.pin[k];
            int color = skin.color[k];
            if (settling) {
                if (dest != null) {
                    color = SwarmRenderer.lerpColor(pin, color, dest.color[k]);
                }
                light = SwarmRenderer.lerpLight(pin, worldLight, dest != null ? dest.light[k] : worldLight);
            } else {
                light = SwarmRenderer.lerpLight(pin, worldLight, skin.light[k]);
            }
            if (s.scale[k] <= 0.0f) continue;
            this.mesh.layoutCarriedVoxel(k, s, ox, oy, oz);
            this.mesh.emitCarriedVoxel(out, skin, k, color, light);
        }
        if (packWater != null) {
            ShaderWater.end(packWater);
        }
        this.mesh.towardCamera(1.0f);
    }

    public void drawBlockPreview(BlockSkin block, boolean allowed, class_243 offset, DrawTarget target) {
        if (block.count == 0) {
            return;
        }
        this.mesh.inWorld();
        this.mesh.towardCamera(0.9995f);
        this.drawPreviewPass(block, offset, target.buffer(VoxelTypes.fluid()), allowed ? -2136944385 : -2130743184);
        this.drawPreviewPass(block, offset, target.buffer(VoxelTypes.glow(class_1059.field_5275)), allowed ? -13606752 : -9428960);
        this.mesh.towardCamera(1.0f);
    }

    private void drawPreviewPass(BlockSkin block, class_243 offset, class_4588 out, int color) {
        float ox = (float)offset.field_1352;
        float oy = (float)offset.field_1351;
        float oz = (float)offset.field_1350;
        for (int i = 0; i < block.count; ++i) {
            this.mesh.layoutPreviewTile(block, i, 0.7f, ox, oy, oz);
            this.mesh.emitCube(out, block.u[i], block.v[i], color, class_4608.field_21444, 0xF000F0);
        }
    }

    private static int lerpColor(float t, int a, int b) {
        if (t <= 0.0f) {
            return a;
        }
        if (t >= 1.0f) {
            return b;
        }
        int out = 0;
        for (int shift = 0; shift < 32; shift += 8) {
            int ca = a >>> shift & 0xFF;
            int cb = b >>> shift & 0xFF;
            out |= Math.round((float)ca + (float)(cb - ca) * t) << shift;
        }
        return out;
    }

    private static int lerpLight(float t, int a, int b) {
        if (t <= 0.0f) {
            return a;
        }
        if (t >= 1.0f) {
            return b;
        }
        int blockA = a & 0xFFFF;
        int blockB = b & 0xFFFF;
        int skyA = a >>> 16 & 0xFFFF;
        int skyB = b >>> 16 & 0xFFFF;
        return Math.round((float)blockA + (float)(blockB - blockA) * t) | Math.round((float)skyA + (float)(skyB - skyA) * t) << 16;
    }

    public void drawFirstPersonSplash(class_742 player, PlayerForm form, class_243 camera, float partialTick, DrawTarget target) {
        Swarm swarm = form.drawSwarm();
        if (!(swarm != null && (swarm.impactActive() || swarm.flying() || swarm.waterActive() || swarm.spreading() || swarm.climbActive() || swarm.wingsActive() || swarm.smotherActive()))) {
            return;
        }
        int light = class_310.method_1551().method_1561().method_23839((class_1297)player, partialTick);
        this.mesh.inWorld();
        this.splashOnly = true;
        this.eyeX = (float)(camera.field_1352 - form.anchorX());
        this.eyeY = (float)(camera.field_1351 - form.anchorY());
        this.eyeZ = (float)(camera.field_1350 - form.anchorZ());
        DisguiseShape spread = swarm.spreading() ? form.disguiseShape() : null;
        this.drawSwarm(swarm, form.drawFrame(), form.skin(), spread, true, light, SwarmRenderer.overlayOf(player), (float)(form.anchorX() - camera.field_1352), (float)(form.anchorY() - camera.field_1351), (float)(form.anchorZ() - camera.field_1350), target);
        this.splashOnly = false;
    }

    public void drawArm(Swarm swarm, BodyFrame body, class_2960 skin, @Nullable DisguiseShape disguise, int light, class_4587.class_4665 handPose, DrawTarget target) {
        this.mesh.inHand(handPose);
        this.drawSwarm(swarm, body, skin, disguise, false, light, class_4608.field_21444, 0.0f, 0.0f, 0.0f, target);
        this.mesh.inWorld();
    }

    private void drawSwarm(Swarm swarm, BodyFrame body, class_2960 skin, @Nullable DisguiseShape disguise, boolean texelAxes, int light, int overlay, float ox, float oy, float oz, DrawTarget target) {
        int count = Math.min(swarm.size, body.count);
        Shapeshift shift = swarm.shift;
        ToolMotes tool = swarm.toolArm();
        int materials = SwarmRenderer.materialCount(body);
        for (int material = 0; material < materials; ++material) {
            int pass;
            class_1921 type = SwarmRenderer.typeOf(body, material, skin);
            class_1921 opaque = VoxelTypes.unsortedTwin(type);
            int n = pass = opaque != null ? 0 : 1;
            while (pass < 2) {
                class_4588 out = null;
                for (int k = 0; k < count; ++k) {
                    float view;
                    if (disguise != null && swarm.blockShare[k] > 0.0f || shift != null && shift.blend[k] < 0.5f || swarm.wingLook(k) || tool.hides(k) || body.material[k] != material || opaque != null && body.seeThrough[k] != (pass == 1)) continue;
                    float f = view = this.splashOnly ? swarm.firstPersonVisibility(k, this.eyeX, this.eyeY, this.eyeZ) : 1.0f;
                    if (view <= 0.0f) continue;
                    if (out == null) {
                        out = target.buffer(pass == 0 ? opaque : type);
                    }
                    this.mesh.layoutVoxel(k, swarm, body, view, ox, oy, oz);
                    this.mesh.emitCube(out, body.texU[k], body.texV[k], body.color[k], overlay, light);
                }
                ++pass;
            }
        }
        if (body.anyGlint) {
            this.drawGlint(swarm, body, disguise, count, overlay, light, ox, oy, oz, target);
        }
        if (tool.active() && !this.splashOnly) {
            this.drawToolArm(tool, overlay, light, ox, oy, oz, target);
        }
        if (swarm.wingsActive()) {
            this.drawWings(swarm, body, count, overlay, light, ox, oy, oz, target);
        }
        if (shift != null && !this.splashOnly) {
            this.drawOldLook(swarm, body, shift, count, light, overlay, ox, oy, oz, target);
        }
        if (disguise != null) {
            this.drawBlockPixels(swarm, body, disguise, texelAxes, count, overlay, ox, oy, oz, target);
        }
    }

    private void drawBlockPixels(Swarm swarm, BodyFrame body, DisguiseShape disguise, boolean texelAxes, int count, int overlay, float ox, float oy, float oz, DrawTarget target) {
        BlockSkin block = disguise.skin;
        TilePatches patches = texelAxes ? disguise.patches() : null;
        class_4588 blocks = null;
        for (int k = 0; k < count; ++k) {
            float split;
            float view;
            int texel = disguise.texelOf[k];
            if (swarm.blockShare[k] <= 0.0f || texel < 0) continue;
            float f = view = this.splashOnly ? swarm.firstPersonVisibility(k, this.eyeX, this.eyeY, this.eyeZ) : 1.0f;
            if (view <= 0.0f) continue;
            if (blocks == null) {
                blocks = target.buffer(block.renderType);
            }
            this.mesh.layoutBlockVoxel(k, swarm, body, block, texel, texelAxes, view, ox, oy, oz);
            this.mesh.emitBlockVoxel(blocks, block, texel, overlay);
            float f2 = split = patches != null ? patches.split(k) : 0.0f;
            if (split <= 0.0f) continue;
            for (int i = patches.from(k); i < patches.to(k); ++i) {
                int tile = patches.tile(i);
                if (tile == texel) continue;
                this.mesh.layoutSplitVoxel(k, swarm, block, texel, tile, split, view, ox, oy, oz);
                this.mesh.emitSplitVoxel(blocks, block, tile, overlay);
            }
        }
    }

    private void drawGlint(Swarm swarm, BodyFrame body, @Nullable DisguiseShape disguise, int count, int overlay, int light, float ox, float oy, float oz, DrawTarget target) {
        Shapeshift shift = swarm.shift;
        class_4588 out = null;
        for (int k = 0; k < count; ++k) {
            float view;
            if (!body.glint[k] || body.types != null && body.material[k] < body.types.length && VoxelTypes.carriesGlint(body.types[body.material[k]]) || disguise != null && swarm.blockShare[k] > 0.0f || shift != null && shift.blend[k] < 0.5f || swarm.wingLook(k) || swarm.toolArm().hides(k)) continue;
            float f = view = this.splashOnly ? swarm.firstPersonVisibility(k, this.eyeX, this.eyeY, this.eyeZ) : 1.0f;
            if (view <= 0.0f) continue;
            if (out == null) {
                out = target.buffer(VoxelTypes.armorGlint());
            }
            this.mesh.layoutVoxel(k, swarm, body, view, ox, oy, oz);
            this.mesh.emitCube(out, body.texU[k], body.texV[k], -1, overlay, light);
        }
    }

    private void drawToolArm(ToolMotes tool, int overlay, int light, float ox, float oy, float oz, DrawTarget target) {
        class_4588 out = null;
        for (int m = 0; m < tool.motes(); ++m) {
            if (!tool.drawn(m)) continue;
            if (out == null) {
                out = target.buffer(VoxelTypes.entityCutoutNoCull(WHITE));
            }
            tool.axes(m, this.moteAxes);
            this.mesh.layoutFree(tool.x(m) + ox, tool.y(m) + oy, tool.z(m) + oz, this.moteAxes);
            float shine = tool.shine(m) * 0.95f;
            int color = 0xFF000000 | tool.color(m);
            this.mesh.emitCube(out, 0.5f, 0.5f, shine > 0.01f ? SwarmRenderer.glinting(color, shine) : color, overlay, shine > 0.01f ? SwarmRenderer.lifted(light, shine) : light);
        }
    }

    private static int glinting(int color, float shine) {
        int brightest = Math.max(color >> 16 & 0xFF, Math.max(color >> 8 & 0xFF, color & 0xFF));
        return SwarmRenderer.lerpColor(shine * (0.3f + 0.7f * (float)brightest / 255.0f), color, -983043);
    }

    private void drawWings(Swarm swarm, BodyFrame body, int count, int overlay, int light, float ox, float oy, float oz, DrawTarget target) {
        class_4588 out = null;
        boolean anyGlow = false;
        for (int k = 0; k < count; ++k) {
            int main;
            float glow;
            float view;
            if (!swarm.wingLook(k)) continue;
            float f = view = this.splashOnly ? swarm.firstPersonVisibility(k, this.eyeX, this.eyeY, this.eyeZ) : 1.0f;
            if (view <= 0.0f) continue;
            if (out == null) {
                out = target.buffer(VoxelTypes.entityCutoutNoCull(WHITE));
            }
            anyGlow |= (glow = swarm.wingGlow(k, main = swarm.wingPatchMain(k))) > 0.02f;
            this.mesh.layoutVoxel(k, swarm, body, view, ox, oy, oz);
            this.mesh.emitCube(out, 0.5f, 0.5f, 0xFF000000 | swarm.wingColor(main), overlay, SwarmRenderer.featherLight(light, glow));
            if (swarm.wingSplit(k) <= 0.0f) continue;
            for (int place = swarm.wingPatchFrom(k); place < swarm.wingPatchTo(k); ++place) {
                if (place == main) continue;
                float placeGlow = swarm.wingGlow(k, place);
                anyGlow |= placeGlow > 0.02f;
                swarm.wingPatchOffset(k, place, this.offset);
                this.mesh.layoutWingSplit(k, swarm, place, this.offset);
                this.mesh.emitCube(out, 0.5f, 0.5f, 0xFF000000 | swarm.wingColor(place), overlay, SwarmRenderer.featherLight(light, placeGlow));
            }
        }
        if (!anyGlow) {
            return;
        }
        class_4588 halo = null;
        for (int k = 0; k < count; ++k) {
            float view;
            if (!swarm.wingLook(k)) continue;
            float f = view = this.splashOnly ? swarm.firstPersonVisibility(k, this.eyeX, this.eyeY, this.eyeZ) : 1.0f;
            if (view <= 0.0f) continue;
            int tint = swarm.wingHot(k) ? 0xFFFFFF : 16773320;
            int main = swarm.wingPatchMain(k);
            this.mesh.layoutVoxel(k, swarm, body, view, ox, oy, oz);
            float glow = Math.min(1.0f, swarm.wingGlow(k, main));
            if (glow > 0.02f) {
                if (halo == null) {
                    halo = target.buffer(VoxelTypes.glow(WHITE));
                }
                this.mesh.grow(1.25f);
                this.mesh.emitCube(halo, 0.5f, 0.5f, SwarmRenderer.scaled(tint, glow), class_4608.field_21444, 0xF000F0);
            }
            if (swarm.wingSplit(k) <= 0.0f) continue;
            for (int place = swarm.wingPatchFrom(k); place < swarm.wingPatchTo(k); ++place) {
                float placeGlow;
                if (place == main || (placeGlow = Math.min(1.0f, swarm.wingGlow(k, place))) <= 0.02f) continue;
                if (halo == null) {
                    halo = target.buffer(VoxelTypes.glow(WHITE));
                }
                swarm.wingPatchOffset(k, place, this.offset);
                this.mesh.layoutWingSplit(k, swarm, place, this.offset);
                this.mesh.grow(1.25f);
                this.mesh.emitCube(halo, 0.5f, 0.5f, SwarmRenderer.scaled(tint, placeGlow), class_4608.field_21444, 0xF000F0);
            }
        }
    }

    private static int featherLight(int light, float glow) {
        return SwarmRenderer.lifted(light, Math.max(0.35f, Math.min(1.0f, glow)));
    }

    private static int lifted(int light, float lift) {
        int block = light & 0xFFFF;
        int sky = light >>> 16 & 0xFFFF;
        return sky << 16 | Math.max(block, Math.round(class_3532.method_16439((float)lift, (float)block, (float)240.0f)));
    }

    private static int scaled(int rgb, float brightness) {
        int r = Math.round((float)(rgb >> 16 & 0xFF) * brightness);
        int g = Math.round((float)(rgb >> 8 & 0xFF) * brightness);
        int b = Math.round((float)(rgb & 0xFF) * brightness);
        return 0xFF000000 | r << 16 | g << 8 | b;
    }

    private void drawOldLook(Swarm swarm, BodyFrame body, Shapeshift shift, int count, int light, int overlay, float ox, float oy, float oz, DrawTarget target) {
        BodyFrame from = shift.from;
        int materials = SwarmRenderer.materialCount(from);
        for (int material = 0; material < materials; ++material) {
            int pass;
            class_1921 type = SwarmRenderer.typeOf(from, material, shift.fromSkin);
            class_1921 opaque = VoxelTypes.unsortedTwin(type);
            int n = pass = opaque != null ? 0 : 1;
            while (pass < 2) {
                int s;
                class_1921 passType = pass == 0 ? opaque : type;
                class_4588 out = null;
                for (int k = 0; k < count; ++k) {
                    if (shift.blend[k] >= 0.5f || from.material[s = shift.source[k]] != material || opaque != null && from.seeThrough[s] != (pass == 1) || !shift.primary[k] && swarm.pin[k] >= 1.0f) continue;
                    if (out == null) {
                        out = target.buffer(passType);
                    }
                    this.mesh.layoutVoxel(k, swarm, body, 1.0f, ox, oy, oz);
                    this.mesh.emitCube(out, from.texU[s], from.texV[s], from.color[s], overlay, light);
                }
                for (int i = 0; i < shift.leftCount; ++i) {
                    s = shift.leftSource[i];
                    if (shift.leftScale[i] <= 0.0f || from.material[s] != material || opaque != null && from.seeThrough[s] != (pass == 1)) continue;
                    if (out == null) {
                        out = target.buffer(passType);
                    }
                    this.mesh.layoutLeftover(i, shift, ox, oy, oz);
                    this.mesh.emitCube(out, from.texU[s], from.texV[s], from.color[s], overlay, light);
                }
                ++pass;
            }
        }
    }

    private static int materialCount(BodyFrame frame) {
        return frame.types != null && frame.types.length > 0 ? frame.types.length : 1;
    }

    private static class_1921 typeOf(BodyFrame frame, int material, class_2960 skin) {
        return frame.types != null && material < frame.types.length ? frame.types[material] : VoxelTypes.entityTranslucent(skin);
    }
}

