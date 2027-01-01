/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_3532
 */
package fr.skindeep.client.swarm;

import fr.skindeep.client.swarm.BodyFrame;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import net.minecraft.class_3532;

public final class BoatLayout {
    private static final float PIXEL = 0.0625f;
    private static final float ORIGIN_Y = 6.0f;
    private static final float HULL_HEIGHT = 9.0f;
    private static final int LAYERS = 10;
    private static final int HULL = 0;
    private static final int LEFT_PADDLE = 1;
    private static final int RIGHT_PADDLE = 2;
    private static final float[][][] BOXES = new float[][][]{new float[][]{{-14.0f, 3.0f, -8.0f, 14.0f, 6.0f, 8.0f}, {-16.0f, -3.0f, -9.0f, -14.0f, 3.0f, 9.0f}, {14.0f, -3.0f, -8.0f, 16.0f, 3.0f, 8.0f}, {-14.0f, -3.0f, 8.0f, 14.0f, 3.0f, 10.0f}, {-14.0f, -3.0f, -10.0f, 14.0f, 3.0f, -8.0f}}, new float[][]{{-1.0f, 0.0f, -5.0f, 1.0f, 2.0f, 13.0f}, {-1.001f, -3.0f, 8.0f, -0.001f, 3.0f, 15.0f}}, new float[][]{{-1.0f, 0.0f, -5.0f, 1.0f, 2.0f, 13.0f}, {0.001f, -3.0f, 8.0f, 1.001f, 3.0f, 15.0f}}};
    private static final float[][] PADDLE_PIVOT = new float[][]{null, {3.0f, -5.0f, 9.0f}, {3.0f, -5.0f, -9.0f}};
    private static final float PADDLE_ROLL = 0.19634955f;
    private final int[] part;
    private final float[] lx;
    private final float[] ly;
    private final float[] lz;
    public final float spacing;
    private final List<float[]> places;
    private final float[][] paddleTurn = new float[3][6];
    private float turnPhase = Float.NaN;
    private static final BoatLayout BLADES = new BoatLayout(0);

    public BoatLayout(int count) {
        this.part = new int[count];
        this.lx = new float[count];
        this.ly = new float[count];
        this.lz = new float[count];
        float cell = 2.5f;
        List<float[]> found = this.cells(cell);
        while (found.size() < count) {
            found = this.cells(cell *= 0.96f);
        }
        this.places = found;
        this.spacing = cell * 0.0625f;
    }

    public void assign(BodyFrame body, float yaw) {
        int count = this.part.length;
        float sin = class_3532.method_15374((double)yaw);
        float cos = class_3532.method_15362((double)yaw);
        float[] voxelKey = new float[count];
        for (int k2 = 0; k2 < count; ++k2) {
            float lf = -body.cx[k2] * sin + body.cz[k2] * cos;
            float ls = body.cx[k2] * cos + body.cz[k2] * sin;
            voxelKey[k2] = BoatLayout.key(body.height(k2), lf, ls);
        }
        Integer[] voxels = new Integer[count];
        for (int k3 = 0; k3 < count; ++k3) {
            voxels[k3] = k3;
        }
        Arrays.sort(voxels, Comparator.comparingDouble(k -> voxelKey[k]));
        int n = this.places.size();
        for (int i = 0; i < count; ++i) {
            float[] place = this.places.get((int)((long)i * (long)n / (long)count));
            int k4 = voxels[i];
            this.part[k4] = (int)place[3];
            this.lx[k4] = place[0];
            this.ly[k4] = place[1];
            this.lz[k4] = place[2];
        }
    }

    public boolean onPaddle(int k) {
        return this.part[k] != 0;
    }

    public void place(int k, float row, float[] out) {
        this.transform(this.part[k], this.lx[k], this.ly[k], this.lz[k], row, out);
    }

    private void transform(int p, float x, float y, float z, float row, float[] out) {
        if (p != 0) {
            if (row != this.turnPhase) {
                this.updatePaddles(row);
            }
            float[] t = this.paddleTurn[p];
            float y1 = y * t[1] - z * t[0];
            float z1 = y * t[0] + z * t[1];
            float x2 = x * t[3] + z1 * t[2];
            float z2 = -x * t[2] + z1 * t[3];
            float x3 = x2 * t[5] - y1 * t[4];
            float y3 = x2 * t[4] + y1 * t[5];
            float[] pivot = PADDLE_PIVOT[p];
            x = pivot[0] + x3;
            y = pivot[1] + y3;
            z = pivot[2] + z2;
        }
        out[0] = x * 0.0625f;
        out[1] = (6.0f - y) * 0.0625f;
        out[2] = z * 0.0625f;
    }

    public static void bladeCenter(boolean right, float row, float[] out) {
        BLADES.transform(right ? 2 : 1, right ? 0.5f : -0.5f, 0.0f, 11.5f, row, out);
    }

