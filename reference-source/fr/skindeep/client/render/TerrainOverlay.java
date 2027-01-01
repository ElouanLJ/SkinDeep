/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  it.unimi.dsi.fastutil.ints.Int2ObjectMap
 *  it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap
 *  it.unimi.dsi.fastutil.longs.Long2ObjectMap
 *  it.unimi.dsi.fastutil.longs.Long2ObjectMap$Entry
 *  it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap
 *  it.unimi.dsi.fastutil.objects.ObjectIterator
 *  net.minecraft.class_2338
 *  net.minecraft.class_2680
 *  net.minecraft.class_310
 *  net.minecraft.class_4076
 *  net.minecraft.class_638
 *  org.jetbrains.annotations.Nullable
 */
package fr.skindeep.client.render;

import fr.skindeep.power.FluidSpread;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.class_2338;
import net.minecraft.class_2680;
import net.minecraft.class_310;
import net.minecraft.class_4076;
import net.minecraft.class_638;
import org.jetbrains.annotations.Nullable;

public final class TerrainOverlay {
    private static final int SETTLE_FRAMES = 5;
    private static final long SETTLE_NANOS = 100000000L;
    private static final long HIDE_TIMEOUT_NANOS = 1500000000L;
    private static final long FORGET_NANOS = 1000000000L;
    @Nullable
    private static volatile View view;
    private static volatile int frame;
    private static final Int2ObjectMap<Entry> ENTRIES;
    @Nullable
    private static class_638 level;

    private TerrainOverlay() {
    }

    @Nullable
    public static class_2680 stateAt(int x, int y, int z) {
        View v = view;
        return v == null ? null : v.stateAt(x, y, z);
    }

    public static boolean coversSection(int sectionX, int sectionY, int sectionZ) {
        View v = view;
        return v != null && v.sections.containsKey(class_4076.method_18685((int)sectionX, (int)sectionY, (int)sectionZ));
    }

    public static void onRegion(int sectionX, int sectionY, int sectionZ) {
        View v = view;
        if (v == null) {
            return;
        }
        Watch[] watches = (Watch[])v.sections.get(class_4076.method_18685((int)sectionX, (int)sectionY, (int)sectionZ));
        if (watches == null) {
            return;
        }
        long now = System.nanoTime();
        for (Watch watch : watches) {
            watch.regionNanos = now;
        }
    }

    public static boolean show(int owner, List<FluidSpread.Cell> cells) {
        class_310 mc = class_310.method_1551();
        if (mc.field_1687 == null) {
            return false;
        }
        if (mc.field_1687 != level) {
            TerrainOverlay.clear();
        }
        level = mc.field_1687;
        Entry entry = (Entry)ENTRIES.get(owner);
        long now = System.nanoTime();
        if (entry == null || entry.hiding) {
            entry = new Entry(cells, null, now);
            ENTRIES.put(owner, (Object)entry);
            TerrainOverlay.publish();
            entry.markDirty();
        }
        entry.touched = now;
        return entry.update(now);
    }

    public static boolean hide(int owner) {
        Entry entry = (Entry)ENTRIES.get(owner);
        if (entry == null) {
            return true;
        }
        long now = System.nanoTime();
        if (!entry.hiding) {
            entry = new Entry(entry.cells, entry, now);
            ENTRIES.put(owner, (Object)entry);
            TerrainOverlay.publish();
            entry.markDirty();
        }
        entry.touched = now;
        if (entry.update(now) || now - entry.since > 1500000000L) {
            ENTRIES.remove(owner);
            TerrainOverlay.publish();
            return true;
        }
        return false;
    }

    public static boolean drawsCell(int owner, class_2338 pos) {
        Entry entry = (Entry)ENTRIES.get(owner);
        if (entry == null || entry.hiding) {
            return false;
        }
        Watch watch = (Watch)entry.watches.get(Entry.sectionOf(pos));
        return watch != null && watch.done;
    }

    public static boolean holds(int owner) {
        Entry entry = (Entry)ENTRIES.get(owner);
        return entry != null && !entry.hiding;
    }

    public static String describe(int owner) {
        Entry entry = (Entry)ENTRIES.get(owner);
        if (entry == null) {
            return "none";
        }
        StringBuilder out = new StringBuilder(entry.hiding ? "withdrawing" : "shown");
        long now = System.nanoTime();
        for (Watch watch : entry.watches.values()) {
            out.append(String.format(" [%d %d %d: built %s, read %s, rebuilt %s]", class_4076.method_18686((long)watch.section), class_4076.method_18689((long)watch.section), class_4076.method_18690((long)watch.section), watch.regionNanos != 0L, watch.readNanos > watch.regionNanos && watch.regionNanos != 0L, watch.done || watch.rebuilt(now)));
        }
        return out.toString();
    }

    public static void frame(@Nullable class_638 current) {
        ++frame;
        if (ENTRIES.isEmpty()) {
            return;
        }
        if (current != level) {
            TerrainOverlay.clear();
            return;
        }
        long now = System.nanoTime();
        ObjectIterator iterator = ENTRIES.values().iterator();
        boolean changed = false;
        while (iterator.hasNext()) {
            Entry entry = (Entry)iterator.next();
            if (now - entry.touched <= 1000000000L) continue;
            iterator.remove();
            if (!entry.hiding) {
                entry.markDirty();
            }
            changed = true;
        }
        if (changed) {
            TerrainOverlay.publish();
        }
    }

