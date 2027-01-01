/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.buffers.GpuBuffer
 *  com.mojang.blaze3d.buffers.GpuBuffer$MappedView
 *  com.mojang.blaze3d.buffers.Std140Builder
 *  com.mojang.blaze3d.pipeline.CompiledRenderPipeline
 *  com.mojang.blaze3d.pipeline.RenderPipeline
 *  com.mojang.blaze3d.pipeline.RenderPipeline$Snippet
 *  com.mojang.blaze3d.platform.DepthTestFunction
 *  com.mojang.blaze3d.systems.CommandEncoder
 *  com.mojang.blaze3d.systems.GpuDevice
 *  com.mojang.blaze3d.systems.RenderPass
 *  com.mojang.blaze3d.systems.RenderSystem
 *  com.mojang.blaze3d.textures.FilterMode
 *  com.mojang.blaze3d.textures.GpuTexture
 *  com.mojang.blaze3d.textures.GpuTextureView
 *  com.mojang.blaze3d.textures.TextureFormat
 *  com.mojang.blaze3d.vertex.VertexFormat$class_5596
 *  com.mojang.logging.LogUtils
 *  net.minecraft.class_1011
 *  net.minecraft.class_1011$class_1012
 *  net.minecraft.class_10789
 *  net.minecraft.class_11285
 *  net.minecraft.class_12137
 *  net.minecraft.class_276
 *  net.minecraft.class_290
 *  net.minecraft.class_310
 *  net.minecraft.class_6367
 *  org.joml.Matrix4f
 *  org.joml.Matrix4fc
 *  org.slf4j.Logger
 */
package fr.skindeep.client.render.mc26;

import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.buffers.Std140Builder;
import com.mojang.blaze3d.pipeline.CompiledRenderPipeline;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.systems.CommandEncoder;
import com.mojang.blaze3d.systems.GpuDevice;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.textures.GpuTexture;
import com.mojang.blaze3d.textures.GpuTextureView;
import com.mojang.blaze3d.textures.TextureFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.logging.LogUtils;
import fr.skindeep.SkinDeep;
import fr.skindeep.client.render.HeavenNoise;
import fr.skindeep.client.render.HeavenScene;
import java.nio.ByteBuffer;
import java.util.OptionalInt;
import net.minecraft.class_1011;
import net.minecraft.class_10789;
import net.minecraft.class_11285;
import net.minecraft.class_12137;
import net.minecraft.class_276;
import net.minecraft.class_290;
import net.minecraft.class_310;
import net.minecraft.class_6367;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.slf4j.Logger;

