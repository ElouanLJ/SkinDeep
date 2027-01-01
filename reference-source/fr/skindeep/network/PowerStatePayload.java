/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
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
import fr.skindeep.network.PowerState;
import net.minecraft.class_2540;
import net.minecraft.class_2960;
import net.minecraft.class_8710;
import net.minecraft.class_9129;
import net.minecraft.class_9139;

public record PowerStatePayload(PowerState state) implements ModPayload,
class_8710
{
    public static final class_2960 ID = SkinDeep.id("power_state");
    public static final class_8710.class_9154<PowerStatePayload> TYPE = new class_8710.class_9154(ID);
    public static final class_9139<class_9129, PowerStatePayload> STREAM_CODEC = class_8710.method_56484(PowerStatePayload::write, PowerStatePayload::read);

    @Override
    public class_2960 payloadId() {
        return ID;
    }

    @Override
    public void write(class_2540 buf) {
        this.state.write(buf);
    }

    public static PowerStatePayload read(class_2540 buf) {
        return new PowerStatePayload(PowerState.read(buf));
    }

    public class_8710.class_9154<PowerStatePayload> method_56479() {
        return TYPE;
    }
}

