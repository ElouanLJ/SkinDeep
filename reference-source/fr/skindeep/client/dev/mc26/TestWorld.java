/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1267
 *  net.minecraft.class_1928
 *  net.minecraft.class_1934
 *  net.minecraft.class_1940
 *  net.minecraft.class_310
 *  net.minecraft.class_5285
 *  net.minecraft.class_5317
 *  net.minecraft.class_7145
 *  net.minecraft.class_7712
 *  net.minecraft.class_7924
 */
package fr.skindeep.client.dev.mc26;

import net.minecraft.class_1267;
import net.minecraft.class_1928;
import net.minecraft.class_1934;
import net.minecraft.class_1940;
import net.minecraft.class_310;
import net.minecraft.class_5285;
import net.minecraft.class_5317;
import net.minecraft.class_7145;
import net.minecraft.class_7712;
import net.minecraft.class_7924;

public final class TestWorld {
    private TestWorld() {
    }

    public static void create(class_310 mc, String name) {
        mc.method_41735().method_41895(name, new class_1940(name, class_1934.field_9220, false, class_1267.field_5801, true, new class_1928(class_7712.field_40260.comp_1011()), class_7712.field_40260), new class_5285(12345L, false, false), registries -> ((class_7145)registries.method_46762(class_7924.field_41250).method_46747(class_5317.field_25054).comp_349()).method_45546(), null);
    }
}

