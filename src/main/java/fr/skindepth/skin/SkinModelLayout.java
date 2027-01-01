package fr.skindepth.skin;

import java.util.ArrayList;
import java.util.List;

/**
 * UV map for the six cuboids of a Java Edition 64x64 player skin.
 * Coordinates are measured in texels from the top-left corner.
 */
public final class SkinModelLayout {
    public enum Part {
        HEAD, BODY, RIGHT_ARM, LEFT_ARM, RIGHT_LEG, LEFT_LEG
    }

    public enum Layer {
        BASE, OUTER
    }

    public enum Face {
        TOP, BOTTOM, RIGHT, FRONT, LEFT, BACK
    }

    /** A rectangular UV region assigned to one cuboid face. */
    public record FaceUv(Part part, Layer layer, Face face,
                         int u, int v, int width, int height,
                         float inflate, boolean mirrorU) {
        public FaceUv {
            if (u < 0 || v < 0 || width <= 0 || height <= 0) {
                throw new IllegalArgumentException("Invalid UV rectangle");
            }
        }
    }

    private final List<FaceUv> faces;
    private final boolean slimArms;
    private final boolean legacy;

    private SkinModelLayout(List<FaceUv> faces, boolean slimArms, boolean legacy) {
        this.faces = List.copyOf(faces);
        this.slimArms = slimArms;
        this.legacy = legacy;
    }

    /**
     * Creates the standard modern 64x64 layout.
     * Slim mode changes only the width and UV net of the arms.
     */
    public static SkinModelLayout modern(boolean slimArms) {
        List<FaceUv> faces = new ArrayList<>();

        addBox(faces, Part.HEAD, Layer.BASE, 0, 0, 8, 8, 8, 0.0f);
        addBox(faces, Part.BODY, Layer.BASE, 16, 16, 8, 12, 4, 0.0f);
        addBox(faces, Part.RIGHT_ARM, Layer.BASE, 40, 16, slimArms ? 3 : 4, 12, 4, 0.0f);
        addBox(faces, Part.LEFT_ARM, Layer.BASE, 32, 48, slimArms ? 3 : 4, 12, 4, 0.0f);
        addBox(faces, Part.RIGHT_LEG, Layer.BASE, 0, 16, 4, 12, 4, 0.0f);
        addBox(faces, Part.LEFT_LEG, Layer.BASE, 16, 48, 4, 12, 4, 0.0f);

        addBox(faces, Part.HEAD, Layer.OUTER, 32, 0, 8, 8, 8, 0.5f);
        addBox(faces, Part.BODY, Layer.OUTER, 16, 32, 8, 12, 4, 0.25f);
        addBox(faces, Part.RIGHT_ARM, Layer.OUTER, 40, 32, slimArms ? 3 : 4, 12, 4, 0.25f);
        addBox(faces, Part.LEFT_ARM, Layer.OUTER, 48, 48, slimArms ? 3 : 4, 12, 4, 0.25f);
        addBox(faces, Part.RIGHT_LEG, Layer.OUTER, 0, 32, 4, 12, 4, 0.25f);
        addBox(faces, Part.LEFT_LEG, Layer.OUTER, 0, 48, 4, 12, 4, 0.25f);

        return new SkinModelLayout(faces, slimArms, false);
    }

    /**
     * Creates the pre-1.8 64x32 layout. Old skins contain a head hat layer
     * and only the right limbs; the left limbs reuse those UV regions mirrored.
     */
    public static SkinModelLayout legacy() {
        List<FaceUv> faces = new ArrayList<>();
        addBox(faces, Part.HEAD, Layer.BASE, 0, 0, 8, 8, 8, 0.0f);
        addBox(faces, Part.HEAD, Layer.OUTER, 32, 0, 8, 8, 8, 0.5f);
        addBox(faces, Part.BODY, Layer.BASE, 16, 16, 8, 12, 4, 0.0f);
        addBox(faces, Part.RIGHT_ARM, Layer.BASE, 40, 16, 4, 12, 4, 0.0f);
        addBox(faces, Part.RIGHT_LEG, Layer.BASE, 0, 16, 4, 12, 4, 0.0f);
        addMirroredBox(faces, Part.LEFT_ARM, 40, 16, 4, 12, 4);
        addMirroredBox(faces, Part.LEFT_LEG, 0, 16, 4, 12, 4);
        return new SkinModelLayout(faces, false, true);
    }

