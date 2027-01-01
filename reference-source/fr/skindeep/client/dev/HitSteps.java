/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1676
 *  net.minecraft.class_2338
 *  net.minecraft.class_243
 *  net.minecraft.class_310
 *  net.minecraft.class_5498
 *  org.jetbrains.annotations.Nullable
 */
package fr.skindeep.client.dev;

import fr.skindeep.client.KeyBindings;
import fr.skindeep.client.dev.DevAutoTest;
import fr.skindeep.client.dev.DevGame;
import fr.skindeep.client.dev.LandingWatch;
import fr.skindeep.client.form.Forms;
import fr.skindeep.client.form.PlayerForm;
import fr.skindeep.client.power.LocalPower;
import fr.skindeep.client.swarm.BodyFrame;
import fr.skindeep.client.swarm.Swarm;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.class_1676;
import net.minecraft.class_2338;
import net.minecraft.class_243;
import net.minecraft.class_310;
import net.minecraft.class_5498;
import org.jetbrains.annotations.Nullable;

final class HitSteps {
    private static class_2338 spot = class_2338.field_10980;
    private static boolean watching;
    private static float widest;
    private static float clearance;
    private static int ticksInReach;
    private static float healthBefore;
    private static float sliceBlocked;
    private static float blowFromX;
    private static float blowFromZ;
    private static float dented;
    private static final float MIN_CLEARANCE = 0.1f;
    private static float lowestHealth;
    @Nullable
    private static class_243 heldAt;
    private static double heldDrift;
    private static final float WEAKENED_HEALTH = 5.0f;
    private static final float MIN_DENTED = 0.01f;
    private static final String TNT_FUSE = "fuse";
    private static final float MAX_IN_SLIT = 0.3f;
    private static final String KNOCKBACK_RESISTANCE = "minecraft:knockback_resistance";

    private HitSteps() {
    }

    static void track(class_310 mc) {
        float blocked;
        float c;
        Swarm swarm;
        if (!watching) {
            return;
        }
        PlayerForm form = Forms.get(mc.field_1724.method_5628());
        Swarm swarm2 = swarm = form != null ? form.swarm() : null;
        if (swarm == null) {
            return;
        }
        widest = Math.max(widest, swarm.partingWidest());
        if (form.projectilesInReach() > 0 || form.strokesInProgress() > 0) {
            ++ticksInReach;
        }
        if ((c = swarm.partingClearance()) < Float.MAX_VALUE) {
            clearance = Math.min(clearance, c);
        }
        if ((blocked = swarm.partingSliceBlocked()) >= 0.0f) {
            sliceBlocked = Math.max(sliceBlocked, blocked);
        }
        dented = Math.max(dented, HitSteps.sideGap(form, swarm));
    }

