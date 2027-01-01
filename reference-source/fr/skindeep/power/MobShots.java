/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_10691
 *  net.minecraft.class_1293
 *  net.minecraft.class_1294
 *  net.minecraft.class_1297
 *  net.minecraft.class_1299
 *  net.minecraft.class_1309
 *  net.minecraft.class_1657
 *  net.minecraft.class_1665
 *  net.minecraft.class_1665$class_1666
 *  net.minecraft.class_1667
 *  net.minecraft.class_1673
 *  net.minecraft.class_1674
 *  net.minecraft.class_1676
 *  net.minecraft.class_1677
 *  net.minecraft.class_1678
 *  net.minecraft.class_1680
 *  net.minecraft.class_1685
 *  net.minecraft.class_1687
 *  net.minecraft.class_1792
 *  net.minecraft.class_1799
 *  net.minecraft.class_1802
 *  net.minecraft.class_1844
 *  net.minecraft.class_1847
 *  net.minecraft.class_1935
 *  net.minecraft.class_1937
 *  net.minecraft.class_2350$class_2351
 *  net.minecraft.class_243
 *  net.minecraft.class_3218
 *  net.minecraft.class_3222
 *  net.minecraft.class_3417
 *  net.minecraft.class_5819
 *  net.minecraft.class_6880
 *  net.minecraft.class_8956
 *  org.jetbrains.annotations.Nullable
 */
package fr.skindeep.power;

import fr.skindeep.network.MobForm;
import fr.skindeep.power.MobAction;
import fr.skindeep.power.MobActions;
import net.minecraft.class_10691;
import net.minecraft.class_1293;
import net.minecraft.class_1294;
import net.minecraft.class_1297;
import net.minecraft.class_1299;
import net.minecraft.class_1309;
import net.minecraft.class_1657;
import net.minecraft.class_1665;
import net.minecraft.class_1667;
import net.minecraft.class_1673;
import net.minecraft.class_1674;
import net.minecraft.class_1676;
import net.minecraft.class_1677;
import net.minecraft.class_1678;
import net.minecraft.class_1680;
import net.minecraft.class_1685;
import net.minecraft.class_1687;
import net.minecraft.class_1792;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_1844;
import net.minecraft.class_1847;
import net.minecraft.class_1935;
import net.minecraft.class_1937;
import net.minecraft.class_2350;
import net.minecraft.class_243;
import net.minecraft.class_3218;
import net.minecraft.class_3222;
import net.minecraft.class_3417;
import net.minecraft.class_5819;
import net.minecraft.class_6880;
import net.minecraft.class_8956;
import org.jetbrains.annotations.Nullable;

final class MobShots {
    private static final int BLAZE_SHOTS = 3;
    private static final int BLAZE_SHOT_GAP = 6;
    private static final int GHAST_WINDUP = 10;
    private static final float BLUE_SKULL = 0.05f;

    private MobShots() {
    }

