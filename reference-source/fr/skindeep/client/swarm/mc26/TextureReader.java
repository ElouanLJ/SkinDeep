/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.buffers.GpuBuffer
 *  com.mojang.blaze3d.buffers.GpuBuffer$MappedView
 *  com.mojang.blaze3d.systems.RenderSystem
 *  com.mojang.blaze3d.textures.GpuTexture
 *  net.minecraft.class_1011
 *  net.minecraft.class_1043
 *  net.minecraft.class_1044
 *  net.minecraft.class_1060
 *  net.minecraft.class_2960
 *  net.minecraft.class_310
 *  net.minecraft.class_3298
 *  net.minecraft.class_9848
 *  org.jetbrains.annotations.Nullable
 */
package fr.skindeep.client.swarm.mc26;

import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.GpuTexture;
import fr.skindeep.client.swarm.SkinPixels;
import fr.skindeep.mixin.client.mc26.TextureManagerAccess;
import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import net.minecraft.class_1011;
import net.minecraft.class_1043;
import net.minecraft.class_1044;
import net.minecraft.class_1060;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_3298;
import net.minecraft.class_9848;
import org.jetbrains.annotations.Nullable;

public final class TextureReader {
    private static final Map<class_2960, SkinPixels.Image> GPU_READS = new HashMap<class_2960, SkinPixels.Image>();

    private TextureReader() {
    }

    /*
     * Enabled aggressive exception aggregation
     */
    @Nullable
    public static SkinPixels.Image read(class_2960 location) {
        class_1043 dynamic;
        class_1060 textures = class_310.method_1551().method_1531();
        class_1044 texture = ((TextureManagerAccess)textures).skindeep$byPath().get(location);
        if (texture == null && location.method_12832().startsWith("textures/")) {
            texture = textures.method_4619(location);
        }
        if (texture == null) {
            return null;
        }
        if (texture instanceof class_1043 && (dynamic = (class_1043)texture).method_4525() != null) {
            return TextureReader.fromImage(dynamic.method_4525());
        }
        Optional resource = class_310.method_1551().method_1478().method_14486(location);
        if (resource.isPresent()) {
            try (InputStream in = ((class_3298)resource.get()).method_14482();){
                SkinPixels.Image image;
                block18: {
                    class_1011 image2 = class_1011.method_4309((InputStream)in);
                    try {
                        image = TextureReader.fromImage(image2);
                        if (image2 == null) break block18;
                    }
                    catch (Throwable throwable) {
                        if (image2 != null) {
                            try {
                                image2.close();
                            }
                            catch (Throwable throwable2) {
                                throwable.addSuppressed(throwable2);
                            }
                        }
                        throw throwable;
                    }
                    image2.close();
                }
                return image;
            }
            catch (IOException e) {
                return null;
            }
        }
        return TextureReader.readBack(location, texture.method_68004());
    }

    private static SkinPixels.Image fromImage(class_1011 image) {
        int width = image.method_4307();
        int height = image.method_4323();
        int[] argb = new int[width * height];
        for (int y = 0; y < height; ++y) {
            for (int x = 0; x < width; ++x) {
                argb[y * width + x] = image.method_61940(x, y);
            }
        }
        return SkinPixels.Image.ifDrawn(width, height, argb);
    }

    @Nullable
    private static SkinPixels.Image readBack(class_2960 location, GpuTexture texture) {
        if (GPU_READS.containsKey(location)) {
            SkinPixels.Image done = GPU_READS.get(location);
            if (done != null) {
                GPU_READS.remove(location);
            }
            return done;
        }
        int width = texture.getWidth(0);
        int height = texture.getHeight(0);
        int texel = texture.getFormat().pixelSize();
        GpuBuffer buffer = RenderSystem.getDevice().createBuffer(() -> "Skin Deep texture read", 9, (long)width * (long)height * (long)texel);
        GPU_READS.put(location, null);
        RenderSystem.getDevice().createCommandEncoder().copyTextureToBuffer(texture, buffer, 0L, () -> {
            try (GpuBuffer.MappedView read = RenderSystem.getDevice().createCommandEncoder().mapBuffer(buffer, true, false);){
                ByteBuffer data = read.data();
                int[] argb = new int[width * height];
                for (int i = 0; i < argb.length; ++i) {
                    argb[i] = class_9848.method_61338((int)data.getInt(i * texel));
                }
                GPU_READS.put(location, SkinPixels.Image.ifDrawn(width, height, argb));
            }
            buffer.close();
        }, 0);
        return null;
    }

    public static void clear() {
        GPU_READS.clear();
    }
}