    static List<DevAutoTest.Step> steps(class_310 mc) {
        ArrayList<DevAutoTest.Step> steps = new ArrayList<DevAutoTest.Step>();
        steps.add(new DevAutoTest.Step("projectiles", 40, () -> {
            DevGame.command(mc, "clear @s");
            mc.field_1690.method_31043(class_5498.field_26665);
            class_2338 at = mc.field_1724.method_24515();
            spot = new class_2338(at.method_10263() + 120, at.method_10264(), at.method_10260());
            DevGame.command(mc, String.format("fill %d %d %d %d %d %d minecraft:air", spot.method_10263() - 8, spot.method_10264(), spot.method_10260() - 8, spot.method_10263() + 8, spot.method_10264() + 8, spot.method_10260() + 8));
            DevGame.command(mc, String.format(Locale.ROOT, "tp @s %.1f %d %.1f 0 15", (double)spot.method_10263() + 0.5, spot.method_10264(), (double)spot.method_10260() + 0.5));
            DevGame.command(mc, "gamemode survival");
            DevGame.command(mc, "effect give @s minecraft:instant_health 1 5");
            PlayerForm form = Forms.get(mc.field_1724.method_5628());
            if (form == null || !form.wanted().swarm()) {
                DevAutoTest.press(KeyBindings.TOGGLE_FORM);
            }
        }));
        HitSteps.arrow(mc, steps, "side", "90", -40.0f, 4.0, 1.2, 0.0, -0.5, 0.0, 0.0, 5, 9);
        HitSteps.arrow(mc, steps, "above", "91", 0.0f, 0.0, 5.0, 0.0, 0.0, -0.5, 0.0, 5, 9);
        HitSteps.arrow(mc, steps, "bow", "92", -40.0f, 4.0, 1.7, -5.0, -1.6, -0.3, 2.0, 1, 3);
        steps.add(new DevAutoTest.Step("melee", 2, () -> {
            DevGame.command(mc, "difficulty easy");
            DevGame.command(mc, "attribute @s minecraft:knockback_resistance base set 1");
        }));
        HitSteps.melee(mc, steps, "sword", "93", "minecraft:iron_sword", 1.3, 0.0, 90.0f, -40.0f);
        HitSteps.melee(mc, steps, "axe", "94", "minecraft:iron_axe", 1.3, 0.0, 90.0f, -40.0f);
        HitSteps.melee(mc, steps, "fist", "95", null, 0.0, -1.3, 0.0f, 120.0f);
        HitSteps.melee(mc, steps, "fist east", "96", null, 1.3, 0.0, 90.0f, -40.0f);
        HitSteps.blast(mc, steps, "near", "97", 1, 1.2, 0.0, true);
        HitSteps.blast(mc, steps, "far", "98", 2, 4.5, 1.5, false);
        HitSteps.blast(mc, steps, "creeper", "99", 3, 1.5, 0.0, false);
        steps.add(new DevAutoTest.Step("projectiles end", 5, () -> {
            DevGame.command(mc, "kill @e[type=minecraft:husk]");
            DevGame.command(mc, "kill @e[type=minecraft:creeper]");
            DevGame.command(mc, "difficulty peaceful");
            DevGame.command(mc, "attribute @s minecraft:knockback_resistance base set 0");
            DevGame.command(mc, "kill @e[type=minecraft:arrow]");
            DevGame.command(mc, "gamemode creative");
        }));
        return steps;
    }

    private static void arrow(class_310 mc, List<DevAutoTest.Step> steps, String name, String shot, float yaw, double ox, double oy, double oz, double mx, double my, double mz, int before, int frames) {
        steps.add(new DevAutoTest.Step("arrow " + name, before, () -> {
            DevGame.command(mc, "kill @e[type=minecraft:arrow]");
            DevGame.command(mc, String.format(Locale.ROOT, "tp @s %.1f %d %.1f %.0f 15", (double)spot.method_10263() + 0.5, spot.method_10264(), (double)spot.method_10260() + 0.5, Float.valueOf(yaw)));
            healthBefore = mc.field_1724.method_6032();
            watching = true;
            widest = 0.0f;
            clearance = Float.MAX_VALUE;
            ticksInReach = 0;
            DevGame.command(mc, String.format(Locale.ROOT, "summon minecraft:arrow %.2f %.2f %.2f {Motion:[%.2fd,%.2fd,%.2fd],NoGravity:1b}", mc.field_1724.method_23317() + ox, mc.field_1724.method_23318() + oy, mc.field_1724.method_23321() + oz, mx, my, mz));
        }));
        for (int i = 0; i < frames; ++i) {
            String frame = shot + (char)(97 + i) + "-arrow-" + name;
            steps.add(new DevAutoTest.Step("arrow " + name + " frame " + i, 1, () -> DevAutoTest.shot(mc, frame)));
        }
        steps.add(new DevAutoTest.Step("arrow " + name + " through", 15, () -> {}));
        steps.add(new DevAutoTest.Step("arrow " + name + " checks", 2, () -> {
            watching = false;
            class_1676 projectile = HitSteps.arrowNear(mc);
            double past = projectile == null ? Double.NaN : projectile.method_73189().method_1020(mc.field_1724.method_73189().method_1031(0.0, 0.9, 0.0)).method_1026(new class_243(mx, my, mz).method_1029());
            DevAutoTest.log(String.format(Locale.ROOT, "arrow %s: voxels parted up to %.3f blocks, clearance around its path %.3f blocks, %d ticks in reach, arrow %.2f blocks past the player, health %.1f -> %.1f, arrows in the body %d", name, Float.valueOf(widest), Float.valueOf(clearance == Float.MAX_VALUE ? -1.0f : clearance), ticksInReach, past, Float.valueOf(healthBefore), Float.valueOf(mc.field_1724.method_6032()), mc.field_1724.method_6022()));
            if (widest < 0.1f) {
                DevAutoTest.fail("the voxels did not part for the arrow " + name);
            }
            if (clearance < 0.1f) {
                DevAutoTest.fail("the hole left no room for the arrow " + name);
            }
            if (mc.field_1724.method_6032() < healthBefore) {
                DevAutoTest.fail("the arrow " + name + " hurt the swarm");
            }
            if (mc.field_1724.method_6022() > 0) {
                DevAutoTest.fail("the arrow " + name + " stuck in the swarm");
            }
            if (!(past > 0.6)) {
                DevAutoTest.fail("the arrow " + name + " did not fly on through the body");
            }
        }));
    }

