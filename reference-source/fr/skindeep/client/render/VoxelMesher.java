/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_3532
 *  net.minecraft.class_4587$class_4665
 *  net.minecraft.class_4588
 *  net.minecraft.class_4608
 *  org.jetbrains.annotations.Nullable
 *  org.joml.Matrix3f
 *  org.joml.Matrix3fc
 *  org.joml.Matrix4f
 *  org.joml.Vector3f
 *  org.joml.Vector3fc
 */
package fr.skindeep.client.render;

import fr.skindeep.client.disguise.BlockSkin;
import fr.skindeep.client.render.WorldView;
import fr.skindeep.client.swarm.BlockSwarm;
import fr.skindeep.client.swarm.BodyFrame;
import fr.skindeep.client.swarm.Shapeshift;
import fr.skindeep.client.swarm.Swarm;
import net.minecraft.class_3532;
import net.minecraft.class_4587;
import net.minecraft.class_4588;
import net.minecraft.class_4608;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix3f;
import org.joml.Matrix3fc;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector3fc;

final class VoxelMesher {
    private static final float PINNED_THICKNESS = 0.02f;
    private final float[] center = new float[3];
    private final float[] axes = new float[9];
    private final float[] boatAxes = new float[9];
    private final float[] climbFrame = new float[9];
    private final float[] wingFrame = new float[9];
    private float wingHalf;
    private final float[] wingCenter = new float[3];
    private final float[] base = new float[9];
    private final Vector3f corner = new Vector3f();
    private final Vector3f normal = new Vector3f();
    private boolean normalsUp;
    private float spanUu;
    private float spanUv;
    private float spanVu;
    private float spanVv;
    @Nullable
    private Matrix4f pose;
    @Nullable
    private Matrix3f normalMatrix;
    private float towardCamera = 1.0f;

    VoxelMesher() {
    }

    void inWorld() {
        class_4587.class_4665 view = WorldView.rotation();
        this.pose = view != null ? view.method_23761() : null;
        this.normalMatrix = view != null ? view.method_23762() : null;
        this.towardCamera = 1.0f;
    }

    void towardCamera(float factor) {
        this.towardCamera = factor;
    }

    void layoutCarriedVoxel(int k, BlockSwarm s, float ox, float oy, float oz) {
        float pin = s.pin[k];
        this.center[0] = class_3532.method_16439((float)pin, (float)s.px[k], (float)s.pinnedX(k)) + ox;
        this.center[1] = class_3532.method_16439((float)pin, (float)s.py[k], (float)s.pinnedY(k)) + oy;
        this.center[2] = class_3532.method_16439((float)pin, (float)s.pz[k], (float)s.pinnedZ(k)) + oz;
        float loose = s.looseFill * (0.85f + 0.3f * s.r0[k]);
        this.spanVv = 0.0f;
        this.spanVu = 0.0f;
        this.spanUv = 0.0f;
        this.spanUu = 0.0f;
        this.onPixel(s.skin, k, class_3532.method_16439((float)pin, (float)loose, (float)1.0f) * 0.5f * s.scale[k], pin);
        float angle = s.spin[k] * (1.0f - pin);
        if (Math.abs(angle) > 1.0E-4f) {
            float cos = class_3532.method_15362((double)angle);
            float sin = class_3532.method_15374((double)angle);
            for (int axis = 0; axis < 3; ++axis) {
                this.rotate(axis * 3, s.spinX[k], s.spinY[k], s.spinZ[k], cos, sin);
            }
        }
    }

    void layoutPreviewTile(BlockSkin block, int texel, float fill, float ox, float oy, float oz) {
        float lift = 0.15f;
        this.center[0] = block.x[texel] + block.nx[texel] * (lift - 0.5f) + ox;
        this.center[1] = block.y[texel] + block.ny[texel] * (lift - 0.5f) + oy;
        this.center[2] = block.z[texel] + block.nz[texel] * (lift - 0.5f) + oz;
        this.spanVv = 0.0f;
        this.spanVu = 0.0f;
        this.spanUv = 0.0f;
        this.spanUu = 0.0f;
        this.onPixel(block, texel, fill * 0.5f, 1.0f);
    }