    static boolean fire(MobAction action, class_3222 player, class_3218 level, MobForm form, @Nullable class_1297 target) {
        class_5819 random = player.method_59922();
        switch (action) {
            case FIREBALLS: {
                MobActions.start(player, form, (p, l, age) -> {
                    if (age % 6 == 0) {
                        class_243 dir = MobShots.spread(p.method_5720(), random, 0.04);
                        MobShots.add(l, (class_1676)MobShots.smallFireball(l, p, dir), p);
                        MobActions.sound(l, (class_1657)p, class_3417.field_14970);
                    }
                    return age >= 12;
                });
                return true;
            }
            case GHAST_FIREBALL: {
                MobActions.sound(level, player.method_73189(), class_3417.field_15130, 3.0f, 1.0f);
                MobActions.start(player, form, (p, l, age) -> {
                    if (age < 10) {
                        return false;
                    }
                    MobShots.add(l, (class_1676)MobShots.largeFireball(l, p, p.method_5720()), p);
                    MobActions.sound(l, p.method_73189(), class_3417.field_15231, 3.0f, 1.0f);
                    return true;
                });
                return true;
            }
            case WITHER_SKULL: {
                class_1687 skull = MobShots.witherSkull(level, player, player.method_5720());
                if (random.method_43057() < 0.05f) {
                    skull.method_7502(true);
                }
                MobShots.add(level, (class_1676)skull, player);
                MobActions.sound(level, (class_1657)player, class_3417.field_14588);
                return true;
            }
            case ARROW: 
            case BOLT: {
                boolean bolt = action == MobAction.BOLT;
                class_1665 arrow = MobShots.arrow(level, player, MobAction.mobId(form));
                arrow.field_7572 = class_1665.class_1666.field_7592;
                MobShots.launch(level, (class_1676)arrow, player, bolt ? 3.15f : 1.6f, 0.5f);
                MobActions.sound(level, (class_1657)player, bolt ? class_3417.field_15187 : class_3417.field_14633);
                return true;
            }
            case TRIDENT: {
                class_1799 held = MobAction.held(form);
                class_1685 trident = new class_1685((class_1937)level, (class_1309)player, held.method_7960() ? new class_1799((class_1935)class_1802.field_8547) : held.method_7972());
                trident.field_7572 = class_1665.class_1666.field_7592;
                MobShots.launch(level, (class_1676)trident, player, 1.6f, 0.5f);
                MobActions.sound(level, (class_1657)player, class_3417.field_14753);
                return true;
            }
            case SPIT: {
                class_1673 spit = new class_1673(class_1299.field_6124, (class_1937)level);
                spit.method_7432((class_1297)player);
                MobShots.launch(level, (class_1676)spit, player, 1.5f, 2.0f);
                MobActions.sound(level, (class_1657)player, class_3417.field_14789);
                return true;
            }
            case SNOWBALL: {
                MobShots.launch(level, MobShots.snowball(level, player), player, 1.6f, 1.0f);
                MobActions.sound(level, player.method_73189(), class_3417.field_14745, 1.0f, 0.4f / (random.method_43057() * 0.4f + 0.8f));
                return true;
            }
            case POTION: {
                class_1676 potion = MobShots.potion(level, player, random.method_43048(4));
                potion.method_33574(MobActions.muzzle((class_1657)player));
                potion.method_24919((class_1297)player, player.method_36455() - 20.0f, player.method_36454(), 0.0f, 0.75f, 1.0f);
                level.method_8649((class_1297)potion);
                MobActions.sound(level, (class_1657)player, class_3417.field_15067);
                return true;
            }
            case WIND_CHARGE: {
                class_243 at = MobActions.muzzle((class_1657)player);
                class_8956 charge = new class_8956((class_1657)player, (class_1937)level, at.field_1352, at.field_1351, at.field_1350);
                charge.method_24919((class_1297)player, player.method_36455(), player.method_36454(), 0.0f, 1.5f, 1.0f);
                level.method_8649((class_1297)charge);
                MobActions.sound(level, (class_1657)player, class_3417.field_47195);
                return true;
            }
            case BULLET: {
                if (target == null) {
                    return false;
                }
                level.method_8649((class_1297)new class_1678((class_1937)level, (class_1309)player, target, class_2350.class_2351.field_11052));
                MobActions.sound(level, (class_1657)player, class_3417.field_15000);
                return true;
            }
        }
        return false;
    }

    private static class_1677 smallFireball(class_3218 level, class_3222 player, class_243 dir) {
        return new class_1677((class_1937)level, (class_1309)player, dir);
    }

    private static class_1674 largeFireball(class_3218 level, class_3222 player, class_243 dir) {
        return new class_1674((class_1937)level, (class_1309)player, dir, 1);
    }

    private static class_1687 witherSkull(class_3218 level, class_3222 player, class_243 dir) {
        return new class_1687((class_1937)level, (class_1309)player, dir);
    }

    private static void add(class_3218 level, class_1676 projectile, class_3222 player) {
        projectile.method_33574(MobActions.muzzle((class_1657)player));
        level.method_8649((class_1297)projectile);
    }

    private static void launch(class_3218 level, class_1676 projectile, class_3222 player, float speed, float spread) {
        projectile.method_33574(MobActions.muzzle((class_1657)player));
        class_243 look = player.method_5720();
        projectile.method_7485(look.field_1352, look.field_1351, look.field_1350, speed, spread);
        level.method_8649((class_1297)projectile);
    }

    private static class_243 spread(class_243 dir, class_5819 random, double amount) {
        return dir.method_1031(random.method_43385(0.0, amount), random.method_43385(0.0, amount), random.method_43385(0.0, amount)).method_1029();
    }

    private static class_1665 arrow(class_3218 level, class_3222 player, String mob) {
        class_1667 arrow = new class_1667((class_1937)level, (class_1309)player, new class_1799((class_1935)class_1802.field_8107), null);
        switch (mob) {
            case "stray": {
                arrow.method_7463(new class_1293(class_1294.field_5909, 600));
                break;
            }
            case "bogged": {
                arrow.method_7463(new class_1293(class_1294.field_5899, 100));
                break;
            }
            case "parched": {
                arrow.method_7463(new class_1293(class_1294.field_5911, 600));
                break;
            }
        }
        return arrow;
    }

    private static class_1676 snowball(class_3218 level, class_3222 player) {
        return new class_1680((class_1937)level, (class_1309)player, new class_1799((class_1935)class_1802.field_8543));
    }

    private static class_1676 potion(class_3218 level, class_3222 player, int which) {
        class_6880 kind = which == 0 ? class_1847.field_9004 : (which == 1 ? class_1847.field_8996 : (which == 2 ? class_1847.field_8982 : class_1847.field_8975));
        class_1799 stack = class_1844.method_57400((class_1792)class_1802.field_8436, (class_6880)kind);
        return new class_10691((class_1937)level, (class_1309)player, stack);
    }
}