    private static void addMirroredBox(List<FaceUv> out, Part part,
                                       int x, int y, int width, int height, int depth) {
        List<FaceUv> sourceFaces = new ArrayList<>();
        addBox(sourceFaces, part, Layer.BASE, x, y, width, height, depth, 0.0f);

        for (FaceUv source : sourceFaces) {
            Face mirroredFace = switch (source.face()) {
                case RIGHT -> Face.LEFT;
                case LEFT -> Face.RIGHT;
                default -> source.face();
            };
            out.add(new FaceUv(part, Layer.BASE, mirroredFace,
                    source.u(), source.v(), source.width(), source.height(),
                    source.inflate(), true));
        }
    }

    private static void addBox(List<FaceUv> out, Part part, Layer layer,
                               int x, int y, int width, int height, int depth,
                               float inflate) {
        addBox(out, part, layer, x, y, width, height, depth, inflate, false);
    }

    private static void addBox(List<FaceUv> out, Part part, Layer layer,
                               int x, int y, int width, int height, int depth,
                               float inflate, boolean mirrorU) {
        // Unfolded cuboid: top, bottom, then right/front/left/back side by side.
        add(out, part, layer, Face.TOP, x + depth, y, width, depth, inflate, mirrorU);
        add(out, part, layer, Face.BOTTOM, x + depth + width, y, width, depth, inflate, mirrorU);
        add(out, part, layer, Face.RIGHT, x, y + depth, depth, height, inflate, mirrorU);
        add(out, part, layer, Face.FRONT, x + depth, y + depth, width, height, inflate, mirrorU);
        add(out, part, layer, Face.LEFT, x + depth + width, y + depth, depth, height, inflate, mirrorU);
        add(out, part, layer, Face.BACK, x + depth + width + depth, y + depth, width, height, inflate, mirrorU);
    }

    private static void add(List<FaceUv> out, Part part, Layer layer, Face face,
                            int u, int v, int width, int height, float inflate,
                            boolean mirrorU) {
        out.add(new FaceUv(part, layer, face, u, v, width, height, inflate, mirrorU));
    }

    public List<FaceUv> faces() {
        return faces;
    }

    public boolean slimArms() {
        return slimArms;
    }

    public boolean isLegacy() {
        return legacy;
    }

    public List<FaceUv> faces(Part part, Layer layer) {
        return faces.stream()
                .filter(face -> face.part() == part && face.layer() == layer)
                .toList();
    }

    public List<FaceUv> faces(Layer layer) {
        return faces.stream().filter(face -> face.layer() == layer).toList();
    }

    public boolean hasOuterLayer() {
        return faces.stream().anyMatch(face -> face.layer() == Layer.OUTER);
    }

    /** A visible texture texel located on one specific cuboid face. */
    public record FacePixel(FaceUv face, int localX, int localY, int argb) { }

    /** Creates a complete blue test mannequin without reading any skin texture. */
    public static List<FacePixel> solidBlueTestPixels(SkinModelLayout layout) {
        List<FacePixel> pixels = new ArrayList<>();
        for (FaceUv face : layout.faces(Layer.BASE)) {
            for (int y = 0; y < face.height(); y++) {
                for (int x = 0; x < face.width(); x++) {
                    pixels.add(new FacePixel(face, x, y, 0xFF0000FF));
                }
            }
        }
        return List.copyOf(pixels);
    }