    void inHand(class_4587.class_4665 handPose) {
        this.pose = handPose.method_23761();
        this.normalMatrix = handPose.method_23762();
    }

    void layoutPixel(int k, BodyFrame body, float half, float ox, float oy, float oz) {
        this.center[0] = body.cx[k] + ox;
        this.center[1] = body.cy[k] + oy;
        this.center[2] = body.cz[k] + oz;
        this.axes[0] = body.ux[k] * half;
        this.axes[1] = body.uy[k] * half;
        this.axes[2] = body.uz[k] * half;
        this.axes[3] = body.vx[k] * half;
        this.axes[4] = body.vy[k] * half;
        this.axes[5] = body.vz[k] * half;
        this.axes[6] = body.nx[k] * half;
        this.axes[7] = body.ny[k] * half;
        this.axes[8] = body.nz[k] * half;
    }

    void layoutFree(float x, float y, float z, float[] halfAxes) {
        this.center[0] = x;
        this.center[1] = y;
        this.center[2] = z;
        System.arraycopy(halfAxes, 0, this.axes, 0, 9);
    }

    void emitCube(class_4588 out, float u, float v, int color, int overlay, int light) {
        this.emitCube(out, u, v, color, overlay, light, false);
    }

    private void emitCube(class_4588 out, float u, float v, int color, int overlay, int light, boolean textured) {
        for (int axis = 0; axis < 3; ++axis) {
            boolean spread = textured && axis == 2;
            this.emitFace(out, axis, -1, u, v, color, overlay, light, spread);
            this.emitFace(out, axis, 1, u, v, color, overlay, light, spread);
        }
    }

    void emitBlockVoxel(class_4588 out, BlockSkin block, int texel, int overlay) {
        this.normalsUp = block.normalsUp;
        this.emitCube(out, block.u[texel], block.v[texel], block.color[texel], overlay, block.light[texel], this.spanUu != 0.0f || this.spanUv != 0.0f || this.spanVu != 0.0f || this.spanVv != 0.0f);
        this.normalsUp = false;
    }

    void emitCarriedVoxel(class_4588 out, BlockSkin block, int texel, int color, int light) {
        this.normalsUp = block.normalsUp;
        this.emitCube(out, block.u[texel], block.v[texel], color, class_4608.field_21444, light, this.spanUu != 0.0f || this.spanUv != 0.0f || this.spanVu != 0.0f || this.spanVv != 0.0f);
        this.normalsUp = false;
    }

    void emitSplitVoxel(class_4588 out, BlockSkin block, int texel, int overlay) {
        this.normalsUp = block.normalsUp;
        this.emitFace(out, 2, 1, block.u[texel], block.v[texel], block.color[texel], overlay, block.light[texel], true);
        this.normalsUp = false;
    }

