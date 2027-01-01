/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1657
 *  net.minecraft.class_1937
 *  net.minecraft.class_1944
 *  net.minecraft.class_2338
 *  net.minecraft.class_2394
 *  net.minecraft.class_2398
 *  net.minecraft.class_243
 *  net.minecraft.class_2680
 *  net.minecraft.class_638
 *  org.jetbrains.annotations.Nullable
 */
package fr.skindeep.client.form;

import fr.skindeep.client.disguise.BlockSkin;
import fr.skindeep.client.disguise.FluidSkin;
import fr.skindeep.client.swarm.BlockSwarm;
import fr.skindeep.network.CarriedBlock;
import fr.skindeep.power.BlockLift;
import fr.skindeep.power.WaterLift;
import java.util.List;
import net.minecraft.class_1657;
import net.minecraft.class_1937;
import net.minecraft.class_1944;
import net.minecraft.class_2338;
import net.minecraft.class_2394;
import net.minecraft.class_2398;
import net.minecraft.class_243;
import net.minecraft.class_2680;
import net.minecraft.class_638;
import org.jetbrains.annotations.Nullable;

public final class CarryStages {
    private static final int HANDOVER_FRAMES = 5;
    private static final float HANDOVER_TIME = 0.12f;
    private static final float SETTLED_TIMEOUT = 3.0f;
    private static final float WATER_TIMEOUT = 5.0f;
    private Stage stage = Stage.HELD;
    private CarriedBlock carry;
    private boolean dropped;
    @Nullable
    private BlockSwarm swarm;
    private float homeX;
    private float homeY;
    private float homeZ;
    private boolean homeSet;
    @Nullable
    private class_2338 target;
    @Nullable
    private class_2680 targetState;
    private float seenTime = -1.0f;
    private int seenFrames;
    private float settledTime = -1.0f;
    private float settleTime;
    private int light;

    CarryStages(CarriedBlock carry) {
        this.carry = carry;
    }

    int serial() {
        return this.carry.serial();
    }

    void want(@Nullable CarriedBlock wanted) {
        if (wanted == null) {
            this.dropped = true;
        } else {
            this.carry = wanted;
        }
    }

    @Nullable
    public BlockSwarm swarm() {
        return this.stage == Stage.DONE || this.stage == Stage.HELD && this.carry.isWater() ? null : this.swarm;
    }

    public int light() {
        return this.light;
    }

    boolean settled() {
        return this.stage == Stage.SETTLING && this.swarm != null && this.swarm.settled();
    }

    boolean done() {
        return this.stage == Stage.DONE;
    }

    void frame(@Nullable class_1657 player, class_638 level, float partialTick, float time, float dt) {
        if (this.swarm == null) {
            class_2338 origin = this.carry.origin();
            BlockSkin skin = this.carry.isWater() ? FluidSkin.ofWater(level, origin, this.carry.cells(), 2400) : BlockSkin.whole(this.carry.state(), origin, level);
            this.swarm = new BlockSwarm(skin, (double)origin.method_10263() + 0.5, (double)origin.method_10264() + 0.5, (double)origin.method_10260() + 0.5, this.carry.isWater() ? this.carry.amount() : 0);
        }
        switch (this.stage.ordinal()) {
            case 0: {
                if (level.method_8320(this.carry.origin()).equals((Object)this.carry.state())) {
                    if (this.dropped) {
                        this.stage = Stage.DONE;
                    }
                    this.seenTime = -1.0f;
                    this.seenFrames = 0;
                    break;
                }
                if (!this.carry.isWater() && !this.handedOver(time)) break;
                this.swarm.release(time);
                this.stage = Stage.CARRIED;
                break;
            }
            case 1: {
                if (this.carry.target() != null || this.dropped) {
                    this.settle(level, this.carry.target() != null ? this.carry.target() : this.carry.origin(), time);
                    break;
                }
                if (player != null && this.carry.isWater()) {
                    class_243 point = BlockLift.homePoint(player, this.carry.distance(), this.swarm.waterRadius() + 0.3f, partialTick);
                    this.glideHome(point.field_1352, point.field_1351, point.field_1350, dt);
                    break;
                }
                if (player == null) break;
                class_2338 cell = BlockLift.homeCell(player, this.carry.distance(), partialTick);
                this.glideHome((double)cell.method_10263() + 0.5, (double)cell.method_10264() + 0.5, (double)cell.method_10260() + 0.5, dt);
                break;
            }
            case 2: {
                if (this.swarm.isWater()) {
                    if (!this.swarm.melted() && !(time - this.settleTime > 5.0f)) break;
                    this.stage = Stage.DONE;
                    break;
                }
                if (!this.swarm.settled()) break;
                if (this.settledTime < 0.0f) {
                    this.settledTime = time;
                }
                if (this.targetState != null && level.method_8320(this.target).method_26204() == this.targetState.method_26204()) {
                    if (!this.handedOver(time)) break;
                    this.stage = Stage.DONE;
                    break;
                }
                if (!(time - this.settledTime > 3.0f)) break;
                this.stage = Stage.DONE;
                break;
            }
        }
        if (this.stage == Stage.DONE) {
            return;
        }
        if (this.stage == Stage.CARRIED) {
            this.swarm.pushHome(time, this.homeX, this.homeY, this.homeZ);
        }
        this.swarm.step(time, dt);
        this.splash(level);
        this.light = CarryStages.lightAt(level, class_2338.method_49637((double)(this.swarm.refX + (double)this.homeX), (double)(this.swarm.refY + (double)this.homeY), (double)(this.swarm.refZ + (double)this.homeZ)));
    }

