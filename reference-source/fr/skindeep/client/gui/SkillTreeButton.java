/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_11909
 *  net.minecraft.class_156
 *  net.minecraft.class_1799
 *  net.minecraft.class_1802
 *  net.minecraft.class_1935
 *  net.minecraft.class_2561
 *  net.minecraft.class_310
 *  net.minecraft.class_332
 *  net.minecraft.class_339
 *  net.minecraft.class_437
 *  net.minecraft.class_5348
 *  net.minecraft.class_6382
 *  net.minecraft.class_7919
 */
package fr.skindeep.client.gui;

import fr.skindeep.ability.Ability;
import fr.skindeep.ability.SkillTree;
import fr.skindeep.client.ability.ClientAbilities;
import fr.skindeep.client.gui.Canvas;
import fr.skindeep.client.gui.SkillTreeScreen;
import java.util.Set;
import net.minecraft.class_11909;
import net.minecraft.class_156;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_1935;
import net.minecraft.class_2561;
import net.minecraft.class_310;
import net.minecraft.class_332;
import net.minecraft.class_339;
import net.minecraft.class_437;
import net.minecraft.class_5348;
import net.minecraft.class_6382;
import net.minecraft.class_7919;

public final class SkillTreeButton
extends class_339 {
    private static final class_1799 ICON = new class_1799((class_1935)class_1802.field_8287);
    private final class_437 inventory;

    public SkillTreeButton(class_437 inventory, int x, int y) {
        super(x, y, 24 + class_310.method_1551().field_1772.method_27525((class_5348)class_2561.method_43471((String)"skindeep.skills.button")), 20, (class_2561)class_2561.method_43471((String)"skindeep.skills.button"));
        this.inventory = inventory;
        this.method_47400(class_7919.method_47407((class_2561)class_2561.method_43471((String)"skindeep.skills.button.desc")));
    }

    public void press() {
        this.open();
    }

    private void open() {
        class_310 minecraft = class_310.method_1551();
        minecraft.method_1507((class_437)new SkillTreeScreen(this.inventory));
    }

    private static boolean somethingToBuy() {
        class_310 mc = class_310.method_1551();
        if (mc.field_1724 == null) {
            return false;
        }
        Set<Ability> owned = ClientAbilities.owned();
        for (Ability skill : SkillTree.skills()) {
            if (!SkillTree.buyable(skill, owned) || !ClientAbilities.allowedByRules(skill) || SkillTree.cost(skill, owned) > mc.field_1724.field_7520) continue;
            return true;
        }
        return false;
    }

    private void draw(Canvas canvas) {
        SkillTreeButton.drawTab(canvas, this, ICON, SkillTreeButton.somethingToBuy() ? 8453920 : -1);
    }

    static void drawTab(Canvas canvas, class_339 button, class_1799 icon, int badge) {
        int x = button.method_46426();
        int y = button.method_46427();
        int w = button.method_25368();
        int h = button.method_25364();
        boolean hot = button.method_25367();
        canvas.frame(x, y, w, h, -16777216);
        canvas.fill(x + 1, y + 1, x + w - 1, y + h - 1, hot ? -14277070 : -15263970);
        canvas.fill(x + 1, y + 1, x + w - 2, y + 2, hot ? -9539962 : -11776930);
        canvas.fill(x + 1, y + 2, x + 2, y + h - 1, hot ? -9539962 : -11776930);
        canvas.fill(x + 2, y + h - 2, x + w - 1, y + h - 1, -16250869);
        canvas.fill(x + w - 2, y + 1, x + w - 1, y + h - 2, -16250869);
        canvas.item(icon, x + 3, y + 2);
        canvas.raise();
        canvas.text(button.method_25369(), x + 21, y + 6, hot ? -8054 : -12454, true);
        if (badge != -1) {
            float pulse = 0.6f + 0.4f * (float)Math.sin((double)class_156.method_658() / 250.0);
            int alpha = Math.round(255.0f * pulse);
            canvas.fill(x + w - 5, y + 1, x + w - 1, y + 5, -16777216);
            canvas.fill(x + w - 4, y + 2, x + w - 2, y + 4, alpha << 24 | badge);
        }
        canvas.end();
    }

    protected void method_48579(class_332 graphics, int mouseX, int mouseY, float a) {
        this.draw(new Canvas(graphics));
    }

    public void method_25348(class_11909 event, boolean doubleClick) {
        this.open();
    }

    protected void method_47399(class_6382 output) {
        this.method_37021(output);
    }
}

