/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_11659
 *  net.minecraft.class_1268
 *  net.minecraft.class_1282
 *  net.minecraft.class_1297
 *  net.minecraft.class_1306
 *  net.minecraft.class_1309
 *  net.minecraft.class_1657
 *  net.minecraft.class_2382
 *  net.minecraft.class_239
 *  net.minecraft.class_243
 *  net.minecraft.class_310
 *  net.minecraft.class_3532
 *  net.minecraft.class_3966
 *  net.minecraft.class_4184
 *  net.minecraft.class_4587
 *  net.minecraft.class_4587$class_4665
 *  net.minecraft.class_638
 *  net.minecraft.class_742
 *  org.jetbrains.annotations.Nullable
 *  org.joml.Matrix4f
 */
package fr.skindeep.client;

import fr.skindeep.client.ability.ClientAbilities;
import fr.skindeep.client.dev.DevAutoTest;
import fr.skindeep.client.dev.FramePerf;
import fr.skindeep.client.form.AscensionStages;
import fr.skindeep.client.form.CameraGlide;
import fr.skindeep.client.form.CarriedBlocks;
import fr.skindeep.client.form.FirstPersonArms;
import fr.skindeep.client.form.FirstPersonCube;
import fr.skindeep.client.form.Forms;
import fr.skindeep.client.form.PlayerForm;
import fr.skindeep.client.power.BlockCarrier;
import fr.skindeep.client.power.BoatRide;
import fr.skindeep.client.power.LocalPower;
import fr.skindeep.client.render.DisguiseBlockRenderer;
import fr.skindeep.client.render.DrawTarget;
import fr.skindeep.client.render.HaloRenderer;
import fr.skindeep.client.render.HeavenScene;
import fr.skindeep.client.render.ShadowPass;
import fr.skindeep.client.render.SwarmRenderer;
import fr.skindeep.client.render.TerrainOverlay;
import fr.skindeep.client.render.WorldView;
import fr.skindeep.client.render.mc26.HeavenSky;
import fr.skindeep.client.render.mc26.SubmittedTarget;
import fr.skindeep.client.render.mc26.TargetPool;
import fr.skindeep.client.swarm.BodyCapture;
import fr.skindeep.client.swarm.SkinPixels;
import fr.skindeep.client.swarm.mc26.ModelDraw;
import net.minecraft.class_11659;
import net.minecraft.class_1268;
import net.minecraft.class_1282;
import net.minecraft.class_1297;
import net.minecraft.class_1306;
import net.minecraft.class_1309;
import net.minecraft.class_1657;
import net.minecraft.class_2382;
import net.minecraft.class_239;
import net.minecraft.class_243;
import net.minecraft.class_310;
import net.minecraft.class_3532;
import net.minecraft.class_3966;
import net.minecraft.class_4184;
import net.minecraft.class_4587;
import net.minecraft.class_638;
import net.minecraft.class_742;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;

public final class ClientEvents {
    private static final SwarmRenderer RENDERER = new SwarmRenderer();
    private static final DisguiseBlockRenderer BLOCK_RENDERER = new DisguiseBlockRenderer();
    private static final HaloRenderer HALO = new HaloRenderer();
    private static final HeavenScene HEAVEN = new HeavenScene();
    private static final float[] HEAD_LAG = new float[3];
    private static final double CAMERA_CLEARANCE = 0.9;
    private static final double CLIMB_CAMERA_CLEARANCE = 1.2;
    private static boolean inWorldEntityPass;
    private static final SubmittedTarget WORLD;
    private static final TargetPool HANDS;
    private static final TargetPool SHADOWS;
    private static boolean heldItemsOnly;

    private ClientEvents() {
    }

    public static void onClientTickStart() {
        LocalPower.tick(class_310.method_1551());
    }

    public static void onClientTickEnd() {
        class_638 level = class_310.method_1551().field_1687;
        BoatRide.afterTick(class_310.method_1551());
        if (level != null) {
            Forms.tick(level);
        }
        DevAutoTest.tick();
    }

    public static void onWorldRenderStart() {
        inWorldEntityPass = true;
        SHADOWS.begin();
    }

    public static void onWorldEntitiesSubmitted(class_11659 collector, class_4587 poseStack) {
        inWorldEntityPass = false;
        class_310 mc = class_310.method_1551();
        WorldView.begin(null);
        WORLD.begin();
        HANDS.begin();
        ClientEvents.drawWorld(mc.field_1773.method_19418(), mc.method_61966().method_60637(false), WORLD);
        WORLD.submit(collector, poseStack);
    }

