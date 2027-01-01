/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1297
 *  net.minecraft.class_2338
 *  net.minecraft.class_243
 *  net.minecraft.class_304
 *  net.minecraft.class_310
 *  org.jetbrains.annotations.Nullable
 */
package fr.skindeep.client.dev;

import fr.skindeep.client.ClientEvents;
import fr.skindeep.client.dev.DevAutoTest;
import fr.skindeep.client.dev.DevGame;
import fr.skindeep.client.disguise.SeeThrough;
import fr.skindeep.client.form.Forms;
import fr.skindeep.client.form.PlayerForm;
import fr.skindeep.client.swarm.BodyFrame;
import fr.skindeep.client.swarm.Swarm;
import fr.skindeep.network.Passage;
import fr.skindeep.network.Transfer;
import java.util.List;
import java.util.Locale;
import java.util.function.IntFunction;
import net.minecraft.class_1297;
import net.minecraft.class_2338;
import net.minecraft.class_243;
import net.minecraft.class_304;
import net.minecraft.class_310;
import org.jetbrains.annotations.Nullable;

final class SqueezeSteps {
    private static class_2338 base = class_2338.field_10980;
    private static class_2338 start = class_2338.field_10980;
    @Nullable
    private static class_243 lastCamera;
    private static boolean watchingCamera;
    private static double cameraMaxStep;
    private static float lastShadow;
    private static float shadowMaxStep;
    private static float shadowMin;
    private static double firstReach;
    private static double lastReach;
    private static double shortestReach;
    private static final float SHADOW_MAX_STEP = 0.5f;

    private SqueezeSteps() {
    }

    static void trackCamera(class_310 mc) {
        if (!watchingCamera) {
            return;
        }
        PlayerForm watched = Forms.get(mc.field_1724.method_5628());
        if (watched != null) {
            float shadow = watched.shadowRadius(1.0f);
            if (lastShadow >= 0.0f) {
                shadowMaxStep = Math.max(shadowMaxStep, Math.abs(shadow - lastShadow));
            }
            shadowMin = Math.min(shadowMin, shadow);
            lastShadow = shadow;
        }
        class_243 eyes = mc.field_1724.method_33571();
        class_243 camera = ClientEvents.onCameraEyes((class_1297)mc.field_1724, eyes.field_1352, eyes.field_1351, eyes.field_1350);
        double reach = DevGame.cameraPosition(mc).method_1022(camera);
        if (firstReach < 0.0) {
            firstReach = reach;
        }
        lastReach = reach;
        shortestReach = Math.min(shortestReach, reach);
        if (lastCamera != null) {
            cameraMaxStep = Math.max(cameraMaxStep, camera.method_1022(lastCamera));
        }
        lastCamera = camera;
    }