    private static void melee(class_310 mc, List<DevAutoTest.Step> steps, String name, String shot, @Nullable String weapon, double ox, double oz, float huskYaw, float yaw) {
        steps.add(new DevAutoTest.Step("melee " + name, 15, () -> {
            DevGame.command(mc, "kill @e[type=minecraft:husk]");
            DevGame.command(mc, String.format(Locale.ROOT, "tp @s %.1f %d %.1f %.0f 15", (double)spot.method_10263() + 0.5, spot.method_10264(), (double)spot.method_10260() + 0.5, Float.valueOf(yaw)));
            DevGame.command(mc, "effect give @s minecraft:instant_health 1 5");
            DevGame.command(mc, String.format(Locale.ROOT, "summon minecraft:husk %.2f %d %.2f {NoAI:1b,Silent:1b,Rotation:[%.0ff,0f]}", (double)spot.method_10263() + 0.5 + ox, spot.method_10264(), (double)spot.method_10260() + 0.5 + oz, Float.valueOf(huskYaw)));
            if (weapon != null) {
                DevGame.command(mc, "item replace entity @e[type=minecraft:husk,limit=1,sort=nearest] weapon.mainhand with " + weapon);
            }
        }));
        steps.add(new DevAutoTest.Step("melee " + name + " hit", 1, () -> {
            healthBefore = mc.field_1724.method_6032();
            watching = true;
            widest = 0.0f;
            clearance = Float.MAX_VALUE;
            sliceBlocked = -1.0f;
            ticksInReach = 0;
            dented = 0.0f;
            double flat = Math.sqrt(ox * ox + oz * oz);
            blowFromX = (float)(ox / flat);
            blowFromZ = (float)(oz / flat);
            DevGame.command(mc, "damage @s 2 minecraft:mob_attack by @e[type=minecraft:husk,limit=1,sort=nearest]");
        }));
        for (int i = 0; i < 8; ++i) {
            String frame = shot + (char)(97 + i) + "-melee-" + name.replace(' ', '-');
            steps.add(new DevAutoTest.Step("melee " + name + " frame " + i, 1, () -> DevAutoTest.shot(mc, frame)));
        }
        steps.add(new DevAutoTest.Step("melee " + name + " checks", 5, () -> {
            watching = false;
            DevAutoTest.log(String.format(Locale.ROOT, "melee %s: voxels parted up to %.3f blocks, at most %.0f%% of the voxels level with the edge left in its slit, %d ticks with a stroke, the struck side %.3f blocks more off its place than the other, health %.1f -> %.1f", name, Float.valueOf(widest), Float.valueOf(sliceBlocked * 100.0f), ticksInReach, Float.valueOf(dented), Float.valueOf(healthBefore), Float.valueOf(mc.field_1724.method_6032())));
            if (mc.field_1724.method_6032() >= healthBefore) {
                DevAutoTest.fail("the husk's blow did not land (" + name + ")");
            }
            if (weapon != null) {
                if (ticksInReach == 0) {
                    DevAutoTest.fail("no stroke went through the swarm (" + name + ")");
                }
                if (widest < 0.08f) {
                    DevAutoTest.fail("the voxels did not part along the stroke (" + name + ")");
                }
                if (sliceBlocked < 0.0f || sliceBlocked > 0.3f) {
                    DevAutoTest.fail("the stroke left no gap in the swarm (" + name + ")");
                }
            } else {
                if (ticksInReach > 0) {
                    DevAutoTest.fail("a bare-handed blow cut the swarm like a blade (" + name + ")");
                }
                if (dented < 0.01f) {
                    DevAutoTest.fail("the bare-handed blow did not dent the swarm (" + name + ")");
                }
            }
        }));
    }

