/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1299
 *  net.minecraft.class_1309
 *  net.minecraft.class_1542
 *  net.minecraft.class_1657
 *  net.minecraft.class_2338
 *  net.minecraft.class_238
 *  net.minecraft.class_2382
 *  net.minecraft.class_239
 *  net.minecraft.class_243
 *  net.minecraft.class_304
 *  net.minecraft.class_310
 *  net.minecraft.class_3532
 *  net.minecraft.class_3965
 *  net.minecraft.class_3966
 *  net.minecraft.class_5498
 *  org.jetbrains.annotations.Nullable
 */
package fr.skindeep.client.dev;

import fr.skindeep.client.KeyBindings;
import fr.skindeep.client.dev.DevAutoTest;
import fr.skindeep.client.dev.DevGame;
import fr.skindeep.client.dev.FilmStrip;
import fr.skindeep.client.form.FirstPersonArms;
import fr.skindeep.client.form.Forms;
import fr.skindeep.client.form.PlayerForm;
import fr.skindeep.client.swarm.Swarm;
import fr.skindeep.network.PowerState;
import fr.skindeep.power.ArmTool;
import fr.skindeep.server.ServerPowerStates;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.minecraft.class_1299;
import net.minecraft.class_1309;
import net.minecraft.class_1542;
import net.minecraft.class_1657;
import net.minecraft.class_2338;
import net.minecraft.class_238;
import net.minecraft.class_2382;
import net.minecraft.class_239;
import net.minecraft.class_243;
import net.minecraft.class_304;
import net.minecraft.class_310;
import net.minecraft.class_3532;
import net.minecraft.class_3965;
import net.minecraft.class_3966;
import net.minecraft.class_5498;
import org.jetbrains.annotations.Nullable;

final class ToolSteps {
    private static final int MAX_TICKS = 6;
    private static final int TURN_TICKS = 4;
    private static final int MAX_FIST_TICKS = 20;
    private static final float FILM_MS = 33.0f;
    private static final float FILM_SECONDS = 1.6f;
    private static final int FILM_TICKS = 34;
    private static final int MAX_MINING_TICKS = 14;
    private static class_2338 base = class_2338.field_10980;
    private static boolean holdingView;
    @Nullable
    private static class_243 aim;
    private static float aimYaw;
    private static float aimPitch;
    private static int turning;
    private static final List<class_304> HELD;
    private static ArmTool expected;
    private static int ticksOnTarget;
    private static int clientTicks;
    private static int serverTicks;
    private static final Map<ArmTool, Integer> SEEN;
    @Nullable
    private static class_2338 mining;
    private static int miningTicks;
    private static boolean mined;
    private static int bodyVoxels;
    private static int armVoxelsBefore;
    private static float huskHealth;
    private static final int STRIP = 12;
    private static final String LITTLE = "attributes:[{id:\"minecraft:scale\",base:0.3d}]";
    private static final String TOOL_KEY = "key.skindeep.tool_arm";

    private ToolSteps() {
    }

    static List<DevAutoTest.Step> steps(class_310 mc) {
        ArrayList<DevAutoTest.Step> steps = new ArrayList<DevAutoTest.Step>();
        ToolSteps.firstPerson(mc, steps);
        ToolSteps.thirdPerson(mc, steps);
        ToolSteps.fight(mc, steps);
        ToolSteps.interrupts(mc, steps);
        ToolSteps.sprint(mc, steps);
        steps.add(new DevAutoTest.Step("tools end", 10, () -> {
            ToolSteps.release(mc);
            holdingView = false;
            DevGame.command(mc, "clear @s");
            DevGame.command(mc, "difficulty peaceful");
            DevGame.command(mc, "gamemode creative");
            ToolSteps.view(mc, class_5498.field_26664);
        }));
        return steps;
    }

