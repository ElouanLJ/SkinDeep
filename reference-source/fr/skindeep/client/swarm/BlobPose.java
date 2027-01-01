/*
 * Decompiled with CFR 0.152.
 */
package fr.skindeep.client.swarm;

public final class BlobPose {
    public static final int PODS = 8;
    public double coreX;
    public double coreY;
    public double coreZ;
    public float fx;
    public float fy;
    public float fz;
    public float nx;
    public float ny;
    public float nz;
    public float sx;
    public float sy;
    public float sz;
    public float speed;
    public float rush;
    public final int[] podId = new int[8];
    public final double[] anchorX = new double[8];
    public final double[] anchorY = new double[8];
    public final double[] anchorZ = new double[8];
    public final float[] anchorNx = new float[8];
    public final float[] anchorNy = new float[8];
    public final float[] anchorNz = new float[8];
    public final float[] out = new float[8];
    public final float[] pull = new float[8];
    public final int[] voxels = new int[8];
    public final float[] thickness = new float[8];
    public final boolean[] holding = new boolean[8];
}