    private void splash(class_638 level) {
        for (int i = 0; i < this.swarm.justMergedCount(); ++i) {
            int k = this.swarm.justMerged(i);
            if (k % 4 != 0) continue;
            level.method_8406((class_2394)class_2398.field_11202, this.swarm.refX + (double)this.swarm.px[k], this.swarm.refY + (double)this.swarm.py[k], this.swarm.refZ + (double)this.swarm.pz[k], 0.0, 0.1, 0.0);
        }
    }

    private void glideHome(double worldX, double worldY, double worldZ, float dt) {
        float x = (float)(worldX - this.swarm.refX);
        float y = (float)(worldY - this.swarm.refY);
        float z = (float)(worldZ - this.swarm.refZ);
        if (!this.homeSet) {
            this.homeX = 0.0f;
            this.homeY = 0.0f;
            this.homeZ = 0.0f;
            this.homeSet = true;
        }
        float f = 1.0f - (float)Math.exp(-dt * 16.0f);
        this.homeX += (x - this.homeX) * f;
        this.homeY += (y - this.homeY) * f;
        this.homeZ += (z - this.homeZ) * f;
    }

    private void settle(class_638 level, class_2338 at, float time) {
        this.target = at;
        this.settleTime = time;
        if (this.carry.isWater()) {
            List<class_2338> cells = WaterLift.pourCells((class_1937)level, at, this.carry.amount());
            if (cells.isEmpty()) {
                cells = List.of(at);
            }
            float[] centers = new float[cells.size() * 3];
            for (int i = 0; i < cells.size(); ++i) {
                centers[i * 3] = (float)((double)cells.get(i).method_10263() + 0.5 - this.swarm.refX);
                centers[i * 3 + 1] = (float)((double)cells.get(i).method_10264() + 0.5 - this.swarm.refY);
                centers[i * 3 + 2] = (float)((double)cells.get(i).method_10260() + 0.5 - this.swarm.refZ);
            }
            this.swarm.pour(time, centers);
            this.stage = Stage.SETTLING;
            return;
        }
        this.targetState = BlockLift.setState((class_1937)level, at, this.carry.state());
        this.homeX = (float)((double)at.method_10263() + 0.5 - this.swarm.refX);
        this.homeY = (float)((double)at.method_10264() + 0.5 - this.swarm.refY);
        this.homeZ = (float)((double)at.method_10260() + 0.5 - this.swarm.refZ);
        this.swarm.settle(time, this.homeX, this.homeY, this.homeZ, BlockSkin.whole(this.targetState, at, level));
        this.stage = Stage.SETTLING;
        this.seenTime = -1.0f;
        this.seenFrames = 0;
    }

    private boolean handedOver(float time) {
        if (this.seenTime < 0.0f) {
            this.seenTime = time;
        }
        return ++this.seenFrames >= 5 && time - this.seenTime >= 0.12f;
    }

    private static int lightAt(class_638 level, class_2338 pos) {
        int block = level.method_8314(class_1944.field_9282, pos);
        int sky = level.method_8314(class_1944.field_9284, pos);
        return block << 4 | sky << 20;
    }

    private static enum Stage {
        HELD,
        CARRIED,
        SETTLING,
        DONE;

    }
}