    private static void firstPerson(class_310 mc, List<DevAutoTest.Step> steps) {
        String name = "tools first person";
        ToolSteps.setUp(mc, steps, name, "fp", class_5498.field_26664, () -> ToolSteps.targets(mc));
        for (Target target : Target.values()) {
            ToolSteps.aimAt(mc, steps, name, "fp-aim-" + target.label(), target, FilmStrip.Region.ARM);
        }
        ToolSteps.away(mc, steps, name, "fp-aim-away", FilmStrip.Region.ARM);
        for (Target target : Target.values()) {
            ToolSteps.mine(mc, steps, name, "fp-mine-" + target.label(), target, FilmStrip.Region.ARM);
        }
        ToolSteps.tearDown(mc, steps, name, "fp", FilmStrip.Region.ARM);
    }

    private static void thirdPerson(class_310 mc, List<DevAutoTest.Step> steps) {
        String name = "tools third person";
        ToolSteps.setUp(mc, steps, name, "f5", class_5498.field_26665, () -> ToolSteps.targets(mc));
        for (Target target : Target.values()) {
            ToolSteps.aimAt(mc, steps, name, "f5-aim-" + target.label(), target, FilmStrip.Region.BODY);
        }
        ToolSteps.away(mc, steps, name, "f5-aim-away", FilmStrip.Region.BODY);
        steps.add(new DevAutoTest.Step(name + " front", 10, () -> ToolSteps.view(mc, class_5498.field_26666)));
        for (Target target : new Target[]{Target.LOG, Target.STONE, Target.DIRT, Target.LEAVES}) {
            ToolSteps.aimAt(mc, steps, name, "f5-front-" + target.label(), target, FilmStrip.Region.BODY);
        }
        ToolSteps.away(mc, steps, name, "f5-front-away", FilmStrip.Region.BODY);
        ToolSteps.mine(mc, steps, name, "f5-front-mine-log", Target.LOG, FilmStrip.Region.BODY);
        steps.add(new DevAutoTest.Step(name + " back again", 10, () -> ToolSteps.view(mc, class_5498.field_26665)));
        ToolSteps.mine(mc, steps, name, "f5-mine-stone", Target.STONE, FilmStrip.Region.BODY);
        ToolSteps.tearDown(mc, steps, name, "f5", FilmStrip.Region.BODY);
    }

    private static void fight(class_310 mc, List<DevAutoTest.Step> steps) {
        String name = "tools fight";
        ToolSteps.setUp(mc, steps, name, "fight", class_5498.field_26664, () -> DevGame.command(mc, "difficulty easy"));
        ToolSteps.husk(mc, steps, name, "fight-aim", false, FilmStrip.Region.ARM);
        ToolSteps.hit(mc, steps, name, "fight-hit-1", FilmStrip.Region.ARM);
        ToolSteps.hit(mc, steps, name, "fight-hit-2", FilmStrip.Region.ARM);
        steps.add(new DevAutoTest.Step(name + " from behind", 5, () -> ToolSteps.view(mc, class_5498.field_26665)));
        ToolSteps.hit(mc, steps, name, "fight-hit-3-f5", FilmStrip.Region.BODY);
        steps.add(new DevAutoTest.Step(name + " husk gone", 34, () -> {
            DevGame.command(mc, "kill @e[type=minecraft:husk]");
            ToolSteps.expect(ArmTool.FIST);
            ToolSteps.film("fight-husk-gone", FilmStrip.Region.BODY);
        }));
        steps.add(new DevAutoTest.Step(name + " husk gone checks", 2, () -> ToolSteps.check("husk gone", 30)));
        steps.add(new DevAutoTest.Step(name + " from the front", 5, () -> ToolSteps.view(mc, class_5498.field_26666)));
        ToolSteps.husk(mc, steps, name, "fight-front-aim", true, FilmStrip.Region.BODY);
        ToolSteps.hit(mc, steps, name, "fight-front-hit", FilmStrip.Region.BODY);
        steps.add(new DevAutoTest.Step(name + " husks out", 30, () -> {
            DevGame.command(mc, "kill @e[type=minecraft:husk]");
            ToolSteps.view(mc, class_5498.field_26664);
        }));
        ToolSteps.tearDown(mc, steps, name, "fight", FilmStrip.Region.ARM);
    }

