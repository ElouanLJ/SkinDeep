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
import fr.skindeep.ability.AbilitySet;
import fr.skindeep.network.ModPayload;
import net.minecraft.class_2540;
import net.minecraft.class_2960;
import net.minecraft.class_8710;
import net.minecraft.class_9129;
import net.minecraft.class_9139;

public record AbilityRulesPayload(AbilitySet rules, boolean admin, boolean skillTree) implements ModPayload,
class_8710
{
    public static final class_2960 ID = SkinDeep.id("ability_rules");
    public static final class_8710.class_9154<AbilityRulesPayload> TYPE = new class_8710.class_9154(ID);
    public static final class_9139<class_9129, AbilityRulesPayload> STREAM_CODEC = class_8710.method_56484(AbilityRulesPayload::write, AbilityRulesPayload::read);

    @Override
    public class_2960 payloadId() {
        return ID;
    }

    @Override
    public void write(class_2540 buf) {
        this.rules.write(buf);
        buf.method_52964(this.admin);
        buf.method_52964(this.skillTree);
    }

    public static AbilityRulesPayload read(class_2540 buf) {
        return new AbilityRulesPayload(AbilitySet.read(buf), buf.readBoolean(), buf.readBoolean());
    }

    public class_8710.class_9154<AbilityRulesPayload> method_56479() {
        return TYPE;
    }
}

