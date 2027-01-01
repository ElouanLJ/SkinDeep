/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1297
 *  net.minecraft.class_1941
 *  net.minecraft.class_2350
 *  net.minecraft.class_2350$class_2351
 *  net.minecraft.class_2350$class_2352
 *  net.minecraft.class_238
 *  net.minecraft.class_265
 *  org.jetbrains.annotations.Nullable
 */
package fr.skindeep.power;

import net.minecraft.class_1297;
import net.minecraft.class_1941;
import net.minecraft.class_2350;
import net.minecraft.class_238;
import net.minecraft.class_265;
import org.jetbrains.annotations.Nullable;

public final class SurfaceContact {
    public static final double MIN_AREA = 1.0E-4;
    private static final double SIDE_MARGIN = 1.0E-4;
    private static final class_2350[] SEARCH_ORDER = new class_2350[]{class_2350.field_11036, class_2350.field_11043, class_2350.field_11035, class_2350.field_11039, class_2350.field_11034, class_2350.field_11033};

    private SurfaceContact() {
    }

    public static double measure(class_1941 level, @Nullable class_1297 entity, class_238 box, class_2350 normal, double gap, Patch out) {
        class_2350.class_2351 axis = normal.method_10166();
        boolean positive = normal.method_10171() == class_2350.class_2352.field_11056;
        double faceAt = positive ? SurfaceContact.min(box, axis) : SurfaceContact.max(box, axis);
        class_238 slab = SurfaceContact.withAxis(box.method_1011(1.0E-4), axis, positive ? faceAt - gap : faceAt, positive ? faceAt : faceAt + gap);
        class_2350.class_2351 a = SurfaceContact.next(axis);
        class_2350.class_2351 b = SurfaceContact.next(a);
        double area = 0.0;
        double minA = Double.MAX_VALUE;
        double maxA = -1.7976931348623157E308;
        double minB = Double.MAX_VALUE;
        double maxB = -1.7976931348623157E308;
        double plane = positive ? -1.7976931348623157E308 : Double.MAX_VALUE;
        for (class_265 shape : level.method_20812(entity, slab)) {
            for (class_238 part : shape.method_1090()) {
                if (!part.method_994(slab)) continue;
                class_238 clip = part.method_999(slab);
                double lowA = SurfaceContact.min(clip, a);
                double highA = SurfaceContact.max(clip, a);
                double lowB = SurfaceContact.min(clip, b);
                double highB = SurfaceContact.max(clip, b);
                double partArea = (highA - lowA) * (highB - lowB);
                if (partArea <= 0.0) continue;
                area += partArea;
                minA = Math.min(minA, lowA);
                maxA = Math.max(maxA, highA);
                minB = Math.min(minB, lowB);
                maxB = Math.max(maxB, highB);
                plane = positive ? Math.max(plane, SurfaceContact.max(clip, axis)) : Math.min(plane, SurfaceContact.min(clip, axis));
            }
        }
        out.area = area;
        if (area <= 0.0) {
            return 0.0;
        }
        out.plane = plane;
        double[] point = new double[]{(box.field_1323 + box.field_1320) * 0.5, (box.field_1322 + box.field_1325) * 0.5, (box.field_1321 + box.field_1324) * 0.5};
        SurfaceContact.set(point, a, SurfaceContact.clamp(SurfaceContact.get(point, a), minA, maxA));
        SurfaceContact.set(point, b, SurfaceContact.clamp(SurfaceContact.get(point, b), minB, maxB));
        SurfaceContact.set(point, axis, plane);
        out.x = point[0];
        out.y = point[1];
        out.z = point[2];
        return area;
    }