    private static void interrupts(class_310 mc, List<DevAutoTest.Step> steps) {
        String name = "tools interrupts";
        ToolSteps.setUp(mc, steps, name, "interrupt", class_5498.field_26665, () -> ToolSteps.targets(mc));
        ToolSteps.interrupt(mc, steps, name, "power-off", ArmTool.OFF, 50, () -> DevAutoTest.press(KeyBindings.TOGGLE_FORM), () -> DevAutoTest.press(KeyBindings.TOGGLE_FORM));
        ToolSteps.interrupt(mc, steps, name, "cube", ArmTool.OFF, 30, () -> ToolSteps.hold(mc.field_1690.field_1832), () -> ToolSteps.letGo(mc.field_1690.field_1832));
        ToolSteps.interrupt(mc, steps, name, "item", ArmTool.OFF, 30, () -> DevGame.command(mc, "item replace entity @s weapon.mainhand with minecraft:diamond_sword"), () -> DevGame.command(mc, "clear @s"));
        ToolSteps.interrupt(mc, steps, name, "hotbar", ArmTool.OFF, 30, () -> {
            DevGame.command(mc, "item replace entity @s hotbar.1 with minecraft:stone");
            DevAutoTest.press(mc.field_1690.field_1852[1]);
        }, () -> {
            DevAutoTest.press(mc.field_1690.field_1852[0]);
            DevGame.command(mc, "clear @s");
        });
        ToolSteps.interrupt(mc, steps, name, "glance", ArmTool.AXE, 6, () -> ToolSteps.lookAway(), () -> ToolSteps.lookAt(Target.LOG.face()));
        ToolSteps.interrupt(mc, steps, name, "away", ArmTool.FIST, 24, () -> ToolSteps.lookAway(), () -> ToolSteps.lookAt(Target.LOG.face()));
        ToolSteps.interrupt(mc, steps, name, "chestplate", ArmTool.AXE, 30, () -> DevGame.command(mc, "item replace entity @s armor.chest with minecraft:diamond_chestplate"), () -> DevGame.command(mc, "item replace entity @s armor.chest with minecraft:air"));
        ToolSteps.tearDown(mc, steps, name, "interrupt", FilmStrip.Region.BODY);
    }

    private static void sprint(class_310 mc, List<DevAutoTest.Step> steps) {
        String name = "tools sprint";
        ToolSteps.setUp(mc, steps, name, "sprint", class_5498.field_26664, () -> {
            String[] strips = new String[]{"dirt", "stone", "oak_log", "stone"};
            for (int i = 0; i < strips.length; ++i) {
                DevGame.command(mc, ToolSteps.fill(base.method_10069(-3, -1, i * 12), base.method_10069(3, -1, i * 12 + 12 - 1), strips[i]));
            }
        });
        ToolSteps.run(mc, steps, name, "sprint-fp", class_5498.field_26664, FilmStrip.Region.ALL);
        ToolSteps.run(mc, steps, name, "sprint-f5", class_5498.field_26665, FilmStrip.Region.BODY);
        steps.add(new DevAutoTest.Step(name + " stopped", 10, () -> ToolSteps.view(mc, class_5498.field_26664)));
        ToolSteps.tearDown(mc, steps, name, "sprint", FilmStrip.Region.ARM);
    }