    private static void blast(class_310 mc, List<DevAutoTest.Step> steps, String name, String shot, int base, double ox, double oz, boolean weakened) {
        steps.add(new DevAutoTest.Step("blast " + name, 20, () -> {
            DevGame.command(mc, "kill @e[type=minecraft:husk]");
            class_2338 at = spot.method_10077(20 * base);
            DevGame.command(mc, String.format("fill %d %d %d %d %d %d minecraft:air", at.method_10263() - 8, at.method_10264(), at.method_10260() - 8, at.method_10263() + 8, at.method_10264() + 8, at.method_10260() + 8));
            DevGame.command(mc, String.format(Locale.ROOT, "tp @s %.1f %d %.1f -40 15", (double)at.method_10263() + 0.5, at.method_10264(), (double)at.method_10260() + 0.5));
            DevGame.command(mc, "effect give @s minecraft:instant_health 1 5");
        }));
        if (weakened) {
            steps.add(new DevAutoTest.Step("blast " + name + " weakened", 25, () -> DevGame.command(mc, String.format(Locale.ROOT, "damage @s %.0f minecraft:generic", Float.valueOf(15.0f)))));
        }
        steps.add(new DevAutoTest.Step("blast " + name + " lit", 2, () -> {
            lowestHealth = healthBefore = mc.field_1724.method_6032();
            heldAt = null;
            heldDrift = 0.0;
            LandingWatch.watchGround();
            String what = name.equals("creeper") ? "minecraft:creeper %.2f %.2f %.2f {ignited:1b,Fuse:1s}" : "minecraft:tnt %.2f %.2f %.2f {fuse:1s}";
            DevGame.command(mc, String.format(Locale.ROOT, "summon " + what, mc.field_1724.method_23317() + ox, mc.field_1724.method_23318(), mc.field_1724.method_23321() + oz));
        }));
        for (int i = 0; i < 18; ++i) {
            String frame = shot + String.format("%02d", i) + "-blast-" + name;
            steps.add(new DevAutoTest.Step("blast " + name + " frame " + i, 4, () -> {
                DevAutoTest.shot(mc, frame);
                lowestHealth = Math.min(lowestHealth, mc.field_1724.method_6032());
                if (LocalPower.blownApart()) {
                    if (heldAt == null) {
                        heldAt = mc.field_1724.method_73189();
                    }
                    double dx = mc.field_1724.method_23317() - HitSteps.heldAt.field_1352;
                    double dz = mc.field_1724.method_23321() - HitSteps.heldAt.field_1350;
                    heldDrift = Math.max(heldDrift, Math.sqrt(dx * dx + dz * dz));
                }
            }));
        }
        steps.add(new DevAutoTest.Step("blast " + name + " rebuilt", 60, () -> {
            PlayerForm form = Forms.get(mc.field_1724.method_5628());
            Swarm swarm = form != null ? form.swarm() : null;
            float torn = swarm != null ? swarm.blastTornShare() : -1.0f;
            DevAutoTest.log(String.format(Locale.ROOT, "blast %s: %.0f%% of the body torn off, health %.1f -> %.1f at the lowest, held in place: %s (moved %.3f blocks across while held), still held: %s", name, Float.valueOf(torn * 100.0f), Float.valueOf(healthBefore), Float.valueOf(lowestHealth), heldAt != null, heldDrift, LocalPower.blownApart()));
            if (torn >= 0.85f && heldAt == null) {
                DevAutoTest.fail("the swarm blown apart by the blast " + name + " was not held in place");
            }
            if (torn < 0.85f && heldAt != null) {
                DevAutoTest.fail("the swarm partly torn by the blast " + name + " was held in place");
            }
            if (heldDrift > 0.05) {
                DevAutoTest.fail("the swarm blown apart by the blast " + name + " moved while held");
            }
            if (LocalPower.blownApart()) {
                DevAutoTest.fail("the swarm is still held after the blast " + name);
            }
            int floating = LandingWatch.floatingVoxels();
            DevAutoTest.log(String.format(Locale.ROOT, "blast %s: at most %d voxels resting on air", name, floating));
            if (floating > 0) {
                DevAutoTest.fail("voxels of the blast " + name + " rested on air");
            }
            if (torn < 0.0f) {
                DevAutoTest.fail("no swarm after the blast " + name);
            } else if (name.equals("near") && torn < 0.9f) {
                DevAutoTest.fail("the TNT right next to the swarm did not blow it all apart");
            } else if (name.equals("far") && (torn <= 0.02f || torn >= 0.9f)) {
                DevAutoTest.fail("the TNT farther off did not tear off only part of the swarm");
            }
            if (lowestHealth < 1.0f || mc.field_1724.method_29504()) {
                DevAutoTest.fail("the blast " + name + " killed the swarm");
            } else if (weakened && lowestHealth > 1.3f) {
                DevAutoTest.fail("the blast " + name + " did not bring the weakened swarm down to half a heart");
            }
        }));
        steps.add(new DevAutoTest.Step("blast " + name + " checks", 2, () -> {
            Swarm swarm;
            DevAutoTest.shot(mc, shot + "z-blast-" + name + "-rebuilt");
            PlayerForm form = Forms.get(mc.field_1724.method_5628());
            Swarm swarm2 = swarm = form != null ? form.swarm() : null;
            if (swarm == null) {
                return;
            }
            float worst = 0.0f;
            for (int k = 0; k < swarm.size; ++k) {
                float dx = swarm.px[k] - swarm.tx[k];
                float dy = swarm.py[k] - swarm.ty[k];
                float dz = swarm.pz[k] - swarm.tz[k];
                worst = Math.max(worst, (float)Math.sqrt(dx * dx + dy * dy + dz * dz));
            }
            DevAutoTest.log(String.format(Locale.ROOT, "blast %s: the body is back, farthest voxel %.3f blocks from its place, still in progress: %s", name, Float.valueOf(worst), swarm.blastActive()));
            if (swarm.blastActive() || worst > 0.3f) {
                DevAutoTest.fail("the swarm did not build itself up again after the blast " + name);
            }
        }));
    }

    private static float sideGap(PlayerForm form, Swarm swarm) {
        BodyFrame body = form.body();
        int n = Math.min(swarm.size, body.count);
        int near = 0;
        int far = 0;
        float nearSum = 0.0f;
        float farSum = 0.0f;
        for (int k = 0; k < n; ++k) {
            float dx = swarm.px[k] - swarm.tx[k];
            float dy = swarm.py[k] - swarm.ty[k];
            float dz = swarm.pz[k] - swarm.tz[k];
            float off = (float)Math.sqrt(dx * dx + dy * dy + dz * dz);
            float side = body.cx[k] * blowFromX + body.cz[k] * blowFromZ;
            if (side > 0.08f) {
                nearSum += off;
                ++near;
                continue;
            }
            if (!(side < -0.08f)) continue;
            farSum += off;
            ++far;
        }
        return near == 0 || far == 0 ? 0.0f : nearSum / (float)near - farSum / (float)far;
    }

    @Nullable
    private static class_1676 arrowNear(class_310 mc) {
        List found = mc.field_1687.method_18467(class_1676.class, mc.field_1724.method_5829().method_1014(40.0));
        return found.isEmpty() ? null : (class_1676)found.get(0);
    }
}

