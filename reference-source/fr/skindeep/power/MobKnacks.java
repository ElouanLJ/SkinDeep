/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1293
 *  net.minecraft.class_1294
 *  net.minecraft.class_1297
 *  net.minecraft.class_1309
 *  net.minecraft.class_1542
 *  net.minecraft.class_1657
 *  net.minecraft.class_1799
 *  net.minecraft.class_1802
 *  net.minecraft.class_1935
 *  net.minecraft.class_1937
 *  net.minecraft.class_2246
 *  net.minecraft.class_2248
 *  net.minecraft.class_2338
 *  net.minecraft.class_2374
 *  net.minecraft.class_2388
 *  net.minecraft.class_2394
 *  net.minecraft.class_2398
 *  net.minecraft.class_243
 *  net.minecraft.class_2680
 *  net.minecraft.class_3218
 *  net.minecraft.class_3222
 *  net.minecraft.class_3414
 *  net.minecraft.class_3417
 *  net.minecraft.class_3481
 */
package fr.skindeep.power;

import fr.skindeep.network.PowerState;
import fr.skindeep.power.BuildGuard;
import fr.skindeep.power.MobAction;
import fr.skindeep.power.MobActions;
import net.minecraft.class_1293;
import net.minecraft.class_1294;
import net.minecraft.class_1297;
import net.minecraft.class_1309;
import net.minecraft.class_1542;
import net.minecraft.class_1657;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_1935;
import net.minecraft.class_1937;
import net.minecraft.class_2246;
import net.minecraft.class_2248;
import net.minecraft.class_2338;
import net.minecraft.class_2374;
import net.minecraft.class_2388;
import net.minecraft.class_2394;
import net.minecraft.class_2398;
import net.minecraft.class_243;
import net.minecraft.class_2680;
import net.minecraft.class_3218;
import net.minecraft.class_3222;
import net.minecraft.class_3414;
import net.minecraft.class_3417;
import net.minecraft.class_3481;

final class MobKnacks {
    private static final double INK_RADIUS = 4.0;
    private static final int INK_BLINDNESS = 100;
    private static final int INVISIBILITY_TICKS = 600;
    private static final int DIG_TICKS = 40;
    private static final double DIG_STRAY = 2.0;
    private static final class_3414[] CRIES = new class_3414[]{class_3417.field_15199, class_3417.field_14547, class_3417.field_15022, class_3417.field_15113, class_3417.field_14577, class_3417.field_15185, class_3417.field_14957, class_3417.field_18815, class_3417.field_18816, class_3417.field_14587, class_3417.field_15098, class_3417.field_15190, class_3417.field_14790, class_3417.field_38059, class_3417.field_14796, class_3417.field_14555, class_3417.field_15220};

    private MobKnacks() {
    }

    static boolean use(MobAction action, class_3222 player, class_3218 level, PowerState state, class_243 aimed) {
        switch (action) {
            case DASH: {
                MobActions.sound(level, (class_1657)player, class_3417.field_40073);
                break;
            }
            case SWIM_DASH: {
                MobActions.sound(level, (class_1657)player, MobAction.mobId(state.mob()).equals("zombie_nautilus") ? class_3417.field_63224 : class_3417.field_63241);
                break;
            }
            case ROLL_UP: {
                MobActions.sound(level, (class_1657)player, state.mobPose() ? class_3417.field_47716 : class_3417.field_49046);
                break;
            }
            case PUFF_UP: {
                MobActions.sound(level, (class_1657)player, state.mobPose() ? class_3417.field_15235 : class_3417.field_15133);
                break;
            }
            case INK: {
                MobKnacks.ink(player, level, MobAction.mobId(state.mob()).equals("glow_squid"));
                break;
            }
            case INVISIBILITY: {
                player.method_6092(new class_1293(class_1294.field_5905, 600));
                MobActions.sound(level, (class_1657)player, class_3417.field_18313);
                break;
            }
            case LAY_EGG: {
                class_1542 egg = new class_1542((class_1937)level, player.method_23317(), player.method_23318() + 0.2, player.method_23321(), new class_1799((class_1935)class_1802.field_8803));
                egg.method_6988();
                level.method_8649((class_1297)egg);
                MobActions.sound(level, (class_1657)player, class_3417.field_15219);
                break;
            }
            case GRAZE: {
                return MobKnacks.graze(player, level, class_2338.method_49638((class_2374)aimed));
            }
            case DIG: {
                return MobKnacks.dig(player, level, state, class_2338.method_49638((class_2374)aimed));
            }
            case MIMIC: {
                MobActions.sound(level, player.method_73189(), CRIES[player.method_59922().method_43048(CRIES.length)], 0.7f, 1.0f + (player.method_59922().method_43057() - player.method_59922().method_43057()) * 0.2f);
                break;
            }
            default: {
                return false;
            }
        }
        return true;
    }

