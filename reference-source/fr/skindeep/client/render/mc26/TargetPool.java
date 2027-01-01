/*
 * Decompiled with CFR 0.152.
 */
package fr.skindeep.client.render.mc26;

import fr.skindeep.client.render.mc26.SubmittedTarget;
import java.util.ArrayList;
import java.util.List;

public final class TargetPool {
    private final List<SubmittedTarget> targets = new ArrayList<SubmittedTarget>();
    private int used;

    public void begin() {
        this.used = 0;
    }

    public SubmittedTarget next() {
        if (this.used == this.targets.size()) {
            this.targets.add(new SubmittedTarget());
        }
        SubmittedTarget target = this.targets.get(this.used++);
        target.begin();
        return target;
    }
}