    private static void drawWorld(class_4184 camera, float partialTick, DrawTarget target) {
        PlayerForm own;
        class_310 mc = class_310.method_1551();
        TerrainOverlay.frame(mc.field_1687);
        HEAVEN.clear();
        if (mc.field_1687 == null) {
            return;
        }
        long frameStart = System.nanoTime();
        Forms.frame(mc.field_1687, partialTick, (player, form) -> {
            boolean climbing;
            AscensionStages ascension = form.ascension();
            if (ascension.active()) {
                float yaw = class_3532.method_17821((float)partialTick, (float)player.field_6220, (float)player.field_6283);
                form.headLag(HEAD_LAG);
                double hx = form.anchorX() + (double)HEAD_LAG[0];
                double hy = form.anchorY() + (double)HEAD_LAG[1];
                double hz = form.anchorZ() + (double)HEAD_LAG[2];
                HALO.draw(ascension, hx, hy, hz, yaw, camera.method_71156(), Forms.clock(), target);
                HEAVEN.offer(ascension, hx, hy + (double)ascension.lift() + (double)2.2f, hz, camera.method_71156(), Forms.clock());
            }
            if (form.isSolidBlock() && form.fluidSurface() != null) {
                BLOCK_RENDERER.drawFluid(form.fluidSurface(), player.method_5628(), form.disguise().pos(), camera.method_71156(), target);
                return;
            }
            boolean bl = climbing = form.climbBlend() > 0.5f;
            if (player == camera.method_19331() && (!camera.method_19333() || ClientEvents.cameraInsideCube(camera, form) || ClientEvents.cameraOnClimber(camera, player, form))) {
                if (!camera.method_19333() || climbing) {
                    RENDERER.drawFirstPersonSplash((class_742)player, (PlayerForm)form, camera.method_71156(), partialTick, target);
                }
                return;
            }
            if (form.isSolidBlock()) {
                BLOCK_RENDERER.draw(form.disguise(), camera.method_71156(), target);
                return;
            }
            FramePerf.beginDraw();
            for (int i = 0; i < FramePerf.drawRepeat; ++i) {
                RENDERER.draw((class_742)player, (PlayerForm)form, camera.method_71156(), partialTick, target);
            }
            FramePerf.endDraw(FramePerf.drawRepeat * form.drawFrame().count);
        });
        FramePerf.onFrame(System.nanoTime() - frameStart);
        CarriedBlocks.frame(mc.field_1687, partialTick, Forms.clock(), carry -> {
            if (carry.swarm() == null) {
                return;
            }
            RENDERER.drawCarried(carry.swarm(), carry.light(), camera.method_71156(), target, false);
        });
        BlockCarrier.Preview aimed = LocalPower.carryPreview(mc);
        if (aimed != null) {
            RENDERER.drawBlockPreview(aimed.skin(), aimed.allowed(), class_243.method_24953((class_2382)aimed.pos()).method_1020(camera.method_71156()), target);
        }
        class_243 ghost = LocalPower.transferPreview(mc, partialTick);
        PlayerForm playerForm = own = mc.field_1724 != null ? Forms.get(mc.field_1724.method_5628()) : null;
        if (ghost != null && own != null) {
            RENDERER.drawGhost(own.body(), own.skin(), ghost.method_1020(camera.method_71156()), target);
        }
    }

    public static void onLevelRendered(class_243 eye, Matrix4f modelView, Matrix4f projection) {
        if (!HEAVEN.present()) {
            return;
        }
        HeavenSky.draw(HEAVEN, eye.field_1352, eye.field_1351, eye.field_1350, modelView, projection);
    }

    private static boolean cameraOnClimber(class_4184 camera, class_742 player, PlayerForm form) {
        double dz;
        double dy;
        if (form.climbBlend() <= 0.5f) {
            return false;
        }
        class_243 eye = camera.method_71156();
        double dx = eye.field_1352 - form.anchorX();
        return dx * dx + (dy = eye.field_1351 - (form.anchorY() + (double)player.method_5751())) * dy + (dz = eye.field_1350 - form.anchorZ()) * dz < 1.44;
    }