    private static void setUp(class_310 mc, List<DevAutoTest.Step> steps, String name, String film, class_5498 camera, Runnable scene) {
        steps.add(new DevAutoTest.Step(name, 40, () -> {
            DevGame.command(mc, "clear @s");
            DevGame.command(mc, "gamemode creative");
            ToolSteps.view(mc, camera);
            class_2338 at = mc.field_1724.method_24515();
            base = new class_2338(at.method_10263(), at.method_10264(), at.method_10260() + 160);
            ToolSteps.toStart(mc);
        }));
        steps.add(new DevAutoTest.Step(name + " scene", 40, () -> {
            for (int z = -8; z < 56; z += 16) {
                DevGame.command(mc, ToolSteps.fill(base.method_10069(-8, 0, z), base.method_10069(8, 8, z + 15), "air"));
            }
            DevGame.command(mc, "skindeep skilltree false");
            DevGame.command(mc, "difficulty peaceful");
            scene.run();
            ToolSteps.toStart(mc);
            ToolSteps.lookAway();
            DevGame.command(mc, "gamemode survival");
            PlayerForm form = Forms.get(mc.field_1724.method_5628());
            if (form == null || !form.wanted().swarm()) {
                DevAutoTest.press(KeyBindings.TOGGLE_FORM);
            }
        }));
        steps.add(new DevAutoTest.Step(name + " key", 10, () -> {
            Swarm swarm = ToolSteps.swarm(mc);
            bodyVoxels = swarm != null ? swarm.size : 0;
            armVoxelsBefore = FirstPersonArms.lastVoxelCount();
            DevAutoTest.log("before the tool arm: body " + bodyVoxels + " voxels, first-person arm " + armVoxelsBefore);
            class_304 key = ToolSteps.toolKey();
            if (key == null) {
                DevAutoTest.log("no key key.skindeep.tool_arm: the tool arm is not checked, only filmed");
            } else if (ToolSteps.clientArm(mc) == ArmTool.OFF) {
                DevAutoTest.press(key);
            }
            ToolSteps.expect(ArmTool.FIST);
        }));
        steps.add(new DevAutoTest.Step(name + " on", 2, () -> ToolSteps.check("turned on, nothing in reach", 6)));
    }

    private static void tearDown(class_310 mc, List<DevAutoTest.Step> steps, String name, String film, FilmStrip.Region region) {
        steps.add(new DevAutoTest.Step(name + " last look", 34, () -> {
            ToolSteps.lookAway();
            ToolSteps.expect(ArmTool.FIST);
        }));
        steps.add(new DevAutoTest.Step(name + " off", 20, () -> {
            ToolSteps.check("at the end, nothing in reach", 20);
            if (ToolSteps.toolKey() != null && ToolSteps.clientArm(mc) != ArmTool.OFF) {
                DevAutoTest.press(ToolSteps.toolKey());
            }
            ToolSteps.expect(ArmTool.OFF);
        }));
        steps.add(new DevAutoTest.Step(name + " checks", 4, () -> {
            ToolSteps.check("turned off", 6);
            ToolSteps.settled(mc, name);
            DevAutoTest.shot(mc, "170-" + film + "-end");
        }));
    }

    private static void targets(class_310 mc) {
        DevGame.command(mc, ToolSteps.fill(base.method_10069(-4, 0, 3), base.method_10069(4, 0, 3), "bedrock"));
        for (Target target : Target.values()) {
            ToolSteps.place(mc, target);
        }
    }

    private static void place(class_310 mc, Target target) {
        class_2338 pos = target.pos();
        DevGame.command(mc, String.format("setblock %d %d %d minecraft:%s", pos.method_10263(), pos.method_10264(), pos.method_10260(), target.block));
    }

    private static void aimAt(class_310 mc, List<DevAutoTest.Step> steps, String name, String film, Target target, FilmStrip.Region region) {
        steps.add(new DevAutoTest.Step(name + " " + film, 34, () -> {
            ToolSteps.lookAt(target.face());
            ToolSteps.expect(target.tool);
            ToolSteps.film(film, region);
        }));
        steps.add(new DevAutoTest.Step(name + " " + film + " checks", 2, () -> {
            class_3965 hit;
            class_239 patt0$temp = mc.field_1765;
            if (!(patt0$temp instanceof class_3965) || !(hit = (class_3965)patt0$temp).method_17777().equals((Object)target.pos())) {
                DevAutoTest.fail("the crosshair is not on the " + target.label() + " (" + film + ")");
            }
            ToolSteps.check(film, 10);
        }));
    }

    private static void away(class_310 mc, List<DevAutoTest.Step> steps, String name, String film, FilmStrip.Region region) {
        steps.add(new DevAutoTest.Step(name + " " + film, 34, () -> {
            ToolSteps.lookAway();
            ToolSteps.expect(ArmTool.FIST);
            ToolSteps.film(film, region);
        }));
        steps.add(new DevAutoTest.Step(name + " " + film + " checks", 2, () -> {
            ToolSteps.check(film, 20);
            ToolSteps.settled(mc, film);
        }));
    }

