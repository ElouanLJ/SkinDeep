/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_243
 *  net.minecraft.class_2540
 *  org.jetbrains.annotations.Nullable
 */
package fr.skindeep.network;

import fr.skindeep.network.NetBuf;
import fr.skindeep.network.Passage;
import net.minecraft.class_243;
import net.minecraft.class_2540;
import org.jetbrains.annotations.Nullable;

public record Transfer(double x, double y, double z, int serial, @Nullable Passage passage) {
    public Transfer(double x, double y, double z, int serial) {
        this(x, y, z, serial, null);
    }

    public void write(class_2540 buf) {
        buf.method_52940(this.x);
        buf.method_52940(this.y);
        buf.method_52940(this.z);
        buf.method_10804(this.serial);
        NetBuf.writeNullable(buf, this.passage, (b, p) -> p.write(b));
    }

    public static Transfer read(class_2540 buf) {
        return new Transfer(buf.readDouble(), buf.readDouble(), buf.readDouble(), buf.method_10816(), NetBuf.readNullable(buf, Passage::read));
    }

    public class_243 pos() {
        return new class_243(this.x, this.y, this.z);
    }
}

