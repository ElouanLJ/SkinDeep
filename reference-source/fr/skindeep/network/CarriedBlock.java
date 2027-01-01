/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_2246
 *  net.minecraft.class_2248
 *  net.minecraft.class_2338
 *  net.minecraft.class_2540
 *  net.minecraft.class_2680
 *  org.jetbrains.annotations.Nullable
 */
package fr.skindeep.network;

import fr.skindeep.network.NetBuf;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.class_2246;
import net.minecraft.class_2248;
import net.minecraft.class_2338;
import net.minecraft.class_2540;
import net.minecraft.class_2680;
import org.jetbrains.annotations.Nullable;

public record CarriedBlock(class_2338 origin, class_2680 state, int serial, float distance, @Nullable class_2338 target, boolean landed, List<class_2338> cells) {
    public CarriedBlock(class_2338 origin, class_2680 state, int serial, float distance) {
        this(origin, state, serial, distance, null, false, List.of());
    }

    public static CarriedBlock water(class_2680 state, int serial, float distance, List<class_2338> cells) {
        return new CarriedBlock(cells.get(0), state, serial, distance, null, false, List.copyOf(cells));
    }

    public boolean isWater() {
        return !this.cells.isEmpty();
    }

    public int amount() {
        return Math.max(1, this.cells.size());
    }

    public CarriedBlock settlingAt(class_2338 pos) {
        return new CarriedBlock(this.origin, this.state, this.serial, this.distance, pos, false, this.cells);
    }

    public CarriedBlock asLanded() {
        return new CarriedBlock(this.origin, this.state, this.serial, this.distance, this.target, true, this.cells);
    }

    public void write(class_2540 buf) {
        buf.method_10807(this.origin);
        buf.method_10804(class_2248.field_10651.method_10206((Object)this.state));
        buf.method_10804(this.serial);
        buf.method_52941(this.distance);
        NetBuf.writeNullable(buf, this.target, (b, p) -> b.method_10807(p));
        buf.method_52964(this.landed);
        buf.method_10804(this.cells.size());
        for (class_2338 cell : this.cells) {
            buf.method_10807(cell);
        }
    }

    public static CarriedBlock read(class_2540 buf) {
        class_2338 origin = buf.method_10811();
        class_2680 state = (class_2680)class_2248.field_10651.method_10200(buf.method_10816());
        int serial = buf.method_10816();
        float distance = buf.readFloat();
        class_2338 target = NetBuf.readNullable(buf, b -> b.method_10811());
        boolean landed = buf.readBoolean();
        int count = Math.min(buf.method_10816(), 256);
        ArrayList<class_2338> cells = new ArrayList<class_2338>(count);
        for (int i = 0; i < count; ++i) {
            cells.add(buf.method_10811());
        }
        return new CarriedBlock(origin, state != null ? state : class_2246.field_10340.method_9564(), serial, distance, target, landed, List.copyOf(cells));
    }
}

