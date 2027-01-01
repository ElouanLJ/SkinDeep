/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1297
 *  net.minecraft.class_1657
 *  net.minecraft.class_1922
 *  net.minecraft.class_1937
 *  net.minecraft.class_2248
 *  net.minecraft.class_2338
 *  net.minecraft.class_2350
 *  net.minecraft.class_2350$class_2351
 *  net.minecraft.class_238
 *  net.minecraft.class_239$class_240
 *  net.minecraft.class_243
 *  net.minecraft.class_265
 *  net.minecraft.class_3222
 *  net.minecraft.class_3532
 *  net.minecraft.class_3959
 *  net.minecraft.class_3959$class_242
 *  net.minecraft.class_3959$class_3960
 *  net.minecraft.class_3965
 *  net.minecraft.class_4050
 *  org.jetbrains.annotations.Nullable
 */
package fr.skindeep.power;

import fr.skindeep.network.Passage;
import fr.skindeep.network.Transfer;
import fr.skindeep.power.Hitbox;
import fr.skindeep.power.SwarmTransfer;
import net.minecraft.class_1297;
import net.minecraft.class_1657;
import net.minecraft.class_1922;
import net.minecraft.class_1937;
import net.minecraft.class_2248;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_238;
import net.minecraft.class_239;
import net.minecraft.class_243;
import net.minecraft.class_265;
import net.minecraft.class_3222;
import net.minecraft.class_3532;
import net.minecraft.class_3959;
import net.minecraft.class_3965;
import net.minecraft.class_4050;
import org.jetbrains.annotations.Nullable;

public final class SwarmSqueeze {
    private static final double MAX_THICKNESS = 0.5;
    public static final double SIDE_REACH = 0.45;
    private static final double MAX_DROP = 3.0;
    private static final double MAX_RISE = 1.0;
    private static final double CLEARANCE = 0.03;
    public static final double PIXEL = 0.0625;

    private SwarmSqueeze() {
    }

    @Nullable
    public static Squeeze find(class_1657 player, class_2350 dir) {
        Passage through;
        if (dir.method_10166() == class_2350.class_2351.field_11052) {
            return null;
        }
        class_1937 level = player.method_73183();
        class_238 box = player.method_5829();
        class_2350.class_2351 axis = dir.method_10166();
        class_2350.class_2351 sideAxis = axis == class_2350.class_2351.field_11048 ? class_2350.class_2351.field_11051 : class_2350.class_2351.field_11048;
        int sign = dir.method_10171().method_10181();
        double lead = sign > 0 ? SwarmSqueeze.max(box, axis) : SwarmSqueeze.min(box, axis);
        int layer = class_3532.method_15357((double)(lead + (double)sign * 0.001));
        double start = lead - (double)sign * 0.02;
        double end = (double)(sign > 0 ? layer + 1 : layer) - (double)sign * 1.0E-4;
        double sideCenter = (SwarmSqueeze.min(box, sideAxis) + SwarmSqueeze.max(box, sideAxis)) * 0.5;
        double feetY = box.field_1322;
        double centerY = feetY + box.method_17940() * 0.5;
        double bestGap = Double.MAX_VALUE;
        double bestThin = Double.MAX_VALUE;
        Passage gap = null;
        Passage thin = null;
        for (double side = SwarmSqueeze.gridStart(SwarmSqueeze.min(box, sideAxis) - 0.45); side < SwarmSqueeze.max(box, sideAxis) + 0.45; side += 0.0625) {
            for (double y = SwarmSqueeze.gridStart(feetY); y < box.field_1325; y += 0.0625) {
                double score;
                class_2338 cell = SwarmSqueeze.cell(axis, layer, side, y);
                double[] extent = SwarmSqueeze.obstacleExtent(level, cell, axis);
                if (extent == null) continue;
                class_243 from = SwarmSqueeze.point(axis, start, side, y);
                class_243 to = SwarmSqueeze.point(axis, end, side, y);
                class_3965 hit = level.method_17742(new class_3959(from, to, class_3959.class_3960.field_17558, class_3959.class_242.field_1348, (class_1297)player));
                double off = (side - sideCenter) * (side - sideCenter) + (y - centerY) * (y - centerY);
                if (hit.method_17783() == class_239.class_240.field_1333) {
                    if (!(off < bestGap)) continue;
                    bestGap = off;
                    double lo = (double)layer + extent[0];
                    double hi = (double)layer + extent[1];
                    gap = SwarmSqueeze.passage(axis, (lo + hi) * 0.5, side, y, dir, (float)((hi - lo) * 0.5));
                    continue;
                }
                class_3965 back = level.method_17742(new class_3959(to, from, class_3959.class_3960.field_17558, class_3959.class_242.field_1348, (class_1297)player));
                if (back.method_17783() == class_239.class_240.field_1333) continue;
                double in = axis.method_10172(hit.method_17784().field_1352, hit.method_17784().field_1351, hit.method_17784().field_1350);
                double out = axis.method_10172(back.method_17784().field_1352, back.method_17784().field_1351, back.method_17784().field_1350);
                double thickness = Math.abs(out - in);
                if (thickness > 0.5 || !((score = thickness * 4.0 + off) < bestThin)) continue;
                bestThin = score;
                thin = SwarmSqueeze.passage(axis, (in + out) * 0.5, side, y, dir, (float)(thickness * 0.5));
            }
        }
        Passage passage = through = gap != null ? gap : thin;
        if (through == null) {
            return null;
        }
        class_243 feet = SwarmSqueeze.landing(player, through, sideAxis, sideCenter, feetY);
        return feet != null ? new Squeeze(feet, through) : null;
    }

