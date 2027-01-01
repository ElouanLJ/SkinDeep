/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.buffers.GpuBuffer
 *  com.mojang.blaze3d.buffers.GpuBuffer$MappedView
 *  com.mojang.blaze3d.systems.GpuDevice
 *  com.mojang.blaze3d.systems.RenderSystem
 *  com.mojang.blaze3d.textures.GpuTexture
 *  net.minecraft.class_11909
 *  net.minecraft.class_11910
 *  net.minecraft.class_1268
 *  net.minecraft.class_243
 *  net.minecraft.class_276
 *  net.minecraft.class_310
 *  net.minecraft.class_318
 *  net.minecraft.class_437
 *  org.jetbrains.annotations.Nullable
 *  org.lwjgl.glfw.GLFW
 */
package fr.skindeep.client.dev;

import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.systems.GpuDevice;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.GpuTexture;
import fr.skindeep.client.dev.DevAutoTest;
import java.io.File;
import java.nio.ByteOrder;
import java.util.Locale;
import java.util.function.Consumer;
import net.minecraft.class_11909;
import net.minecraft.class_11910;
import net.minecraft.class_1268;
import net.minecraft.class_243;
import net.minecraft.class_276;
import net.minecraft.class_310;
import net.minecraft.class_318;
import net.minecraft.class_437;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.glfw.GLFW;

final class DevGame {
    private DevGame() {
    }

    static void command(class_310 mc, String command) {
        mc.method_1562().method_45730(command);
    }

    static void gameRule(class_310 mc, String rule, boolean value) {
        rule = switch (rule) {
            case "doDaylightCycle" -> "advance_time";
            case "naturalRegeneration" -> "natural_health_regeneration";
            case "doMobSpawning" -> "spawn_mobs";
            default -> rule;
        };
        DevGame.command(mc, "gamerule " + rule + " " + value);
    }

    static void hideGui(class_310 mc, boolean hidden) {
        mc.field_1690.field_1842 = hidden;
    }

    @Nullable
    static class_437 screen(class_310 mc) {
        return mc.field_1755;
    }

    static void click(class_437 screen, double x, double y) {
        class_11909 event = new class_11909(x, y, new class_11910(0, 0));
        boolean taken = screen.method_25402(event, false);
        screen.method_25406(event);
        DevAutoTest.log(String.format(Locale.ROOT, "click at %.0f, %.0f on %s: %s", x, y, screen.getClass().getSimpleName(), taken ? "taken" : "not taken"));
    }

    static void shot(class_310 mc, String name) {
        class_318.method_22690((File)mc.field_1697, (String)name, (class_276)mc.method_1522(), (int)1, message -> {});
    }

    static void nextFrame(class_310 mc, Runnable task) {
        mc.method_63588(task);
    }

    static int frameWidth(class_310 mc) {
        return mc.method_1522().field_1482;
    }

    static int frameHeight(class_310 mc) {
        return mc.method_1522().field_1481;
    }

    static void readFrame(class_310 mc, int x, int y, int width, int height, Consumer<int[]> done) {
        class_276 target = mc.method_1522();
        GpuTexture texture = target.method_30277();
        int texel = texture.getFormat().pixelSize();
        GpuDevice device = RenderSystem.getDevice();
        long length = (long)width * (long)height * (long)texel;
        GpuBuffer buffer = device.createBuffer(() -> "Skin Deep film", 9, (long)target.field_1482 * (long)target.field_1481 * (long)texel);
        device.createCommandEncoder().copyTextureToBuffer(texture, buffer, 0L, () -> {
            int[] pixels = new int[width * height];
            try (GpuBuffer.MappedView read = RenderSystem.getDevice().createCommandEncoder().mapBuffer(buffer.slice(0L, length), true, false);){
                read.data().order(ByteOrder.nativeOrder()).asIntBuffer().get(pixels);
            }
            buffer.close();
            done.accept(pixels);
        }, 0, x, target.field_1481 - y - height, width, height);
    }

    static void resizeWindow(class_310 mc, int width, int height) {
        GLFW.glfwSetWindowSize((long)mc.method_22683().method_4490(), (int)width, (int)height);
    }

    static void swing(class_310 mc) {
        mc.field_1724.method_6104(class_1268.field_5808);
    }

    static void takeFocus(class_310 mc) {
        mc.method_15995(true);
    }

    static class_243 cameraPosition(class_310 mc) {
        return mc.field_1773.method_19418().method_71156();
    }
}

