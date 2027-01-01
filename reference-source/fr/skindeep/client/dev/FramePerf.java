/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.lwjgl.opengl.GL15
 *  org.lwjgl.opengl.GL33
 */
package fr.skindeep.client.dev;

import com.sun.management.ThreadMXBean;
import fr.skindeep.client.dev.FilmStrip;
import java.lang.management.GarbageCollectorMXBean;
import java.lang.management.ManagementFactory;
import java.util.Arrays;
import org.lwjgl.opengl.GL15;
import org.lwjgl.opengl.GL33;

public final class FramePerf {
    public static int drawRepeat = 1;
    private static boolean active;
    private static long frames;
    private static long lastFrame;
    private static long simNanos;
    private static long drawNanos;
    private static long gpuNanos;
    private static long gpuSamples;
    private static long voxels;
    private static long drawStart;
    private static int query;
    private static boolean queryPending;
    private static long[] frameTimes;
    private static int frameTimeCount;
    private static long allocStart;
    private static long gcCountStart;
    private static long gcMillisStart;
    private static long drawSpent;
    private static long passStart;
    private static long passNanos;

    private FramePerf() {
    }

    public static boolean active() {
        return active;
    }

    public static void start(int repeat) {
        drawRepeat = repeat;
        passNanos = 0L;
        voxels = 0L;
        gpuSamples = 0L;
        gpuNanos = 0L;
        drawNanos = 0L;
        simNanos = 0L;
        frames = 0L;
        passStart = 0L;
        frameTimeCount = 0;
        lastFrame = 0L;
        allocStart = FramePerf.threadAllocated();
        gcCountStart = FramePerf.gcCount();
        gcMillisStart = FramePerf.gcMillis();
        active = true;
    }

    public static String stop() {
        Stats s = FramePerf.stopStats();
        return String.format("%d frames, frame %.2f ms (%.0f fps), capture+simulation %.3f ms, draw CPU %.3f ms, draw GPU %.3f ms, voxels drawn %d", s.frames(), s.frameMs(), s.fps(), s.simMs(), s.drawCpuMs(), s.drawGpuMs(), s.voxels());
    }

    public static Stats stopStats() {
        FramePerf.collectGpu();
        active = false;
        drawRepeat = 1;
        long allocated = FramePerf.threadAllocated() - allocStart;
        long n = Math.max(1L, frames);
        long[] times = Arrays.copyOf(frameTimes, frameTimeCount);
        long[] sorted = (long[])times.clone();
        Arrays.sort(sorted);
        long total = 0L;
        for (long t : times) {
            total += t;
        }
        double frameMs = (double)total / 1000000.0 / (double)Math.max(1, times.length);
        int slowest = Math.max(1, sorted.length / 100);
        long slowTotal = 0L;
        for (int i = sorted.length - slowest; i < sorted.length; ++i) {
            slowTotal += sorted[Math.max(0, i)];
        }
        double low1Fps = sorted.length == 0 ? 0.0 : 1000.0 / ((double)slowTotal / 1000000.0 / (double)slowest);
        return new Stats(frames, frameMs, FramePerf.percentile(sorted, 0.5), FramePerf.percentile(sorted, 0.95), FramePerf.percentile(sorted, 0.99), low1Fps, (double)simNanos / 1000000.0 / (double)n, (double)drawNanos / 1000000.0 / (double)n, (double)passNanos / 1000000.0 / (double)n, (double)gpuNanos / 1000000.0 / (double)Math.max(1L, gpuSamples), voxels / n, allocated < 0L ? -1.0 : (double)allocated / 1024.0 / (double)n, FramePerf.gcCount() - gcCountStart, FramePerf.gcMillis() - gcMillisStart, times);
    }

    private static double percentile(long[] sorted, double p) {
        if (sorted.length == 0) {
            return 0.0;
        }
        return (double)sorted[Math.min(sorted.length - 1, (int)Math.floor(p * (double)sorted.length))] / 1000000.0;
    }

    public static void onFrame(long nanos) {
        FilmStrip.onFrame();
        if (!active) {
            return;
        }
        long now = System.nanoTime();
        if (lastFrame != 0L) {
            if (frameTimeCount == frameTimes.length) {
                frameTimes = Arrays.copyOf(frameTimes, frameTimes.length * 2);
            }
            FramePerf.frameTimes[FramePerf.frameTimeCount++] = now - lastFrame;
        }
        lastFrame = now;
        ++frames;
        simNanos += nanos - drawSpent;
        drawNanos += drawSpent;
        drawSpent = 0L;
    }

    public static void beginDraw() {
        if (!active) {
            return;
        }
        drawStart = System.nanoTime();
    }

    public static void endDraw(int voxelCount) {
        if (!active) {
            return;
        }
        drawSpent += System.nanoTime() - drawStart;
        voxels += (long)voxelCount;
    }

    public static void beginPass() {
        if (!active) {
            return;
        }
        FramePerf.collectGpu();
        if (query < 0) {
            query = GL15.glGenQueries();
        }
        GL15.glBeginQuery((int)35007, (int)query);
        passStart = System.nanoTime();
    }

    public static void endPass() {
        if (!active || passStart == 0L) {
            return;
        }
        passNanos += System.nanoTime() - passStart;
        passStart = 0L;
        GL15.glEndQuery((int)35007);
        queryPending = true;
    }

    private static void collectGpu() {
        if (!queryPending) {
            return;
        }
        gpuNanos += GL33.glGetQueryObjecti64((int)query, (int)34918);
        ++gpuSamples;
        queryPending = false;
    }

    private static long threadAllocated() {
        java.lang.management.ThreadMXBean threadMXBean = ManagementFactory.getThreadMXBean();
        if (threadMXBean instanceof ThreadMXBean) {
            ThreadMXBean bean = (ThreadMXBean)threadMXBean;
            return bean.getCurrentThreadAllocatedBytes();
        }
        return -1L;
    }

    private static long gcCount() {
        long count = 0L;
        for (GarbageCollectorMXBean gc : ManagementFactory.getGarbageCollectorMXBeans()) {
            count += Math.max(0L, gc.getCollectionCount());
        }
        return count;
    }

    private static long gcMillis() {
        long millis = 0L;
        for (GarbageCollectorMXBean gc : ManagementFactory.getGarbageCollectorMXBeans()) {
            millis += Math.max(0L, gc.getCollectionTime());
        }
        return millis;
    }

    static {
        query = -1;
        frameTimes = new long[8192];
    }

    public record Stats(long frames, double frameMs, double p50Ms, double p95Ms, double p99Ms, double low1Fps, double simMs, double drawCpuMs, double passCpuMs, double drawGpuMs, long voxels, double allocKbPerFrame, long gcCount, long gcMillis, long[] frameNanos) {
        public double fps() {
            return 1000.0 / this.frameMs;
        }
    }
}