    void layoutBlockVoxel(int k, Swarm s, BodyFrame body, BlockSkin block, int texel, boolean texelAxes, float view, float ox, float oy, float oz) {
        float flush = texelAxes ? s.blockFlush[k] : 0.0f;
        float settle = Math.max(s.pin[k], flush);
        this.center[0] = class_3532.method_16439((float)settle, (float)s.px[k], (float)s.tx[k]) + ox;
        this.center[1] = class_3532.method_16439((float)settle, (float)s.py[k], (float)s.ty[k]) + oy;
        this.center[2] = class_3532.method_16439((float)settle, (float)s.pz[k], (float)s.tz[k]) + oz;
        float half = class_3532.method_16439((float)flush, (float)0.7f, (float)1.0f) * 0.5f * s.scale[k] * view;
        this.spanVv = 0.0f;
        this.spanVu = 0.0f;
        this.spanUv = 0.0f;
        this.spanUu = 0.0f;
        if (texelAxes) {
            this.onPixel(block, texel, half, flush);
        } else {
            this.axes[0] = body.ux[k] * half;
            this.axes[1] = body.uy[k] * half;
            this.axes[2] = body.uz[k] * half;
            this.axes[3] = body.vx[k] * half;
            this.axes[4] = body.vy[k] * half;
            this.axes[5] = body.vz[k] * half;
            this.axes[6] = body.nx[k] * half;
            this.axes[7] = body.ny[k] * half;
            this.axes[8] = body.nz[k] * half;
        }
        float angle = s.spin[k] * (1.0f - settle);
        if (Math.abs(angle) > 1.0E-4f) {
            float cos = class_3532.method_15362((double)angle);
            float sin = class_3532.method_15374((double)angle);
            for (int axis = 0; axis < 3; ++axis) {
                this.rotate(axis * 3, s.spinX[k], s.spinY[k], s.spinZ[k], cos, sin);
            }
        }
    }

    void layoutSplitVoxel(int k, Swarm s, BlockSkin block, int anchor, int tile, float split, float view, float ox, float oy, float oz) {
        float flush = s.blockFlush[k];
        float settle = Math.max(s.pin[k], flush);
        this.center[0] = class_3532.method_16439((float)settle, (float)s.px[k], (float)s.tx[k]) + ox + (block.x[tile] - block.nx[tile] * 0.5f - block.x[anchor] + block.nx[anchor] * 0.5f) * split;
        this.center[1] = class_3532.method_16439((float)settle, (float)s.py[k], (float)s.ty[k]) + oy + (block.y[tile] - block.ny[tile] * 0.5f - block.y[anchor] + block.ny[anchor] * 0.5f) * split;
        this.center[2] = class_3532.method_16439((float)settle, (float)s.pz[k], (float)s.tz[k]) + oz + (block.z[tile] - block.nz[tile] * 0.5f - block.z[anchor] + block.nz[anchor] * 0.5f) * split;
        this.onPixel(block, tile, class_3532.method_16439((float)flush, (float)0.7f, (float)1.0f) * 0.5f * s.scale[k] * view * split, flush);
    }

    private void onPixel(BlockSkin block, int texel, float half, float flush) {
        float halfDepth = half * class_3532.method_16439((float)flush, (float)1.0f, (float)0.02f);
        this.axes[0] = block.ux[texel] * half;
        this.axes[1] = block.uy[texel] * half;
        this.axes[2] = block.uz[texel] * half;
        this.axes[3] = block.vx[texel] * half;
        this.axes[4] = block.vy[texel] * half;
        this.axes[5] = block.vz[texel] * half;
        this.axes[6] = block.nx[texel] * halfDepth;
        this.axes[7] = block.ny[texel] * halfDepth;
        this.axes[8] = block.nz[texel] * halfDepth;
        this.center[0] = this.center[0] + (block.nx[texel] * 0.5f - this.axes[6]);
        this.center[1] = this.center[1] + (block.ny[texel] * 0.5f - this.axes[7]);
        this.center[2] = this.center[2] + (block.nz[texel] * 0.5f - this.axes[8]);
        this.spanUu = block.duU[texel] * 0.5f;
        this.spanUv = block.dvU[texel] * 0.5f;
        this.spanVu = block.duV[texel] * 0.5f;
        this.spanVv = block.dvV[texel] * 0.5f;
    }

