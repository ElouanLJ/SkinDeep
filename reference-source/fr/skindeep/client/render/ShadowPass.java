/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.logging.LogUtils
 *  org.slf4j.Logger
 */
package fr.skindeep.client.render;

import com.mojang.logging.LogUtils;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import org.slf4j.Logger;

public final class ShadowPass {
    private static final Logger LOG = LogUtils.getLogger();
    private static boolean resolved;
    private static Object irisApi;
    private static MethodHandle renderingShadowPass;
    private static MethodHandle packInUse;
    private static int standIns;

    private ShadowPass() {
    }

    public static boolean active() {
        ShadowPass.resolve();
        if (renderingShadowPass == null) {
            return false;
        }
        try {
            return renderingShadowPass.invoke(irisApi);
        }
        catch (Throwable e) {
            LOG.warn("Iris could not say whether it draws its shadows; a shader pack's shadows will show the player's own model", e);
            renderingShadowPass = null;
            return false;
        }
    }

    public static boolean packInUse() {
        ShadowPass.resolve();
        try {
            return renderingShadowPass != null && packInUse != null && packInUse.invoke(irisApi);
        }
        catch (Throwable e) {
            return false;
        }
    }

    public static void countStandIn() {
        ++standIns;
    }

    public static int standIns() {
        return standIns;
    }

    private static void resolve() {
        if (!resolved) {
            resolved = true;
            try {
                Class<?> apiClass = Class.forName("net.irisshaders.iris.api.v0.IrisApi");
                MethodHandles.Lookup lookup = MethodHandles.publicLookup();
                irisApi = lookup.findStatic(apiClass, "getInstance", MethodType.methodType(apiClass)).invoke();
                renderingShadowPass = lookup.findVirtual(apiClass, "isRenderingShadowPass", MethodType.methodType(Boolean.TYPE));
                packInUse = lookup.findVirtual(apiClass, "isShaderPackInUse", MethodType.methodType(Boolean.TYPE));
            }
            catch (ClassNotFoundException apiClass) {
            }
            catch (Throwable e) {
                LOG.warn("Iris is not as expected: a shader pack's shadows will show the player's own model", e);
                renderingShadowPass = null;
            }
        }
    }
}

