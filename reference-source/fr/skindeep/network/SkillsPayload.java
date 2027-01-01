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
import fr.skindeep.ability.Ability;
import fr.skindeep.network.ModPayload;
import java.util.EnumSet;
import java.util.Set;
import java.util.TreeSet;
import net.minecraft.class_2540;
import net.minecraft.class_2960;
import net.minecraft.class_8710;
import net.minecraft.class_9129;
import net.minecraft.class_9139;

public record SkillsPayload(boolean enabled, Set<Ability> owned, Set<String> forms) implements ModPayload,
class_8710
{
    public static final class_2960 ID = SkinDeep.id("skills");
    public static final class_8710.class_9154<SkillsPayload> TYPE = new class_8710.class_9154(ID);
    public static final class_9139<class_9129, SkillsPayload> STREAM_CODEC = class_8710.method_56484(SkillsPayload::write, SkillsPayload::read);

    @Override
    public class_2960 payloadId() {
        return ID;
    }

    @Override
    public void write(class_2540 buf) {
        buf.method_52964(this.enabled);
        buf.method_10804(this.owned.size());
        for (Ability ability : this.owned) {
            buf.method_10814(ability.id());
        }
        buf.method_10804(this.forms.size());
        for (String form : this.forms) {
            buf.method_10814(form);
        }
    }

    public static SkillsPayload read(class_2540 buf) {
        boolean enabled = buf.readBoolean();
        int count = buf.method_10816();
        EnumSet<Ability> owned = EnumSet.noneOf(Ability.class);
        for (int i = 0; i < count; ++i) {
            Ability ability = Ability.byId(buf.method_19772());
            if (ability == null) continue;
            owned.add(ability);
        }
        int formCount = buf.method_10816();
        TreeSet<String> forms = new TreeSet<String>();
        for (int i = 0; i < formCount; ++i) {
            forms.add(buf.method_19772());
        }
        return new SkillsPayload(enabled, owned, forms);
    }

    public class_8710.class_9154<SkillsPayload> method_56479() {
        return TYPE;
    }
}

