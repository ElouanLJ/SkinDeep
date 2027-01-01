/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.logging.LogUtils
 *  net.minecraft.class_1297
 *  net.minecraft.class_1299
 *  net.minecraft.class_1308
 *  net.minecraft.class_1309
 *  net.minecraft.class_1320
 *  net.minecraft.class_1407
 *  net.minecraft.class_1408
 *  net.minecraft.class_1410
 *  net.minecraft.class_1412
 *  net.minecraft.class_1420
 *  net.minecraft.class_1428
 *  net.minecraft.class_1496
 *  net.minecraft.class_1510
 *  net.minecraft.class_1528
 *  net.minecraft.class_1545
 *  net.minecraft.class_1560
 *  net.minecraft.class_1571
 *  net.minecraft.class_1593
 *  net.minecraft.class_1634
 *  net.minecraft.class_1937
 *  net.minecraft.class_3483
 *  net.minecraft.class_3532
 *  net.minecraft.class_3730
 *  net.minecraft.class_3988
 *  net.minecraft.class_5134
 *  net.minecraft.class_5766
 *  net.minecraft.class_6880
 *  org.jetbrains.annotations.Nullable
 *  org.slf4j.Logger
 */
package fr.skindeep.power;

import com.mojang.logging.LogUtils;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.class_1297;
import net.minecraft.class_1299;
import net.minecraft.class_1308;
import net.minecraft.class_1309;
import net.minecraft.class_1320;
import net.minecraft.class_1407;
import net.minecraft.class_1408;
import net.minecraft.class_1410;
import net.minecraft.class_1412;
import net.minecraft.class_1420;
import net.minecraft.class_1428;
import net.minecraft.class_1496;
import net.minecraft.class_1510;
import net.minecraft.class_1528;
import net.minecraft.class_1545;
import net.minecraft.class_1560;
import net.minecraft.class_1571;
import net.minecraft.class_1593;
import net.minecraft.class_1634;
import net.minecraft.class_1937;
import net.minecraft.class_3483;
import net.minecraft.class_3532;
import net.minecraft.class_3730;
import net.minecraft.class_3988;
import net.minecraft.class_5134;
import net.minecraft.class_5766;
import net.minecraft.class_6880;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;

public record MobTraits(Class<? extends class_1297> entityClass, float speed, float stepHeight, float jumpStrength, float flySpeed, float swimSpeed, int maxAir, boolean flies, boolean flutters, boolean climbs, boolean swims, boolean breathesWater, boolean fireImmune, boolean fallImmune, boolean teleports) {
    private static final Logger LOG = LogUtils.getLogger();
    public static final double PLAYER_SPEED = 0.1;
    private static final double PLAYER_INPUT = 0.98;
    public static final float MIN_SPEED = 0.3f;
    public static final float MAX_SPEED = 2.0f;
    public static final float PLAYER_STEP = 0.6f;
    public static final float PLAYER_JUMP = 0.42f;
    public static final int PLAYER_AIR = 300;
    private static final float SWIM_BASE = 0.5f;
    private static final float SWIM_PER_SPEED = 1.7f;
    private static final double REFERENCE_FLYING_SPEED = 0.4;
    private static final Map<class_1299<?>, MobTraits> CACHE = new ConcurrentHashMap();

    public static MobTraits of(class_1299<?> type, class_1937 level) {
        MobTraits traits = CACHE.get(type);
        if (traits == null) {
            traits = MobTraits.read(type, level);
            CACHE.putIfAbsent(type, traits);
        }
        return traits;
    }

    public static boolean imitable(class_1299<?> type, class_1937 level) {
        Class<? extends class_1297> entityClass = MobTraits.of(type, level).entityClass();
        return class_1308.class.isAssignableFrom(entityClass) && !class_1510.class.isAssignableFrom(entityClass);
    }

    @Nullable
    public static class_1297 sample(class_1299<?> type, class_1937 level) {
        try {
            return type.method_5883(level, class_3730.field_52444);
        }
        catch (LinkageError | RuntimeException e) {
            LOG.warn("Skin Deep: unable to build a {} to read its powers", type, (Object)e);
            return null;
        }
    }

    private static MobTraits read(class_1299<?> type, class_1937 level) {
        int maxAir;
        boolean breathes;
        double speed;
        class_1408 class_14082;
        class_1297 entity = MobTraits.sample(type, level);
        if (!(entity instanceof class_1309)) {
            return new MobTraits(entity != null ? entity.getClass() : class_1297.class, 1.0f, 0.6f, 0.42f, 1.0f, 1.0f, 300, false, false, false, false, false, type.method_19946(), type.method_40124().method_40220(class_3483.field_42971), false);
        }
        class_1309 sample = (class_1309)entity;
        if (sample instanceof class_1308) {
            class_1308 mob = (class_1308)sample;
            class_14082 = mob.method_5942();
        } else {
            class_14082 = null;
        }
        class_1408 navigation = class_14082;
        boolean waterBound = navigation instanceof class_1412;
        boolean swims = waterBound || navigation instanceof class_5766;
        boolean flies = navigation instanceof class_1407 || sample instanceof class_1420 || sample instanceof class_1571 || sample instanceof class_1593 || sample instanceof class_1634 || sample instanceof class_1545 || sample instanceof class_1528;
        double attribute = MobTraits.value(sample, (class_6880<class_1320>)class_5134.field_23719, 0.1);
        if (sample instanceof class_1496) {
            speed = attribute / 0.1;
        } else {
            double move = attribute * (sample instanceof class_3988 ? 0.5 : 1.0);
            speed = move * move / 0.098;
        }
        if (waterBound) {
            speed = 0.3f;
        }
        double flying = MobTraits.value(sample, (class_6880<class_1320>)class_5134.field_23720, 0.4);
        float jump = (float)MobTraits.value(sample, (class_6880<class_1320>)class_5134.field_23728, 0.42f);
        try {
            breathes = sample.method_6094();
        }
        catch (RuntimeException e) {
            breathes = false;
        }
        float swimSpeed = swims ? class_3532.method_15363((float)(0.5f + 1.7f * (float)attribute), (float)0.6f, (float)2.8f) : 1.0f;
        try {
            maxAir = class_3532.method_15340((int)sample.method_5748(), (int)0, (int)24000);
        }
        catch (RuntimeException e) {
            maxAir = 300;
        }
        return new MobTraits(sample.getClass(), class_3532.method_15363((float)((float)speed), (float)0.3f, (float)2.0f), class_3532.method_15363((float)sample.method_49476(), (float)0.5f, (float)1.5f), class_3532.method_15363((float)jump, (float)0.3f, (float)1.2f), class_3532.method_15363((float)((float)(flying / 0.4)), (float)0.6f, (float)1.6f), swimSpeed, maxAir, flies, sample instanceof class_1428, navigation instanceof class_1410, swims, breathes, type.method_19946(), type.method_40124().method_40220(class_3483.field_42971), sample instanceof class_1560);
    }

    private static double value(class_1309 entity, class_6880<class_1320> attribute, double fallback) {
        return entity.method_6127().method_45331(attribute) ? entity.method_45325(attribute) : fallback;
    }
}