public final class HeavenSky {
    private static final Logger LOG = LogUtils.getLogger();
    private static final int VOLUME_DIVISOR = 2;
    private static final int UBO_SIZE = 144;
    private static final RenderPipeline VOLUME = RenderPipeline.builder((RenderPipeline.Snippet[])new RenderPipeline.Snippet[0]).withLocation(SkinDeep.id("pipeline/heaven_volume")).withVertexShader("core/screenquad").withFragmentShader(SkinDeep.id("core/heaven_volume")).withShaderDefine("SKINDEEP_FORWARD_DEPTH").withUniform("HeavenInfo", class_10789.field_60031).withSampler("DepthSampler").withSampler("NoiseSampler").withoutBlend().withDepthWrite(false).withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST).withVertexFormat(class_290.field_60033, VertexFormat.class_5596.field_27379).build();
    private static final RenderPipeline COMPOSITE = RenderPipeline.builder((RenderPipeline.Snippet[])new RenderPipeline.Snippet[0]).withLocation(SkinDeep.id("pipeline/heaven_composite")).withVertexShader("core/screenquad").withFragmentShader(SkinDeep.id("core/heaven_composite")).withShaderDefine("SKINDEEP_FORWARD_DEPTH").withUniform("HeavenInfo", class_10789.field_60031).withSampler("SceneSampler").withSampler("DepthSampler").withSampler("VolumeSampler").withoutBlend().withDepthWrite(false).withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST).withVertexFormat(class_290.field_60033, VertexFormat.class_5596.field_27379).build();
    private static boolean failed;
    private static class_6367 scene;
    private static class_6367 scattered;
    private static GpuTexture noise;
    private static GpuTextureView noiseView;
    private static class_11285 ubo;
    private static final Matrix4f INVERSE;
    private static int drawn;

    private HeavenSky() {
    }

    public static void draw(HeavenScene sky, double cameraX, double cameraY, double cameraZ, Matrix4f modelView, Matrix4f projection) {
        CompiledRenderPipeline composite;
        CompiledRenderPipeline volume;
        if (!sky.present() || failed) {
            return;
        }
        class_310 mc = class_310.method_1551();
        class_276 main = mc.method_1522();
        if (main.method_71639() == null || main.method_71640() == null) {
            return;
        }
        try {
            volume = RenderSystem.getDevice().precompilePipeline(VOLUME);
            composite = RenderSystem.getDevice().precompilePipeline(COMPOSITE);
            if (!volume.isValid() || !composite.isValid()) {
                volume = null;
            }
        }
        catch (RuntimeException e) {
            LOG.error("The ascension's sky shaders could not be compiled; the sky stays as it is", (Throwable)e);
            failed = true;
            return;
        }
        if (volume == null || composite == null) {
            LOG.error("The ascension's sky shaders could not be compiled; the sky stays as it is");
            failed = true;
            return;
        }
        HeavenSky.ready(main);
        GpuDevice device = RenderSystem.getDevice();
        CommandEncoder encoder = device.createCommandEncoder();
        encoder.copyTextureToTexture(main.method_30277(), scene.method_30277(), 0, 0, 0, 0, 0, main.field_1482, main.field_1481);
        projection.mul((Matrix4fc)modelView, INVERSE).invert();
        GpuBuffer info = ubo.method_71119();
        boolean zeroToOne = false;
        try (GpuBuffer.MappedView view = encoder.mapBuffer(info, false, true);){
            Std140Builder.intoBuffer((ByteBuffer)view.data()).putMat4f((Matrix4fc)INVERSE).putVec4((float)(sky.centerX - cameraX), (float)(sky.centerY - cameraY), (float)(sky.centerZ - cameraZ), sky.time).putVec4(sky.clouds, sky.hole, sky.beam, sky.beamReach).putVec4(26.0f, 11.0f, 70.0f, 7.0f).putVec4(sky.darkness * sky.viewerDark, sky.darkness, 2.4f, sky.halo).putVec4((float)(sky.haloX - cameraX), (float)(sky.haloY - cameraY), (float)(sky.haloZ - cameraZ), zeroToOne ? 1.0f : 0.0f);
        }
        class_12137 nearest = RenderSystem.getSamplerCache().method_75294(FilterMode.NEAREST);
        class_12137 linear = RenderSystem.getSamplerCache().method_75294(FilterMode.LINEAR);
        try (RenderPass pass = encoder.createRenderPass(() -> "Skin Deep heaven volume", scattered.method_71639(), OptionalInt.empty());){
            pass.setPipeline(VOLUME);
            pass.setUniform("HeavenInfo", info);
            pass.bindTexture("DepthSampler", main.method_71640(), nearest);
            pass.bindTexture("NoiseSampler", noiseView, linear);
            pass.draw(0, 3);
        }
        pass = encoder.createRenderPass(() -> "Skin Deep heaven composite", main.method_71639(), OptionalInt.empty());
        try {
            pass.setPipeline(COMPOSITE);
            pass.setUniform("HeavenInfo", info);
            pass.bindTexture("SceneSampler", scene.method_71639(), nearest);
            pass.bindTexture("DepthSampler", main.method_71640(), nearest);
            pass.bindTexture("VolumeSampler", scattered.method_71639(), linear);
            pass.draw(0, 3);
        }
        finally {
            if (pass != null) {
                pass.close();
            }
        }
        ubo.method_71121();
        ++drawn;
    }

    public static int drawnFrames() {
        return drawn;
    }

    private static void ready(class_276 main) {
        GpuDevice device = RenderSystem.getDevice();
        if (noise == null) {
            int[] pixels = HeavenNoise.atlas();
            try (class_1011 image = new class_1011(class_1011.class_1012.field_4997, 272, 136, false);){
                for (int y = 0; y < 136; ++y) {
                    for (int x = 0; x < 272; ++x) {
                        image.method_61941(x, y, pixels[y * 272 + x]);
                    }
                }
                noise = device.createTexture(() -> "Skin Deep heaven noise", 5, TextureFormat.RGBA8, 272, 136, 1, 1);
                device.createCommandEncoder().writeToTexture(noise, image);
            }
            noiseView = device.createTextureView(noise);
        }
        if (ubo == null) {
            ubo = new class_11285(() -> "Skin Deep heaven info", 130, 144);
        }
        int w = Math.max(1, main.field_1482 / 2);
        int h = Math.max(1, main.field_1481 / 2);
        if (scene == null) {
            scene = new class_6367("Skin Deep heaven scene", main.field_1482, main.field_1481, false);
            scattered = new class_6367("Skin Deep heaven volume", w, h, false);
        } else if (HeavenSky.scene.field_1482 != main.field_1482 || HeavenSky.scene.field_1481 != main.field_1481) {
            scene.method_1234(main.field_1482, main.field_1481);
            scattered.method_1234(w, h);
        }
    }

    public static void reload() {
        failed = false;
    }

    static {
        INVERSE = new Matrix4f();
    }
}

