/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.logging.LogUtils
 *  it.unimi.dsi.fastutil.longs.LongOpenHashSet
 *  net.minecraft.class_1297
 *  net.minecraft.class_1306
 *  net.minecraft.class_1309
 *  net.minecraft.class_1921
 *  net.minecraft.class_2960
 *  net.minecraft.class_4588
 *  net.minecraft.class_742
 *  org.slf4j.Logger
 */
package fr.skindeep.client.swarm;

import com.mojang.logging.LogUtils;
import fr.skindeep.client.render.DrawTarget;
import fr.skindeep.client.render.VoxelTypes;
import fr.skindeep.client.swarm.RawQuads;
import fr.skindeep.client.swarm.SkinPixels;
import fr.skindeep.client.swarm.SpyConsumer;
import fr.skindeep.client.swarm.mc26.ModelDraw;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import net.minecraft.class_1297;
import net.minecraft.class_1306;
import net.minecraft.class_1309;
import net.minecraft.class_1921;
import net.minecraft.class_2960;
import net.minecraft.class_4588;
import net.minecraft.class_742;
import org.slf4j.Logger;

public final class BodyCapture {
    private static final Logger LOG = LogUtils.getLogger();
    private static boolean capturing;
    private static boolean failureLogged;
    private static final Map<class_1921, Optional<class_2960>> TEXTURE_OF;
    private final QuadSink sink = new QuadSink();
    private final Map<class_1921, class_4588> recorders = new IdentityHashMap<class_1921, class_4588>();
    private class_2960 skin;
    private Set<class_1921> skinTypes = Set.of();
    private boolean allLayers;
    private boolean withArmor;
    private final LongOpenHashSet glintKeys = new LongOpenHashSet();
    private final GlintRecorder glintRecorder = new GlintRecorder(this.glintKeys);
    private final DrawTarget spy = this::bufferFor;

    public static boolean isCapturing() {
        return capturing;
    }

    public boolean capture(class_742 player, float partialTick, RawQuads out) {
        this.useSkin(player);
        this.withArmor = true;
        return this.record((class_1297)player, out, () -> ModelDraw.entity((class_1297)player, partialTick, this.spy));
    }

    public boolean captureEntity(class_1309 entity, float partialTick, RawQuads out) {
        this.allLayers = true;
        this.withArmor = false;
        return this.record((class_1297)entity, out, () -> ModelDraw.entity((class_1297)entity, partialTick, this.spy));
    }

    public boolean captureArm(class_742 player, class_1306 arm, RawQuads out) {
        this.useSkin(player);
        this.withArmor = false;
        boolean[] drawn = new boolean[]{false};
        return this.record((class_1297)player, out, () -> {
            drawn[0] = ModelDraw.arm(player, arm, this.spy);
        }) && drawn[0];
    }

