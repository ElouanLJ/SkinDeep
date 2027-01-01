/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  it.unimi.dsi.fastutil.ints.Int2ObjectMap
 *  it.unimi.dsi.fastutil.ints.Int2ObjectMap$Entry
 *  it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap
 *  it.unimi.dsi.fastutil.objects.ObjectIterator
 *  net.minecraft.class_1297
 *  net.minecraft.class_156
 *  net.minecraft.class_1657
 *  net.minecraft.class_310
 *  net.minecraft.class_638
 *  net.minecraft.class_742
 *  org.jetbrains.annotations.Nullable
 */
package fr.skindeep.client.form;

import fr.skindeep.client.form.CarriedBlocks;
import fr.skindeep.client.form.PlayerForm;
import fr.skindeep.network.PowerState;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import java.util.function.BiConsumer;
import net.minecraft.class_1297;
import net.minecraft.class_156;
import net.minecraft.class_1657;
import net.minecraft.class_310;
import net.minecraft.class_638;
import net.minecraft.class_742;
import org.jetbrains.annotations.Nullable;

public final class Forms {
    private static final float MAX_FRAME_DT = 0.05f;
    private static final Int2ObjectMap<PlayerForm> FORMS = new Int2ObjectOpenHashMap();
    private static long lastFrameNanos;
    private static float clock;

    private Forms() {
    }

    public static float clock() {
        return clock;
    }

    @Nullable
    public static PlayerForm get(int entityId) {
        return (PlayerForm)FORMS.get(entityId);
    }

    public static void setWanted(int entityId, PowerState state) {
        class_1297 entity;
        CarriedBlocks.setWanted(entityId, state.carry());
        PlayerForm form = (PlayerForm)FORMS.get(entityId);
        if (form == null) {
            if (!state.swarm() && state.transfer() == null) {
                return;
            }
            form = new PlayerForm();
            FORMS.put(entityId, (Object)form);
        }
        boolean sizeChanged = form.wanted().changesSize(state);
        form.setWanted(state);
        class_638 level = class_310.method_1551().field_1687;
        class_1297 class_12972 = entity = level != null ? level.method_8469(entityId) : null;
        if (sizeChanged && entity != null) {
            entity.method_18382();
        }
    }

    @Nullable
    public static PowerState stateOf(class_1657 player) {
        PlayerForm form = (PlayerForm)FORMS.get(player.method_5628());
        return form != null ? form.wanted() : null;
    }

    public static boolean hidesModel(class_1657 player) {
        PlayerForm form = (PlayerForm)FORMS.get(player.method_5628());
        return form != null && form.hidesModel();
    }

    public static void tick(class_638 level) {
        ObjectIterator iterator = FORMS.int2ObjectEntrySet().iterator();
        while (iterator.hasNext()) {
            class_742 player;
            Int2ObjectMap.Entry entry;
            block4: {
                block3: {
                    entry = (Int2ObjectMap.Entry)iterator.next();
                    class_1297 entity = level.method_8469(entry.getIntKey());
                    if (!(entity instanceof class_742)) break block3;
                    player = (class_742)entity;
                    if (!((PlayerForm)entry.getValue()).isIdle()) break block4;
                }
                iterator.remove();
                continue;
            }
            ((PlayerForm)entry.getValue()).tick(player);
        }
    }

    public static void frame(class_638 level, float partialTick, BiConsumer<class_742, PlayerForm> draw) {
        long now = class_156.method_648();
        float dt = lastFrameNanos == 0L ? 0.0f : Math.min(0.05f, (float)(now - lastFrameNanos) / 1.0E9f);
        lastFrameNanos = now;
        if (class_310.method_1551().method_1493()) {
            dt = 0.0f;
        }
        clock += dt;
        for (Int2ObjectMap.Entry entry : FORMS.int2ObjectEntrySet()) {
            class_1297 class_12972 = level.method_8469(entry.getIntKey());
            if (!(class_12972 instanceof class_742)) continue;
            class_742 player = (class_742)class_12972;
            PlayerForm form = (PlayerForm)entry.getValue();
            form.frame(player, partialTick, dt, clock);
            if (!form.isVisible()) continue;
            draw.accept(player, form);
        }
    }

    public static void onExplosion(class_638 level, double x, double y, double z) {
        for (Int2ObjectMap.Entry entry : FORMS.int2ObjectEntrySet()) {
            class_1297 class_12972 = level.method_8469(entry.getIntKey());
            if (!(class_12972 instanceof class_742)) continue;
            class_742 player = (class_742)class_12972;
            ((PlayerForm)entry.getValue()).onExplosion(player, x, y, z);
        }
    }

    public static void clear() {
        FORMS.clear();
        CarriedBlocks.clear();
        lastFrameNanos = 0L;
    }
}

