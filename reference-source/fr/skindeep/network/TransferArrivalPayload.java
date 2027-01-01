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
import fr.skindeep.network.Transfer;
import net.minecraft.class_2540;
import net.minecraft.class_2960;
import net.minecraft.class_8710;
import net.minecraft.class_9129;
import net.minecraft.class_9139;

public record TransferArrivalPayload(Transfer transfer) implements ModPayload,
class_8710
{
    public static final class_2960 ID = SkinDeep.id("transfer_arrival");
    public static final class_8710.class_9154<TransferArrivalPayload> TYPE = new class_8710.class_9154(ID);
    public static final class_9139<class_9129, TransferArrivalPayload> STREAM_CODEC = class_8710.method_56484(TransferArrivalPayload::write, TransferArrivalPayload::read);

    @Override
    public class_2960 payloadId() {
        return ID;
    }

    @Override
    public void write(class_2540 buf) {
        this.transfer.write(buf);
    }

    public static TransferArrivalPayload read(class_2540 buf) {
        return new TransferArrivalPayload(Transfer.read(buf));
    }

    public class_8710.class_9154<TransferArrivalPayload> method_56479() {
        return TYPE;
    }
}