    private static boolean cameraInsideCube(class_4184 camera, PlayerForm form) {
        double dz;
        double dy;
        if (form.cubeBlend() < 0.5f) {
            return false;
        }
        class_243 eye = camera.method_71156();
        double dx = eye.field_1352 - form.anchorX();
        return dx * dx + (dy = eye.field_1351 - (form.anchorY() + (double)0.45f)) * dy + (dz = eye.field_1350 - form.anchorZ()) * dz < 0.81;
    }

    private static boolean hiddenFromViewer(@Nullable class_1297 player) {
        class_310 mc = class_310.method_1551();
        return player != null && mc.field_1724 != null && player.method_5756((class_1657)mc.field_1724);
    }

    @Nullable
    private static PlayerForm replacingForm(int playerId) {
        if (BodyCapture.isCapturing() || !inWorldEntityPass && !ShadowPass.active()) {
            return null;
        }
        PlayerForm form = Forms.get(playerId);
        return form != null && form.hidesModel() ? form : null;
    }

    public static boolean onSubmitPlayer(int playerId, class_4587 poseStack, class_11659 collector, int light) {
        class_1297 class_12972;
        PlayerForm form = ClientEvents.replacingForm(playerId);
        if (form == null) {
            return false;
        }
        float partialTick = class_310.method_1551().method_61966().method_60637(false);
        if (form.isMobSolid() && !ClientEvents.hiddenFromViewer(class_310.method_1551().field_1687 != null ? class_310.method_1551().field_1687.method_8469(playerId) : null)) {
            ModelDraw.inWorld((class_1297)form.mobLook().mimic(), partialTick, poseStack, collector, light);
        }
        if (ShadowPass.active() && class_310.method_1551().field_1687 != null && (class_12972 = class_310.method_1551().field_1687.method_8469(playerId)) instanceof class_742) {
            class_742 player = (class_742)class_12972;
            SubmittedTarget target = SHADOWS.next();
            ClientEvents.drawShadowStandIn(player, form, poseStack, partialTick, target);
            target.submit(collector, poseStack);
        }
        return !ClientEvents.heldItemsOnly(form);
    }