    private static void ink(class_3222 player, class_3218 level, boolean glow) {
        class_243 at = player.method_73189().method_1031(0.0, (double)(player.method_17682() / 2.0f), 0.0);
        level.method_65096((class_2394)(glow ? class_2398.field_28478 : class_2398.field_11233), at.field_1352, at.field_1351, at.field_1350, 30, 0.4, 0.4, 0.4, 0.15);
        MobActions.sound(level, (class_1657)player, glow ? class_3417.field_28396 : class_3417.field_15121);
        for (class_1309 victim : level.method_8390(class_1309.class, player.method_5829().method_1014(4.0), e -> e != player && e.method_5805())) {
            victim.method_6092(new class_1293(class_1294.field_5919, 100));
        }
    }

    private static boolean graze(class_3222 player, class_3218 level, class_2338 pos) {
        class_2680 state = level.method_8320(pos);
        boolean block = state.method_27852(class_2246.field_10219);
        if (!block && !MobKnacks.isGrassPlant(state) || !BuildGuard.mayTake(player, pos, state)) {
            return false;
        }
        if (block) {
            level.method_20290(2001, pos, class_2248.method_9507((class_2680)state));
            level.method_8652(pos, class_2246.field_10566.method_9564(), 2);
        } else {
            level.method_22352(pos, false);
        }
        player.method_7344().method_7585(2, 0.1f);
        return true;
    }

    private static boolean isGrassPlant(class_2680 state) {
        return state.method_27852(class_2246.field_10479) || state.method_27852(class_2246.field_10112) || state.method_27852(class_2246.field_10214);
    }

    private static boolean dig(class_3222 player, class_3218 level, PowerState state, class_2338 pos) {
        class_2680 ground = level.method_8320(pos);
        if (!(ground.method_26164(class_3481.field_42607) && level.method_22347(pos.method_10084()) && BuildGuard.mayAct(player, pos))) {
            return false;
        }
        class_243 start = player.method_73189();
        MobActions.sound(level, (class_1657)player, class_3417.field_42604);
        MobActions.start(player, state.mob(), (p, l, age) -> {
            if (p.method_73189().method_1022(start) > 2.0 || l.method_8320(pos) != ground) {
                return true;
            }
            if (age % 4 == 0) {
                l.method_65096((class_2394)new class_2388(class_2398.field_11217, ground), (double)pos.method_10263() + 0.5, (double)(pos.method_10264() + 1), (double)pos.method_10260() + 0.5, 6, 0.3, 0.05, 0.3, 0.0);
            }
            if (age < 39) {
                return false;
            }
            class_1799 seed = new class_1799((class_1935)(p.method_59922().method_43056() ? class_1802.field_42711 : class_1802.field_43195));
            class_1542 item = new class_1542((class_1937)l, (double)pos.method_10263() + 0.5, (double)pos.method_10264() + 1.1, (double)pos.method_10260() + 0.5, seed);
            item.method_6988();
            l.method_8649((class_1297)item);
            MobActions.sound(l, (class_1657)p, class_3417.field_42600);
            return true;
        });
        return true;
    }

    static void pufferSting(class_3222 player) {
        class_3218 level = player.method_51469();
        for (class_1309 victim : level.method_8390(class_1309.class, player.method_5829().method_1014(0.3), e -> {
            class_1657 other;
            return e != player && e.method_5805() && e.field_6235 == 0 && (!(e instanceof class_1657) || !(other = (class_1657)e).method_68878() && !other.method_7325());
        })) {
            victim.method_64419(level.method_48963().method_48802((class_1657)player), 3.0f);
            victim.method_6092(new class_1293(class_1294.field_5899, 120));
            MobActions.sound(level, victim.method_73189(), class_3417.field_14848, 1.0f, 1.0f);
        }
    }
}