    @Nullable
    private static class_243 landing(class_1657 player, Passage through, class_2350.class_2351 sideAxis, double sideCenter, double feetY) {
        class_2350 dir = through.dir();
        class_2350.class_2351 axis = dir.method_10166();
        int sign = dir.method_10171().method_10181();
        double half = (double)Hitbox.width(player.method_18377(class_4050.field_18076)) * 0.5;
        double exit = axis.method_10172(through.x(), through.y(), through.z()) + (double)((float)sign * through.depth());
        double gapSide = sideAxis.method_10172(through.x(), through.y(), through.z());
        double[] sides = new double[]{sideCenter, gapSide, Math.floor(gapSide) + 0.5};
        for (double past = 0.0; past <= 0.75; past += 0.25) {
            double along = exit + (double)sign * (half + 0.03 + past);
            for (double side : sides) {
                class_243 feet;
                class_243 top = SwarmSqueeze.point(axis, along, side, feetY + 1.0);
                class_3965 floor = player.method_73183().method_17742(new class_3959(top, top.method_1023(0.0, 4.0, 0.0), class_3959.class_3960.field_17558, class_3959.class_242.field_1348, (class_1297)player));
                if (floor.method_17783() != class_239.class_240.field_1333 && SwarmTransfer.isValid(player, feet = SwarmSqueeze.point(axis, along, side, floor.method_17784().field_1351))) {
                    return feet;
                }
                class_243 sameHeight = SwarmSqueeze.point(axis, along, side, feetY);
                if (!SwarmTransfer.isValid(player, sameHeight)) continue;
                return sameHeight;
            }
        }
        return null;
    }

    public static boolean isValid(class_3222 player, Transfer transfer) {
        Passage through = transfer.passage();
        if (through == null) {
            return false;
        }
        class_243 feet = transfer.pos();
        class_243 at = player.method_73189();
        double dx = feet.field_1352 - at.field_1352;
        double dz = feet.field_1350 - at.field_1350;
        if (dx * dx + dz * dz > 6.25 || Math.abs(feet.field_1351 - at.field_1351) > 3.5) {
            return false;
        }
        if (!player.method_5829().method_1014(1.5).method_1006(through.pos())) {
            return false;
        }
        class_2338 cell = class_2338.method_49637((double)through.x(), (double)through.y(), (double)through.z());
        if (SwarmSqueeze.obstacleExtent((class_1937)player.method_51469(), cell, through.dir().method_10166()) == null) {
            return false;
        }
        return SwarmTransfer.isValid((class_1657)player, feet);
    }

    @Nullable
    private static double[] obstacleExtent(class_1937 level, class_2338 cell, class_2350.class_2351 axis) {
        class_2338 below;
        class_265 shape = level.method_8320(cell).method_26220((class_1922)level, cell);
        if (shape.method_1110() && ((shape = level.method_8320(below = cell.method_10074()).method_26220((class_1922)level, below)).method_1110() || shape.method_1105(class_2350.class_2351.field_11052) <= 1.0)) {
            return null;
        }
        if (class_2248.method_9614((class_265)shape)) {
            return null;
        }
        return new double[]{shape.method_1091(axis), shape.method_1105(axis)};
    }

    private static Passage passage(class_2350.class_2351 axis, double along, double side, double y, class_2350 dir, float depth) {
        class_243 p = SwarmSqueeze.point(axis, along, side, y);
        return new Passage(p.field_1352, p.field_1351, p.field_1350, dir, Math.max(depth, 0.02f));
    }

    public static double gridStart(double from) {
        return (Math.ceil(from / 0.0625 - 0.5) + 0.5) * 0.0625;
    }

    private static class_243 point(class_2350.class_2351 axis, double along, double side, double y) {
        return axis == class_2350.class_2351.field_11048 ? new class_243(along, y, side) : new class_243(side, y, along);
    }

    private static class_2338 cell(class_2350.class_2351 axis, int layer, double side, double y) {
        int s = class_3532.method_15357((double)side);
        int h = class_3532.method_15357((double)y);
        return axis == class_2350.class_2351.field_11048 ? new class_2338(layer, h, s) : new class_2338(s, h, layer);
    }

    private static double min(class_238 box, class_2350.class_2351 axis) {
        return axis.method_10172(box.field_1323, box.field_1322, box.field_1321);
    }

    private static double max(class_238 box, class_2350.class_2351 axis) {
        return axis.method_10172(box.field_1320, box.field_1325, box.field_1324);
    }

    public record Squeeze(class_243 feet, Passage passage) {
    }
}