    private void loadBaseAxes(int k, Swarm s, BodyFrame body) {
        this.base[0] = body.ux[k];
        this.base[1] = body.uy[k];
        this.base[2] = body.uz[k];
        this.base[3] = body.vx[k];
        this.base[4] = body.vy[k];
        this.base[5] = body.vz[k];
        this.base[6] = body.nx[k];
        this.base[7] = body.ny[k];
        this.base[8] = body.nz[k];
        Shapeshift shift = s.shift;
        if (shift == null || shift.blend[k] >= 1.0f) {
            return;
        }
        float b = shift.blend[k];
        BodyFrame from = shift.from;
        int src = shift.source[k];
        this.base[0] = class_3532.method_16439((float)b, (float)from.ux[src], (float)this.base[0]);
        this.base[1] = class_3532.method_16439((float)b, (float)from.uy[src], (float)this.base[1]);
        this.base[2] = class_3532.method_16439((float)b, (float)from.uz[src], (float)this.base[2]);
        this.base[3] = class_3532.method_16439((float)b, (float)from.vx[src], (float)this.base[3]);
        this.base[4] = class_3532.method_16439((float)b, (float)from.vy[src], (float)this.base[4]);
        this.base[5] = class_3532.method_16439((float)b, (float)from.vz[src], (float)this.base[5]);
        this.base[6] = class_3532.method_16439((float)b, (float)from.nx[src], (float)this.base[6]);
        this.base[7] = class_3532.method_16439((float)b, (float)from.ny[src], (float)this.base[7]);
        this.base[8] = class_3532.method_16439((float)b, (float)from.nz[src], (float)this.base[8]);
    }

    void layoutVoxel(int k, Swarm s, BodyFrame body, float viewScale, float ox, float oy, float oz) {
        float angle;
        int i;
        float pin = s.pin[k];
        float f = s.form[k];
        this.loadBaseAxes(k, s, body);
        float idleSize = 0.78f * (0.85f + 0.3f * s.r0[k]) * s.scale[k];
        float half = class_3532.method_16439((float)f, (float)1.0f, (float)idleSize) * 0.5f * viewScale;
        float halfDepth = half * class_3532.method_16439((float)f, (float)0.02f, (float)1.0f);
        for (i = 0; i < 6; ++i) {
            this.axes[i] = this.base[i] * half;
        }
        for (i = 6; i < 9; ++i) {
            this.axes[i] = this.base[i] * halfDepth;
        }
        float cube = s.cubeShare[k];
        float water = s.waterShare[k];
        float climb = s.climbShare[k];
        if (climb > 0.0f) {
            float dx = s.px[k] - s.tx[k];
            float dy = s.py[k] - s.ty[k];
            float dz = s.pz[k] - s.tz[k];
            float arrived = class_3532.method_15363((float)(1.0f - (class_3532.method_15355((float)(dx * dx + dy * dy + dz * dz)) - 0.04f) / 0.3f), (float)0.0f, (float)1.0f);
            climb *= arrived * arrived * (3.0f - 2.0f * arrived);
        }
        float wing = s.wingShare[k];
        float faceless = Math.max(Math.max(Math.max(cube, water), climb), wing);
        this.center[0] = class_3532.method_16439((float)pin, (float)s.px[k], (float)s.tx[k]) + ox - this.axes[6] * (1.0f - faceless);
        this.center[1] = class_3532.method_16439((float)pin, (float)s.py[k], (float)s.ty[k]) + oy - this.axes[7] * (1.0f - faceless);
        this.center[2] = class_3532.method_16439((float)pin, (float)s.pz[k], (float)s.tz[k]) + oz - this.axes[8] * (1.0f - faceless);
        if (cube > 0.0f) {
            float cubeHalf = s.cubeLayout.spacing * 0.92f * 0.5f * s.scale[k] * viewScale;
            for (int i2 = 0; i2 < 9; ++i2) {
                float aligned = i2 % 4 == 0 ? cubeHalf : 0.0f;
                int n = i2;
                this.axes[n] = this.axes[n] + (aligned - this.axes[i2]) * cube;
            }
        }
        if (water > 0.0f) {
            float cos;
            float boatHalf = s.boatSpacing() * 0.92f * 0.5f * s.scale[k] * viewScale;
            float sin = class_3532.method_15374((double)s.boatYaw()) * boatHalf;
            this.boatAxes[0] = cos = class_3532.method_15362((double)s.boatYaw()) * boatHalf;
            this.boatAxes[2] = sin;
            this.boatAxes[4] = boatHalf;
            this.boatAxes[6] = -sin;
            this.boatAxes[8] = cos;
            for (int i3 = 0; i3 < 9; ++i3) {
                int n = i3;
                this.axes[n] = this.axes[n] + (this.boatAxes[i3] - this.axes[i3]) * water;
            }
        }
        if (climb > 0.0f) {
            float climbHalf = s.climbSpacing() * 1.15f * 0.5f * s.scale[k] * viewScale;
            s.climbFrame(k, this.climbFrame);
            for (int i4 = 0; i4 < 9; ++i4) {
                int n = i4;
                this.axes[n] = this.axes[n] + (this.climbFrame[i4] * climbHalf - this.axes[i4]) * climb;
            }
        }
        if (wing > 0.0f) {
            this.wingHalf = class_3532.method_15355((float)(this.base[0] * this.base[0] + this.base[1] * this.base[1] + this.base[2] * this.base[2])) * half;
            s.wingFrame(k, this.wingFrame);
            for (int i5 = 0; i5 < 9; ++i5) {
                float edge = this.wingFrame[i5] * this.wingHalf * (i5 >= 6 ? 0.75f : 1.0f);
                int n = i5;
                this.axes[n] = this.axes[n] + (edge - this.axes[i5]) * wing;
            }
            this.wingCenter[0] = this.center[0];
            this.wingCenter[1] = this.center[1];
            this.wingCenter[2] = this.center[2];
        }
        if (Math.abs(angle = s.spin[k] * (1.0f - pin) * (1.0f - Math.max(water, climb))) > 1.0E-4f) {
            float cos = class_3532.method_15362((double)angle);
            float sin = class_3532.method_15374((double)angle);
            for (int axis = 0; axis < 3; ++axis) {
                this.rotate(axis * 3, s.spinX[k], s.spinY[k], s.spinZ[k], cos, sin);
            }
        }
    }

