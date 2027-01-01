/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  it.unimi.dsi.fastutil.ints.Int2ObjectMap
 *  it.unimi.dsi.fastutil.ints.Int2ObjectMap$Entry
 *  it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap
 *  it.unimi.dsi.fastutil.objects.ObjectIterator
 *  net.minecraft.class_1297
 *  net.minecraft.class_1657
 *  net.minecraft.class_638
 *  org.jetbrains.annotations.Nullable
 */
package fr.skindeep.client.form;

import fr.skindeep.client.form.CarryStages;
import fr.skindeep.network.CarriedBlock;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import java.util.function.Consumer;
import net.minecraft.class_1297;
import net.minecraft.class_1657;
import net.minecraft.class_638;
import org.jetbrains.annotations.Nullable;

public final class CarriedBlocks {
    private static final float MAX_FRAME_DT = 0.05f;
    private static final Int2ObjectMap<CarryStages> CARRIES = new Int2ObjectOpenHashMap();
    private static float lastClock = Float.NaN;

    private CarriedBlocks() {
    }

    static void setWanted(int playerId, @Nullable CarriedBlock carry) {
        CarryStages current = (CarryStages)CARRIES.get(playerId);
        if (current != null && carry != null && current.serial() != carry.serial()) {
            current = null;
        }
        if (current == null) {
            if (carry != null) {
                CARRIES.put(playerId, (Object)new CarryStages(carry));
            }
            return;
        }
        current.want(carry);
    }

    public static boolean settled(int playerId, int serial) {
        CarryStages carry = (CarryStages)CARRIES.get(playerId);
        return carry != null && carry.serial() == serial && carry.settled();
    }

    @Nullable
    public static CarryStages get(int playerId) {
        return (CarryStages)CARRIES.get(playerId);
    }

    public static void frame(class_638 level, float partialTick, float clock, Consumer<CarryStages> draw) {
        float dt = Float.isNaN(lastClock) ? 0.0f : Math.min(0.05f, Math.max(0.0f, clock - lastClock));
        lastClock = clock;
        ObjectIterator iterator = CARRIES.int2ObjectEntrySet().iterator();
        while (iterator.hasNext()) {
            class_1657 p;
            Int2ObjectMap.Entry entry = (Int2ObjectMap.Entry)iterator.next();
            CarryStages carry = (CarryStages)entry.getValue();
            class_1297 class_12972 = level.method_8469(entry.getIntKey());
            class_1657 player = class_12972 instanceof class_1657 ? (p = (class_1657)class_12972) : null;
            carry.frame(player, level, partialTick, clock, dt);
            if (carry.done()) {
                iterator.remove();
                continue;
            }
            draw.accept(carry);
        }
    }

    public static void clear() {
        CARRIES.clear();
        lastClock = Float.NaN;
    }
}

