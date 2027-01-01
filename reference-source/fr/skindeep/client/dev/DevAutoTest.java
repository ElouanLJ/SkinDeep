/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.logging.LogUtils
 *  net.minecraft.class_304
 *  net.minecraft.class_310
 *  net.minecraft.class_3419
 *  net.minecraft.class_3675$class_306
 *  net.minecraft.class_437
 *  net.minecraft.class_442
 *  net.minecraft.class_490
 *  org.slf4j.Logger
 */
package fr.skindeep.client.dev;

import com.mojang.logging.LogUtils;
import fr.skindeep.client.KeyBindings;
import fr.skindeep.client.dev.AbilitySteps;
import fr.skindeep.client.dev.ArmorSteps;
import fr.skindeep.client.dev.BoatWatch;
import fr.skindeep.client.dev.CarrySteps;
import fr.skindeep.client.dev.ClimbSteps;
import fr.skindeep.client.dev.ClimbWatch;
import fr.skindeep.client.dev.DevGame;
import fr.skindeep.client.dev.FallSteps;
import fr.skindeep.client.dev.FilmStrip;
import fr.skindeep.client.dev.FluidSteps;
import fr.skindeep.client.dev.HitSteps;
import fr.skindeep.client.dev.LandingWatch;
import fr.skindeep.client.dev.MobActionSteps;
import fr.skindeep.client.dev.MobPowerSteps;
import fr.skindeep.client.dev.MoveSteps;
import fr.skindeep.client.dev.PerfSteps;
import fr.skindeep.client.dev.ShapeSteps;
import fr.skindeep.client.dev.SkillSteps;
import fr.skindeep.client.dev.SmotherSteps;
import fr.skindeep.client.dev.SqueezeSteps;
import fr.skindeep.client.dev.ToolLookSteps;
import fr.skindeep.client.dev.ToolMixSteps;
import fr.skindeep.client.dev.ToolRuleSteps;
import fr.skindeep.client.dev.ToolSteps;
import fr.skindeep.client.dev.WaterSteps;
import fr.skindeep.client.dev.WingSteps;
import fr.skindeep.client.dev.mc26.TestWorld;
import fr.skindeep.client.form.Forms;
import fr.skindeep.client.form.PlayerForm;
import fr.skindeep.client.gui.AbilityTreeScreen;
import fr.skindeep.client.gui.FormsScreen;
import fr.skindeep.client.gui.SkillTreeScreen;
import java.util.ArrayList;
import net.minecraft.class_304;
import net.minecraft.class_310;
import net.minecraft.class_3419;
import net.minecraft.class_3675;
import net.minecraft.class_437;
import net.minecraft.class_442;
import net.minecraft.class_490;
import org.slf4j.Logger;

public final class DevAutoTest {
    public static final boolean ENABLED = Boolean.getBoolean("skindeep.autotest");
    private static final Logger LOG = LogUtils.getLogger();
    private static boolean muted;
    private static boolean worldCreated;
    private static int stepIndex;
    private static int wait;
    private static int maxParticles;
    private static int failures;
    private static final String FROM;
    private static final String UNTIL;
    private static Step[] stepList;
    private static final boolean PERF;
    private static boolean partial;

    private DevAutoTest() {
    }

    public static void tick() {
        if (!ENABLED) {
            return;
        }
        class_310 mc = class_310.method_1551();
        if (!muted) {
            mc.field_1690.method_45578(class_3419.field_15250).method_41748((Object)0.0);
            muted = true;
        }
        if (!worldCreated) {
            if (DevGame.screen(mc) instanceof class_442) {
                DevAutoTest.createWorld(mc);
            }
            return;
        }
        if (mc.field_1724 == null || mc.field_1687 == null) {
            return;
        }
        class_437 open = DevGame.screen(mc);
        if (!(open == null || open instanceof AbilityTreeScreen || open instanceof SkillTreeScreen || open instanceof FormsScreen || open instanceof class_490)) {
            return;
        }
        DevAutoTest.trackParticles(mc);
        LandingWatch.trackLanding(mc);
        LandingWatch.trackGround(mc);
        BoatWatch.trackDisc(mc);
        BoatWatch.trackEyes(mc);
        BoatWatch.trackMount(mc);
        SqueezeSteps.trackCamera(mc);
        MoveSteps.trackTransfer(mc);
        ClimbWatch.track(mc);
        HitSteps.track(mc);
        ToolLookSteps.track(mc);
        ToolMixSteps.track(mc);
        WingSteps.track(mc);
        CarrySteps.track(mc);
        ToolRuleSteps.track(mc);
        SmotherSteps.track(mc);
        ToolSteps.track(mc);
        if (wait > 0) {
            --wait;
            return;
        }
        Step[] steps = DevAutoTest.steps(mc);
        if (++stepIndex >= steps.length) {
            return;
        }
        Step step = steps[stepIndex];
        DevAutoTest.log("step \"" + step.name() + "\" (" + DevAutoTest.describe(mc) + ", fps " + mc.method_47599() + ")");
        step.action().run();
        wait = step.waitAfter();
    }