    @Nullable
    public static class_2350 find(class_1941 level, @Nullable class_1297 entity, class_238 box, @Nullable class_2350 preferred, double gap, Patch out) {
        if (preferred != null && SurfaceContact.measure(level, entity, box, preferred, gap, out) > 1.0E-4) {
            return preferred;
        }
        class_2350 best = null;
        double bestArea = 1.0E-4;
        Patch scratch = new Patch();
        for (class_2350 normal : SEARCH_ORDER) {
            double area;
            if (normal == preferred || !((area = SurfaceContact.measure(level, entity, box, normal, gap, scratch)) > bestArea * 1.001)) continue;
            best = normal;
            bestArea = area;
            SurfaceContact.copy(scratch, out);
        }
        return best;
    }

    public static double floorWithin(class_1941 level, @Nullable class_1297 entity, class_238 box, double reach) {
        double depth;
        class_238 top;
        double rise = reach;
        if (!level.method_8587(entity, box.method_989(0.0, rise, 0.0).method_1011(1.0E-7))) {
            rise = 0.0;
            if (!level.method_8587(entity, box.method_1011(1.0E-7))) {
                return Double.NaN;
            }
        }
        if (level.method_8587(entity, (top = box.method_989(0.0, rise, 0.0)).method_989(0.0, -(depth = rise + reach), 0.0).method_1011(1.0E-7))) {
            return Double.NaN;
        }
        double low = 0.0;
        double high = 1.0;
        for (int i = 0; i < 12; ++i) {
            double mid = (low + high) * 0.5;
            if (level.method_8587(entity, top.method_989(0.0, -depth * mid, 0.0).method_1011(1.0E-7))) {
                low = mid;
                continue;
            }
            high = mid;
        }
        return top.field_1322 - depth * low;
    }

    private static void copy(Patch from, Patch to) {
        to.area = from.area;
        to.x = from.x;
        to.y = from.y;
        to.z = from.z;
        to.plane = from.plane;
    }

    private static class_2350.class_2351 next(class_2350.class_2351 axis) {
        return switch (axis) {
            default -> throw new MatchException(null, null);
            case class_2350.class_2351.field_11048 -> class_2350.class_2351.field_11052;
            case class_2350.class_2351.field_11052 -> class_2350.class_2351.field_11051;
            case class_2350.class_2351.field_11051 -> class_2350.class_2351.field_11048;
        };
    }

    private static double clamp(double value, double low, double high) {
        return value < low ? low : Math.min(value, high);
    }

    private static double get(double[] point, class_2350.class_2351 axis) {
        return point[axis.ordinal()];
    }

    private static void set(double[] point, class_2350.class_2351 axis, double value) {
        point[axis.ordinal()] = value;
    }

    static double min(class_238 box, class_2350.class_2351 axis) {
        return switch (axis) {
            default -> throw new MatchException(null, null);
            case class_2350.class_2351.field_11048 -> box.field_1323;
            case class_2350.class_2351.field_11052 -> box.field_1322;
            case class_2350.class_2351.field_11051 -> box.field_1321;
        };
    }

    static double max(class_238 box, class_2350.class_2351 axis) {
        return switch (axis) {
            default -> throw new MatchException(null, null);
            case class_2350.class_2351.field_11048 -> box.field_1320;
            case class_2350.class_2351.field_11052 -> box.field_1325;
            case class_2350.class_2351.field_11051 -> box.field_1324;
        };
    }

    private static class_238 withAxis(class_238 box, class_2350.class_2351 axis, double low, double high) {
        return switch (axis) {
            default -> throw new MatchException(null, null);
            case class_2350.class_2351.field_11048 -> new class_238(low, box.field_1322, box.field_1321, high, box.field_1325, box.field_1324);
            case class_2350.class_2351.field_11052 -> new class_238(box.field_1323, low, box.field_1321, box.field_1320, high, box.field_1324);
            case class_2350.class_2351.field_11051 -> new class_238(box.field_1323, box.field_1322, low, box.field_1320, box.field_1325, high);
        };
    }

    public static final class Patch {
        public double area;
        public double x;
        public double y;
        public double z;
        public double plane;
    }
}

