/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_11909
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

import fr.skindeep.client.gui.Canvas;
import fr.skindeep.client.gui.FormsScreen;
import fr.skindeep.client.gui.SkillTreeButton;
import net.minecraft.class_11909;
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

public final class FormsButton
extends class_339 {
    private static final class_1799 ICON = new class_1799((class_1935)class_1802.field_8470);
    private final class_437 inventory;

    public FormsButton(class_437 inventory, int x, int y) {
        super(x, y, 24 + class_310.method_1551().field_1772.method_27525((class_5348)class_2561.method_43471((String)"skindeep.forms.button")), 20, (class_2561)class_2561.method_43471((String)"skindeep.forms.button"));
        this.inventory = inventory;
        this.method_47400(class_7919.method_47407((class_2561)class_2561.method_43471((String)"skindeep.forms.button.desc")));
    }

    public void press() {
        class_310 minecraft = class_310.method_1551();
        minecraft.method_1507((class_437)new FormsScreen(this.inventory));
    }

    private void draw(Canvas canvas) {
        SkillTreeButton.drawTab(canvas, this, ICON, FormsScreen.somethingNew() ? 16764762 : -1);
    }

    protected void method_48579(class_332 graphics, int mouseX, int mouseY, float a) {
        this.draw(new Canvas(graphics));
    }

    public void method_25348(class_11909 event, boolean doubleClick) {
        this.press();
    }

    protected void method_47399(class_6382 output) {
        this.method_37021(output);
    }
}

