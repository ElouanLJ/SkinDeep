/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_2338
 *  net.minecraft.class_3610
 *  net.minecraft.class_3612
 *  net.minecraft.class_638
 */
package fr.skindeep.client.disguise;

import fr.skindeep.client.disguise.BlockSkin;
import fr.skindeep.client.disguise.FluidSurface;
import fr.skindeep.power.FluidSpread;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.class_2338;
import net.minecraft.class_3610;
import net.minecraft.class_3612;
import net.minecraft.class_638;

public final class FluidSkin {
    public final BlockSkin skin;
    public final int[] cellOf;
    public final float[] reach;

    private FluidSkin(BlockSkin skin, int[] cellOf, float[] reach) {
        this.skin = skin;
        this.cellOf = cellOf;
        this.reach = reach;
    }

    public static int count(FluidSurface surface, int grid) {
        int count = 0;
        for (int f = 0; f < surface.faces; ++f) {
            if (!surface.outer(f)) continue;
            count += FluidSkin.divisions(surface.lengthS(f), grid) * FluidSkin.divisions(surface.lengthT(f), grid);
        }
        return count;
    }

    public static FluidSkin of(FluidSurface surface, int grid) {
        ArrayList<float[]> texels = new ArrayList<float[]>();
        ArrayList<int[]> colorLight = new ArrayList<int[]>();
        ArrayList<Integer> cells = new ArrayList<Integer>();
        for (int f = 0; f < surface.faces; ++f) {
            if (!surface.outer(f)) continue;
            int columns = FluidSkin.divisions(surface.lengthS(f), grid);
            int rows = FluidSkin.divisions(surface.lengthT(f), grid);
            float ds = 1.0f / (float)columns;
            float dt = 1.0f / (float)rows;
            float[] outward = new float[]{surface.facing(f).method_10148(), surface.facing(f).method_10164(), surface.facing(f).method_10165()};
            for (int j = 0; j < rows; ++j) {
                for (int i = 0; i < columns; ++i) {
                    float s = ((float)i + 0.5f) * ds;
                    float t = ((float)j + 0.5f) * dt;
                    float[] tile = new float[18];
                    tile[0] = surface.at(surface.x, f, s, t);
                    tile[1] = surface.at(surface.y, f, s, t);
                    tile[2] = surface.at(surface.z, f, s, t);
                    tile[3] = surface.alongS(surface.x, f, t, ds);
                    tile[4] = surface.alongS(surface.y, f, t, ds);
                    tile[5] = surface.alongS(surface.z, f, t, ds);
                    tile[6] = surface.alongT(surface.x, f, s, dt);
                    tile[7] = surface.alongT(surface.y, f, s, dt);
                    tile[8] = surface.alongT(surface.z, f, s, dt);
                    float size = Math.min(FluidSkin.length(tile, 3), FluidSkin.length(tile, 6));
                    tile[9] = outward[0] * size;
                    tile[10] = outward[1] * size;
                    tile[11] = outward[2] * size;
                    tile[12] = surface.at(surface.u, f, s, t);
                    tile[13] = surface.at(surface.v, f, s, t);
                    tile[14] = surface.alongS(surface.u, f, t, ds);
                    tile[15] = surface.alongS(surface.v, f, t, ds);
                    tile[16] = surface.alongT(surface.u, f, s, dt);
                    tile[17] = surface.alongT(surface.v, f, s, dt);
                    texels.add(tile);
                    colorLight.add(new int[]{surface.colorAt(f, s, t), surface.lightAt(f, s, t)});
                    cells.add(surface.cellOf[f]);
                }
            }
        }
        int count = texels.size();
        int[] cellOf = new int[count];
        float[] reach = new float[count];
        for (int i = 0; i < count; ++i) {
            cellOf[i] = (Integer)cells.get(i);
            float[] t = (float[])texels.get(i);
            reach[i] = (float)Math.sqrt(t[0] * t[0] + t[2] * t[2]);
        }
        return new FluidSkin(new BlockSkin(texels, colorLight, surface.renderType, true), cellOf, reach);
    }

    public static BlockSkin ofWater(class_638 level, class_2338 origin, List<class_2338> cells, int maxTiles) {
        int grid;
        class_3610 source = class_3612.field_15910.method_15729(false);
        ArrayList<FluidSpread.Cell> sources = new ArrayList<FluidSpread.Cell>();
        for (class_2338 cell : cells) {
            sources.add(new FluidSpread.Cell(cell, source, 0));
        }
        FluidSurface surface = FluidSurface.capture(level, origin, sources);
        for (grid = 16; grid > 1 && FluidSkin.count(surface, grid) > maxTiles; --grid) {
        }
        return FluidSkin.of((FluidSurface)surface, (int)grid).skin;
    }

    private static int divisions(float length, int grid) {
        return Math.max(1, Math.round(length * (float)grid));
    }

    private static float length(float[] v, int i) {
        return (float)Math.sqrt(v[i] * v[i] + v[i + 1] * v[i + 1] + v[i + 2] * v[i + 2]);
    }
}

