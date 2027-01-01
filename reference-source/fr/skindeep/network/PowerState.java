/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_2540
 *  org.jetbrains.annotations.Nullable
 */
package fr.skindeep.network;

import fr.skindeep.network.CarriedBlock;
import fr.skindeep.network.Disguise;
import fr.skindeep.network.MobForm;
import fr.skindeep.network.NetBuf;
import fr.skindeep.network.Transfer;
import fr.skindeep.power.ArmTool;
import java.util.Objects;
import net.minecraft.class_2540;
import org.jetbrains.annotations.Nullable;

public record PowerState(boolean swarm, @Nullable Transfer transfer, boolean cube, @Nullable Disguise disguise, @Nullable MobForm mob, boolean boat, boolean climb, @Nullable CarriedBlock carry, int smother, boolean mobPose, ArmTool arm) {
    public static final PowerState HUMAN = new PowerState(false, null, false, null, null, false, false, null, -1, false, ArmTool.OFF);

    public void write(class_2540 buf) {
        buf.method_52964(this.swarm);
        NetBuf.writeNullable(buf, this.transfer, (b, t) -> t.write(b));
        buf.method_52964(this.cube);
        NetBuf.writeNullable(buf, this.disguise, (b, d) -> d.write(b));
        NetBuf.writeNullable(buf, this.mob, (b, m) -> m.write(b));
        buf.method_52964(this.boat);
        buf.method_52964(this.climb);
        NetBuf.writeNullable(buf, this.carry, (b, c) -> c.write(b));
        buf.method_10804(this.smother + 1);
        buf.method_52964(this.mobPose);
        buf.method_10804(this.arm.ordinal());
    }

    public static PowerState read(class_2540 buf) {
        boolean swarm = buf.readBoolean();
        Transfer transfer = NetBuf.readNullable(buf, Transfer::read);
        boolean cube = buf.readBoolean();
        Disguise disguise = NetBuf.readNullable(buf, Disguise::read);
        MobForm mob = NetBuf.readNullable(buf, MobForm::read);
        boolean boat = buf.readBoolean();
        boolean climb = buf.readBoolean();
        CarriedBlock carry = NetBuf.readNullable(buf, CarriedBlock::read);
        int smother = buf.method_10816() - 1;
        boolean mobPose = buf.readBoolean();
        ArmTool arm = ArmTool.byOrdinal(buf.method_10816());
        return new PowerState(swarm, transfer, cube, disguise, mob, boat, climb, carry, smother, mobPose, arm);
    }

    public PowerState withArm(ArmTool arm) {
        return new PowerState(this.swarm, this.transfer, this.cube, this.disguise, this.mob, this.boat, this.climb, this.carry, this.smother, this.mobPose, arm);
    }

    public boolean changesSize(PowerState other) {
        return this.cube != other.cube || this.smother != other.smother || this.climb != other.climb || !Objects.equals(this.disguise, other.disguise) || !Objects.equals(this.mob, other.mob);
    }
}

