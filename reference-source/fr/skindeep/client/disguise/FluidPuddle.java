/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  it.unimi.dsi.fastutil.ints.IntArrays
 *  net.minecraft.class_1922
 *  net.minecraft.class_638
 */
package fr.skindeep.client.disguise;

import fr.skindeep.client.disguise.DisguiseShape;
import fr.skindeep.client.disguise.FluidSkin;
import fr.skindeep.client.disguise.FluidSurface;
import fr.skindeep.client.swarm.Swarm;
import fr.skindeep.network.Disguise;
import fr.skindeep.power.FluidSpread;
import it.unimi.dsi.fastutil.ints.IntArrays;
import java.util.List;
import net.minecraft.class_1922;
import net.minecraft.class_638;

public final class FluidPuddle {
    private static final int MAX_GRID = 16;
    public final DisguiseShape shape;
    public final FluidSurface surface;

    private FluidPuddle(DisguiseShape shape, FluidSurface surface) {
        this.shape = shape;
        this.surface = surface;
    }

    public static FluidPuddle of(Swarm swarm, Disguise disguise, class_638 level) {
        List<FluidSpread.Cell> cells = FluidSpread.predict((class_1922)level, disguise.pos(), FluidSpread.Rules.water());
        FluidSurface surface = FluidSurface.capture(level, disguise.pos(), cells);
        FluidSkin tiles = FluidSkin.of(surface, FluidPuddle.grid(surface));
        int count = tiles.skin.count;
        int[] order = new int[count];
        int[] step = new int[count];
        for (int i = 0; i < count; ++i) {
            order[i] = i;
            step[i] = cells.get(tiles.cellOf[i]).step();
        }
        IntArrays.quickSort((int[])order, (a, b) -> step[a] != step[b] ? Integer.compare(step[a], step[b]) : Float.compare(tiles.reach[a], tiles.reach[b]));
        return new FluidPuddle(DisguiseShape.forSpread(swarm, tiles.skin, order), surface);
    }

    private static int grid(FluidSurface surface) {
        for (int grid = 16; grid > 1; --grid) {
            if (FluidSkin.count(surface, grid) > 32000) continue;
            return grid;
        }
        return 1;
    }
}

