/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1297
 *  net.minecraft.class_1299
 *  net.minecraft.class_1309
 *  net.minecraft.class_1937
 *  net.minecraft.class_3730
 *  org.jetbrains.annotations.Nullable
 */
package fr.skindeep.client.mob.mc26;

import net.minecraft.class_1297;
import net.minecraft.class_1299;
import net.minecraft.class_1309;
import net.minecraft.class_1937;
import net.minecraft.class_3730;
import org.jetbrains.annotations.Nullable;

public final class MimicMirror {
    private static int nextId = -1000000;

    private MimicMirror() {
    }

    @Nullable
    public static class_1297 create(class_1299<?> type, class_1937 level) {
        class_1297 entity = type.method_5883(level, class_3730.field_52444);
        if (entity != null) {
            entity.method_5838(nextId--);
        }
        return entity;
    }

    public static void copySwing(class_1309 from, class_1309 to) {
        to.field_6229 = from.field_6229;
        to.field_6251 = from.field_6251;
        to.field_6252 = from.field_6252;
        to.field_6279 = from.field_6279;
    }
}

