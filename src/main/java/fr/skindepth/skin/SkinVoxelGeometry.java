package fr.skindepth.skin;

/**
 * Pure geometry mapping from a skin texel on a cuboid face to player-local
 * coordinates. Kept independent of Bukkit so the model geometry is testable.
 */
public final class SkinVoxelGeometry {
    private SkinVoxelGeometry() { }

    public static Position position(SkinModelLayout.FacePixel pixel, boolean slimArms) {
        SkinModelLayout.FaceUv face = pixel.face();
        Dimensions dimensions = dimensions(face.part(), slimArms);
        float inflate = face.inflate();
        // Minecraft inflates the whole cuboid, not just the face normal.
        float halfWidth = dimensions.width / 2.0f + inflate;
        float halfHeight = dimensions.height / 2.0f + inflate;
        float halfDepth = dimensions.depth / 2.0f + inflate;
        float x;
        float y = halfHeight - pixel.localY() - 0.5f;
        float z;
        // The voxel extends half a texel beyond the expanded cuboid surface.
        float offset = 0.5f;

        switch (face.face()) {
            case FRONT -> {
                x = -halfWidth + pixel.localX() + 0.5f;
                z = halfDepth + offset;
            }
            case BACK -> {
                x = halfWidth - pixel.localX() - 0.5f;
                z = -halfDepth - offset;
            }
            case RIGHT -> {
                x = halfWidth + offset;
                z = halfDepth - pixel.localX() - 0.5f;
            }
            case LEFT -> {
                x = -halfWidth - offset;
                z = -halfDepth + pixel.localX() + 0.5f;
            }
            case TOP -> {
                x = -halfWidth + pixel.localX() + 0.5f;
                y = halfHeight + offset;
                z = -halfDepth + pixel.localY() + 0.5f;
            }
            case BOTTOM -> {
                x = -halfWidth + pixel.localX() + 0.5f;
                y = -halfHeight - offset;
                z = halfDepth - pixel.localY() - 0.5f;
            }
            default -> throw new IllegalStateException("Face inconnue : " + face.face());
        }

        float centerX = 0.0f;
        float centerY = 0.0f;
        switch (face.part()) {
            case HEAD -> centerY = 1.75f;
            case BODY -> centerY = 1.125f;
            case RIGHT_ARM -> {
                centerX = -(0.25f + dimensions.width / 2.0f / 16.0f);
                centerY = 1.125f;
            }
            case LEFT_ARM -> {
                centerX = 0.25f + dimensions.width / 2.0f / 16.0f;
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
        }

        return new Position(centerX + x / 16.0f, centerY + y / 16.0f, z / 16.0f);
    }

    private static Dimensions dimensions(SkinModelLayout.Part part, boolean slimArms) {
        return switch (part) {
            case HEAD -> new Dimensions(8, 8, 8);
            case BODY -> new Dimensions(8, 12, 4);
            case RIGHT_ARM, LEFT_ARM -> new Dimensions(slimArms ? 3 : 4, 12, 4);
            case RIGHT_LEG, LEFT_LEG -> new Dimensions(4, 12, 4);
        };
    }

    public record Position(float x, float y, float z) { }
    private record Dimensions(float width, float height, float depth) { }
}