    /*
     * Exception decompiling
     */
    static List<DevAutoTest.Step> steps(class_310 mc) {
        /*
         * This method has failed to decompile.  When submitting a bug report, please provide this stack trace, and (if you hold appropriate legal rights) the relevant class file.
         * 
         * java.lang.UnsupportedOperationException
         *     at org.benf.cfr.reader.bytecode.analysis.parse.expression.NewAnonymousArray.getDimSize(NewAnonymousArray.java:142)
         *     at org.benf.cfr.reader.bytecode.analysis.opgraph.op4rewriters.LambdaRewriter.isNewArrayLambda(LambdaRewriter.java:455)
         *     at org.benf.cfr.reader.bytecode.analysis.opgraph.op4rewriters.LambdaRewriter.rewriteDynamicExpression(LambdaRewriter.java:409)
         *     at org.benf.cfr.reader.bytecode.analysis.opgraph.op4rewriters.LambdaRewriter.rewriteDynamicExpression(LambdaRewriter.java:167)
         *     at org.benf.cfr.reader.bytecode.analysis.opgraph.op4rewriters.LambdaRewriter.rewriteExpression(LambdaRewriter.java:105)
         *     at org.benf.cfr.reader.bytecode.analysis.parse.rewriters.ExpressionRewriterHelper.applyForwards(ExpressionRewriterHelper.java:12)
         *     at org.benf.cfr.reader.bytecode.analysis.parse.expression.StaticFunctionInvokation.applyExpressionRewriterToArgs(StaticFunctionInvokation.java:103)
         *     at org.benf.cfr.reader.bytecode.analysis.parse.expression.StaticFunctionInvokation.applyExpressionRewriter(StaticFunctionInvokation.java:90)
         *     at org.benf.cfr.reader.bytecode.analysis.opgraph.op4rewriters.LambdaRewriter.rewriteExpression(LambdaRewriter.java:103)
         *     at org.benf.cfr.reader.bytecode.analysis.structured.statement.StructuredExpressionStatement.rewriteExpressions(StructuredExpressionStatement.java:70)
         *     at org.benf.cfr.reader.bytecode.analysis.opgraph.op4rewriters.LambdaRewriter.rewrite(LambdaRewriter.java:88)
         *     at org.benf.cfr.reader.bytecode.analysis.opgraph.Op04StructuredStatement.rewriteLambdas(Op04StructuredStatement.java:1137)
         *     at org.benf.cfr.reader.bytecode.CodeAnalyser.getAnalysisInner(CodeAnalyser.java:912)
         *     at org.benf.cfr.reader.bytecode.CodeAnalyser.getAnalysisOrWrapFail(CodeAnalyser.java:278)
         *     at org.benf.cfr.reader.bytecode.CodeAnalyser.getAnalysis(CodeAnalyser.java:201)
         *     at org.benf.cfr.reader.entities.attributes.AttributeCode.analyse(AttributeCode.java:94)
         *     at org.benf.cfr.reader.entities.Method.analyse(Method.java:531)
         *     at org.benf.cfr.reader.entities.ClassFile.analyseMid(ClassFile.java:1055)
         *     at org.benf.cfr.reader.entities.ClassFile.analyseTop(ClassFile.java:942)
         *     at org.benf.cfr.reader.Driver.doJarVersionTypes(Driver.java:257)
         *     at org.benf.cfr.reader.Driver.doJar(Driver.java:139)
         *     at org.benf.cfr.reader.CfrDriverImpl.analyse(CfrDriverImpl.java:76)
         *     at org.benf.cfr.reader.Main.main(Main.java:54)
         */
        throw new IllegalStateException("Decompilation failed");
    }

    private static void checkWallSideFirst(PlayerForm form, String name) {
        Swarm swarm = form.swarm();
        BodyFrame body = form.body();
        if (swarm == null || body == null) {
            return;
        }
        int n = Math.min(swarm.size, body.count);
        int goneCount = 0;
        double all = 0.0;
        double gone = 0.0;
        for (int k = 0; k < n; ++k) {
            all += (double)body.cx[k];
            float dx = swarm.px[k] - body.cx[k];
            float dy = swarm.py[k] - body.cy[k];
            float dz = swarm.pz[k] - body.cz[k];
            if (!(dx * dx + dy * dy + dz * dz > 0.01f)) continue;
            gone += (double)body.cx[k];
            ++goneCount;
        }
        if (goneCount == 0) {
            DevAutoTest.fail("no voxel has left the body yet at the " + name);
            return;
        }
        double lead = gone / (double)goneCount - all / (double)n;
        DevAutoTest.log(String.format("%s: %d voxels gone, %.3f blocks towards the wall from the middle of the body", name, goneCount, lead));
        if (lead < 0.03) {
            DevAutoTest.fail("the squeeze through the " + name + " did not start from the side of the body facing the wall");
        }
    }

