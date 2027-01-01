/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1309
 *  net.minecraft.class_1799
 *  net.minecraft.class_2561
 *  net.minecraft.class_310
 *  net.minecraft.class_327
 *  net.minecraft.class_332
 *  net.minecraft.class_490
 *  net.minecraft.class_5481
 *  net.minecraft.class_742
 *  net.minecraft.class_7532
 *  net.minecraft.class_8685
 */
package fr.skindeep.client.gui;

import net.minecraft.class_1309;
import net.minecraft.class_1799;
import net.minecraft.class_2561;
import net.minecraft.class_310;
import net.minecraft.class_327;
import net.minecraft.class_332;
import net.minecraft.class_490;
import net.minecraft.class_5481;
import net.minecraft.class_742;
import net.minecraft.class_7532;
import net.minecraft.class_8685;

public final class Canvas {
    private final class_332 graphics;
    public final class_327 font;

    public Canvas(class_332 graphics) {
        this.font = class_310.method_1551().field_1772;
        this.graphics = graphics;
    }

    public void fill(int x0, int y0, int x1, int y1, int argb) {
        if (x1 > x0 && y1 > y0) {
            this.graphics.method_25294(x0, y0, x1, y1, argb);
        }
    }

    public void frame(int x, int y, int w, int h, int argb) {
        this.fill(x, y, x + w, y + 1, argb);
        this.fill(x, y + h - 1, x + w, y + h, argb);
        this.fill(x, y + 1, x + 1, y + h - 1, argb);
        this.fill(x + w - 1, y + 1, x + w, y + h - 1, argb);
    }

    public void text(class_2561 text, int x, int y, int argb, boolean shadow) {
        this.graphics.method_51439(this.font, text, x, y, argb, shadow);
    }

    public void text(class_5481 text, int x, int y, int argb, boolean shadow) {
        this.graphics.method_51430(this.font, text, x, y, argb, shadow);
    }

    public void text(String text, int x, int y, int argb, boolean shadow) {
        this.graphics.method_51433(this.font, text, x, y, argb, shadow);
    }

    public void outlinedText(String text, int x, int y, int argb) {
        int black = argb & 0xFF000000;
        this.text(text, x + 1, y, black, false);
        this.text(text, x - 1, y, black, false);
        this.text(text, x, y + 1, black, false);
        this.text(text, x, y - 1, black, false);
        this.text(text, x, y, argb, false);
    }

    public void item(class_1799 stack, int x, int y) {
        this.graphics.method_51427(stack, x, y);
    }

    public void item(class_1799 stack, int x, int y, float scale) {
        this.graphics.method_51448().pushMatrix();
        this.graphics.method_51448().translate((float)x, (float)y);
        this.graphics.method_51448().scale(scale, scale);
        this.graphics.method_51427(stack, 0, 0);
        this.graphics.method_51448().popMatrix();
    }

    public void face(class_742 player, int x, int y, int size) {
        class_7532.method_52722((class_332)this.graphics, (class_8685)player.method_52814(), (int)x, (int)y, (int)size);
    }

    public void entity(class_1309 entity, int x0, int y0, int x1, int y1, int scale, float mouseX, float mouseY) {
        class_490.method_2486((class_332)this.graphics, (int)x0, (int)y0, (int)x1, (int)y1, (int)scale, (float)0.0625f, (float)mouseX, (float)mouseY, (class_1309)entity);
    }

    public void raise() {
        this.graphics.method_71048();
    }

    public void clip(int x0, int y0, int x1, int y1) {
        this.graphics.method_44379(x0, y0, x1, y1);
    }

    public void unclip() {
        this.graphics.method_44380();
    }

    public void end() {
    }
}

