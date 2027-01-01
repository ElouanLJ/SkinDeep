/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_4587
 *  net.minecraft.class_4587$class_4665
 *  org.jetbrains.annotations.Nullable
 *  org.joml.Matrix3fc
 *  org.joml.Matrix4fc
 */
package fr.skindeep.client.render;

import net.minecraft.class_4587;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix3fc;
import org.joml.Matrix4fc;

public final class WorldView {
    @Nullable
    private static class_4587.class_4665 rotation;

    private WorldView() {
    }

    public static void begin(@Nullable class_4587 levelPose) {
        rotation = null;
    }

    @Nullable
    public static class_4587.class_4665 beginEntity(class_4587.class_4665 entityPose) {
        class_4587.class_4665 world = rotation;
        rotation = entityPose;
        return world;
    }

    public static void end(@Nullable class_4587.class_4665 world) {
        rotation = world;
    }

    @Nullable
    static class_4587.class_4665 rotation() {
        return rotation;
    }

    static class_4587 newPoseStack() {
        class_4587 stack = new class_4587();
        if (rotation != null) {
            stack.method_23760().method_23761().set((Matrix4fc)rotation.method_23761());
            stack.method_23760().method_23762().set((Matrix3fc)rotation.method_23762());
        }
        return stack;
    }
}

