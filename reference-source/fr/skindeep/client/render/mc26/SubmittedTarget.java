/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_11659
 *  net.minecraft.class_1921
 *  net.minecraft.class_4587
 *  net.minecraft.class_4588
 */
package fr.skindeep.client.render.mc26;

import fr.skindeep.client.render.DrawTarget;
import fr.skindeep.client.render.mc26.VertexRecording;
import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.class_11659;
import net.minecraft.class_1921;
import net.minecraft.class_4587;
import net.minecraft.class_4588;

public final class SubmittedTarget
implements DrawTarget {
    private final Map<class_1921, VertexRecording> byType = new IdentityHashMap<class_1921, VertexRecording>();
    private final List<VertexRecording> order = new ArrayList<VertexRecording>();

    public void begin() {
        for (VertexRecording recording : this.order) {
            recording.clear();
        }
        this.order.clear();
    }

    @Override
    public class_4588 buffer(class_1921 type) {
        VertexRecording recording = this.byType.computeIfAbsent(type, t -> new VertexRecording());
        if (recording.isEmpty() && !this.order.contains(recording)) {
            recording.type = type;
            this.order.add(recording);
        }
        return recording;
    }

    public void submit(class_11659 collector, class_4587 poseStack) {
        for (VertexRecording recording : this.order) {
            if (recording.isEmpty()) continue;
            collector.method_73483(poseStack, recording.type, (pose, buffer) -> recording.replay(buffer));
        }
    }
}

