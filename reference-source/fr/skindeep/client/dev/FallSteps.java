/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_310
 *  net.minecraft.class_5498
 */
package fr.skindeep.client.dev;

import fr.skindeep.client.KeyBindings;
import fr.skindeep.client.dev.AutoTestChecks;
import fr.skindeep.client.dev.DevAutoTest;
import fr.skindeep.client.dev.DevGame;
import fr.skindeep.client.dev.LandingWatch;
import java.util.List;
import java.util.Locale;
import net.minecraft.class_310;
import net.minecraft.class_5498;

final class FallSteps {
    private FallSteps() {
    }

    static List<DevAutoTest.Step> steps(class_310 mc) {
        return List.of(new DevAutoTest.Step("harmless fall", 40, () -> LandingWatch.watchLanding(mc, "2.5", new Object[0])), new DevAutoTest.Step("after the harmless fall", 2, () -> AutoTestChecks.checkImpact(mc, -1.0f, -1.0f, "harmless fall")), new DevAutoTest.Step("light fall", 50, () -> LandingWatch.watchLanding(mc, "5", 4, "38-fall-light", 12, "39-fall-light-rebound")), new DevAutoTest.Step("after the light fall", 2, () -> AutoTestChecks.checkImpact(mc, 0.05f, 0.2f, "light fall")), new DevAutoTest.Step("hard fall", 90, () -> LandingWatch.watchLanding(mc, "30", 3, "40-fall-hard", 8, "41-fall-hard-flat", 18, "42-fall-hard-rebound", 30, "42b-fall-hard-back")), new DevAutoTest.Step("after the hard fall", 2, () -> AutoTestChecks.checkImpact(mc, 0.99f, 1.0f, "hard fall")), new DevAutoTest.Step("fall then walk", 100, () -> LandingWatch.watchLanding(mc, "30", 2, () -> mc.field_1690.field_1894.method_23481(true), 8, "42c-fall-walk", 16, "42d-fall-walk", 24, "42e-fall-walk", 26, () -> mc.field_1690.field_1894.method_23481(false))), new DevAutoTest.Step("first-person fall", 100, () -> {
            mc.field_1690.method_31043(class_5498.field_26664);
            DevGame.hideGui(mc, false);
            mc.field_1724.method_36457(55.0f);
            LandingWatch.watchLanding(mc, "30", 3, "42f-fall-first-person", 8, "42g-fall-first-person", 18, "42h-fall-first-person", 30, "42i-fall-first-person");
        }), new DevAutoTest.Step("first-person transfer aim", 4, () -> {
            mc.field_1724.method_36457(8.0f);
            DevAutoTest.press(KeyBindings.TRANSFER);
        }), new DevAutoTest.Step("first-person ghost", 2, () -> DevAutoTest.shot(mc, "42j0-transfer-ghost")), new DevAutoTest.Step("first-person transfer go", 5, () -> DevAutoTest.press(KeyBindings.TRANSFER)), new DevAutoTest.Step("first-person transfer leaving", 10, () -> DevAutoTest.shot(mc, "42j-transfer-first-person")), new DevAutoTest.Step("first-person transfer flock", 6, () -> DevAutoTest.shot(mc, "42k0-transfer-first-person")), new DevAutoTest.Step("first-person transfer flock mid-way", 25, () -> DevAutoTest.shot(mc, "42k1-transfer-first-person")), new DevAutoTest.Step("first-person transfer flight", 10, () -> DevAutoTest.shot(mc, "42k-transfer-first-person")), new DevAutoTest.Step("first-person transfer arrived", 2, () -> DevAutoTest.shot(mc, "42l-transfer-first-person")), new DevAutoTest.Step("back to F5", 10, () -> {
            mc.field_1690.method_31043(class_5498.field_26665);
            DevGame.hideGui(mc, true);
            mc.field_1724.method_36457(30.0f);
        }), new DevAutoTest.Step("survival", 10, () -> {
            DevGame.gameRule(mc, "naturalRegeneration", false);
            DevGame.command(mc, "gamemode survival");
        }), new DevAutoTest.Step("cushioned fall", 30, () -> LandingWatch.watchLanding(mc, "10", new Object[0])), new DevAutoTest.Step("after the cushioned fall", 2, () -> {
            float health = AutoTestChecks.serverHealth(mc);
            float expected = 17.0f;
            float vanilla = 14.0f;
            DevAutoTest.log(String.format("cushioned fall: health %.1f (expected %.0f, %.0f without the power)", Float.valueOf(health), Float.valueOf(expected), Float.valueOf(vanilla)));
            if (Math.abs(health - expected) > 0.5f) {
                DevAutoTest.fail("the fall was not cushioned");
            }
            DevGame.command(mc, "effect give @s minecraft:instant_health 1 5");
        }), new DevAutoTest.Step("pillar", 10, () -> {
            int x = mc.field_1724.method_31477() + 12;
            int y = mc.field_1724.method_31478();
            int z = mc.field_1724.method_31479();
            DevGame.command(mc, String.format("fill %d %d %d %d %d %d minecraft:air", x - 4, y, z - 4, x + 4, y + 6, z + 4));
            DevGame.command(mc, String.format("fill %d %d %d %d %d %d minecraft:stone", x, y, z, x, y + 2, z));
            DevGame.command(mc, String.format(Locale.ROOT, "tp @s %.1f %d %.1f", (double)x + 0.5, y + 3, (double)z + 0.5));
        }), new DevAutoTest.Step("fall on the pillar", 50, () -> {
            LandingWatch.watchGround();
            LandingWatch.watchLanding(mc, "30", 3, "42m-fall-pillar", 8, "42n-fall-pillar", 14, "42o-fall-pillar");
        }), new DevAutoTest.Step("after the fall on the pillar", 2, () -> {
            int floating = LandingWatch.floatingVoxels();
            float lowest = LandingWatch.lowestVoxel();
            DevAutoTest.log(String.format("fall on the pillar: at most %d voxels resting on air, the lowest went %.2f blocks below the feet", floating, Float.valueOf(lowest)));
            if (floating > 0) {
                DevAutoTest.fail("voxels of the hard landing rested on air past the pillar's edge");
            }
            if (lowest > -1.0f) {
                DevAutoTest.fail("no voxel of the hard landing fell off the pillar");
            }
        }), new DevAutoTest.Step("lethal fall", 70, () -> LandingWatch.watchLanding(mc, "60", new Object[0])), new DevAutoTest.Step("after the lethal fall", 2, () -> {
            float health = AutoTestChecks.serverHealth(mc);
            DevAutoTest.log(String.format("lethal fall: health %.1f (expected 1, half a heart)", Float.valueOf(health)));
            if (Math.abs(health - 1.0f) > 0.01f) {
                DevAutoTest.fail("the lethal fall did not leave half a heart");
            }
            DevGame.command(mc, "gamemode creative");
            DevGame.gameRule(mc, "naturalRegeneration", true);
            DevGame.command(mc, "effect give @s minecraft:instant_health 1 5");
        }));
    }
}