    /**
     * Extracts all non-transparent texels and associates each one with its
     * model part, layer, face and position within that face.
     */
    public List<FacePixel> mapVisiblePixels(SkinTexture texture) {
        int expectedHeight = legacy ? 32 : 64;
        if (texture.width() != 64 || texture.height() != expectedHeight) {
            throw new IllegalArgumentException("This model layout requires a 64x" + expectedHeight + " skin");
        }

        List<FacePixel> mapped = new ArrayList<>();
        for (FaceUv baseFace : faces(Layer.BASE)) {
            FaceUv outerFace = faces.stream()
                    .filter(face -> face.part() == baseFace.part()
                            && face.layer() == Layer.OUTER
                            && face.face() == baseFace.face())
                    .findFirst().orElse(null);

            for (int y = 0; y < baseFace.height(); y++) {
                for (int x = 0; x < baseFace.width(); x++) {
                    int baseArgb = pixelAt(texture, baseFace, x, y);
                    int outerArgb = outerFace == null ? 0 : pixelAt(texture, outerFace, x, y);
                    int outerAlpha = outerArgb >>> 24;

                    if (outerAlpha > 0) {
                        int composite = compositeOver(outerArgb, baseArgb);
                        mapped.add(new FacePixel(outerFace, x, y, composite));
                    } else if ((baseArgb >>> 24) != 0) {
                        mapped.add(new FacePixel(baseFace, x, y, baseArgb));
                    }
                }
            }
        }

        // Retain any overlay-only faces should a future layout define them.
        for (FaceUv outerFace : faces(Layer.OUTER)) {
            boolean hasBase = faces.stream().anyMatch(face ->
                    face.part() == outerFace.part() && face.layer() == Layer.BASE
                            && face.face() == outerFace.face());
            if (hasBase) continue;
            for (int y = 0; y < outerFace.height(); y++) {
                for (int x = 0; x < outerFace.width(); x++) {
                    int argb = pixelAt(texture, outerFace, x, y);
                    if ((argb >>> 24) != 0) mapped.add(new FacePixel(outerFace, x, y, argb));
                }
            }
        }
        return List.copyOf(mapped);
    }

    /** Samples the front texture texel for a solid voxel at the given model coordinates. */
    public int sampleFrontColor(SkinTexture texture, Part part, int x, int y) {
        FaceUv base = faces(part, Layer.BASE).stream()
                .filter(face -> face.face() == Face.FRONT).findFirst().orElseThrow();
        FaceUv outer = faces(part, Layer.OUTER).stream()
                .filter(face -> face.face() == Face.FRONT).findFirst().orElse(null);
        int sx = Math.min(base.width() - 1, Math.max(0, x));
        int sy = base.height() - 1 - Math.min(base.height() - 1, Math.max(0, y));
        int baseArgb = pixelAt(texture, base, sx, sy);
        int outerArgb = outer == null ? 0 : pixelAt(texture, outer, sx, sy);
        return (outerArgb >>> 24) == 0 ? baseArgb : compositeOver(outerArgb, baseArgb);
    }

    private static int pixelAt(SkinTexture texture, FaceUv face, int x, int y) {
        int sourceX = face.u() + (face.mirrorU() ? face.width() - 1 - x : x);
        return texture.argbAt(sourceX, face.v() + y);
    }

    /** Flattens an overlay texel over its base texel because item tint has no alpha channel. */
    private static int compositeOver(int foreground, int background) {
        int foregroundAlpha = foreground >>> 24;
        int backgroundAlpha = background >>> 24;
        int inverseForegroundAlpha = 255 - foregroundAlpha;
        int outputAlpha = foregroundAlpha
                + (backgroundAlpha * inverseForegroundAlpha + 127) / 255;
        if (outputAlpha == 0) return 0;

        int red = compositeChannel((foreground >>> 16) & 0xFF,
                (background >>> 16) & 0xFF, foregroundAlpha, backgroundAlpha,
                inverseForegroundAlpha, outputAlpha);
        int green = compositeChannel((foreground >>> 8) & 0xFF,
                (background >>> 8) & 0xFF, foregroundAlpha, backgroundAlpha,
                inverseForegroundAlpha, outputAlpha);
        int blue = compositeChannel(foreground & 0xFF, background & 0xFF,
                foregroundAlpha, backgroundAlpha, inverseForegroundAlpha, outputAlpha);
        return (outputAlpha << 24) | (red << 16) | (green << 8) | blue;
    }

    private static int compositeChannel(int foreground, int background,
                                        int foregroundAlpha, int backgroundAlpha,
                                        int inverseForegroundAlpha, int outputAlpha) {
        int premultiplied = foreground * foregroundAlpha
                + (background * backgroundAlpha * inverseForegroundAlpha + 127) / 255;
        return Math.min(255, (premultiplied + outputAlpha / 2) / outputAlpha);
    }

}
