/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1299
 *  net.minecraft.class_1304
 *  net.minecraft.class_1799
 *  net.minecraft.class_2540
 *  net.minecraft.class_2945$class_7834
 *  net.minecraft.class_3532
 *  net.minecraft.class_7923
 */
package fr.skindeep.network;

import fr.skindeep.network.NetBuf;
import fr.skindeep.power.Hitbox;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.class_1299;
import net.minecraft.class_1304;
import net.minecraft.class_1799;
import net.minecraft.class_2540;
import net.minecraft.class_2945;
import net.minecraft.class_3532;
import net.minecraft.class_7923;

public record MobForm(int serial, class_1299<?> type, List<class_2945.class_7834<?>> data, List<Equipment> equipment, float width, float height, float eyeHeight) {
    public static final float MIN_SIZE = 0.1f;
    public static final float MAX_SIZE = 16.0f;

    public void write(class_2540 buf) {
        buf.method_10804(this.serial);
        buf.method_10804(class_7923.field_41177.method_10206(this.type));
        NetBuf.writeEntityData(buf, this.data);
        buf.method_10804(this.equipment.size());
        for (Equipment item : this.equipment) {
            buf.method_10804(item.slot().ordinal());
            NetBuf.writeItem(buf, item.stack());
        }
        buf.method_52941(this.width);
        buf.method_52941(this.height);
        buf.method_52941(this.eyeHeight);
    }

    public static MobForm read(class_2540 buf) {
        int serial = buf.method_10816();
        class_1299 type = (class_1299)class_7923.field_41177.method_10200(buf.method_10816());
        List<class_2945.class_7834<?>> data = NetBuf.readEntityData(buf);
        class_1304[] slots = class_1304.values();
        int count = Math.min(buf.method_10816(), slots.length);
        ArrayList<Equipment> equipment = new ArrayList<Equipment>(count);
        for (int i = 0; i < count; ++i) {
            class_1304 slot = slots[class_3532.method_15340((int)buf.method_10816(), (int)0, (int)(slots.length - 1))];
            equipment.add(new Equipment(slot, NetBuf.readItem(buf)));
        }
        float width = MobForm.clampSize(buf.readFloat());
        float height = MobForm.clampSize(buf.readFloat());
        float eyeHeight = class_3532.method_15363((float)buf.readFloat(), (float)0.0f, (float)height);
        return new MobForm(serial, type, data, equipment, width, height, eyeHeight);
    }

    public Hitbox hitbox() {
        return new Hitbox(this.width, this.height, this.eyeHeight);
    }

    private static float clampSize(float size) {
        return Float.isFinite(size) ? class_3532.method_15363((float)size, (float)0.1f, (float)16.0f) : 1.0f;
    }

    /*
     * Enabled force condition propagation
     * Lifted jumps to return sites
     */
    @Override
    public boolean equals(Object other) {
        if (!(other instanceof MobForm)) return false;
        MobForm form = (MobForm)other;
        if (form.serial != this.serial) return false;
        if (form.type != this.type) return false;
        return true;
    }

    @Override
    public int hashCode() {
        return this.serial * 31 + class_7923.field_41177.method_10206(this.type);
    }

    @Override
    public String toString() {
        return "MobForm[" + String.valueOf(class_7923.field_41177.method_10221(this.type)) + " #" + this.serial + "]";
    }

    public record Equipment(class_1304 slot, class_1799 stack) {
    }
}

