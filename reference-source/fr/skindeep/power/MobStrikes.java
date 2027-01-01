/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1293
 *  net.minecraft.class_1294
 *  net.minecraft.class_1297
 *  net.minecraft.class_1309
 *  net.minecraft.class_1548
 *  net.minecraft.class_1657
 *  net.minecraft.class_1669
 *  net.minecraft.class_1922
 *  net.minecraft.class_1937
 *  net.minecraft.class_1937$class_7867
 *  net.minecraft.class_2338
 *  net.minecraft.class_2350
 *  net.minecraft.class_2350$class_2351
 *  net.minecraft.class_238
 *  net.minecraft.class_2394
 *  net.minecraft.class_2398
 *  net.minecraft.class_243
 *  net.minecraft.class_265
 *  net.minecraft.class_2680
 *  net.minecraft.class_3218
 *  net.minecraft.class_3222
 *  net.minecraft.class_3417
 *  net.minecraft.class_3419
 *  net.minecraft.class_3532
 *  net.minecraft.class_5134
 *  org.jetbrains.annotations.Nullable
 */
package fr.skindeep.power;

import fr.skindeep.network.MobForm;
import fr.skindeep.power.MobAction;
import fr.skindeep.power.MobActions;
import fr.skindeep.power.MobTraits;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import net.minecraft.class_1293;
import net.minecraft.class_1294;
import net.minecraft.class_1297;
import net.minecraft.class_1309;
import net.minecraft.class_1548;
import net.minecraft.class_1657;
import net.minecraft.class_1669;
import net.minecraft.class_1922;
import net.minecraft.class_1937;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_238;
import net.minecraft.class_2394;
import net.minecraft.class_2398;
import net.minecraft.class_243;
import net.minecraft.class_265;
import net.minecraft.class_2680;
import net.minecraft.class_3218;
import net.minecraft.class_3222;
import net.minecraft.class_3417;
import net.minecraft.class_3419;
import net.minecraft.class_3532;
import net.minecraft.class_5134;
import org.jetbrains.annotations.Nullable;

final class MobStrikes {
    static final int CREEPER_FUSE = 30;
    static final int SONIC_CHARGE = 34;
    private static final double SONIC_RANGE = 20.0;
    private static final double SONIC_WIDTH = 1.0;
    private static final int FANGS = 16;
    static final int BEAM_CHARGE = 40;
    private static final double ROAR_RADIUS = 4.0;
    static final int RAM_TICKS = 14;

    private MobStrikes() {
    }

    static boolean strike(MobAction action, class_3222 player, class_3218 level, MobForm form, @Nullable class_1297 target) {
        switch (action) {
            case EXPLODE: {
                MobActions.sound(level, player.method_73189(), class_3417.field_15057, 1.0f, 0.5f);
                float power = MobStrikes.charged(form, level) ? 6.0f : 3.0f;
                MobActions.start(player, form, (p, l, age) -> {
                    if (age < 29) {
                        return false;
                    }
                    l.method_8437((class_1297)p, p.method_23317(), p.method_23318(), p.method_23321(), power, class_1937.class_7867.field_40890);
                    return true;
                });
                return true;
            }
            case SONIC_BOOM: {
                MobActions.sound(level, player.method_73189(), class_3417.field_38831, 3.0f, 1.0f);
                MobActions.start(player, form, (p, l, age) -> {
                    if (age < 33) {
                        return false;
                    }
                    MobStrikes.sonicBoom(p, l);
                    return true;
                });
                return true;
            }
            case FANGS: {
                MobStrikes.fangs(player, level);
                MobActions.sound(level, (class_1657)player, class_3417.field_14858);
                return true;
            }
            case BEAM: {
                if (!(target instanceof class_1309)) {
                    return false;
                }
                class_1309 victim = (class_1309)target;
                boolean elder = MobAction.mobId(form).equals("elder_guardian");
                MobActions.sound(level, (class_1657)player, class_3417.field_14880);
                MobActions.start(player, form, (p, l, age) -> MobStrikes.beam(p, l, victim, elder, age));
                return true;
            }
            case ROAR: {
                MobStrikes.roar(player, level);
                return true;
            }
            case RAM: {
                MobActions.sound(level, (class_1657)player, class_3417.field_29813);
                HashSet hit = new HashSet();
                MobActions.start(player, form, (p, l, age) -> MobStrikes.ram(p, l, hit) || age >= 14);
                return true;
            }
        }
        return false;
    }

    private static boolean charged(MobForm form, class_3218 level) {
        class_1297 sample = MobTraits.sample(form.type(), (class_1937)level);
        if (!(sample instanceof class_1548)) {
            return false;
        }
        class_1548 creeper = (class_1548)sample;
        try {
            if (!form.data().isEmpty()) {
                creeper.method_5841().method_12779(form.data());
            }
        }
        catch (RuntimeException e) {
            return false;
        }
        return creeper.method_61492();
    }

    private static void sonicBoom(class_3222 player, class_3218 level) {
        class_243 from = player.method_33571();
        class_243 dir = player.method_5720();
        class_243 to = from.method_1019(dir.method_1021(20.0));
        int i = 1;
        while ((double)i <= 20.0) {
            class_243 at = from.method_1019(dir.method_1021((double)i));
            level.method_65096((class_2394)class_2398.field_38908, at.field_1352, at.field_1351, at.field_1350, 1, 0.0, 0.0, 0.0, 0.0);
            ++i;
        }
        List struck = level.method_8390(class_1309.class, new class_238(from, to).method_1014(2.0), e -> e != player && e.method_5805() && e.method_5829().method_1014(1.0).method_992(from, to).isPresent());
        for (class_1309 victim : struck) {
            victim.method_64419(level.method_48963().method_48821((class_1297)player), 10.0f);
            double resist = 1.0 - victim.method_45325(class_5134.field_23718);
            MobActions.shove((class_1297)victim, dir.field_1352 * 2.5 * resist, dir.field_1351 * 0.5 * resist, dir.field_1350 * 2.5 * resist);
        }
        MobActions.sound(level, player.method_73189(), class_3417.field_38830, 3.0f, 1.0f);
    }