    private static void mine(class_310 mc, List<DevAutoTest.Step> steps, String name, String film, Target target, FilmStrip.Region region) {
        steps.add(new DevAutoTest.Step(name + " " + film, 25, () -> {
            DevGame.command(mc, "kill @e[type=minecraft:item]");
            ToolSteps.lookAt(target.face());
        }));
        steps.add(new DevAutoTest.Step(name + " " + film + " hold", 34, () -> {
            ToolSteps.film(film, region);
            mining = target.pos();
            miningTicks = 0;
            mined = false;
            DevAutoTest.press(mc.field_1690.field_1886);
            ToolSteps.hold(mc.field_1690.field_1886);
        }));
        steps.add(new DevAutoTest.Step(name + " " + film + " checks", 2, () -> {
            ToolSteps.letGo(mc.field_1690.field_1886);
            mining = null;
            List drops = mc.field_1687.method_18467(class_1542.class, new class_238(target.pos()).method_1014(3.0));
            DevAutoTest.log(String.format(Locale.ROOT, "%s: %s in %d ticks, dropped %s", film, mined ? "broken" : "not broken", miningTicks, drops.isEmpty() ? "nothing" : ((class_1542)drops.get(0)).method_6983().toString()));
            if (ToolSteps.toolKey() == null) {
                return;
            }
            if (!mined || miningTicks > 14) {
                DevAutoTest.fail("the " + target.label() + " does not break as with a diamond tool (" + film + ")");
            }
            if (target == Target.STONE && drops.isEmpty()) {
                DevAutoTest.fail("the stone mined with the tool arm dropped nothing");
            }
        }));
    }

    private static void husk(class_310 mc, List<DevAutoTest.Step> steps, String name, String film, boolean small, FilmStrip.Region region) {
        String tag = small ? ",NoGravity:1b,attributes:[{id:\"minecraft:scale\",base:0.3d}]" : "";
        double x = small ? 0.6 : 0.5;
        double y = small ? 1.3 : 0.0;
        steps.add(new DevAutoTest.Step(name + " " + film + " husk", 10, () -> DevGame.command(mc, String.format(Locale.ROOT, "summon minecraft:husk %.2f %.2f %.2f {NoAI:1b,Silent:1b,PersistenceRequired:1b,Rotation:[180f,0f]%s}", (double)base.method_10263() + x, (double)base.method_10264() + y, (double)base.method_10260() + 3.0, tag))));
        steps.add(new DevAutoTest.Step(name + " " + film, 34, () -> {
            ToolSteps.lookAt(new class_243((double)base.method_10263() + x, (double)base.method_10264() + (small ? y + 0.3 : 1.3), (double)base.method_10260() + 3.0));
            ToolSteps.expect(ArmTool.SWORD);
            ToolSteps.film(film, region);
        }));
        steps.add(new DevAutoTest.Step(name + " " + film + " checks", 2, () -> {
            if (!(mc.field_1765 instanceof class_3966)) {
                DevAutoTest.fail("the crosshair is not on the husk (" + film + ")");
            }
            ToolSteps.check(film, 10);
        }));
    }

    private static void hit(class_310 mc, List<DevAutoTest.Step> steps, String name, String film, FilmStrip.Region region) {
        steps.add(new DevAutoTest.Step(name + " " + film, 34, () -> {
            huskHealth = ToolSteps.huskHealth(mc);
            ToolSteps.film(film, region);
            DevAutoTest.press(mc.field_1690.field_1886);
        }));
        steps.add(new DevAutoTest.Step(name + " " + film + " checks", 2, () -> {
            float lost = huskHealth - ToolSteps.huskHealth(mc);
            DevAutoTest.log(String.format(Locale.ROOT, "%s: the husk lost %.1f of %.1f health", film, Float.valueOf(lost), Float.valueOf(huskHealth)));
            if (huskHealth <= 0.0f) {
                DevAutoTest.fail("no husk to hit (" + film + ")");
            } else if (lost <= 0.0f) {
                DevAutoTest.fail("the blow did not land (" + film + ")");
            } else if (ToolSteps.toolKey() != null && lost < 5.5f && huskHealth > 7.0f) {
                DevAutoTest.fail("the blow is not a diamond sword's (" + film + ")");
            }
        }));
    }

