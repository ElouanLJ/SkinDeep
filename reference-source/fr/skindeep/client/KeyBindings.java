/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper
 *  net.minecraft.class_304
 *  net.minecraft.class_304$class_11900
 *  net.minecraft.class_3675$class_306
 *  net.minecraft.class_3675$class_307
 */
package fr.skindeep.client;

import fr.skindeep.SkinDeep;
import java.util.List;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.class_304;
import net.minecraft.class_3675;

public final class KeyBindings {
    public static final class_304.class_11900 CATEGORY = new class_304.class_11900(SkinDeep.id("main"));
    public static final class_304 TOGGLE_FORM = KeyBindings.key("key.skindeep.toggle", 86);
    public static final class_304 TRANSFER = KeyBindings.key("key.skindeep.transfer", 74);
    public static final class_304 DISGUISE = KeyBindings.key("key.skindeep.disguise", 66);
    public static final class_304 CLIMB = KeyBindings.key("key.skindeep.climb", 71);
    public static final class_304 CARRY = KeyBindings.key("key.skindeep.carry", 72);
    public static final class_304 TOOL_ARM = KeyBindings.key("key.skindeep.tool_arm", 78);
    public static final List<class_304> ALL = List.of(TOGGLE_FORM, TRANSFER, DISGUISE, CLIMB, CARRY, TOOL_ARM);

    private KeyBindings() {
    }

    public static class_3675.class_306 boundKey(class_304 mapping) {
        return KeyBindingHelper.getBoundKeyOf((class_304)mapping);
    }

    private static class_304 key(String name, int keyCode) {
        return new class_304(name, class_3675.class_307.field_1668, keyCode, CATEGORY);
    }
}

