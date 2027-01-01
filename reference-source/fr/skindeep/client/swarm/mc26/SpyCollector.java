/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_10017
 *  net.minecraft.class_10017$class_10018
 *  net.minecraft.class_10017$class_11680
 *  net.minecraft.class_10444$class_10445
 *  net.minecraft.class_1058
 *  net.minecraft.class_1087
 *  net.minecraft.class_11659
 *  net.minecraft.class_11659$class_11660
 *  net.minecraft.class_11659$class_11947
 *  net.minecraft.class_11785
 *  net.minecraft.class_11791
 *  net.minecraft.class_12075
 *  net.minecraft.class_1921
 *  net.minecraft.class_243
 *  net.minecraft.class_2561
 *  net.minecraft.class_2680
 *  net.minecraft.class_310
 *  net.minecraft.class_327$class_6415
 *  net.minecraft.class_3879
 *  net.minecraft.class_4587
 *  net.minecraft.class_4587$class_4665
 *  net.minecraft.class_4588
 *  net.minecraft.class_5481
 *  net.minecraft.class_630
 *  net.minecraft.class_777
 *  net.minecraft.class_778
 *  net.minecraft.class_811
 *  net.minecraft.class_918
 *  org.joml.Quaternionf
 *  org.jspecify.annotations.Nullable
 */
package fr.skindeep.client.swarm.mc26;

import fr.skindeep.client.render.DrawTarget;
import java.util.List;
import net.minecraft.class_10017;
import net.minecraft.class_10444;
import net.minecraft.class_1058;
import net.minecraft.class_1087;
import net.minecraft.class_11659;
import net.minecraft.class_11785;
import net.minecraft.class_11791;
import net.minecraft.class_12075;
import net.minecraft.class_1921;
import net.minecraft.class_243;
import net.minecraft.class_2561;
import net.minecraft.class_2680;
import net.minecraft.class_310;
import net.minecraft.class_327;
import net.minecraft.class_3879;
import net.minecraft.class_4587;
import net.minecraft.class_4588;
import net.minecraft.class_5481;
import net.minecraft.class_630;
import net.minecraft.class_777;
import net.minecraft.class_778;
import net.minecraft.class_811;
import net.minecraft.class_918;
import org.joml.Quaternionf;
import org.jspecify.annotations.Nullable;

public final class SpyCollector
implements class_11659 {
    private final DrawTarget out;

    public SpyCollector(DrawTarget out) {
        this.out = out;
    }

    public class_11785 method_73529(int order) {
        return this;
    }

    public void method_73483(class_4587 poseStack, class_1921 renderType, class_11659.class_11660 renderer) {
        renderer.render(poseStack.method_23760(), this.out.buffer(renderType));
    }

    public <S> void method_73490(class_3879<? super S> model, S state, class_4587 poseStack, class_1921 renderType, int lightCoords, int overlayCoords, int tintedColor, @Nullable class_1058 sprite, int outlineColor, // Could not load outer class - annotation placement on inner may be incorrect
     @Nullable class_11683.class_11792 crumblingOverlay) {
        class_4588 buffer = this.out.buffer(renderType);
        if (sprite != null) {
            buffer = sprite.method_24108(buffer);
        }
        model.method_2819(state);
        model.method_62100(poseStack, buffer, lightCoords, overlayCoords, tintedColor);
    }

    public void method_73494(class_630 part, class_4587 poseStack, class_1921 renderType, int lightCoords, int overlayCoords, @Nullable class_1058 sprite, boolean sheeted, boolean hasFoil, int tintColor, // Could not load outer class - annotation placement on inner may be incorrect
     @Nullable class_11683.class_11792 crumblingOverlay, int outlineColor) {
        class_4588 buffer = this.out.buffer(renderType);
        if (sprite != null) {
            buffer = sprite.method_24108(buffer);
        }
        part.method_22699(poseStack, buffer, lightCoords, overlayCoords, tintColor);
    }

    public void method_73480(class_4587 poseStack, class_811 displayContext, int lightCoords, int overlayCoords, int outlineColor, int[] tintLayers, List<class_777> quads, class_1921 renderType, class_10444.class_10445 foilType) {
        class_918.method_62476((class_811)displayContext, (class_4587)poseStack, this.out::buffer, (int)lightCoords, (int)overlayCoords, (int[])tintLayers, quads, (class_1921)renderType, (class_10444.class_10445)class_10444.class_10445.field_55341);
    }

    public void method_73484(class_4587 poseStack, class_1921 renderType, class_1087 model, float r, float g, float b, int lightCoords, int overlayCoords, int outlineColor) {
        class_778.method_3367((class_4587.class_4665)poseStack.method_23760(), (class_4588)this.out.buffer(renderType), (class_1087)model, (float)r, (float)g, (float)b, (int)lightCoords, (int)overlayCoords);
    }

    public void method_73481(class_4587 poseStack, class_2680 state, int lightCoords, int overlayCoords, int outlineColor) {
        class_310.method_1551().method_1541().method_3353(state, poseStack, this.out::buffer, lightCoords, overlayCoords);
    }

    public void method_73482(class_4587 poseStack, @Nullable class_243 nameTagAttachment, int offset, class_2561 name, boolean seeThrough, int lightCoords, double distanceToCameraSq, class_12075 camera) {
    }

    public void method_73485(class_4587 poseStack, class_11791 movingBlockRenderState) {
    }

    public void method_74315(class_11659.class_11947 renderer) {
    }

    public void method_73479(class_4587 poseStack, float radius, List<class_10017.class_11680> pieces) {
    }

    public void method_73478(class_4587 poseStack, float x, float y, class_5481 string, boolean dropShadow, class_327.class_6415 displayMode, int lightCoords, int color, int backgroundColor, int outlineColor) {
    }

    public void method_73488(class_4587 poseStack, class_10017 renderState, Quaternionf rotation) {
    }

    public void method_73486(class_4587 poseStack, class_10017.class_10018 leashState) {
    }
}