    private void useSkin(class_742 player) {
        this.allLayers = false;
        class_2960 texture = player.method_52814().comp_1626().comp_3627();
        if (!texture.equals((Object)this.skin)) {
            this.skin = texture;
            this.skinTypes = Set.of(VoxelTypes.skinTypes(texture));
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private boolean record(class_1297 entity, RawQuads out, Runnable render) {
        out.types.clear();
        out.textures.clear();
        out.covering.clear();
        out.glinting.clear();
        this.recorders.clear();
        this.glintKeys.clear();
        this.glintRecorder.vertex = 0;
        if (!this.allLayers) {
            out.types.add(VoxelTypes.entityTranslucent(this.skin));
            out.textures.add(this.skin);
        }
        this.sink.begin(out);
        capturing = true;
        try {
            render.run();
        }
        catch (RuntimeException e) {
            if (!failureLogged) {
                failureLogged = true;
                LOG.warn("Skin Deep: could not capture the model of {}", (Object)entity.method_5477().getString(), (Object)e);
            }
            this.sink.end();
            boolean bl = false;
            return bl;
        }
        finally {
            capturing = false;
        }
        if (out.images.length != out.textures.size()) {
            out.images = new SkinPixels.Image[out.textures.size()];
        }
        for (int m = 0; m < out.textures.size(); ++m) {
            out.images[m] = SkinPixels.get(out.textures.get(m));
        }
        int quads = this.sink.end();
        for (int i = 0; i < quads * 12; ++i) {
            if (Float.isFinite(out.pos[i])) continue;
            return false;
        }
        for (int q = 0; q < quads; ++q) {
            out.glint[q] = out.glinting.get(out.material[q]) || !this.glintKeys.isEmpty() && this.glintKeys.contains(BodyCapture.positionKey(out.pos[q * 12], out.pos[q * 12 + 1], out.pos[q * 12 + 2]));
        }
        return quads > 0;
    }

    private static long positionKey(float x, float y, float z) {
        long qx = Math.round(x * 4096.0f) & 0x1FFFFF;
        long qy = Math.round(y * 4096.0f) & 0x1FFFFF;
        long qz = Math.round(z * 4096.0f) & 0x1FFFFF;
        return qx << 42 | qy << 21 | qz;
    }

    public class_2960 skin() {
        return this.skin;
    }

    private class_4588 bufferFor(class_1921 type) {
        class_4588 recorder = this.recorders.get(type);
        if (recorder != null) {
            return recorder;
        }
        boolean armor = VoxelTypes.isArmor(type);
        if ((this.allLayers || this.withArmor) && VoxelTypes.isGlintOverlay(type)) {
            recorder = this.glintRecorder;
        } else if (!this.allLayers && this.skinTypes.contains(type)) {
            recorder = new QuadRecorder(this.sink, 0);
        } else if (this.allLayers || this.withArmor && armor) {
            Optional texture = TEXTURE_OF.computeIfAbsent(type, BodyCapture::voxelTexture);
            if (texture.isEmpty()) {
                return MutedConsumer.INSTANCE;
            }
            RawQuads out = this.sink.target;
            out.types.add(type);
            out.textures.add((class_2960)texture.get());
            if (armor && !VoxelTypes.isElytra(type)) {
                out.covering.set(out.types.size() - 1);
            }
            if (VoxelTypes.carriesGlint(type)) {
                out.glinting.set(out.types.size() - 1);
            }
            recorder = new QuadRecorder(this.sink, out.types.size() - 1);
        } else {
            return MutedConsumer.INSTANCE;
        }
        this.recorders.put(type, recorder);
        return recorder;
    }

    private static Optional<class_2960> voxelTexture(class_1921 type) {
        String name = VoxelTypes.name(type);
        if (name.isEmpty() || VoxelTypes.isGlintOverlay(type) || name.startsWith("text") || name.contains("lines") || name.contains("outline") || name.contains("energy_swirl") || name.contains("breeze_wind") || name.contains("leash") || name.contains("lightning") || name.contains("shadow") || name.contains("beam")) {
            return Optional.empty();
        }
        return VoxelTypes.texture(type);
    }

    static {
        TEXTURE_OF = new IdentityHashMap<class_1921, Optional<class_2960>>();
    }

    private static final class QuadSink {
        RawQuads target;
        int vertex = -1;

        private QuadSink() {
        }

        void begin(RawQuads quads) {
            this.target = quads;
            this.vertex = -1;
        }

        int end() {
            this.target.quadCount = (this.vertex + 1) / 4;
            return this.target.quadCount;
        }
    }

    private static final class GlintRecorder
    extends SpyConsumer {
        private final LongOpenHashSet keys;
        private int vertex;

        GlintRecorder(LongOpenHashSet keys) {
            this.keys = keys;
        }

        @Override
        protected void onVertex(float x, float y, float z) {
            if (this.vertex++ % 4 == 0) {
                this.keys.add(BodyCapture.positionKey(x, y, z));
            }
        }
    }

    private static final class QuadRecorder
    extends SpyConsumer {
        private final QuadSink sink;
        private final int material;

        QuadRecorder(QuadSink sink, int material) {
            this.sink = sink;
            this.material = material;
        }

        @Override
        protected void onVertex(float x, float y, float z) {
            int vertex = ++this.sink.vertex;
            RawQuads target = this.sink.target;
            target.ensureQuads(vertex / 4 + 1);
            target.pos[vertex * 3] = x;
            target.pos[vertex * 3 + 1] = y;
            target.pos[vertex * 3 + 2] = z;
            if (vertex % 4 == 0) {
                target.material[vertex / 4] = this.material;
                target.color[vertex / 4] = -1;
            }
        }

        @Override
        protected void onUv(float u, float v) {
            int vertex = this.sink.vertex;
            if (vertex >= 0) {
                this.sink.target.uv[vertex * 2] = u;
                this.sink.target.uv[vertex * 2 + 1] = v;
            }
        }

        @Override
        protected void onNormal(float x, float y, float z) {
            int vertex = this.sink.vertex;
            if (vertex >= 0 && vertex % 4 == 0) {
                int q = vertex / 4;
                this.sink.target.normal[q * 3] = x;
                this.sink.target.normal[q * 3 + 1] = y;
                this.sink.target.normal[q * 3 + 2] = z;
            }
        }

        @Override
        protected void onColor(int red, int green, int blue, int alpha) {
            int vertex = this.sink.vertex;
            if (vertex >= 0 && vertex % 4 == 0) {
                this.sink.target.color[vertex / 4] = alpha << 24 | red << 16 | green << 8 | blue;
            }
        }
    }

    private static final class MutedConsumer
    extends SpyConsumer {
        static final MutedConsumer INSTANCE = new MutedConsumer();

        private MutedConsumer() {
        }

        @Override
        protected void onVertex(float x, float y, float z) {
        }
    }
}

