package fr.skindepth.skin;

import org.junit.jupiter.api.Test;

import java.awt.image.BufferedImage;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class SkinModelLayoutTest {

    @Test
    void modernLayoutsContainOnlyUvRectanglesInside64By64Texture() {
        for (boolean slim : List.of(false, true)) {
            SkinModelLayout layout = SkinModelLayout.modern(slim);
            assertEquals(72, layout.faces().size());
            assertTrue(layout.hasOuterLayer());
            for (SkinModelLayout.FaceUv face : layout.faces()) {
                assertTrue(face.u() + face.width() <= 64,
                        () -> "UV X outside texture: " + face);
                assertTrue(face.v() + face.height() <= 64,
                        () -> "UV Y outside texture: " + face);
            }
        }
    }

    @Test
    void legacyLayoutContainsOnlyUvRectanglesInside64By32Texture() {
        SkinModelLayout layout = SkinModelLayout.legacy();
        assertEquals(42, layout.faces().size());
        assertTrue(layout.isLegacy());
        assertTrue(layout.hasOuterLayer());
        assertEquals(6, layout.faces(SkinModelLayout.Part.HEAD, SkinModelLayout.Layer.OUTER).size());
        assertTrue(layout.faces(SkinModelLayout.Part.BODY, SkinModelLayout.Layer.OUTER).isEmpty());
        assertTrue(layout.faces(SkinModelLayout.Part.RIGHT_ARM, SkinModelLayout.Layer.OUTER).isEmpty());
        assertTrue(layout.faces(SkinModelLayout.Part.LEFT_ARM, SkinModelLayout.Layer.OUTER).isEmpty());
        assertTrue(layout.faces(SkinModelLayout.Part.RIGHT_LEG, SkinModelLayout.Layer.OUTER).isEmpty());
        assertTrue(layout.faces(SkinModelLayout.Part.LEFT_LEG, SkinModelLayout.Layer.OUTER).isEmpty());
        for (SkinModelLayout.FaceUv face : layout.faces()) {
            assertTrue(face.u() + face.width() <= 64,
                    () -> "UV X outside texture: " + face);
            assertTrue(face.v() + face.height() <= 32,
                    () -> "UV Y outside texture: " + face);
        }
    }


    @Test
    void legacyHatLayerMapsPixelsFromTheHeadOverlayRegion() {
        BufferedImage image = new BufferedImage(64, 32, BufferedImage.TYPE_INT_ARGB);
        SkinModelLayout layout = SkinModelLayout.legacy();
        SkinModelLayout.FaceUv hatFront = layout.faces(
                        SkinModelLayout.Part.HEAD, SkinModelLayout.Layer.OUTER)
                .stream().filter(face -> face.face() == SkinModelLayout.Face.FRONT)
                .findFirst().orElseThrow();

        int expected = 0x8042A5F5;
        image.setRGB(hatFront.u() + 2, hatFront.v() + 3, expected);

        List<SkinModelLayout.FacePixel> pixels =
                layout.mapVisiblePixels(new SkinTexture(image));

        SkinModelLayout.FacePixel mapped = pixels.stream()
                .filter(pixel -> pixel.face().equals(hatFront))
                .findFirst().orElseThrow();
        assertEquals(2, mapped.localX());
        assertEquals(3, mapped.localY());
        assertEquals(expected, mapped.argb());
    }

    @Test
    void slimModelUsesThreeTexelsForArmFrontFaces() {
        SkinModelLayout classic = SkinModelLayout.modern(false);
        SkinModelLayout slim = SkinModelLayout.modern(true);

        int classicWidth = classic.faces(SkinModelLayout.Part.RIGHT_ARM, SkinModelLayout.Layer.BASE)
                .stream().filter(face -> face.face() == SkinModelLayout.Face.FRONT)
                .findFirst().orElseThrow().width();
        int slimWidth = slim.faces(SkinModelLayout.Part.RIGHT_ARM, SkinModelLayout.Layer.BASE)
                .stream().filter(face -> face.face() == SkinModelLayout.Face.FRONT)
                .findFirst().orElseThrow().width();

        assertEquals(4, classicWidth);
        assertEquals(3, slimWidth);
    }

    @Test
    void mappingKeepsExactArgbAndIgnoresTransparentTexels() {
        BufferedImage image = new BufferedImage(64, 64, BufferedImage.TYPE_INT_ARGB);
        SkinModelLayout.FaceUv front = SkinModelLayout.modern(false)
                .faces(SkinModelLayout.Part.HEAD, SkinModelLayout.Layer.BASE)
                .stream().filter(face -> face.face() == SkinModelLayout.Face.FRONT)
                .findFirst().orElseThrow();

        int expected = 0x7F12AB34;
        image.setRGB(front.u() + 2, front.v() + 3, expected);

        SkinTexture texture = new SkinTexture(image);
        List<SkinModelLayout.FacePixel> pixels =
                SkinModelLayout.modern(false).mapVisiblePixels(texture);

        assertEquals(1, pixels.size());
        SkinModelLayout.FacePixel pixel = pixels.getFirst();
        assertEquals(SkinModelLayout.Part.HEAD, pixel.face().part());
        assertEquals(SkinModelLayout.Face.FRONT, pixel.face().face());
        assertEquals(2, pixel.localX());
        assertEquals(3, pixel.localY());
        assertEquals(expected, pixel.argb());
    }

    @Test
    void legacyLeftArmMirrorsSourceTexelsHorizontally() {
        BufferedImage image = new BufferedImage(64, 32, BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < 32; y++) {
            for (int x = 0; x < 64; x++) {
                image.setRGB(x, y, 0xFF000000 | (x << 8) | y);
            }
        }

        SkinTexture texture = new SkinTexture(image);
        SkinModelLayout layout = SkinModelLayout.legacy();
        SkinModelLayout.FaceUv leftFront = layout.faces(
                        SkinModelLayout.Part.LEFT_ARM, SkinModelLayout.Layer.BASE)
                .stream().filter(face -> face.face() == SkinModelLayout.Face.FRONT)
                .findFirst().orElseThrow();

        SkinModelLayout.FacePixel firstPixel = layout.mapVisiblePixels(texture).stream()
                .filter(pixel -> pixel.face().equals(leftFront))
                .filter(pixel -> pixel.localX() == 0 && pixel.localY() == 0)
                .findFirst().orElseThrow();

        int expectedSourceX = leftFront.u() + leftFront.width() - 1;
        assertEquals(image.getRGB(expectedSourceX, leftFront.v()), firstPixel.argb());
    }

    @Test
    void modernLeftAndRightLimbsReadIndependentTextureRegions() {
        BufferedImage image = new BufferedImage(64, 64, BufferedImage.TYPE_INT_ARGB);
        SkinModelLayout layout = SkinModelLayout.modern(false);

        SkinModelLayout.FaceUv rightArm = layout.faces(
                        SkinModelLayout.Part.RIGHT_ARM, SkinModelLayout.Layer.BASE)
                .stream().filter(face -> face.face() == SkinModelLayout.Face.FRONT)
                .findFirst().orElseThrow();
        SkinModelLayout.FaceUv leftArm = layout.faces(
                        SkinModelLayout.Part.LEFT_ARM, SkinModelLayout.Layer.BASE)
                .stream().filter(face -> face.face() == SkinModelLayout.Face.FRONT)
                .findFirst().orElseThrow();
        SkinModelLayout.FaceUv rightLeg = layout.faces(
                        SkinModelLayout.Part.RIGHT_LEG, SkinModelLayout.Layer.BASE)
                .stream().filter(face -> face.face() == SkinModelLayout.Face.FRONT)
                .findFirst().orElseThrow();
        SkinModelLayout.FaceUv leftLeg = layout.faces(
                        SkinModelLayout.Part.LEFT_LEG, SkinModelLayout.Layer.BASE)
                .stream().filter(face -> face.face() == SkinModelLayout.Face.FRONT)
                .findFirst().orElseThrow();

        int rightArmColor = 0xFFFF0000;
        int leftArmColor = 0xFF00FF00;
        int rightLegColor = 0xFF0000FF;
        int leftLegColor = 0xFFFFFF00;
        image.setRGB(rightArm.u(), rightArm.v(), rightArmColor);
        image.setRGB(leftArm.u(), leftArm.v(), leftArmColor);
        image.setRGB(rightLeg.u(), rightLeg.v(), rightLegColor);
        image.setRGB(leftLeg.u(), leftLeg.v(), leftLegColor);

        List<SkinModelLayout.FacePixel> pixels =
                layout.mapVisiblePixels(new SkinTexture(image));

        assertEquals(rightArmColor, findPixel(pixels, SkinModelLayout.Part.RIGHT_ARM).argb());
        assertEquals(leftArmColor, findPixel(pixels, SkinModelLayout.Part.LEFT_ARM).argb());
        assertEquals(rightLegColor, findPixel(pixels, SkinModelLayout.Part.RIGHT_LEG).argb());
        assertEquals(leftLegColor, findPixel(pixels, SkinModelLayout.Part.LEFT_LEG).argb());
    }

    @Test
    void modernLimbFacesDoNotUseLegacyMirroring() {
        SkinModelLayout layout = SkinModelLayout.modern(false);
        for (SkinModelLayout.Part part : List.of(
                SkinModelLayout.Part.RIGHT_ARM,
                SkinModelLayout.Part.LEFT_ARM,
                SkinModelLayout.Part.RIGHT_LEG,
                SkinModelLayout.Part.LEFT_LEG)) {
            assertTrue(layout.faces(part, SkinModelLayout.Layer.BASE).stream()
                    .noneMatch(SkinModelLayout.FaceUv::mirrorU),
                    () -> part + " must use its own modern UVs");
        }
    }

    @Test
    void outerLayerInflatesHeadVoxelCoordinatesOnAllAxes() {
        SkinModelLayout layout = SkinModelLayout.modern(false);
        SkinModelLayout.FaceUv baseFront = layout.faces(
                        SkinModelLayout.Part.HEAD, SkinModelLayout.Layer.BASE)
                .stream().filter(face -> face.face() == SkinModelLayout.Face.FRONT)
                .findFirst().orElseThrow();
        SkinModelLayout.FaceUv outerFront = layout.faces(
                        SkinModelLayout.Part.HEAD, SkinModelLayout.Layer.OUTER)
                .stream().filter(face -> face.face() == SkinModelLayout.Face.FRONT)
                .findFirst().orElseThrow();

        SkinVoxelGeometry.Position base = SkinVoxelGeometry.position(
                new SkinModelLayout.FacePixel(baseFront, 0, 0, 0xFFFFFFFF), false);
        SkinVoxelGeometry.Position outer = SkinVoxelGeometry.position(
                new SkinModelLayout.FacePixel(outerFront, 0, 0, 0xFFFFFFFF), false);

        assertEquals(-0.5f / 16.0f, outer.x() - base.x(), 0.0001f);
        assertEquals(0.5f / 16.0f, outer.y() - base.y(), 0.0001f);
        assertEquals(0.5f / 16.0f, outer.z() - base.z(), 0.0001f);
    }

    @Test
    void translucentOuterLayerIsCompositedOverBaseAndDoesNotDuplicateVoxel() {
        BufferedImage image = new BufferedImage(64, 64, BufferedImage.TYPE_INT_ARGB);
        SkinModelLayout layout = SkinModelLayout.modern(false);
        SkinModelLayout.FaceUv baseFront = layout.faces(
                        SkinModelLayout.Part.HEAD, SkinModelLayout.Layer.BASE)
                .stream().filter(face -> face.face() == SkinModelLayout.Face.FRONT)
                .findFirst().orElseThrow();
        SkinModelLayout.FaceUv outerFront = layout.faces(
                        SkinModelLayout.Part.HEAD, SkinModelLayout.Layer.OUTER)
                .stream().filter(face -> face.face() == SkinModelLayout.Face.FRONT)
                .findFirst().orElseThrow();

        image.setRGB(baseFront.u() + 2, baseFront.v() + 3, 0xFF0000FF);
        image.setRGB(outerFront.u() + 2, outerFront.v() + 3, 0x80FF0000);

        List<SkinModelLayout.FacePixel> pixels =
                layout.mapVisiblePixels(new SkinTexture(image));

        assertEquals(1, pixels.size());
        SkinModelLayout.FacePixel pixel = pixels.getFirst();
        assertEquals(SkinModelLayout.Layer.OUTER, pixel.face().layer());
        assertEquals(2, pixel.localX());
        assertEquals(3, pixel.localY());
        assertEquals(128, (pixel.argb() >>> 16) & 0xFF, 1);
        assertEquals(0, (pixel.argb() >>> 8) & 0xFF);
        assertEquals(127, pixel.argb() & 0xFF, 1);
        assertEquals(255, pixel.argb() >>> 24);
    }

    private static SkinModelLayout.FacePixel findPixel(
            List<SkinModelLayout.FacePixel> pixels, SkinModelLayout.Part part) {
        return pixels.stream()
                .filter(pixel -> pixel.face().part() == part)
                .findFirst()
                .orElseThrow();
    }


    @Test
    void legacyMirroringSwapsLeftAndRightSideFaces() {
        BufferedImage image = new BufferedImage(64, 32, BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < 32; y++) {
            for (int x = 0; x < 64; x++) {
                image.setRGB(x, y, 0xFF000000 | (x << 8) | y);
            }
        }

        SkinTexture texture = new SkinTexture(image);
        SkinModelLayout layout = SkinModelLayout.legacy();
        List<SkinModelLayout.FacePixel> pixels = layout.mapVisiblePixels(texture);

        SkinModelLayout.FaceUv rightArmLeftSide = layout.faces(
                        SkinModelLayout.Part.RIGHT_ARM, SkinModelLayout.Layer.BASE)
                .stream().filter(face -> face.face() == SkinModelLayout.Face.LEFT)
                .findFirst().orElseThrow();
        SkinModelLayout.FaceUv leftArmRightSide = layout.faces(
                        SkinModelLayout.Part.LEFT_ARM, SkinModelLayout.Layer.BASE)
                .stream().filter(face -> face.face() == SkinModelLayout.Face.RIGHT)
                .findFirst().orElseThrow();

        SkinModelLayout.FacePixel mirrored = pixels.stream()
                .filter(pixel -> pixel.face().equals(leftArmRightSide))
                .filter(pixel -> pixel.localX() == 0 && pixel.localY() == 0)
                .findFirst().orElseThrow();

        int expectedSourceX = rightArmLeftSide.u() + rightArmLeftSide.width() - 1;
        assertEquals(image.getRGB(expectedSourceX, rightArmLeftSide.v()), mirrored.argb());
    }

}