    private static void interrupt(class_310 mc, List<DevAutoTest.Step> steps, String name, String film, ArmTool during, int ticks, Runnable act, Runnable undo) {
        String step = name + " " + film;
        steps.add(new DevAutoTest.Step(step, 12, () -> {
            ToolSteps.lookAt(Target.LOG.face());
            FilmStrip.film("interrupt-" + film, FilmStrip.Region.BODY, 50.0f, (float)(12 + ticks + 44) / 20.0f);
        }));
        steps.add(new DevAutoTest.Step(step + " breaks in", ticks, () -> {
            act.run();
            ToolSteps.expect(during);
        }));
        steps.add(new DevAutoTest.Step(step + " undone", 46, () -> {
            DevAutoTest.shot(mc, "171-interrupt-" + film);
            ToolSteps.check(film + " during", during == ArmTool.FIST ? 20 : 6);
            undo.run();
            ToolSteps.expect(ArmTool.AXE);
        }));
        steps.add(new DevAutoTest.Step(step + " axe again", 40, () -> {
            ToolSteps.check(film + " undone", 46);
            ToolSteps.lookAway();
            ToolSteps.expect(ArmTool.FIST);
        }));
        steps.add(new DevAutoTest.Step(step + " checks", 2, () -> {
            ToolSteps.check(film + " arm again", 20);
            ToolSteps.settled(mc, film);
        }));
    }

    private static void run(class_310 mc, List<DevAutoTest.Step> steps, String name, String film, class_5498 camera, FilmStrip.Region region) {
        steps.add(new DevAutoTest.Step(name + " " + film + " start", 20, () -> {
            ToolSteps.toStart(mc);
            ToolSteps.view(mc, camera);
            ToolSteps.look(0.0f, 45.0f);
        }));
        int ticks = 163;
        steps.add(new DevAutoTest.Step(name + " " + film, ticks, () -> {
            SEEN.clear();
            ToolSteps.hold(mc.field_1690.field_1894);
            ToolSteps.hold(mc.field_1690.field_1867);
            FilmStrip.film(film, region, 66.0f, (float)ticks / 20.0f);
        }));
        steps.add(new DevAutoTest.Step(name + " " + film + " checks", 30, () -> {
            boolean sprinting = mc.field_1724.method_5624();
            double run = mc.field_1724.method_23321() - (double)base.method_10260();
            ToolSteps.letGo(mc.field_1690.field_1894);
            ToolSteps.letGo(mc.field_1690.field_1867);
            DevAutoTest.log(String.format(Locale.ROOT, "%s: sprinted %.1f blocks (still sprinting: %s), ticks as each tool %s", film, run, sprinting, SEEN));
            if (run < 36.0) {
                DevAutoTest.fail("the player did not sprint over the strips (" + film + ")");
            }
            if (ToolSteps.toolKey() == null) {
                return;
            }
            for (ArmTool tool : new ArmTool[]{ArmTool.SHOVEL, ArmTool.PICKAXE, ArmTool.AXE}) {
                if (SEEN.getOrDefault((Object)tool, 0) >= 20) continue;
                DevAutoTest.fail("the arm was hardly a " + String.valueOf((Object)tool) + " while sprinting (" + film + ")");
            }
        }));
    }

    static void track(class_310 mc) {
        if (holdingView) {
            ToolSteps.turnView(mc);
        }
        for (class_304 key : HELD) {
            key.method_23481(true);
        }
        if (!HELD.isEmpty()) {
            ToolSteps.keepMouse(mc);
        }
        ArmTool client = ToolSteps.clientArm(mc);
        SEEN.merge(client, 1, Integer::sum);
        ++ticksOnTarget;
        if (clientTicks < 0 && client == expected) {
            clientTicks = ticksOnTarget;
        }
        if (serverTicks < 0 && ToolSteps.serverArm(mc) == expected) {
            serverTicks = ticksOnTarget;
        }
        if (mining != null && !mined) {
            ++miningTicks;
            if (mc.field_1687.method_8320(mining).method_26215()) {
                mined = true;
                ToolSteps.letGo(mc.field_1690.field_1886);
            }
        }
    }

