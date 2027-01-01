/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1921
 *  net.minecraft.class_2338
 *  net.minecraft.class_2350
 *  net.minecraft.class_2350$class_2351
 *  net.minecraft.class_2680
 *  net.minecraft.class_638
 */
package fr.skindeep.client.disguise;

import fr.skindeep.client.disguise.QuadSink;
import fr.skindeep.client.disguise.SmoothFluidLight;
import fr.skindeep.client.render.VoxelTypes;
import fr.skindeep.client.render.mc26.FluidModels;
import fr.skindeep.power.FluidSpread;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import net.minecraft.class_1921;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_2680;
import net.minecraft.class_638;

public final class FluidSurface {
    final float[] x;
    final float[] y;
    final float[] z;
    final float[] u;
    final float[] v;
    final int[] color;
    final int[] light;
    final class_2350[] facing;
    final int[] cellOf;
    final boolean[] outer;
    public final int faces;
    public final List<FluidSpread.Cell> cells;
    public final class_1921 renderType;

    private FluidSurface(List<float[]> vertices, List<int[]> colorLight, List<class_2350> facing, List<Integer> cellOf, List<Boolean> outer, List<FluidSpread.Cell> cells, class_1921 renderType) {
        int count = vertices.size();
        this.x = new float[count];
        this.y = new float[count];
        this.z = new float[count];
        this.u = new float[count];
        this.v = new float[count];
        this.color = new int[count];
        this.light = new int[count];
        for (int i = 0; i < count; ++i) {
            float[] vertex = vertices.get(i);
            this.x[i] = vertex[0];
            this.y[i] = vertex[1];
            this.z[i] = vertex[2];
            this.u[i] = vertex[3];
            this.v[i] = vertex[4];
            this.color[i] = colorLight.get(i)[0];
            this.light[i] = colorLight.get(i)[1];
        }
        this.faces = facing.size();
        this.facing = facing.toArray(new class_2350[0]);
        this.cellOf = cellOf.stream().mapToInt(Integer::intValue).toArray();
        this.outer = new boolean[this.faces];
        for (int f = 0; f < this.faces; ++f) {
            this.outer[f] = outer.get(f);
        }
        this.cells = cells;
        this.renderType = renderType;
    }

    public static FluidSurface capture(class_638 level, class_2338 source, List<FluidSpread.Cell> cells) {
        HashMap<class_2338, class_2680> overlay = new HashMap<class_2338, class_2680>();
        for (FluidSpread.Cell cell : cells) {
            overlay.put(cell.pos(), cell.state().method_15759());
        }
        ArrayList<float[]> vertices = new ArrayList<float[]>();
        ArrayList<int[]> colorLight = new ArrayList<int[]>();
        ArrayList<class_2350> facing = new ArrayList<class_2350>();
        ArrayList<Integer> cellOf = new ArrayList<Integer>();
        ArrayList<Boolean> outer = new ArrayList<Boolean>();
        SmoothFluidLight smooth = new SmoothFluidLight(level, overlay);
        for (int c = 0; c < cells.size(); ++c) {
            class_2338 pos = cells.get(c).pos();
            boolean smoothLight = SmoothFluidLight.applies(cells.get(c).state());
            QuadSink sink = new QuadSink(true);
            FluidModels.tesselate(level, overlay, pos, sink);
            float[] corner = new float[]{pos.method_10263() & 0xF, pos.method_10264() & 0xF, pos.method_10260() & 0xF};
            float[] offset = new float[]{(float)(pos.method_10263() - source.method_10263()) - 0.5f, (float)(pos.method_10264() - source.method_10264()) - 0.5f, (float)(pos.method_10260() - source.method_10260()) - 0.5f};
            for (int q = 0; q < sink.quadCount(); ++q) {
                class_2350 face = sink.facing(q);
                boolean seen = FluidSurface.seenFromOutside(sink, q, face, corner);
                class_2350 lightFace = seen ? face : face.method_10153();
                for (int n = 0; n < 4; ++n) {
                    float s = n == 1 || n == 2 ? 1.0f : 0.0f;
                    float t = n >= 2 ? 1.0f : 0.0f;
                    vertices.add(new float[]{sink.pos(q, n, 0) - corner[0] + offset[0], sink.pos(q, n, 1) - corner[1] + offset[1], sink.pos(q, n, 2) - corner[2] + offset[2], sink.uvAt(q, s, t, 0), sink.uvAt(q, s, t, 1)});
                    int color = sink.colorAt(q, s, t);
                    int light = sink.lightAt(q, s, t);
                    if (smoothLight) {
                        smooth.light(pos, lightFace, sink.pos(q, n, 0) - corner[0], sink.pos(q, n, 1) - corner[1], sink.pos(q, n, 2) - corner[2], lightFace.method_10166() != class_2350.class_2351.field_11052);
                        color = FluidSurface.shade(color, smooth.brightness);
                        light = smooth.light;
                    }
                    colorLight.add(new int[]{color, light});
                }
                facing.add(face);
                cellOf.add(c);
                outer.add(seen);
            }
        }
        return new FluidSurface(vertices, colorLight, facing, cellOf, outer, cells, VoxelTypes.fluid());
    }

