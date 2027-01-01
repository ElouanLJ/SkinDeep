/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_3532
 *  net.minecraft.class_638
 *  org.jetbrains.annotations.Nullable
 */
package fr.skindeep.client.form;

import fr.skindeep.client.disguise.BlockSkin;
import fr.skindeep.client.disguise.DisguiseShape;
import fr.skindeep.client.disguise.FluidPuddle;
import fr.skindeep.client.disguise.FluidSurface;
import fr.skindeep.client.render.TerrainOverlay;
import fr.skindeep.client.swarm.Swarm;
import fr.skindeep.network.Disguise;
import net.minecraft.class_3532;
import net.minecraft.class_638;
import org.jetbrains.annotations.Nullable;

final class DisguiseStages {
    private Stage stage = Stage.NONE;
    private float time;
    @Nullable
    private Disguise disguise;
    @Nullable
    private DisguiseShape shape;
    @Nullable
    private FluidPuddle puddle;
    private boolean inTerrain;

    DisguiseStages() {
    }

    boolean idle() {
        return this.stage == Stage.NONE;
    }

    boolean isSolidBlock() {
        return this.stage == Stage.SOLID && this.disguise != null;
    }

    @Nullable
    FluidSurface surface() {
        return this.puddle != null ? this.puddle.surface : null;
    }

    float shadowScale() {
        if (this.shape == null) {
            return 1.0f;
        }
        DisguiseShape.Timing timing = this.shape.timing;
        return switch (this.stage.ordinal()) {
            default -> throw new MatchException(null, null);
            case 1 -> 1.0f - class_3532.method_15363((float)(this.time / timing.wave()), (float)0.0f, (float)1.0f);
            case 2 -> 0.0f;
            case 3 -> class_3532.method_15363((float)(this.time / timing.breaking()), (float)0.0f, (float)1.0f);
            case 0 -> 1.0f;
        };
    }

    boolean inTerrain() {
        return this.inTerrain;
    }

    @Nullable
    Disguise disguise() {
        return this.stage == Stage.NONE ? null : this.disguise;
    }

    @Nullable
    DisguiseShape shape() {
        return this.stage == Stage.NONE ? null : this.shape;
    }

    boolean forming() {
        return this.stage != Stage.BREAKING;
    }

    float time() {
        return this.stage == Stage.SOLID ? Float.MAX_VALUE : this.time;
    }

    void update(int owner, @Nullable Disguise want, Swarm swarm, class_638 level, float dt) {
        this.time += dt;
        if (this.shape != null && this.shape.owner != swarm && this.disguise != null) {
            this.plan(this.disguise, swarm, level);
        }
        switch (this.stage.ordinal()) {
            case 0: {
                if (want == null) break;
                this.start(want, swarm, level);
                break;
            }
            case 1: {
                if (want == null) {
                    this.enter(Stage.BREAKING);
                    break;
                }
                if (!(this.time >= this.shape.timing.forming())) break;
                this.enter(Stage.SOLID);
                break;
            }
            case 2: {
                boolean leaving;
                boolean bl = leaving = want == null || !want.equals(this.disguise);
                if (this.puddle != null) {
                    boolean bl2 = this.inTerrain = !leaving && TerrainOverlay.show(owner, this.puddle.surface.cells);
                    if (leaving && !TerrainOverlay.hide(owner)) break;
                }
                if (want == null) {
                    this.enter(Stage.BREAKING);
                    break;
                }
                if (!leaving) break;
                this.start(want, swarm, level);
                break;
            }
            case 3: {
                if (want != null) {
                    this.start(want, swarm, level);
                    break;
                }
                if (!(this.time >= this.shape.timing.breaking())) break;
                this.stage = Stage.NONE;
                this.shape = null;
                this.puddle = null;
                this.disguise = null;
            }
        }
        this.updatePatches();
    }

    private void updatePatches() {
        if (this.shape != null && this.shape.patches() != null) {
            this.shape.patches().update(this.forming(), this.time());
        }
    }

    void fill(Swarm.Motion m) {
        m.disguise = this.shape();
        m.disguiseForming = this.forming();
        m.disguiseTime = this.time();
    }

    private void start(Disguise want, Swarm swarm, class_638 level) {
        this.disguise = want;
        this.plan(want, swarm, level);
        this.enter(Stage.FORMING);
    }

    private void plan(Disguise target, Swarm swarm, class_638 level) {
        if (target.isFluid()) {
            this.puddle = FluidPuddle.of(swarm, target, level);
            this.shape = this.puddle.shape;
        } else {
            this.puddle = null;
            this.shape = DisguiseShape.forBody(swarm, BlockSkin.of(target.state(), target.pos(), level));
        }
    }

    private void enter(Stage next) {
        this.stage = next;
        this.inTerrain = false;
        this.time = 0.0f;
    }

    private static enum Stage {
        NONE,
        FORMING,
        SOLID,
        BREAKING;

    }
}