    void layoutWingSplit(int k, Swarm s, int place, float[] offset) {
        float split = s.wingSplit(k);
        this.center[0] = this.wingCenter[0] + offset[0] * split;
        this.center[1] = this.wingCenter[1] + offset[1] * split;
        this.center[2] = this.wingCenter[2] + offset[2] * split;
        s.wingPlaceFrame(k, place, this.wingFrame);
        float half = this.wingHalf * split;
        for (int i = 0; i < 9; ++i) {
            this.axes[i] = this.wingFrame[i] * half * (i >= 6 ? 0.75f : 1.0f);
        }
    }

    void grow(float factor) {
        int i = 0;
        while (i < 9) {
            int n = i++;
            this.axes[n] = this.axes[n] * factor;
        }
    }

    void layoutLeftover(int i, Shapeshift shift, float ox, float oy, float oz) {
        BodyFrame from = shift.from;
        int s = shift.leftSource[i];
        float f = shift.leftForm[i];
        float half = class_3532.method_16439((float)f, (float)1.0f, (float)0.78f) * 0.5f * shift.leftScale[i];
        float halfDepth = half * class_3532.method_16439((float)f, (float)0.02f, (float)1.0f);
        this.axes[0] = from.ux[s] * half;
        this.axes[1] = from.uy[s] * half;
        this.axes[2] = from.uz[s] * half;
        this.axes[3] = from.vx[s] * half;
        this.axes[4] = from.vy[s] * half;
        this.axes[5] = from.vz[s] * half;
        this.axes[6] = from.nx[s] * halfDepth;
        this.axes[7] = from.ny[s] * halfDepth;
        this.axes[8] = from.nz[s] * halfDepth;
        this.center[0] = shift.lpx[i] + ox - this.axes[6];
        this.center[1] = shift.lpy[i] + oy - this.axes[7];
        this.center[2] = shift.lpz[i] + oz - this.axes[8];
        float angle = shift.leftSpin[i];
        if (Math.abs(angle) > 1.0E-4f) {
            float cos = class_3532.method_15362((double)angle);
            float sin = class_3532.method_15374((double)angle);
            for (int axis = 0; axis < 3; ++axis) {
                this.rotate(axis * 3, shift.leftSpinX[i], shift.leftSpinY[i], shift.leftSpinZ[i], cos, sin);
            }
        }
    }