    private static int shade(int argb, float factor) {
        int r = Math.round((float)(argb >> 16 & 0xFF) * factor);
        int g = Math.round((float)(argb >> 8 & 0xFF) * factor);
        int b = Math.round((float)(argb & 0xFF) * factor);
        return argb & 0xFF000000 | Math.min(r, 255) << 16 | Math.min(g, 255) << 8 | Math.min(b, 255);
    }

    private static boolean seenFromOutside(QuadSink sink, int q, class_2350 face, float[] corner) {
        int depth = face.method_10166().ordinal();
        float d = sink.pos(q, 0, depth) - corner[depth];
        if (face == class_2350.field_11036) {
            return true;
        }
        if (face == class_2350.field_11033) {
            return d < 0.05f;
        }
        return face.method_10171().method_10181() > 0 ? d > 0.5f : d < 0.5f;
    }

    float at(float[] values, int f, float s, float t) {
        int i = f * 4;
        return values[i] * (1.0f - s) * (1.0f - t) + values[i + 1] * s * (1.0f - t) + values[i + 2] * s * t + values[i + 3] * (1.0f - s) * t;
    }

    int colorAt(int f, float s, float t) {
        int argb = 0;
        for (int shift = 0; shift < 32; shift += 8) {
            argb |= FluidSurface.channelAt(this.color, f, s, t, shift, 255) << shift;
        }
        return argb;
    }

    int lightAt(int f, float s, float t) {
        return FluidSurface.channelAt(this.light, f, s, t, 0, 65535) | FluidSurface.channelAt(this.light, f, s, t, 16, 65535) << 16;
    }

    private static int channelAt(int[] packed, int f, float s, float t, int shift, int mask) {
        int i = f * 4;
        float value = (float)(packed[i] >>> shift & mask) * (1.0f - s) * (1.0f - t) + (float)(packed[i + 1] >>> shift & mask) * s * (1.0f - t) + (float)(packed[i + 2] >>> shift & mask) * s * t + (float)(packed[i + 3] >>> shift & mask) * (1.0f - s) * t;
        return Math.min(mask, Math.round(value));
    }

    float alongS(float[] values, int f, float t, float fraction) {
        int i = f * 4;
        return ((1.0f - t) * (values[i + 1] - values[i]) + t * (values[i + 2] - values[i + 3])) * fraction;
    }

    float alongT(float[] values, int f, float s, float fraction) {
        int i = f * 4;
        return ((1.0f - s) * (values[i + 3] - values[i]) + s * (values[i + 2] - values[i + 1])) * fraction;
    }

    float lengthS(int f) {
        return this.length(f * 4, f * 4 + 1);
    }

    float lengthT(int f) {
        return this.length(f * 4, f * 4 + 3);
    }

    private float length(int a, int b) {
        float dx = this.x[b] - this.x[a];
        float dy = this.y[b] - this.y[a];
        float dz = this.z[b] - this.z[a];
        return (float)Math.sqrt(dx * dx + dy * dy + dz * dz);
    }

    public float x(int i) {
        return this.x[i];
    }

    public float y(int i) {
        return this.y[i];
    }

    public float z(int i) {
        return this.z[i];
    }

    public float u(int i) {
        return this.u[i];
    }

    public float v(int i) {
        return this.v[i];
    }

    public int color(int i) {
        return this.color[i];
    }

    public int light(int i) {
        return this.light[i];
    }

    public class_2350 facing(int f) {
        return this.facing[f];
    }

    public int cellOf(int f) {
        return this.cellOf[f];
    }

    public boolean outer(int f) {
        return this.outer[f];
    }
}

