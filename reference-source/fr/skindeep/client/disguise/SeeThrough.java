/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1059
 *  net.minecraft.class_1920
 *  net.minecraft.class_1922
 *  net.minecraft.class_2338
 *  net.minecraft.class_2350$class_2351
 *  net.minecraft.class_238
 *  net.minecraft.class_2464
 *  net.minecraft.class_2680
 *  net.minecraft.class_3532
 *  net.minecraft.class_4587
 *  net.minecraft.class_638
 *  org.jetbrains.annotations.Nullable
 */
package fr.skindeep.client.disguise;

import fr.skindeep.client.disguise.QuadSink;
import fr.skindeep.client.render.mc26.BlockModels;
import fr.skindeep.client.swarm.SkinPixels;
import fr.skindeep.power.SwarmSqueeze;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import net.minecraft.class_1059;
import net.minecraft.class_1920;
import net.minecraft.class_1922;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_238;
import net.minecraft.class_2464;
import net.minecraft.class_2680;
import net.minecraft.class_3532;
import net.minecraft.class_4587;
import net.minecraft.class_638;
import org.jetbrains.annotations.Nullable;

public final class SeeThrough {
    private static final int MIN_ALPHA = 26;

    private SeeThrough() {
    }

    public static void warmUp() {
        SkinPixels.getNow(class_1059.field_5275);
    }

    @Nullable
    public static float[] holes(class_638 level, class_2350.class_2351 axis, int layer, class_238 body, double sideReach) {
        SkinPixels.Image atlas = SkinPixels.getNow(class_1059.field_5275);
        if (atlas == null) {
            return null;
        }
        class_2350.class_2351 sideAxis = axis == class_2350.class_2351.field_11048 ? class_2350.class_2351.field_11051 : class_2350.class_2351.field_11048;
        double sideMin = sideAxis.method_10172(body.field_1323, body.field_1322, body.field_1321) - sideReach;
        double sideMax = sideAxis.method_10172(body.field_1320, body.field_1325, body.field_1324) + sideReach;
        HashMap<class_2338, Cover> cells = new HashMap<class_2338, Cover>();
        ArrayList<Float> out = new ArrayList<Float>();
        for (double side = SwarmSqueeze.gridStart(sideMin); side < sideMax; side += 0.0625) {
            for (double y = SwarmSqueeze.gridStart(body.field_1322); y < body.field_1325; y += 0.0625) {
                int s = class_3532.method_15357((double)side);
                int h = class_3532.method_15357((double)y);
                class_2338 pos = axis == class_2350.class_2351.field_11048 ? new class_2338(layer, h, s) : new class_2338(s, h, layer);
                Cover cover = cells.computeIfAbsent(pos, p -> Cover.of(level, p, axis, atlas));
                if (cover.covers((float)(side - (double)s), (float)(y - (double)h))) continue;
                out.add(Float.valueOf(axis == class_2350.class_2351.field_11048 ? (float)layer + 0.5f : (float)side));
                out.add(Float.valueOf((float)y));
                out.add(Float.valueOf(axis == class_2350.class_2351.field_11048 ? (float)side : (float)layer + 0.5f));
            }
        }
        float[] holes = new float[out.size()];
        for (int i = 0; i < holes.length; ++i) {
            holes[i] = ((Float)out.get(i)).floatValue();
        }
        return holes;
    }

    private static final class Cover {
        @Nullable
        private final QuadSink sink;
        private final List<Integer> faces = new ArrayList<Integer>();
        private final List<class_238> outline;
        private final int a;
        private final int b;
        private final SkinPixels.Image atlas;

        private Cover(@Nullable QuadSink sink, List<class_238> outline, class_2350.class_2351 axis, SkinPixels.Image atlas) {
            this.sink = sink;
            this.outline = outline;
            this.atlas = atlas;
            this.a = axis == class_2350.class_2351.field_11048 ? 2 : 0;
            this.b = 1;
            if (sink != null) {
                for (int q = 0; q < sink.quadCount(); ++q) {
                    if (sink.facing(q).method_10166() != axis) continue;
                    this.faces.add(q);
                }
            }
        }

        static Cover of(class_638 level, class_2338 pos, class_2350.class_2351 axis, SkinPixels.Image atlas) {
            class_2680 state = level.method_8320(pos);
            if (state.method_26215()) {
                return new Cover(null, List.of(), axis, atlas);
            }
            if (state.method_26217() != class_2464.field_11458) {
                return new Cover(null, state.method_26218((class_1922)level, pos).method_1090(), axis, atlas);
            }
            QuadSink sink = new QuadSink(false);
            BlockModels.tesselate((class_1920)level, state, pos, new class_4587(), type -> sink);
            Cover cover = new Cover(sink, List.of(), axis, atlas);
            return cover.faces.isEmpty() ? new Cover(null, state.method_26218((class_1922)level, pos).method_1090(), axis, atlas) : cover;
        }

        boolean covers(float pa, float pb) {
            for (class_238 box : this.outline) {
                double hi;
                double lo = this.a == 0 ? box.field_1323 : box.field_1321;
                double d = hi = this.a == 0 ? box.field_1320 : box.field_1324;
                if (!((double)pa >= lo) || !((double)pa <= hi) || !((double)pb >= box.field_1322) || !((double)pb <= box.field_1325)) continue;
                return true;
            }
            if (this.sink == null) {
                return false;
            }
            Iterator<Object> iterator = this.faces.iterator();
            while (iterator.hasNext()) {
                int argb;
                int q = (Integer)iterator.next();
                float[] st = this.sink.locate(q, this.a, this.b, pa, pb);
                if (st == null || (argb = this.atlas.at(this.sink.uvAt(q, st[0], st[1], 0), this.sink.uvAt(q, st[0], st[1], 1))) >>> 24 < 26) continue;
                return true;
            }
            return false;
        }
    }
}

