/*
 * Decompiled with CFR 0.152.
 */
package fr.skindeep.client.render;

public final class HeavenNoise {
    public static final int SIZE = 32;
    public static final int CELL = 34;
    public static final int COLUMNS = 8;
    public static final int ROWS = 4;
    public static final int WIDTH = 272;
    public static final int HEIGHT = 136;

    private HeavenNoise() {
    }

    public static int[] atlas() {
        float[] billow = new float[32768];
        float[] puffs = new float[32768];
        float[] wisps = new float[32768];
        int[][] cells4 = HeavenNoise.cells(4, 11);
        int[][] cells8 = HeavenNoise.cells(8, 23);
        int[][] cells16 = HeavenNoise.cells(16, 37);
        for (int z = 0; z < 32; ++z) {
            for (int y = 0; y < 32; ++y) {
                for (int x = 0; x < 32; ++x) {
                    float c;
                    int i = (z * 32 + y) * 32 + x;
                    float b = 0.0f;
                    float amplitude = 0.5f;
                    float total = 0.0f;
                    int octave = 0;
                    int period = 4;
                    while (octave < 4) {
                        b += amplitude * HeavenNoise.gradient((float)(x * period) / 32.0f, (float)(y * period) / 32.0f, (float)(z * period) / 32.0f, period, 7 + octave);
                        total += amplitude;
                        ++octave;
                        period *= 2;
                        amplitude *= 0.5f;
                    }
                    billow[i] = b / total * 0.5f + 0.5f;
                    puffs[i] = c = 0.625f * (1.0f - HeavenNoise.cellular(x, y, z, 4, cells4)) + 0.25f * (1.0f - HeavenNoise.cellular(x, y, z, 8, cells8)) + 0.125f * (1.0f - HeavenNoise.cellular(x, y, z, 16, cells16));
                    wisps[i] = HeavenNoise.gradient((float)(x * 8) / 32.0f, (float)(y * 8) / 32.0f, (float)(z * 8) / 32.0f, 8, 91) * 0.5f + 0.5f;
                }
            }
        }
        int[] out = new int[36992];
        for (int z = 0; z < 32; ++z) {
            int ox = z % 8 * 34;
            int oy = z / 8 * 34;
            for (int py = 0; py < 34; ++py) {
                int y = Math.floorMod(py - 1, 32);
                for (int px = 0; px < 34; ++px) {
                    int x = Math.floorMod(px - 1, 32);
                    int i = (z * 32 + y) * 32 + x;
                    out[(oy + py) * 272 + ox + px] = 0xFF000000 | HeavenNoise.byteOf(billow[i]) << 16 | HeavenNoise.byteOf(puffs[i]) << 8 | HeavenNoise.byteOf(wisps[i]);
                }
            }
        }
        return out;
    }

    private static int byteOf(float v) {
        return Math.max(0, Math.min(255, Math.round(v * 255.0f)));
    }

    private static float gradient(float x, float y, float z, int period, int seed) {
        int x0 = (int)Math.floor(x);
        int y0 = (int)Math.floor(y);
        int z0 = (int)Math.floor(z);
        float fx = x - (float)x0;
        float fy = y - (float)y0;
        float fz = z - (float)z0;
        float u = HeavenNoise.fade(fx);
        float v = HeavenNoise.fade(fy);
        float w = HeavenNoise.fade(fz);
        float result = 0.0f;
        for (int c = 0; c < 8; ++c) {
            int dx = c & 1;
            int dy = c >> 1 & 1;
            int dz = c >> 2 & 1;
            int h = HeavenNoise.hash(Math.floorMod(x0 + dx, period), Math.floorMod(y0 + dy, period), Math.floorMod(z0 + dz, period), seed);
            float gx = (float)(h & 0xFF) / 127.5f - 1.0f;
            float gy = (float)(h >> 8 & 0xFF) / 127.5f - 1.0f;
            float gz = (float)(h >> 16 & 0xFF) / 127.5f - 1.0f;
            float dot = gx * (fx - (float)dx) + gy * (fy - (float)dy) + gz * (fz - (float)dz);
            result += dot * (dx == 1 ? u : 1.0f - u) * (dy == 1 ? v : 1.0f - v) * (dz == 1 ? w : 1.0f - w);
        }
        return Math.max(-1.0f, Math.min(1.0f, result * 1.6f));
    }

    private static int[][] cells(int count, int seed) {
        int[][] points = new int[count * count * count][3];
        float cell = 32.0f / (float)count;
        for (int z = 0; z < count; ++z) {
            for (int y = 0; y < count; ++y) {
                for (int x = 0; x < count; ++x) {
                    int h = HeavenNoise.hash(x, y, z, seed);
                    int[] p = points[(z * count + y) * count + x];
                    p[0] = Math.round(((float)x + (float)(h & 0xFF) / 255.0f) * cell * 16.0f);
                    p[1] = Math.round(((float)y + (float)(h >> 8 & 0xFF) / 255.0f) * cell * 16.0f);
                    p[2] = Math.round(((float)z + (float)(h >> 16 & 0xFF) / 255.0f) * cell * 16.0f);
                }
            }
        }
        return points;
    }

    private static float cellular(int x, int y, int z, int count, int[][] points) {
        float cell = 32.0f / (float)count;
        int cx = (int)((float)x / cell);
        int cy = (int)((float)y / cell);
        int cz = (int)((float)z / cell);
        float px = ((float)x + 0.5f) * 16.0f;
        float py = ((float)y + 0.5f) * 16.0f;
        float pz = ((float)z + 0.5f) * 16.0f;
        float best = Float.MAX_VALUE;
        for (int dz = -1; dz <= 1; ++dz) {
            for (int dy = -1; dy <= 1; ++dy) {
                for (int dx = -1; dx <= 1; ++dx) {
                    int nx = cx + dx;
                    int ny = cy + dy;
                    int nz = cz + dz;
                    int[] p = points[(Math.floorMod(nz, count) * count + Math.floorMod(ny, count)) * count + Math.floorMod(nx, count)];
                    float qx = (float)p[0] + (float)(nx - Math.floorMod(nx, count)) * cell * 16.0f;
                    float qy = (float)p[1] + (float)(ny - Math.floorMod(ny, count)) * cell * 16.0f;
                    float qz = (float)p[2] + (float)(nz - Math.floorMod(nz, count)) * cell * 16.0f;
                    float d = (qx - px) * (qx - px) + (qy - py) * (qy - py) + (qz - pz) * (qz - pz);
                    best = Math.min(best, d);
                }
            }
        }
        return Math.min(1.0f, (float)Math.sqrt(best) / (cell * 16.0f));
    }

    private static float fade(float t) {
        return t * t * t * (t * (t * 6.0f - 15.0f) + 10.0f);
    }

    private static int hash(int x, int y, int z, int seed) {
        int h = seed * 668265261 ^ x * 374761393 ^ y * 1640531527 ^ z * -1640531535;
        h ^= h >>> 15;
        h *= -2048144789;
        h ^= h >>> 13;
        h *= -1028477387;
        h ^= h >>> 16;
        return h;
    }
}

