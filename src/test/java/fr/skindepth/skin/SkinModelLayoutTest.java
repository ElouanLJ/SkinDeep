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
        assertEquals(36, layout.faces().size());
        assertTrue(layout.isLegacy());
        assertFalse(layout.hasOuterLayer());
        for (SkinModelLayout.FaceUv face : layout.faces()) {
            assertTrue(face.u() + face.width() <= 64,
                    () -> "UV X outside texture: " + face);
            assertTrue(face.v() + face.height() <= 32,
                    () -> "UV Y outside texture: " + face);
        }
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
}
