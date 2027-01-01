package fr.skindepth.skin;

import java.util.ArrayList;
import java.util.List;

/**
 * Builds a genuinely volumetric voxel model. Each cuboid is filled from its
 * interior rather than placing cubes only on the six outside skin faces.
 */
public final class SkinVoxelGeometry {
    private SkinVoxelGeometry() { }

    public static List<Voxel> solidVoxels(SkinModelLayout layout, SkinTexture texture) {
        List<Voxel> voxels = new ArrayList<>(1900);
        for (SkinModelLayout.Part part : SkinModelLayout.Part.values()) {
            Dimensions d = dimensions(part, layout.slimArms());
            float centerX = 0.0f;
            float centerY;
            switch (part) {
                case HEAD -> centerY = 1.75f;
                case BODY -> centerY = 1.125f;
                case RIGHT_ARM -> {
                    centerX = -(0.25f + d.width / 32.0f);
                    centerY = 1.125f;
                }
                case LEFT_ARM -> {
                    centerX = 0.25f + d.width / 32.0f;
                    centerY = 1.125f;
                }
                case RIGHT_LEG -> {
                    centerX = -0.125f;
                    centerY = 0.375f;
                }
                case LEFT_LEG -> {
                    centerX = 0.125f;
                    centerY = 0.375f;
                }
                default -> throw new IllegalStateException("Unknown model part");
            }

            for (int y = 0; y < d.height; y++) {
                for (int z = 0; z < d.depth; z++) {
                    for (int x = 0; x < d.width; x++) {
                        float localX = centerX + (x - d.width / 2.0f + 0.5f) / 16.0f;
                        float localY = centerY + (d.height / 2.0f - y - 0.5f) / 16.0f;
                        float localZ = (z - d.depth / 2.0f + 0.5f) / 16.0f;
                        int color = layout.sampleFrontColor(texture, part, x, y);\n                        voxels.add(new Voxel(part, localX, localY, localZ, color));
                    }
                }
            }
        }
        return List.copyOf(voxels);
    }

    private static Dimensions dimensions(SkinModelLayout.Part part, boolean slimArms) {
        return switch (part) {
            case HEAD -> new Dimensions(8, 8, 8);
            case BODY -> new Dimensions(8, 12, 4);
            case RIGHT_ARM, LEFT_ARM -> new Dimensions(slimArms ? 3 : 4, 12, 4);
            case RIGHT_LEG, LEFT_LEG -> new Dimensions(4, 12, 4);
        };
    }

    public record Voxel(SkinModelLayout.Part part, float x, float y, float z, int argb) { }
    private record Dimensions(int width, int height, int depth) { }
}
