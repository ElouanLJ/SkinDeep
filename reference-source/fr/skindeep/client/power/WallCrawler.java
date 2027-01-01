/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1297
 *  net.minecraft.class_1937
 *  net.minecraft.class_1941
 *  net.minecraft.class_2350
 *  net.minecraft.class_238
 *  net.minecraft.class_243
 *  net.minecraft.class_315
 *  net.minecraft.class_3532
 *  net.minecraft.class_746
 *  org.jetbrains.annotations.Nullable
 */
package fr.skindeep.client.power;

import fr.skindeep.power.SurfaceContact;
import net.minecraft.class_1297;
import net.minecraft.class_1937;
import net.minecraft.class_1941;
import net.minecraft.class_2350;
import net.minecraft.class_238;
import net.minecraft.class_243;
import net.minecraft.class_315;
import net.minecraft.class_3532;
import net.minecraft.class_746;
import org.jetbrains.annotations.Nullable;

final class WallCrawler {
    private static final double SUBSTEP = 0.1;
    private static final int MAX_SUBSTEPS = 24;
    private static final double HOLD_GAP = 0.04;
    private static final double GRAB_GAP = 0.12;
    private static final double EDGE_PROBE = 0.12000000000000001;
    private static final double GLIDE_HEIGHT = 1.05;
    private static final double GLIDE_LOOK = 1.0;
    private static final double REGRIP_GAP = 0.3;
    private static final double BACK_ONTO = 0.3;
    private static final float LOOK_UP = 10.0f;
    private static final double EPSILON = 1.0E-7;
    private boolean active;
    @Nullable
    private class_2350 normal;
    private double edgeGrace;
    private boolean gliding;
    private final SurfaceContact.Patch patch = new SurfaceContact.Patch();

    WallCrawler() {
    }

    boolean active() {
        return this.active;
    }

    @Nullable
    class_2350 normal() {
        return this.normal;
    }

    void start(class_746 player) {
        this.active = true;
        this.normal = null;
        this.gliding = false;
        this.edgeGrace = 0.0;
        player.method_31549().field_7479 = false;
    }

    void stop(class_746 player) {
        if (!this.active) {
            return;
        }
        this.active = false;
        this.normal = null;
        player.method_5875(false);
    }

    void forget() {
        this.active = false;
        this.normal = null;
    }