    public static void clear() {
        ENTRIES.clear();
        view = null;
        level = null;
    }

    private static void publish() {
        if (ENTRIES.isEmpty()) {
            view = null;
            return;
        }
        view = new View((Iterable<Entry>)ENTRIES.values());
    }

    static {
        ENTRIES = new Int2ObjectOpenHashMap();
    }

    private static final class View {
        final Long2ObjectMap<Slot> cells = new Long2ObjectOpenHashMap();
        final Long2ObjectMap<Watch[]> sections = new Long2ObjectOpenHashMap();
        int minX = Integer.MAX_VALUE;
        int minY = Integer.MAX_VALUE;
        int minZ = Integer.MAX_VALUE;
        int maxX = Integer.MIN_VALUE;
        int maxY = Integer.MIN_VALUE;
        int maxZ = Integer.MIN_VALUE;

        View(Iterable<Entry> entries) {
            Long2ObjectOpenHashMap bySection = new Long2ObjectOpenHashMap();
            for (Entry entry : entries) {
                for (Watch watch : entry.watches.values()) {
                    ((List)bySection.computeIfAbsent(watch.section, k -> new ArrayList())).add(watch);
                }
                for (FluidSpread.Cell cell : entry.cells) {
                    class_2338 pos = cell.pos();
                    Watch watch = (Watch)entry.watches.get(Entry.sectionOf(pos));
                    this.cells.put(pos.method_10063(), (Object)new Slot(entry.hiding ? null : cell.state().method_15759(), watch));
                    this.minX = Math.min(this.minX, pos.method_10263());
                    this.maxX = Math.max(this.maxX, pos.method_10263());
                    this.minY = Math.min(this.minY, pos.method_10264());
                    this.maxY = Math.max(this.maxY, pos.method_10264());
                    this.minZ = Math.min(this.minZ, pos.method_10260());
                    this.maxZ = Math.max(this.maxZ, pos.method_10260());
                }
            }
            for (Long2ObjectMap.Entry section : bySection.long2ObjectEntrySet()) {
                this.sections.put(section.getLongKey(), (Object)((List)section.getValue()).toArray(new Watch[0]));
            }
        }

        @Nullable
        class_2680 stateAt(int x, int y, int z) {
            if (x < this.minX || x > this.maxX || y < this.minY || y > this.maxY || z < this.minZ || z > this.maxZ) {
                return null;
            }
            Slot slot = (Slot)this.cells.get(class_2338.method_10064((int)x, (int)y, (int)z));
            if (slot == null) {
                return null;
            }
            slot.watch.read();
            return slot.state;
        }
    }

    private static final class Watch {
        final long section;
        final boolean mayHoldWater;
        volatile long regionNanos;
        volatile long readNanos;
        volatile int readFrame;
        boolean done;

        Watch(long section, @Nullable Watch shown) {
            this.section = section;
            this.mayHoldWater = shown != null && shown.regionNanos != 0L;
        }

        void read() {
            this.readNanos = System.nanoTime();
            this.readFrame = frame;
        }

        boolean rebuilt(long now) {
            long region = this.regionNanos;
            long read = this.readNanos;
            return region != 0L && read > region && now - read >= 100000000L && frame - this.readFrame >= 5;
        }
    }

    private static final class Entry {
        final List<FluidSpread.Cell> cells;
        final boolean hiding;
        final long since;
        final Long2ObjectMap<Watch> watches = new Long2ObjectOpenHashMap();
        long touched;

        Entry(List<FluidSpread.Cell> cells, @Nullable Entry shown, long since) {
            this.cells = cells;
            this.hiding = shown != null;
            this.since = since;
            this.touched = since;
            for (FluidSpread.Cell cell : cells) {
                this.watches.computeIfAbsent(Entry.sectionOf(cell.pos()), section -> new Watch(section, shown != null ? (Watch)shown.watches.get(section) : null));
            }
        }

        boolean update(long now) {
            boolean complete = true;
            for (Watch watch : this.watches.values()) {
                if (!watch.done) {
                    watch.done = watch.rebuilt(now);
                }
                if (watch.done || this.hiding && !watch.mayHoldWater) continue;
                complete = false;
            }
            return complete;
        }

        void markDirty() {
            for (Watch watch : this.watches.values()) {
                int x = class_4076.method_18686((long)watch.section);
                int y = class_4076.method_18689((long)watch.section);
                int z = class_4076.method_18690((long)watch.section);
                if (level == null) continue;
                level.method_62146(x, y, z, x, y, z);
            }
        }

        private static long sectionOf(class_2338 pos) {
            return class_4076.method_18685((int)class_4076.method_18675((int)pos.method_10263()), (int)class_4076.method_18675((int)pos.method_10264()), (int)class_4076.method_18675((int)pos.method_10260()));
        }
    }

    private record Slot(@Nullable class_2680 state, Watch watch) {
    }
}

