/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1059
 *  net.minecraft.class_12247$class_12338
 *  net.minecraft.class_12249
 *  net.minecraft.class_1921
 *  net.minecraft.class_2960
 *  org.jetbrains.annotations.Nullable
 */
package fr.skindeep.client.render;

import fr.skindeep.client.render.mc26.GlowType;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.Optional;
import net.minecraft.class_1059;
import net.minecraft.class_12247;
import net.minecraft.class_12249;
import net.minecraft.class_1921;
import net.minecraft.class_2960;
import org.jetbrains.annotations.Nullable;

public final class VoxelTypes {
    private static final Map<class_1921, Optional<class_1921>> UNSORTED_TWINS = new IdentityHashMap<class_1921, Optional<class_1921>>();

    private VoxelTypes() {
    }

    public static class_1921 entityTranslucent(class_2960 texture) {
        return class_12249.method_76000((class_2960)texture);
    }

    public static class_1921 fluid() {
        return VoxelTypes.entityTranslucent(class_1059.field_5275);
    }

    public static class_1921 entityCutoutNoCull(class_2960 texture) {
        return class_12249.method_75990((class_2960)texture);
    }

    @Nullable
    public static class_1921 unsortedTwin(class_1921 type) {
        return UNSORTED_TWINS.computeIfAbsent(type, t -> VoxelTypes.name(t).equals("entity_translucent") ? VoxelTypes.texture(t).map(VoxelTypes::entityCutoutNoCull) : Optional.empty()).orElse(null);
    }

    public static class_1921 glow(class_2960 texture) {
        return GlowType.of(texture);
    }

    public static class_1921 armorGlint() {
        return class_12249.method_75989();
    }

    public static class_1921[] skinTypes(class_2960 skin) {
        return new class_1921[]{class_12249.method_76000((class_2960)skin), class_12249.method_75990((class_2960)skin), class_12249.method_75994((class_2960)skin), class_12249.method_75982((class_2960)skin), class_12249.method_75998((class_2960)skin)};
    }

    public static String name(class_1921 type) {
        return type.field_64011;
    }

    public static Optional<class_2960> texture(class_1921 type) {
        class_12247.class_12338 binding = (class_12247.class_12338)type.field_64013.field_63987.get("Sampler0");
        return binding != null ? Optional.of(binding.comp_5228()) : Optional.empty();
    }

    public static boolean isGlintOverlay(class_1921 type) {
        return VoxelTypes.texture(type).map(t -> t.method_12832().contains("enchanted_glint")).orElse(false);
    }

    public static boolean carriesGlint(class_1921 type) {
        return VoxelTypes.name(type).contains("glint") && !VoxelTypes.isGlintOverlay(type);
    }

    public static boolean isArmor(class_1921 type) {
        return VoxelTypes.name(type).startsWith("armor") && !VoxelTypes.isGlintOverlay(type);
    }

    public static boolean isElytra(class_1921 type) {
        if (!VoxelTypes.isArmor(type)) {
            return false;
        }
        return VoxelTypes.texture(type).map(t -> {
            String path = t.method_12832();
            return path.contains("elytra") || path.contains("/wings/") || path.startsWith("skins/");
        }).orElse(false);
    }
}

