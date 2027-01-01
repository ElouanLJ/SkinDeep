/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.pipeline.BlendFunction
 *  com.mojang.blaze3d.pipeline.RenderPipeline
 *  com.mojang.blaze3d.pipeline.RenderPipeline$Snippet
 *  com.mojang.blaze3d.vertex.VertexFormat$class_5596
 *  com.mojang.logging.LogUtils
 *  net.minecraft.class_10799
 *  net.minecraft.class_12247
 *  net.minecraft.class_12249
 *  net.minecraft.class_156
 *  net.minecraft.class_1921
 *  net.minecraft.class_290
 *  net.minecraft.class_2960
 *  org.slf4j.Logger
 */
package fr.skindeep.client.render.mc26;

import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.logging.LogUtils;
import fr.skindeep.SkinDeep;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.util.function.Function;
import net.minecraft.class_10799;
import net.minecraft.class_12247;
import net.minecraft.class_12249;
import net.minecraft.class_156;
import net.minecraft.class_1921;
import net.minecraft.class_290;
import net.minecraft.class_2960;
import org.slf4j.Logger;

public final class GlowType {
    private static final RenderPipeline PIPELINE = RenderPipeline.builder((RenderPipeline.Snippet[])new RenderPipeline.Snippet[]{class_10799.field_60127}).withLocation(SkinDeep.id("pipeline/glow")).withVertexShader("core/entity").withFragmentShader("core/entity").withShaderDefine("EMISSIVE").withShaderDefine("NO_OVERLAY").withShaderDefine("NO_CARDINAL_LIGHTING").withSampler("Sampler0").withBlend(BlendFunction.ADDITIVE).withDepthWrite(false).withVertexFormat(class_290.field_1580, VertexFormat.class_5596.field_27382).build();
    private static final Function<class_2960, class_1921> TYPES = class_156.method_34866(texture -> class_1921.method_75940((String)"skindeep_glow", (class_12247)class_12247.method_75927((RenderPipeline)PIPELINE).method_75934("Sampler0", texture).method_75937().method_75938()));
    private static final Logger LOG = LogUtils.getLogger();
    private static boolean resolved;
    private static Object irisApi;
    private static MethodHandle packInUse;

    private GlowType() {
    }

    public static class_1921 of(class_2960 texture) {
        return GlowType.shaderPackInUse() ? class_12249.method_76014((class_2960)texture) : TYPES.apply(texture);
    }

    private static boolean shaderPackInUse() {
        if (!resolved) {
            resolved = true;
            try {
                Class<?> apiClass = Class.forName("net.irisshaders.iris.api.v0.IrisApi");
                MethodHandles.Lookup lookup = MethodHandles.publicLookup();
                irisApi = lookup.findStatic(apiClass, "getInstance", MethodType.methodType(apiClass)).invoke();
                packInUse = lookup.findVirtual(apiClass, "isShaderPackInUse", MethodType.methodType(Boolean.TYPE));
            }
            catch (ClassNotFoundException apiClass) {
            }
            catch (Throwable e) {
                LOG.warn("Iris is not as expected: the mod's glows keep their own look under a shader pack", e);
                packInUse = null;
            }
        }
        if (packInUse == null) {
            return false;
        }
        try {
            return packInUse.invoke(irisApi);
        }
        catch (Throwable e) {
            LOG.warn("Iris could not say whether a shader pack is in use; the mod's glows keep their own look", e);
            packInUse = null;
            return false;
        }
    }
}