    private static void fangs(class_3222 player, class_3218 level) {
        class_243 look = player.method_5720();
        float yaw = (float)class_3532.method_15349((double)look.field_1350, (double)look.field_1352);
        double minY = player.method_23318() - 3.0;
        double maxY = player.method_23318() + 1.0;
        block0: for (int i = 0; i < 16; ++i) {
            double reach = 1.25 * (double)(i + 1);
            double x = player.method_23317() + (double)class_3532.method_15362((double)yaw) * reach;
            double z = player.method_23321() + (double)class_3532.method_15374((double)yaw) * reach;
            class_2338 pos = class_2338.method_49637((double)x, (double)maxY, (double)z);
            do {
                class_2680 state;
                class_265 shape;
                class_2338 below;
                if (!level.method_8320(below = pos.method_10074()).method_26206((class_1922)level, below, class_2350.field_11036)) continue;
                double top = 0.0;
                if (!level.method_22347(pos) && !(shape = (state = level.method_8320(pos)).method_26220((class_1922)level, pos)).method_1110()) {
                    top = shape.method_1105(class_2350.class_2351.field_11052);
                }
                level.method_8649((class_1297)new class_1669((class_1937)level, x, (double)pos.method_10264() + top, z, yaw, i, (class_1309)player));
                continue block0;
            } while ((pos = pos.method_10074()).method_10264() >= class_3532.method_15357((double)minY) - 1);
        }
    }

    private static boolean beam(class_3222 player, class_3218 level, class_1309 target, boolean elder, int age) {
        if (!target.method_5805() || target.method_73183() != level || (double)target.method_5739((class_1297)player) > MobAction.BEAM.range + 4.0 || !player.method_6057((class_1297)target)) {
            return true;
        }
        class_243 from = player.method_33571();
        class_243 to = target.method_5829().method_1005();
        class_243 step = to.method_1020(from);
        int points = Math.max(2, (int)(step.method_1033() * 2.0));
        for (int i = 1; i < points; ++i) {
            class_243 at = from.method_1019(step.method_1021((double)i / (double)points));
            level.method_65096((class_2394)class_2398.field_28479, at.field_1352, at.field_1351, at.field_1350, 1, 0.0, 0.0, 0.0, 0.0);
        }
        if (age < 39) {
            return false;
        }
        target.method_64419(level.method_48963().method_48815((class_1297)player, (class_1297)player), elder ? 8.0f : 6.0f);
        if (elder) {
            for (class_3222 other : level.method_8390(class_3222.class, player.method_5829().method_1014(16.0), p -> p != player)) {
                other.method_6092(new class_1293(class_1294.field_5901, 6000, 2));
                level.method_43128(null, other.method_23317(), other.method_23318(), other.method_23321(), class_3417.field_15203, class_3419.field_15251, 1.0f, 1.0f);
            }
        }
        return true;
    }

    private static void roar(class_3222 player, class_3218 level) {
        MobActions.sound(level, player.method_73189(), class_3417.field_14733, 1.0f, 1.0f);
        for (class_1309 victim : level.method_8390(class_1309.class, player.method_5829().method_1014(4.0), e -> e != player && e.method_5805() && (double)e.method_5739((class_1297)player) <= 4.0)) {
            victim.method_64419(level.method_48963().method_48802((class_1657)player), 6.0f);
            double dx = victim.method_23317() - player.method_23317();
            double dz = victim.method_23321() - player.method_23321();
            double d = Math.max(dx * dx + dz * dz, 0.001);
            MobActions.shove((class_1297)victim, dx / d * 4.0, 0.2, dz / d * 4.0);
        }
        class_243 at = player.method_73189();
        double width = player.method_17681();
        double height = player.method_17682();
        level.method_65096((class_2394)class_2398.field_11203, at.field_1352, at.field_1351 + height / 2.0, at.field_1350, 40, width, height / 2.0, width, 0.1);
    }

    private static boolean ram(class_3222 player, class_3218 level, Set<class_1297> hit) {
        class_243 look = player.method_5720();
        class_243 dir = new class_243(look.field_1352, 0.0, look.field_1350);
        dir = dir.method_1027() > 1.0E-6 ? dir.method_1029() : class_243.field_1353;
        Iterator iterator = level.method_8390(class_1309.class, player.method_5829().method_1014(0.4), e -> e != player && e.method_5805() && !hit.contains(e)).iterator();
        if (iterator.hasNext()) {
            class_1309 victim = (class_1309)iterator.next();
            hit.add((class_1297)victim);
            victim.method_64419(level.method_48963().method_48802((class_1657)player), 2.0f);
            double resist = 1.0 - victim.method_45325(class_5134.field_23718);
            MobActions.shove((class_1297)victim, dir.field_1352 * 1.6 * resist, 0.35 * resist, dir.field_1350 * 1.6 * resist);
            MobActions.sound(level, victim.method_73189(), class_3417.field_33439, 1.0f, 1.0f);
            return true;
        }
        return false;
    }
}