    private static Step[] steps(class_310 mc) {
        if (stepList == null) {
            if (PERF) {
                ArrayList<Step> list = new ArrayList<Step>();
                list.add(DevAutoTest.allSteps(mc)[0]);
                list.addAll(PerfSteps.steps(mc));
                stepList = list.toArray(new Step[0]);
            } else {
                Step[] stepArray = stepList = FROM.isEmpty() ? DevAutoTest.allSteps(mc) : DevAutoTest.fromStep(mc, DevAutoTest.allSteps(mc));
                if (!UNTIL.isEmpty()) {
                    stepList = DevAutoTest.untilStep(stepList);
                }
            }
        }
        return stepList;
    }

    private static Step[] fromStep(class_310 mc, Step[] all) {
        ArrayList<Step> list = new ArrayList<Step>();
        list.add(all[0]);
        list.add(new Step("activation", 40, () -> DevAutoTest.press(KeyBindings.TOGGLE_FORM)));
        boolean found = false;
        for (Step step : all) {
            if (!(found |= step.name().equals(FROM))) continue;
            list.add(step);
        }
        if (!found) {
            DevAutoTest.fail("no step named " + FROM);
        }
        partial = true;
        return list.toArray(new Step[0]);
    }

    private static Step[] untilStep(Step[] steps) {
        ArrayList<Step> list = new ArrayList<Step>();
        boolean found = false;
        for (Step step : steps) {
            if (step.name().equals(UNTIL)) {
                found = true;
                break;
            }
            list.add(step);
        }
        if (!found) {
            DevAutoTest.fail("no step named " + UNTIL);
        }
        list.add(steps[steps.length - 1]);
        partial = true;
        return list.toArray(new Step[0]);
    }

    private static Step[] allSteps(class_310 mc) {
        ArrayList<Step> all = new ArrayList<Step>();
        all.addAll(MoveSteps.steps(mc));
        all.addAll(ShapeSteps.trunk(mc));
        all.addAll(ShapeSteps.mobs(mc));
        all.addAll(MobPowerSteps.steps(mc));
        all.addAll(MobActionSteps.steps(mc));
        all.addAll(SmotherSteps.steps(mc));
        all.addAll(FallSteps.steps(mc));
        all.addAll(ShapeSteps.trapdoor(mc));
        all.addAll(ArmorSteps.steps(mc));
        all.addAll(FluidSteps.steps(mc));
        all.addAll(WaterSteps.steps(mc));
        all.addAll(SqueezeSteps.steps(mc));
        all.addAll(ClimbSteps.steps(mc));
        all.addAll(HitSteps.steps(mc));
        all.addAll(ToolLookSteps.steps(mc));
        all.addAll(ToolMixSteps.steps(mc));
        all.addAll(WingSteps.steps(mc));
        all.addAll(AbilitySteps.steps(mc));
        all.addAll(SkillSteps.steps(mc));
        all.addAll(CarrySteps.steps(mc));
        all.addAll(ToolRuleSteps.steps(mc));
        all.addAll(ToolSteps.steps(mc));
        all.add(new Step("end", 0, () -> {
            DevAutoTest.log("max particles: " + maxParticles + ", arm voxels: " + MoveSteps.armVoxels);
            boolean ok = maxParticles > 0 && (MoveSteps.armVoxels > 0 || partial) && failures == 0;
            DevAutoTest.log(ok ? "RESULT: OK" : "RESULT: FAILED (body or arm swarm missing)");
            FilmStrip.finish();
            mc.method_1592();
        }));
        return all.toArray(new Step[0]);
    }

    private static void createWorld(class_310 mc) {
        worldCreated = true;
        mc.field_1690.field_1837 = false;
        String name = "skindeep-autotest-" + System.currentTimeMillis();
        DevAutoTest.log("creating world " + name);
        TestWorld.create(mc, name);
    }

    static void press(class_304 key) {
        class_304.method_1420((class_3675.class_306)KeyBindings.boundKey(key));
    }

    static void shot(class_310 mc, String name) {
        DevGame.shot(mc, "skindeep-" + name + ".png");
    }

    private static void trackParticles(class_310 mc) {
        PlayerForm form = Forms.get(mc.field_1724.method_5628());
        if (form != null && form.swarm() != null) {
            maxParticles = Math.max(maxParticles, form.swarm().size);
        }
    }

    static void fail(String message) {
        ++failures;
        LOG.error("[AUTOTEST] FAILED {}", (Object)message);
    }

    private static String describe(class_310 mc) {
        PlayerForm form = Forms.get(mc.field_1724.method_5628());
        if (form == null) {
            return "no form";
        }
        return String.valueOf((Object)form.phase()) + ", voxels " + (form.swarm() != null ? form.swarm().size : 0) + ", position " + mc.field_1724.method_24515().method_23854();
    }

    static void log(String message) {
        LOG.info("[AUTOTEST] {}", (Object)message);
    }

    static {
        stepIndex = -1;
        FROM = System.getenv().getOrDefault("SKINDEEP_AUTOTEST_FROM", "");
        UNTIL = System.getenv().getOrDefault("SKINDEEP_AUTOTEST_UNTIL", "");
        PERF = "1".equals(System.getenv("SKINDEEP_AUTOTEST_PERF"));
    }

    record Step(String name, int waitAfter, Runnable action) {
    }
}

