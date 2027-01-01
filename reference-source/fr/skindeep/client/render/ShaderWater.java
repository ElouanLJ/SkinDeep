/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.logging.LogUtils
 *  net.minecraft.class_4588
 *  org.jetbrains.annotations.Nullable
 *  org.slf4j.Logger
 */
package fr.skindeep.client.render;

import com.mojang.logging.LogUtils;
import fr.skindeep.client.render.DrawTarget;
import net.minecraft.class_4588;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;

public final class ShaderWater {
    private static final Logger LOG = LogUtils.getLogger();

    private ShaderWater() {
    }

    public static boolean inUse() {
        return false;
    }

    @Nullable
    public static class_4588 begin(DrawTarget target) {
        return null;
    }

    public static void end(class_4588 out) {
    }
}