    void tick(class_746 player, class_315 options) {
        double floor;
        if (!this.active) {
            return;
        }
        class_1937 level = player.method_73183();
        class_238 box = player.method_5829();
        if (Math.abs(box.field_1325 - box.field_1322 - (double)0.6f) > 0.001) {
            return;
        }
        if (this.normal == null && !this.grab(player, level, box)) {
            player.method_5875(false);
            return;
        }
        player.method_5875(true);
        player.method_38785();
        class_243 n = WallCrawler.unit(this.normal);
        float forward = (options.field_1894.method_1434() ? 1.0f : 0.0f) - (options.field_1881.method_1434() ? 1.0f : 0.0f);
        float strafe = (options.field_1849.method_1434() ? 1.0f : 0.0f) - (options.field_1913.method_1434() ? 1.0f : 0.0f);
        class_243 wish = WallCrawler.wish(player, n, forward, strafe);
        double budget = wish.method_1027() > 1.0E-6 ? 0.4199999809265137 : 0.0;
        class_238 b = box;
        for (int i = 0; i < 24 && budget > 1.0E-5 && this.normal != null; ++i) {
            class_243 turned;
            n = WallCrawler.unit(this.normal);
            class_238 start = b;
            double step = Math.min(budget, 0.1);
            double glide = this.normal == class_2350.field_11036 ? WallCrawler.glideFloor(level, (class_1297)player, b, wish, this.gliding) : Double.NaN;
            double ahead = step;
            if (!Double.isNaN(glide)) {
                double slope = class_3532.method_15350((double)((glide - b.field_1322) / step), (double)-1.0, (double)1.0);
                ahead = step / Math.sqrt(1.0 + slope * slope);
                class_243 rise = new class_243(0.0, slope * ahead, 0.0);
                b = b.method_997(rise.method_1021(WallCrawler.sweep(level, (class_1297)player, b, rise)));
                this.gliding = glide < b.field_1322 - 0.001;
            } else {
                this.gliding = false;
            }
            class_243 move = wish.method_1021(ahead);
            double done = WallCrawler.sweep(level, (class_1297)player, b, move);
            b = b.method_997(move.method_1021(done));
            budget -= step * done;
            this.edgeGrace -= ahead * done;
            if (done < 1.0) {
                double lift;
                class_243 up = n.method_1021((double)0.2f);
                if (WallCrawler.free(level, (class_1297)player, b.method_997(up)) && WallCrawler.free(level, (class_1297)player, b.method_997(up).method_997(wish.method_1021(Math.min(budget, 0.05) + 0.01)))) {
                    b = b.method_997(up);
                    continue;
                }
                double d = lift = Double.isNaN(glide) ? Double.NaN : WallCrawler.liftOver(level, (class_1297)player, b, wish);
                if (!Double.isNaN(lift)) {
                    double rise = Math.min(lift, Math.max(step, 0.02));
                    b = b.method_989(0.0, rise, 0.0);
                    budget -= rise;
                    continue;
                }
                class_2350 obstacle = WallCrawler.blocking(level, (class_1297)player, b, wish, n);
                if (obstacle == null) {
                    wish = WallCrawler.dominantOnly(wish);
                    continue;
                }
                turned = WallCrawler.wish(player, WallCrawler.unit(obstacle.method_10153()), forward, strafe);
                if (turned.method_1026(n) < -0.3) {
                    budget = 0.0;
                    break;
                }
                wish = turned;
                this.normal = obstacle.method_10153();
                this.edgeGrace = 0.0;
                continue;
            }
            if (!Double.isNaN(glide)) continue;
            if (this.edgeGrace > 0.0) {
                if (!this.holds(level, player, b, this.normal)) continue;
                this.edgeGrace = 0.0;
                continue;
            }
            if (this.holds(level, player, b, this.normal)) continue;
            class_243 down = n.method_1021((double)-0.2f);
            double drop = WallCrawler.sweep(level, (class_1297)player, b, down);
            if (drop < 1.0) {
                b = b.method_997(down.method_1021(drop));
                continue;
            }
            class_2350 face = WallCrawler.edgeFace(level, (class_1297)player, b, wish, n);
            if (face == null) {
                this.normal = null;
                break;
            }
            turned = WallCrawler.wish(player, WallCrawler.unit(face), forward, strafe);
            if (turned.method_1026(n) > 0.3) {
                b = start;
                budget = 0.0;
                break;
            }
            wish = turned;
            this.normal = face;
            this.edgeGrace = 0.6f;
        }
        double d = this.normal == class_2350.field_11036 ? SurfaceContact.floorWithin((class_1941)level, (class_1297)player, b, this.gliding ? 2.1 : 1.05) : (floor = Double.NaN);
        if (!Double.isNaN(floor) && b.field_1322 - floor > 1.0E-4 && wish.method_1027() < 1.0E-6) {
            class_243 down = new class_243(0.0, Math.max(floor - b.field_1322, -0.15000000000000002), 0.0);
            b = b.method_997(down.method_1021(WallCrawler.sweep(level, (class_1297)player, b, down)));
        }
        if (this.normal != null && this.edgeGrace <= 0.0) {
            if (this.holds(level, player, b, this.normal)) {
                class_243 toward = WallCrawler.unit(this.normal).method_1021(-0.04);
                b = b.method_997(toward.method_1021(WallCrawler.sweep(level, (class_1297)player, b, toward)));
            } else if (Double.isNaN(floor)) {
                this.normal = SurfaceContact.find((class_1941)level, (class_1297)player, b, this.normal, 0.3, this.patch);
                if (this.normal != null) {
                    class_243 toward = WallCrawler.unit(this.normal).method_1021(-0.3);
                    b = b.method_997(toward.method_1021(WallCrawler.sweep(level, (class_1297)player, b, toward)));
                }
            }
        }
        player.method_18800(b.field_1323 - box.field_1323, b.field_1322 - box.field_1322, b.field_1321 - box.field_1321);
        if (this.normal == null) {
            player.method_5875(false);
        }
    }

    private static class_243 wish(class_746 player, class_243 n, float forward, float strafe) {
        class_243 heading = WallCrawler.straightOn(player, n);
        class_243 wish = heading.method_1021((double)forward).method_1019(heading.method_1036(n).method_1021((double)strafe));
        return wish.method_1027() > 1.0E-6 ? wish.method_1029() : class_243.field_1353;
    }

    static class_243 straightOn(class_746 player, class_243 n) {
        class_243 look = WallCrawler.lookHeading(player);
        if (Math.abs(n.field_1351) > 0.5) {
            return look;
        }
        double toward = look.method_1026(n);
        double vertical = toward < 0.0 || player.method_36455() < -10.0f ? 1.0 : -1.0;
        class_243 along = look.method_1020(n.method_1021(toward)).method_1031(0.0, vertical * Math.abs(toward), 0.0);
        return along.method_1027() > 1.0E-6 ? along.method_1029() : new class_243(0.0, vertical, 0.0);
    }