    private void updatePaddles(float row) {
        this.turnPhase = row;
        float pitch = class_3532.method_16439((float)((class_3532.method_15374((double)(-row)) + 1.0f) * 0.5f), (float)-1.0471976f, (float)-0.2617994f);
        float yaw = class_3532.method_16439((float)((class_3532.method_15374((double)(-row + 1.0f)) + 1.0f) * 0.5f), (float)-0.7853982f, (float)0.7853982f);
        BoatLayout.setTurn(this.paddleTurn[1], pitch, yaw);
        BoatLayout.setTurn(this.paddleTurn[2], pitch, (float)Math.PI - yaw);
    }

    private static void setTurn(float[] t, float pitch, float yaw) {
        t[0] = class_3532.method_15374((double)pitch);
        t[1] = class_3532.method_15362((double)pitch);
        t[2] = class_3532.method_15374((double)yaw);
        t[3] = class_3532.method_15362((double)yaw);
        t[4] = class_3532.method_15374((double)0.19634954631328583);
        t[5] = class_3532.method_15362((double)0.19634954631328583);
    }

    private static float key(float height, float forward, float side) {
        int layer = Math.min(9, (int)(class_3532.method_15363((float)height, (float)0.0f, (float)1.0f) * 10.0f));
        float angle = (float)((Math.atan2(side, forward) + Math.PI) / (Math.PI * 2));
        return (float)layer + Math.min(angle, 0.999f);
    }

    private List<float[]> cells(float cell) {
        ArrayList<float[]> out = new ArrayList<float[]>();
        float[] rest = new float[3];
        for (int p = 0; p < BOXES.length; ++p) {
            int k;
            int j;
            int i;
            float[][] boxes = BOXES[p];
            float[] min = new float[]{Float.MAX_VALUE, Float.MAX_VALUE, Float.MAX_VALUE};
            float[] max = new float[]{-3.4028235E38f, -3.4028235E38f, -3.4028235E38f};
            for (float[] box : boxes) {
                for (int a = 0; a < 3; ++a) {
                    min[a] = Math.min(min[a], box[a]);
                    max[a] = Math.max(max[a], box[a + 3]);
                }
            }
            int nx = (int)Math.ceil((max[0] - min[0]) / cell - 0.001f);
            int ny = (int)Math.ceil((max[1] - min[1]) / cell - 0.001f);
            int nz = (int)Math.ceil((max[2] - min[2]) / cell - 0.001f);
            float cx = cell;
            float cy = cell;
            float cz = cell;
            for (int a = 0; a < 3; ++a) {
                int n = a == 0 ? nx : (a == 1 ? ny : nz);
                int n2 = a;
                min[n2] = min[n2] - ((float)n * cell - (max[a] - min[a])) * 0.5f;
            }
            boolean[][][] full = new boolean[nx][ny][nz];
            for (i = 0; i < nx; ++i) {
                for (j = 0; j < ny; ++j) {
                    for (k = 0; k < nz; ++k) {
                        full[i][j][k] = BoatLayout.filled(boxes, min[0] + ((float)i + 0.5f) * cx, min[1] + ((float)j + 0.5f) * cy, min[2] + ((float)k + 0.5f) * cz, cx, cy, cz);
                    }
                }
            }
            for (i = 0; i < nx; ++i) {
                for (j = 0; j < ny; ++j) {
                    for (k = 0; k < nz; ++k) {
                        if (!full[i][j][k] || !BoatLayout.seen(full, i, j, k, p == 0)) continue;
                        float x = min[0] + ((float)i + 0.5f) * cx;
                        float y = min[1] + ((float)j + 0.5f) * cy;
                        float z = min[2] + ((float)k + 0.5f) * cz;
                        this.transform(p, x, y, z, 0.0f, rest);
                        out.add(new float[]{x, y, z, p, BoatLayout.key(rest[1] / 0.5625f, rest[0], rest[2])});
                    }
                }
            }
        }
        out.sort(Comparator.comparingDouble(c -> c[4]));
        return out;
    }

    private static boolean filled(float[][] boxes, float x, float y, float z, float cx, float cy, float cz) {
        for (float[] box : boxes) {
            if (!BoatLayout.within(x, box[0], box[3], cx) || !BoatLayout.within(y, box[1], box[4], cy) || !BoatLayout.within(z, box[2], box[5], cz)) continue;
            return true;
        }
        return false;
    }

    private static boolean within(float v, float lo, float hi, float cell) {
        float grow = Math.max(0.0f, (cell - (hi - lo)) * 0.5f) + 0.001f;
        return v > lo - grow && v < hi + grow;
    }

    private static boolean seen(boolean[][][] full, int i, int j, int k, boolean hull) {
        int nx = full.length;
        int ny = full[0].length;
        int nz = full[0][0].length;
        if (i == 0 || i == nx - 1 || k == 0 || k == nz - 1 || j == 0) {
            return true;
        }
        if (j == ny - 1 && !hull) {
            return true;
        }
        return !full[i - 1][j][k] || !full[i + 1][j][k] || !full[i][j - 1][k] || j + 1 < ny && !full[i][j + 1][k] || !full[i][j][k - 1] || !full[i][j][k + 1];
    }
}

