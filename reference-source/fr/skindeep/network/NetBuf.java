/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1799
 *  net.minecraft.class_2540
 *  net.minecraft.class_2945$class_7834
 *  net.minecraft.class_9129
 */
package fr.skindeep.network;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.class_1799;
import net.minecraft.class_2540;
import net.minecraft.class_2945;
import net.minecraft.class_9129;

public final class NetBuf {
    private NetBuf() {
    }

    public static void writeItem(class_2540 buf, class_1799 stack) {
        class_1799.field_49268.encode((Object)((class_9129)buf), (Object)stack);
    }

    public static class_1799 readItem(class_2540 buf) {
        return (class_1799)class_1799.field_49268.decode((Object)((class_9129)buf));
    }

    public static void writeEntityData(class_2540 buf, List<class_2945.class_7834<?>> data) {
        for (class_2945.class_7834<?> value : data) {
            value.method_46361((class_9129)buf);
        }
        buf.method_52997(255);
    }

    public static List<class_2945.class_7834<?>> readEntityData(class_2540 buf) {
        short id;
        ArrayList data = new ArrayList();
        while ((id = buf.readUnsignedByte()) != 255) {
            data.add(class_2945.class_7834.method_46362((class_9129)((class_9129)buf), (int)id));
        }
        return data;
    }

    public static <T> void writeNullable(class_2540 buf, T value, Writer<T> writer) {
        buf.method_52964(value != null);
        if (value != null) {
            writer.write(buf, value);
        }
    }

    public static <T> T readNullable(class_2540 buf, Reader<T> reader) {
        return buf.readBoolean() ? (T)reader.read(buf) : null;
    }

    @FunctionalInterface
    public static interface Writer<T> {
        public void write(class_2540 var1, T var2);
    }

    @FunctionalInterface
    public static interface Reader<T> {
        public T read(class_2540 var1);
    }
}