    private boolean grab(class_746 player, class_1937 level, class_238 box) {
        this.normal = SurfaceContact.find((class_1941)level, (class_1297)player, box, class_2350.field_11036, 0.12, this.patch);
        if (this.normal == null) {
            return false;
        }
        this.edgeGrace = 0.0;
        return true;
    }

    private static double glideFloor(class_1937 level, class_1297 entity, class_238 box, class_243 wish, boolean gliding) {
        double reach = gliding ? 2.1 : 1.05;
        double ahead = SurfaceContact.floorWithin((class_1941)level, entity, box.method_997(wish.method_1021(1.0)), reach);
        return Double.isNaN(ahead) ? SurfaceContact.floorWithin((class_1941)level, entity, box, reach) : ahead;
    }

    private static double liftOver(class_1937 level, class_1297 entity, class_238 box, class_243 wish) {
        for (double h = 0.05; h <= 1.050001; h += 0.05) {
            class_238 raised = box.method_989(0.0, h, 0.0);
            if (!WallCrawler.free(level, entity, raised)) {
                return Double.NaN;
            }
            if (!WallCrawler.free(level, entity, raised.method_997(wish.method_1021(0.02)))) continue;
            return h;
        }
        return Double.NaN;
    }

    private boolean holds(class_1937 level, class_746 player, class_238 box, class_2350 face) {
        return SurfaceContact.measure((class_1941)level, (class_1297)player, box, face, 0.04, this.patch) > 1.0E-4;
    }

    @Nullable
    private static class_2350 blocking(class_1937 level, class_1297 entity, class_238 box, class_243 wish, class_243 n) {
        class_2350 best = null;
        double bestShare = 0.001;
        for (class_2350 direction : class_2350.values()) {
            class_243 d = WallCrawler.unit(direction);
            double share = d.method_1026(wish);
            if (share <= bestShare || Math.abs(d.method_1026(n)) > 0.5 || WallCrawler.free(level, entity, box.method_997(d.method_1021(0.01)))) continue;
            best = direction;
            bestShare = share;
        }
        return best;
    }

    @Nullable
    private static class_2350 edgeFace(class_1937 level, class_1297 entity, class_238 box, class_243 wish, class_243 n) {
        class_2350 best = null;
        double bestShare = 0.001;
        for (class_2350 direction : class_2350.values()) {
            class_238 behindBelow;
            class_243 d = WallCrawler.unit(direction);
            double share = d.method_1026(wish);
            if (share <= bestShare || Math.abs(d.method_1026(n)) > 0.5 || WallCrawler.free(level, entity, behindBelow = box.method_997(d.method_1021(-0.12000000000000001)).method_997(n.method_1021(-0.02)))) continue;
            best = direction;
            bestShare = share;
        }
        return best;
    }

    private static double sweep(class_1937 level, class_1297 entity, class_238 box, class_243 move) {
        if (WallCrawler.free(level, entity, box.method_997(move))) {
            return 1.0;
        }
        double low = 0.0;
        double high = 1.0;
        for (int i = 0; i < 10; ++i) {
            double mid = (low + high) * 0.5;
            if (WallCrawler.free(level, entity, box.method_997(move.method_1021(mid)))) {
                low = mid;
                continue;
            }
            high = mid;
        }
        return low;
    }

    private static boolean free(class_1937 level, class_1297 entity, class_238 box) {
        return level.method_8587(entity, box.method_1011(1.0E-7));
    }

    private static class_243 dominantOnly(class_243 v) {
        double ax = Math.abs(v.field_1352);
        double ay = Math.abs(v.field_1351);
        double az = Math.abs(v.field_1350);
        if (ax >= ay && ax >= az) {
            return new class_243(Math.signum(v.field_1352), 0.0, 0.0);
        }
        if (ay >= az) {
            return new class_243(0.0, Math.signum(v.field_1351), 0.0);
        }
        return new class_243(0.0, 0.0, Math.signum(v.field_1350));
    }

    private static class_243 lookHeading(class_746 player) {
        float yaw = player.method_36454() * ((float)Math.PI / 180);
        return new class_243((double)(-class_3532.method_15374((double)yaw)), 0.0, (double)class_3532.method_15362((double)yaw));
    }

    static class_243 unit(class_2350 direction) {
        return new class_243((double)direction.method_10148(), (double)direction.method_10164(), (double)direction.method_10165());
    }
}

