/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_243
 *  net.minecraft.class_2540
 *  net.minecraft.class_2960
 *  net.minecraft.class_8710
 *  net.minecraft.class_8710$class_9154
 *  net.minecraft.class_9129
 *  net.minecraft.class_9139
 */
package fr.skindeep.network;

import fr.skindeep.SkinDeep;
import fr.skindeep.network.ModPayload;
import net.minecraft.class_243;
import net.minecraft.class_2540;
import net.minecraft.class_2960;
import net.minecraft.class_8710;
import net.minecraft.class_9129;
import net.minecraft.class_9139;

public record MobActionPayload(int action, class_243 target, int entityId) implements ModPayload,
class_8710
{
    public static final class_2960 ID = SkinDeep.id("mob_action");
    public static final class_8710.class_9154<MobActionPayload> TYPE = new class_8710.class_9154(ID);
    public static final class_9139<class_9129, MobActionPayload> STREAM_CODEC = class_8710.method_56484(MobActionPayload::write, MobActionPayload::read);

    @Override
    public class_2960 payloadId() {
        return ID;
    }

    @Override
    public void write(class_2540 buf) {
        buf.method_10804(this.action);
        buf.method_52940(this.target.field_1352);
        buf.method_52940(this.target.field_1351);
        buf.method_52940(this.target.field_1350);
        buf.method_10804(this.entityId + 1);
    }

    public static MobActionPayload read(class_2540 buf) {
        return new MobActionPayload(buf.method_10816(), new class_243(buf.readDouble(), buf.readDouble(), buf.readDouble()), buf.method_10816() - 1);
    }

    public class_8710.class_9154<MobActionPayload> method_56479() {
        return TYPE;
    }
}