    private static void turnView(class_310 mc) {
        float share;
        float yaw = aimYaw;
        float pitch = aimPitch;
        if (aim != null) {
            class_243 to = aim.method_1020(mc.field_1724.method_33571());
            yaw = (float)(class_3532.method_15349((double)to.field_1350, (double)to.field_1352) * 57.2957763671875) - 90.0f;
            pitch = (float)(-(class_3532.method_15349((double)to.field_1351, (double)Math.sqrt(to.field_1352 * to.field_1352 + to.field_1350 * to.field_1350)) * 57.2957763671875));
        }
        float f = share = turning > 1 ? 1.0f / (float)turning : 1.0f;
        if (turning > 0) {
            --turning;
        }
        mc.field_1724.method_36456(mc.field_1724.method_36454() + class_3532.method_15393((float)(yaw - mc.field_1724.method_36454())) * share);
        mc.field_1724.method_36457(mc.field_1724.method_36455() + (pitch - mc.field_1724.method_36455()) * share);
    }

    private static void keepMouse(class_310 mc) {
        if (mc.field_1729.method_1613()) {
            return;
        }
        DevGame.takeFocus(mc);
        mc.field_1729.method_1612();
        mc.field_1690.field_1886.method_23481(false);
    }

    @Nullable
    private static class_304 toolKey() {
        for (class_304 key : KeyBindings.ALL) {
            if (!key.method_1431().equals(TOOL_KEY)) continue;
            return key;
        }
        return null;
    }

    private static ArmTool clientArm(class_310 mc) {
        PowerState state = Forms.stateOf((class_1657)mc.field_1724);
        return state != null ? state.arm() : ArmTool.OFF;
    }

    private static ArmTool serverArm(class_310 mc) {
        PowerState state = ServerPowerStates.get((class_1657)mc.field_1724);
        return state != null ? state.arm() : ArmTool.OFF;
    }

    @Nullable
    private static Swarm swarm(class_310 mc) {
        PlayerForm form = Forms.get(mc.field_1724.method_5628());
        return form != null ? form.swarm() : null;
    }

    private static void expect(ArmTool tool) {
        expected = tool;
        ticksOnTarget = 0;
        serverTicks = -1;
        clientTicks = -1;
    }

    private static void check(String what, int ticks) {
        class_310 mc = class_310.method_1551();
        ArmTool client = ToolSteps.clientArm(mc);
        ArmTool server = ToolSteps.serverArm(mc);
        DevAutoTest.log(String.format(Locale.ROOT, "%s: arm %s (server %s), expected %s, there after %d ticks (server %d)", new Object[]{what, client, server, expected, clientTicks, serverTicks}));
        if (ToolSteps.toolKey() == null) {
            return;
        }
        if (client != expected) {
            DevAutoTest.fail("the arm is " + String.valueOf((Object)client) + ", not " + String.valueOf((Object)expected) + " (" + what + ")");
        } else if (clientTicks > ticks) {
            DevAutoTest.fail("the arm took " + clientTicks + " ticks to be " + String.valueOf((Object)expected) + " (" + what + ")");
        }
        if (server != expected) {
            DevAutoTest.fail("the server has the arm as " + String.valueOf((Object)server) + ", not " + String.valueOf((Object)expected) + " (" + what + ")");
        } else if (serverTicks > ticks + 3) {
            DevAutoTest.fail("the server took " + serverTicks + " ticks to know the arm is " + String.valueOf((Object)expected) + " (" + what + ")");
        }
    }

