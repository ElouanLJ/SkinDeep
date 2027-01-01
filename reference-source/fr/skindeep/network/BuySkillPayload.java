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
import net.minecraft.class_2540;
import net.minecraft.class_2960;
import net.minecraft.class_8710;
import net.minecraft.class_9129;
import net.minecraft.class_9139;

public record BuySkillPayload(String skill) implements ModPayload,
class_8710
{
    public static final class_2960 ID = SkinDeep.id("buy_skill");
    public static final class_8710.class_9154<BuySkillPayload> TYPE = new class_8710.class_9154(ID);
    public static final class_9139<class_9129, BuySkillPayload> STREAM_CODEC = class_8710.method_56484(BuySkillPayload::write, BuySkillPayload::read);

    @Override
    public class_2960 payloadId() {
        return ID;
    }

    @Override
    public void write(class_2540 buf) {
        buf.method_10814(this.skill);
    }

    public static BuySkillPayload read(class_2540 buf) {
        return new BuySkillPayload(buf.method_19772());
    }

    public class_8710.class_9154<BuySkillPayload> method_56479() {
        return TYPE;
    }
}