    private static void wall(class_310 mc, List<DevAutoTest.Step> steps, String name, int north, String shot, float yaw, class_304 key, IntFunction<String[]> build) {
        String slug = name.replace(' ', '-');
        steps.add(new DevAutoTest.Step(name + " wall", 20, () -> {
            start = base.method_10076(north);
            int x = start.method_10263() + 2;
            int y = start.method_10264();
            int z = start.method_10260();
            DevGame.command(mc, String.format("fill %d %d %d %d %d %d minecraft:air", x - 3, y, z - 3, x + 4, y + 3, z + 3));
            for (String command : (String[])build.apply(z)) {
                DevGame.command(mc, String.format(command, x, y, z - 2, y + 2, z + 2, y + 1));
            }
            DevGame.command(mc, String.format(Locale.ROOT, "tp @s %.1f %d %.1f %.0f 50", (double)start.method_10263() + 0.5, y, (double)z + 0.5, Float.valueOf(yaw)));
        }));
        steps.add(new DevAutoTest.Step(name + " walk into it", 22, () -> key.method_23481(true)));
        steps.add(new DevAutoTest.Step(name + " leaving", 12, () -> {
            Passage through;
            key.method_23481(false);
            DevAutoTest.shot(mc, shot + "a-squeeze-" + slug + "-leaving");
            PlayerForm form = Forms.get(mc.field_1724.method_5628());
            Transfer transfer = form != null ? form.wanted().transfer() : null;
            Passage passage = through = transfer != null ? transfer.passage() : null;
            if (through == null) {
                DevAutoTest.fail("no squeeze through the " + name);
                return;
            }
            DevAutoTest.log(String.format("squeeze through the %s: opening at %.3f %.3f %.3f (depth %.3f), feet to %.2f %.2f %.2f", name, through.x(), through.y(), through.z(), Float.valueOf(through.depth()), transfer.x(), transfer.y(), transfer.z()));
            float[] holes = SeeThrough.holes(mc.field_1687, through.dir().method_10166(), start.method_10263() + 2, mc.field_1724.method_5829(), 0.45);
            DevAutoTest.log("see-through pixels in front of the body: " + String.valueOf(holes == null ? "textures not readable" : Integer.valueOf(holes.length / 3)));
            if (holes == null || holes.length == 0) {
                DevAutoTest.fail("no see-through pixel in the " + name);
            }
            SqueezeSteps.checkWallSideFirst(form, name);
            watchingCamera = true;
            lastCamera = null;
            cameraMaxStep = 0.0;
            firstReach = -1.0;
            shortestReach = Double.MAX_VALUE;
            lastShadow = -1.0f;
            shadowMaxStep = 0.0f;
            shadowMin = 1.0f;
        }));
        steps.add(new DevAutoTest.Step(name + " pouring", 12, () -> DevAutoTest.shot(mc, shot + "b-squeeze-" + slug + "-pouring")));
        steps.add(new DevAutoTest.Step(name + " coming out", 14, () -> DevAutoTest.shot(mc, shot + "c-squeeze-" + slug + "-out")));
        steps.add(new DevAutoTest.Step(name + " recomposed", 25, () -> DevAutoTest.shot(mc, shot + "d-squeeze-" + slug + "-recomposed")));
        steps.add(new DevAutoTest.Step(name + " through", 2, () -> {
            PlayerForm form;
            DevAutoTest.shot(mc, shot + "e-squeeze-" + slug + "-through");
            double past = mc.field_1724.method_23317() - ((double)start.method_10263() + 2.5);
            DevAutoTest.log(String.format("past the %s wall by %.2f blocks, in a wall: %s", name, past, mc.field_1724.method_5757()));
            if (past < 0.3) {
                DevAutoTest.fail("the body did not get through the " + name);
            }
            if (mc.field_1724.method_5757()) {
                DevAutoTest.fail("the player is stuck in the " + name);
            }
            if ((form = Forms.get(mc.field_1724.method_5628())) != null && form.swarm() != null && form.swarm().flying()) {
                DevAutoTest.fail("the squeeze through the " + name + " has not ended");
            }
            watchingCamera = false;
            DevAutoTest.log(String.format("%s: the camera's eyes moved at most %.3f blocks in a tick", name, cameraMaxStep));
            DevAutoTest.log(String.format("%s: the shadow went down to %.2f, changing at most %.2f in a tick, now %.2f", name, Float.valueOf(shadowMin), Float.valueOf(shadowMaxStep), Float.valueOf(lastShadow)));
            DevAutoTest.log(String.format("%s: the third-person camera was %.2f blocks behind at the start, %.2f at the end, %.2f at the closest", name, firstReach, lastReach, shortestReach));
            if (shortestReach < Math.min(firstReach, lastReach) - 0.25) {
                DevAutoTest.fail("the third-person camera zoomed in through the " + name);
            }
            if (shadowMin > 0.05f) {
                DevAutoTest.fail("the shadow did not fade out during the squeeze through the " + name);
            }
            if (shadowMaxStep > 0.5f) {
                DevAutoTest.fail("the shadow jumped during the squeeze through the " + name);
            }
            if (cameraMaxStep > 0.4) {
                DevAutoTest.fail("the camera jumped through the " + name + " instead of gliding");
            }
        }));
    }

    private static /* synthetic */ void lambda$steps$6(class_310 mc) {
        mc.field_1690.field_1894.method_23481(false);
    }

    private static /* synthetic */ String[] lambda$steps$5(int z) {
        return new String[]{"fill %1$d %2$d %3$d %1$d %4$d %5$d minecraft:stone", "fill %1$d %2$d %3$d %1$d %2$d %5$d minecraft:chest[facing=west]"};
    }

    static {
        lastShadow = -1.0f;
        firstReach = -1.0;
    }
}