    public static float playerShadowRadius(int playerId, float radius) {
        PlayerForm form = Forms.get(playerId);
        return form != null ? form.shadowRadius(radius) : radius;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private static void drawShadowStandIn(class_742 player, PlayerForm form, class_4587 poseStack, float partialTick, DrawTarget target) {
        ShadowPass.countStandIn();
        class_243 origin = new class_243(form.anchorX(), form.anchorY(), form.anchorZ());
        class_4587.class_4665 world = WorldView.beginEntity(poseStack.method_23760());
        try {
            if (form.isSolidBlock()) {
                if (form.fluidSurface() == null) {
                    BLOCK_RENDERER.draw(form.disguise(), origin, target);
                }
            } else {
                RENDERER.draw(player, form, origin, partialTick, target);
            }
        }
        finally {
            WorldView.end(world);
        }
    }

    private static boolean heldItemsOnly(PlayerForm form) {
        heldItemsOnly = form.showsHeldItems();
        return heldItemsOnly;
    }

    public static boolean drawsHeldItemsOnly() {
        return heldItemsOnly;
    }

    public static void onPlayerDrawn() {
        heldItemsOnly = false;
    }

    public static boolean onUseKey() {
        class_3966 hit;
        boolean sneaking;
        class_310 mc = class_310.method_1551();
        if (LocalPower.blownApart()) {
            return true;
        }
        if (LocalPower.useCarry(mc)) {
            return true;
        }
        boolean bl = sneaking = mc.field_1724 != null && mc.field_1724.method_5715();
        if (!sneaking && LocalPower.tryMobPower(mc)) {
            return true;
        }
        class_239 class_2392 = mc.field_1765;
        if (class_2392 instanceof class_3966 && LocalPower.tryImitate(mc, (hit = (class_3966)class_2392).method_17782())) {
            return true;
        }
        if (LocalPower.tryMobPower(mc)) {
            return true;
        }
        return LocalPower.tryBoatFromWater(mc);
    }

    public static class_243 onCameraEyes(class_1297 entity, double x, double y, double z) {
        class_310 mc = class_310.method_1551();
        if (entity != mc.field_1724) {
            return new class_243(x, y, z);
        }
        PlayerForm form = Forms.get(entity.method_5628());
        class_243 shift = form != null ? form.cameraShift(new class_243(x, y - (double)entity.method_5751(), z)) : null;
        return shift != null ? new class_243(x + shift.field_1352, y + shift.field_1351, z + shift.field_1350) : new class_243(x, y, z);
    }

    @Nullable
    public static CameraGlide cameraGlide(class_1297 entity) {
        if (entity != class_310.method_1551().field_1724) {
            return null;
        }
        PlayerForm form = Forms.get(entity.method_5628());
        return form != null ? form.cameraGlide() : null;
    }

    public static boolean onAttackKey() {
        class_310 mc = class_310.method_1551();
        if (LocalPower.blownApart() || LocalPower.letGoOnAttack(mc) || LocalPower.cancelTransferAim() || LocalPower.cancelCarry(mc)) {
            return true;
        }
        LocalPower.onAttack(mc);
        return false;
    }

    public static boolean onWheel(int notches) {
        return LocalPower.onWheel(class_310.method_1551(), notches);
    }

    public static boolean onMovementInput() {
        return LocalPower.inputFrozen();
    }

    public static boolean onSneakInput() {
        return LocalPower.ascending() || LocalPower.smothering() >= 0;
    }

    public static boolean onRenderArm(class_742 player, class_1306 side, class_4587 poseStack, DrawTarget target, int light) {
        if (BodyCapture.isCapturing()) {
            return false;
        }
        FirstPersonArms.ArmSwarm arm = FirstPersonArms.update(player, side);
        if (arm == null) {
            return false;
        }
        RENDERER.drawArm(arm.swarm(), arm.body(), arm.skin(), null, light, poseStack.method_23760(), target);
        return true;
    }

    public static boolean onRenderHand(class_1268 hand, class_4587 poseStack, DrawTarget target, int light) {
        class_310 mc = class_310.method_1551();
        if (mc.field_1724 == null) {
            return false;
        }
        PlayerForm form = Forms.get(mc.field_1724.method_5628());
        if (form != null && form.hidesModel() && form.armVisibility() <= 0.0f) {
            return true;
        }
        boolean hide = FirstPersonCube.hidesHands(form);
        if (hand != class_1268.field_5808) {
            return hide;
        }
        FirstPersonCube.View view = FirstPersonCube.update((class_742)mc.field_1724, form);
        if (view != null) {
            RENDERER.drawArm(view.swarm(), view.frame(), view.skin(), view.disguise(), light, poseStack.method_23760(), target);
        }
        return hide;
    }

    public static boolean onRenderArm(class_742 player, class_1306 side, class_4587 poseStack, class_11659 collector, int light) {
        SubmittedTarget target = HANDS.next();
        boolean replaced = ClientEvents.onRenderArm(player, side, poseStack, target, light);
        target.submit(collector, poseStack);
        return replaced;
    }

    public static boolean onRenderHand(class_1268 hand, class_4587 poseStack, class_11659 collector, int light) {
        SubmittedTarget target = HANDS.next();
        boolean hidden = ClientEvents.onRenderHand(hand, poseStack, target, light);
        target.submit(collector, poseStack);
        return hidden;
    }

    public static void onDamaged(class_1309 victim, class_1282 source) {
        if (!(victim instanceof class_742)) {
            return;
        }
        class_742 player = (class_742)victim;
        PlayerForm form = Forms.get(player.method_5628());
        if (form != null) {
            form.onDamaged(player, source);
        }
    }

    public static void onExplosion(double x, double y, double z) {
        class_310 mc = class_310.method_1551();
        LocalPower.onExplosion(mc, new class_243(x, y, z));
        if (mc.field_1687 != null) {
            Forms.onExplosion(mc.field_1687, x, y, z);
        }
    }

    public static boolean hidesRocketParticles(@Nullable class_1309 boosted) {
        if (!(boosted instanceof class_742)) {
            return false;
        }
        class_742 player = (class_742)boosted;
        PlayerForm form = Forms.get(player.method_5628());
        return form != null && form.isVisible();
    }

    public static void onLoggingOut() {
        Forms.clear();
        TerrainOverlay.clear();
        FirstPersonArms.clear();
        FirstPersonCube.clear();
        LocalPower.reset();
        SkinPixels.clear();
        ClientAbilities.reset();
    }

    static {
        WORLD = new SubmittedTarget();
        HANDS = new TargetPool();
        SHADOWS = new TargetPool();
    }
}

