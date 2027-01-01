/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_310
 *  net.minecraft.class_5498
 */
package fr.skindeep.client.dev;

import fr.skindeep.client.KeyBindings;
import fr.skindeep.client.dev.DevAutoTest;
import fr.skindeep.client.dev.DevGame;
import fr.skindeep.client.dev.FramePerf;
import fr.skindeep.client.form.Forms;
import fr.skindeep.client.form.PlayerForm;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.nio.file.attribute.FileAttribute;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.class_310;
import net.minecraft.class_5498;

final class PerfSteps {
    private static final int WINDOW = 160;
    private static final int SETTLE = 20;
    private static final int MORPH = 70;
    private static final int ROUNDS = Integer.getInteger("skindeep.perf.rounds", Integer.parseInt(System.getenv().getOrDefault("SKINDEEP_PERF_ROUNDS", "4")));
    private static final String LABEL = System.getenv().getOrDefault("SKINDEEP_PERF_LABEL", "run");
    private static final String[] SIZE = System.getenv().getOrDefault("SKINDEEP_PERF_SIZE", "1920x1080").split("x");
    private static final int WIDTH = Integer.parseInt(SIZE[0]);
    private static final int HEIGHT = Integer.parseInt(SIZE[1]);
    private static boolean swarm;

    private PerfSteps() {
    }

    static List<DevAutoTest.Step> steps(class_310 mc) {
        ArrayList<DevAutoTest.Step> steps = new ArrayList<DevAutoTest.Step>();
        steps.add(new DevAutoTest.Step("perf setup", 40, () -> {
            DevGame.resizeWindow(mc, WIDTH, HEIGHT);
            mc.field_1690.method_42433().method_41748((Object)false);
            mc.field_1690.method_42524().method_41748((Object)260);
            mc.field_1724.method_36456(-90.0f);
            mc.field_1724.method_36457(10.0f);
            DevAutoTest.log("perf: label " + LABEL + ", " + ROUNDS + " rounds of 160 ticks per scene, window " + mc.method_22683().method_4489() + "x" + mc.method_22683().method_4506() + ", render distance " + String.valueOf(mc.field_1690.method_42503().method_41753()));
        }));
        for (int round = 1; round <= ROUNDS; ++round) {
            boolean[] blArray;
            boolean swarmFirst;
            boolean bl = swarmFirst = round % 2 == 0;
            if (swarmFirst) {
                boolean[] blArray2 = new boolean[2];
                blArray2[0] = true;
                blArray = blArray2;
                blArray2[1] = false;
            } else {
                boolean[] blArray3 = new boolean[2];
                blArray3[0] = false;
                blArray = blArray3;
                blArray3[1] = true;
            }
            for (boolean asSwarm : blArray) {
                steps.add(PerfSteps.power(mc, asSwarm));
                String form = asSwarm ? "swarm" : "human";
                PerfSteps.scenes(mc, steps, form, round, asSwarm);
            }
        }
        steps.add(PerfSteps.power(mc, false));
        steps.add(new DevAutoTest.Step("perf end", 0, () -> {
            mc.field_1690.method_42433().method_41748((Object)true);
            mc.field_1690.method_42524().method_41748((Object)120);
            DevAutoTest.log("RESULT: PERF DONE");
            mc.method_1592();
        }));
        return steps;
    }

    private static void scenes(class_310 mc, List<DevAutoTest.Step> steps, String form, int round, boolean asSwarm) {
        PerfSteps.camera(mc, steps, class_5498.field_26665);
        PerfSteps.measure(steps, form + "-f5-idle", round, 1, null, null);
        steps.add(new DevAutoTest.Step("walk forward", 0, () -> mc.field_1690.field_1894.method_23481(true)));
        PerfSteps.measure(steps, form + "-f5-walk", round, 1, () -> {
            mc.field_1690.field_1894.method_23481(false);
            mc.field_1690.field_1881.method_23481(true);
        }, () -> mc.field_1690.field_1881.method_23481(false));
        PerfSteps.camera(mc, steps, class_5498.field_26664);
        PerfSteps.measure(steps, form + "-1p-idle", round, 1, null, null);
        if (asSwarm) {
            PerfSteps.camera(mc, steps, class_5498.field_26665);
            PerfSteps.measure(steps, form + "-f5-idle-x2", round, 2, null, null);
        }
    }

    private static void camera(class_310 mc, List<DevAutoTest.Step> steps, class_5498 type) {
        steps.add(new DevAutoTest.Step("camera " + String.valueOf(type), 20, () -> {
            mc.field_1690.method_31043(type);
            DevGame.hideGui(mc, type != class_5498.field_26664);
            mc.field_1724.method_36456(-90.0f);
            mc.field_1724.method_36457(10.0f);
        }));
    }

    private static void measure(List<DevAutoTest.Step> steps, String scene, int round, int repeat, Runnable halfway, Runnable after) {
        if (halfway == null) {
            steps.add(new DevAutoTest.Step("measure " + scene, 160, () -> FramePerf.start(repeat)));
        } else {
            steps.add(new DevAutoTest.Step("measure " + scene, 80, () -> FramePerf.start(repeat)));
            steps.add(new DevAutoTest.Step("halfway " + scene, 80, halfway));
        }
        steps.add(new DevAutoTest.Step("end " + scene, 0, () -> {
            PerfSteps.report(class_310.method_1551(), scene, round, FramePerf.stopStats());
            if (after != null) {
                after.run();
            }
        }));
    }

    private static DevAutoTest.Step power(class_310 mc, boolean on) {
        return new DevAutoTest.Step(on ? "power on" : "power off", 70, () -> {
            if (swarm != on) {
                DevAutoTest.press(KeyBindings.TOGGLE_FORM);
            }
            swarm = on;
        });
    }

    private static void report(class_310 mc, String scene, int round, FramePerf.Stats s) {
        boolean isSwarm;
        PlayerForm form = Forms.get(mc.field_1724.method_5628());
        boolean bl = isSwarm = form != null && form.hidesModel();
        if (scene.startsWith("swarm") != isSwarm) {
            DevAutoTest.fail("perf: " + scene + " measured in the wrong form");
        }
        DevAutoTest.log(String.format(Locale.ROOT, "PERF label=%s scene=%s round=%d frames=%d avg_ms=%.3f fps=%.1f p50_ms=%.3f p95_ms=%.3f p99_ms=%.3f low1_fps=%.1f sim_ms=%.4f draw_cpu_ms=%.4f pass_cpu_ms=%.4f draw_gpu_ms=%.4f voxels=%d alloc_kb_frame=%.2f gc_count=%d gc_ms=%d", LABEL, scene, round, s.frames(), s.frameMs(), s.fps(), s.p50Ms(), s.p95Ms(), s.p99Ms(), s.low1Fps(), s.simMs(), s.drawCpuMs(), s.passCpuMs(), s.drawGpuMs(), s.voxels(), s.allocKbPerFrame(), s.gcCount(), s.gcMillis()));
        Path dir = mc.field_1697.toPath().resolve("perf").resolve(LABEL);
        StringBuilder csv = new StringBuilder("frame_ms\n");
        for (long t : s.frameNanos()) {
            csv.append(String.format(Locale.ROOT, "%.4f%n", (double)t / 1000000.0));
        }
        try {
            Files.createDirectories(dir, new FileAttribute[0]);
            Files.writeString(dir.resolve(scene + "-r" + round + ".csv"), (CharSequence)csv, new OpenOption[0]);
        }
        catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}

