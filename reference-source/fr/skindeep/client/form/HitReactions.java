/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1282
 *  net.minecraft.class_1297
 *  net.minecraft.class_1309
 *  net.minecraft.class_1657
 *  net.minecraft.class_1799
 *  net.minecraft.class_243
 *  net.minecraft.class_3489
 *  net.minecraft.class_3532
 *  net.minecraft.class_5819
 *  net.minecraft.class_742
 *  net.minecraft.class_8103
 *  org.jetbrains.annotations.Nullable
 */
package fr.skindeep.client.form;

import fr.skindeep.client.form.PartingSense;
import fr.skindeep.client.swarm.BodyFrame;
import fr.skindeep.client.swarm.Swarm;
import fr.skindeep.power.ArmTool;
import fr.skindeep.power.ToolArm;
import net.minecraft.class_1282;
import net.minecraft.class_1297;
import net.minecraft.class_1309;
import net.minecraft.class_1657;
import net.minecraft.class_1799;
import net.minecraft.class_243;
import net.minecraft.class_3489;
import net.minecraft.class_3532;
import net.minecraft.class_5819;
import net.minecraft.class_742;
import net.minecraft.class_8103;
import org.jetbrains.annotations.Nullable;

final class HitReactions {
    private final class_5819 random = class_5819.method_43047();
    private float blastTime = -100.0f;
    private float blastTorn;
    private float blastStrength;
    private float unplacedBlast = -100.0f;
    private static final float UNPLACED_WAIT = 0.5f;

    HitReactions() {
    }

    void react(class_742 victim, class_1282 source, Swarm swarm, BodyFrame body, PartingSense parting, double anchorX, double anchorY, double anchorZ, float time) {
        class_243 from = source.method_5510();
        class_1297 direct = source.method_5526();
        if (source.method_48789(class_8103.field_42249)) {
            if (from != null) {
                this.blast(victim, swarm, body, from, anchorX, anchorY, anchorZ, time);
            } else {
                this.unplacedBlast = time;
            }
            return;
        }
        if (source.method_48789(class_8103.field_42250)) {
            return;
        }
        if (direct instanceof class_1309) {
            class_1309 attacker = (class_1309)direct;
            if (source.method_5529() == attacker && attacker != victim) {
                if (HitReactions.isBlade(attacker.method_6047()) || HitReactions.hasBladeArm(attacker)) {
                    parting.slash(victim, attacker, time);
                } else {
                    this.blow(victim, swarm, attacker.method_33571(), null, 1.0f * (0.85f + 0.3f * this.random.method_43057()), anchorX, anchorY, anchorZ, time);
                }
                return;
            }
        }
        if (from == null) {
            return;
        }
        class_243 flight = direct != null ? direct.method_18798() : class_243.field_1353;
        this.blow(victim, swarm, from, flight.method_1027() > 1.0E-4 ? flight.method_1029() : null, 0.8f * (0.85f + 0.3f * this.random.method_43057()), anchorX, anchorY, anchorZ, time);
    }

    private static boolean isBlade(class_1799 stack) {
        return stack.method_31573(class_3489.field_42611) || stack.method_31573(class_3489.field_42612);
    }

    private static boolean hasBladeArm(class_1309 attacker) {
        if (!(attacker instanceof class_1657)) {
            return false;
        }
        class_1657 player = (class_1657)attacker;
        ArmTool arm = ToolArm.of(player);
        return arm == ArmTool.SWORD || arm == ArmTool.AXE;
    }

    private void blow(class_742 victim, Swarm swarm, class_243 from, @Nullable class_243 along, float strength, double anchorX, double anchorY, double anchorZ, float time) {
        float dz;
        float dy;
        float dx;
        double flat;
        float height = victim.method_17682();
        float half = victim.method_17681() * 0.5f;
        float y = class_3532.method_15363((float)((float)(from.field_1351 - anchorY)), (float)(0.15f * height), (float)(0.9f * height));
        double sx = from.field_1352 - anchorX;
        double sz = from.field_1350 - anchorZ;
        if (along != null) {
            sx = -along.field_1352;
            sz = -along.field_1350;
        }
        float ox = (flat = Math.sqrt(sx * sx + sz * sz)) > 1.0E-4 ? (float)(sx / flat) : 0.0f;
        float oz = flat > 1.0E-4 ? (float)(sz / flat) : 1.0f;
        float hx = ox * half;
        float hz = oz * half;
        if (along != null) {
            dx = (float)along.field_1352;
            dy = (float)along.field_1351;
            dz = (float)along.field_1350;
        } else {
            double ix = (double)hx - (from.field_1352 - anchorX);
            double iy = (double)y - (from.field_1351 - anchorY);
            double iz = (double)hz - (from.field_1350 - anchorZ);
            double len = Math.sqrt(ix * ix + iy * iy + iz * iz) + 1.0E-6;
            dx = (float)(ix / len);
            dy = (float)(iy / len);
            dz = (float)(iz / len);
        }
        swarm.onBlow(time, hx, y, hz, dx, dy, dz, strength);
    }

    void explosionAt(class_742 victim, Swarm swarm, BodyFrame body, class_243 at, double anchorX, double anchorY, double anchorZ, float time) {
        if (time - this.unplacedBlast > 0.5f) {
            return;
        }
        this.unplacedBlast = -100.0f;
        this.blast(victim, swarm, body, at, anchorX, anchorY, anchorZ, time);
    }

    float lastTorn() {
        return this.blastTorn;
    }

    void burst(class_742 victim, Swarm swarm, BodyFrame body, class_243 at, double anchorX, double anchorY, double anchorZ, float time) {
        this.blast(victim, swarm, body, at, anchorX, anchorY, anchorZ, time);
    }

    private void blast(class_742 victim, Swarm swarm, BodyFrame body, class_243 at, double anchorX, double anchorY, double anchorZ, float time) {
        float ex = (float)(at.field_1352 - anchorX);
        float ey = (float)(at.field_1351 - anchorY);
        float ez = (float)(at.field_1350 - anchorZ);
        float middle = victim.method_17682() * 0.5f;
        float distance = (float)Math.sqrt(ex * ex + (ey - middle) * (ey - middle) + ez * ez);
        float strength = class_3532.method_15363((float)((7.0f - distance) / 5.8f), (float)0.0f, (float)1.0f);
        swarm.onBlast(body, time, ex, ey, ez, strength);
        this.blastTime = time;
        this.blastTorn = swarm.blastTornShare();
        this.blastStrength = strength;
    }

    float armVisibility(float time) {
        float u = time - this.blastTime;
        if (u < 0.0f || this.blastTorn <= 0.0f) {
            return 1.0f;
        }
        float gone = HitReactions.smooth(class_3532.method_15363((float)(u / 0.08f), (float)0.0f, (float)1.0f));
        float back = 2.75f * (0.6f + 0.4f * this.blastStrength) + 0.315f;
        return 1.0f - Math.min(1.0f, this.blastTorn * 1.4f) * (gone *= 1.0f - HitReactions.smooth(class_3532.method_15363((float)((u - back) / 0.35f), (float)0.0f, (float)1.0f)));
    }

    private static float smooth(float t) {
        return t * t * (3.0f - 2.0f * t);
    }
}