    private static void settled(class_310 mc, String what) {
        Swarm swarm = ToolSteps.swarm(mc);
        if (swarm == null) {
            DevAutoTest.fail("no swarm (" + what + ")");
            return;
        }
        float worst = 0.0f;
        float smallest = Float.MAX_VALUE;
        for (int k = 0; k < swarm.size; ++k) {
            float dx = swarm.px[k] - swarm.tx[k];
            float dy = swarm.py[k] - swarm.ty[k];
            float dz = swarm.pz[k] - swarm.tz[k];
            worst = Math.max(worst, (float)Math.sqrt(dx * dx + dy * dy + dz * dz));
            smallest = Math.min(smallest, swarm.scale[k]);
        }
        int arm = FirstPersonArms.lastVoxelCount();
        DevAutoTest.log(String.format(Locale.ROOT, "%s: body %d voxels (%d before), farthest %.3f blocks from its place, smallest scale %.2f, first-person arm %d (%d before)", what, swarm.size, bodyVoxels, Float.valueOf(worst), Float.valueOf(smallest), arm, armVoxelsBefore));
        if (swarm.size != bodyVoxels) {
            DevAutoTest.fail("the body does not have the voxels it had (" + what + ")");
        }
        if (worst > 0.3f) {
            DevAutoTest.fail("a voxel stayed away from its place (" + what + ")");
        }
        if (smallest < 0.5f) {
            DevAutoTest.fail("a voxel stayed shrunk: a hole in the body (" + what + ")");
        }
        if (mc.field_1690.method_31044().method_31034() && armVoxelsBefore > 0 && arm != armVoxelsBefore) {
            DevAutoTest.fail("the first-person arm does not have the voxels it had (" + what + ")");
        }
    }

    private static float huskHealth(class_310 mc) {
        return mc.field_1687.method_8390(class_1309.class, new class_238(base).method_1014(8.0), e -> e.method_5864() == class_1299.field_6071).stream().map(class_1309::method_6032).max(Float::compare).orElse(Float.valueOf(0.0f)).floatValue();
    }

    private static void film(String film, FilmStrip.Region region) {
        FilmStrip.film(film, region, 33.0f, 1.6f);
    }

    private static void lookAt(class_243 point) {
        aim = point;
        turning = 4;
        holdingView = true;
    }

    private static void look(float yaw, float pitch) {
        aim = null;
        aimYaw = yaw;
        aimPitch = pitch;
        turning = 4;
        holdingView = true;
    }

    private static void lookAway() {
        ToolSteps.look(0.0f, -35.0f);
    }

    private static void hold(class_304 key) {
        if (!HELD.contains(key)) {
            HELD.add(key);
        }
        key.method_23481(true);
    }

    private static void letGo(class_304 key) {
        HELD.remove(key);
        key.method_23481(false);
    }

    private static void release(class_310 mc) {
        for (class_304 key : List.copyOf(HELD)) {
            ToolSteps.letGo(key);
        }
        mining = null;
    }

    private static void view(class_310 mc, class_5498 camera) {
        mc.field_1690.method_31043(camera);
        DevGame.hideGui(mc, !camera.method_31034());
        mc.field_1690.method_41808().method_41748((Object)(camera.method_31034() ? 70 : 50));
    }

    private static void toStart(class_310 mc) {
        DevGame.command(mc, String.format(Locale.ROOT, "tp @s %.1f %d %.1f 0 0", (double)base.method_10263() + 0.5, base.method_10264(), (double)base.method_10260() + 0.5));
    }

    private static String fill(class_2338 from, class_2338 to, String block) {
        return String.format("fill %d %d %d %d %d %d minecraft:%s", from.method_10263(), from.method_10264(), from.method_10260(), to.method_10263(), to.method_10264(), to.method_10260(), block);
    }

    static {
        HELD = new ArrayList<class_304>();
        expected = ArmTool.OFF;
        SEEN = new EnumMap<ArmTool, Integer>(ArmTool.class);
    }

    private static enum Target {
        LOG("oak_log", ArmTool.AXE),
        STONE("stone", ArmTool.PICKAXE),
        SAND("sand", ArmTool.SHOVEL),
        DIRT("dirt", ArmTool.SHOVEL),
        LEAVES("oak_leaves[persistent=true]", ArmTool.HOE),
        COBWEB("cobweb", ArmTool.SWORD);

        final String block;
        final ArmTool tool;

        private Target(String block, ArmTool tool) {
            this.block = block;
            this.tool = tool;
        }

        String label() {
            return this.name().toLowerCase(Locale.ROOT);
        }

        class_2338 pos() {
            return base.method_10069(this.ordinal() - 3, 1, 3);
        }

        class_243 face() {
            return class_243.method_24953((class_2382)this.pos()).method_1031(0.0, 0.0, -0.5);
        }
    }
}