    private void rotate(int i, float x, float y, float z, float cos, float sin) {
        float vx = this.axes[i];
        float vy = this.axes[i + 1];
        float vz = this.axes[i + 2];
        float dot = (x * vx + y * vy + z * vz) * (1.0f - cos);
        this.axes[i] = vx * cos + (y * vz - z * vy) * sin + x * dot;
        this.axes[i + 1] = vy * cos + (z * vx - x * vz) * sin + y * dot;
        this.axes[i + 2] = vz * cos + (x * vy - y * vx) * sin + z * dot;
    }

    private void emitFace(class_4588 out, int axis, int sign, float u, float v, int color, int overlay, int light, boolean spread) {
        boolean reversed;
        int first = (axis + 1) % 3 * 3;
        float fy = this.axes[first + 1];
        int second = (axis + 2) % 3 * 3;
        float sz = this.axes[second + 2];
        float fz = this.axes[first + 2];
        float sy = this.axes[second + 1];
        float nx = fy * sz - fz * sy;
        int main = axis * 3;
        float px = this.axes[main] * (float)sign;
        float sx = this.axes[second];
        float fx = this.axes[first];
        float ny = fz * sx - fx * sz;
        float py = this.axes[main + 1] * (float)sign;
        float nz = fx * sy - fy * sx;
        float pz = this.axes[main + 2] * (float)sign;
        boolean bl = reversed = nx * px + ny * py + nz * pz < 0.0f;
        if (reversed) {
            nx = -nx;
            ny = -ny;
            nz = -nz;
        }
        float cx = this.center[0] + px;
        float cy = this.center[1] + py;
        float cz = this.center[2] + pz;
        float len = (float)Math.sqrt(nx * nx + ny * ny + nz * nz) + 1.0E-9f;
        this.normal.set(nx / len, ny / len, nz / len);
        this.corner.set(cx, cy, cz).mul(this.towardCamera);
        if (this.pose != null) {
            this.pose.transformPosition(this.corner);
            this.normal.mul((Matrix3fc)this.normalMatrix);
        }
        if (this.normal.dot((Vector3fc)this.corner) >= 0.0f) {
            return;
        }
        if (this.normalsUp) {
            this.normal.set(0.0f, 1.0f, 0.0f);
            if (this.pose != null) {
                this.normal.mul((Matrix3fc)this.normalMatrix);
            }
        }
        for (int n = 0; n < 4; ++n) {
            int i = reversed ? 3 - n : n;
            float cf = i == 1 || i == 2 ? 1.0f : -1.0f;
            float cs = i >= 2 ? 1.0f : -1.0f;
            this.corner.set(cx + fx * cf + sx * cs, cy + fy * cf + sy * cs, cz + fz * cf + sz * cs).mul(this.towardCamera);
            if (this.pose != null) {
                this.pose.transformPosition(this.corner);
            }
            float cu = spread ? u + this.spanUu * cf + this.spanVu * cs : u;
            float cv = spread ? v + this.spanUv * cf + this.spanVv * cs : v;
            out.method_23919(this.corner.x, this.corner.y, this.corner.z, color, cu, cv, overlay, light, this.normal.x, this.normal.y, this.normal.z);
        }
    }
}

