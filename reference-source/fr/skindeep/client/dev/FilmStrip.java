/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_310
 */
package fr.skindeep.client.dev;

import fr.skindeep.client.dev.DevAutoTest;
import fr.skindeep.client.dev.DevGame;
import fr.skindeep.client.form.Forms;
import java.awt.image.BufferedImage;
import java.awt.image.RenderedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.nio.file.attribute.FileAttribute;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import javax.imageio.ImageIO;
import net.minecraft.class_310;

public final class FilmStrip {
    private static final int MAX_WIDTH = 720;
    private static final int MAX_PENDING = 60;
    private static ExecutorService writers;
    private static final AtomicInteger PENDING;
    private static String name;
    private static Region region;
    private static float everySeconds;
    private static int everyFrames;
    private static float startClock;
    private static float endClock;
    private static float nextClock;
    private static int framesSeen;
    private static int taken;
    private static int skipped;
    private static final List<String> TIMES;
    private static long[] frameNanos;
    private static int frameCount;
    private static long lastFrame;

    private FilmStrip() {
    }

    static void film(String filmName, Region part, float everyMs, float seconds) {
        FilmStrip.start(filmName, part, everyMs / 1000.0f, 0, seconds);
    }

    static void filmFrames(String filmName, Region part, int frames, float seconds) {
        FilmStrip.start(filmName, part, 0.0f, Math.max(1, frames), seconds);
    }

    private static void start(String filmName, Region part, float every, int frames, float seconds) {
        if (name != null) {
            FilmStrip.stop();
        }
        name = filmName;
        region = part;
        everySeconds = every;
        everyFrames = frames;
        startClock = nextClock = Forms.clock();
        endClock = startClock + seconds;
        frameCount = 0;
        skipped = 0;
        taken = 0;
        framesSeen = 0;
        lastFrame = 0L;
        TIMES.clear();
    }

    static boolean rolling() {
        return name != null;
    }

    static void onFrame() {
        if (name == null) {
            return;
        }
        long now = System.nanoTime();
        if (lastFrame != 0L) {
            if (frameCount == frameNanos.length) {
                frameNanos = Arrays.copyOf(frameNanos, frameCount * 2);
            }
            FilmStrip.frameNanos[FilmStrip.frameCount++] = now - lastFrame;
        }
        lastFrame = now;
        float clock = Forms.clock();
        if (clock > endClock) {
            FilmStrip.stop();
            return;
        }
        boolean due = everyFrames > 0 ? framesSeen % everyFrames == 0 : clock >= nextClock;
        ++framesSeen;
        if (!due) {
            return;
        }
        if (everyFrames == 0) {
            while (nextClock <= clock) {
                nextClock += everySeconds;
            }
        }
        if (PENDING.get() >= 60) {
            ++skipped;
            return;
        }
        FilmStrip.take(clock);
    }

    private static void take(float clock) {
        class_310 mc = class_310.method_1551();
        String file = String.format(Locale.ROOT, "film-%s-%03d.png", name, taken++);
        TIMES.add(String.format(Locale.ROOT, "%s %.0f", file, Float.valueOf((clock - startClock) * 1000.0f)));
        Region part = region;
        PENDING.incrementAndGet();
        DevGame.nextFrame(mc, () -> {
            int frameWidth = DevGame.frameWidth(mc);
            int frameHeight = DevGame.frameHeight(mc);
            int x = Math.round(part.x0 * (float)frameWidth);
            int y = Math.round(part.y0 * (float)frameHeight);
            int width = Math.max(1, Math.round(part.x1 * (float)frameWidth) - x);
            int height = Math.max(1, Math.round(part.y1 * (float)frameHeight) - y);
            Path path = FilmStrip.folder(mc).resolve(file);
            try {
                DevGame.readFrame(mc, x, y, width, height, pixels -> FilmStrip.writers().execute(() -> {
                    try {
                        FilmStrip.write(pixels, width, height, path);
                    }
                    catch (IOException e) {
                        DevAutoTest.log("film picture not written: " + String.valueOf(e));
                    }
                    finally {
                        PENDING.decrementAndGet();
                    }
                }));
            }
            catch (RuntimeException e) {
                PENDING.decrementAndGet();
                DevAutoTest.fail("the frame can't be read for " + file + ": " + String.valueOf(e));
            }
        });
    }

    private static void stop() {
        String done = name;
        name = null;
        List<String> times = List.copyOf(TIMES);
        Path path = FilmStrip.folder(class_310.method_1551()).resolve("film-" + done + ".txt");
        FilmStrip.writers().execute(() -> {
            try {
                Files.createDirectories(path.getParent(), new FileAttribute[0]);
                Files.write(path, (Iterable<? extends CharSequence>)times, new OpenOption[0]);
            }
            catch (IOException e) {
                DevAutoTest.log("film times not written: " + String.valueOf(e));
            }
        });
        long[] sorted = Arrays.copyOf(frameNanos, frameCount);
        Arrays.sort(sorted);
        long total = 0L;
        for (long t : sorted) {
            total += t;
        }
        DevAutoTest.log(String.format(Locale.ROOT, "film %s: %d pictures (%d skipped), game at %.0f fps, frame p95 %.1f ms, slowest %.1f ms", done, taken, skipped, total == 0L ? 0.0 : (double)frameCount * 1.0E9 / (double)total, frameCount == 0 ? 0.0 : (double)sorted[(int)((double)frameCount * 0.95)] / 1000000.0, frameCount == 0 ? 0.0 : (double)sorted[frameCount - 1] / 1000000.0));
    }

    static void finish() {
        if (name != null) {
            FilmStrip.stop();
        }
        if (writers == null) {
            return;
        }
        writers.shutdown();
        try {
            if (!writers.awaitTermination(20L, TimeUnit.SECONDS)) {
                DevAutoTest.log("film pictures left unwritten: " + PENDING.get());
            }
        }
        catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private static Path folder(class_310 mc) {
        return mc.field_1697.toPath().resolve("screenshots");
    }

    private static ExecutorService writers() {
        if (writers == null) {
            writers = Executors.newFixedThreadPool(2, task -> {
                Thread thread = new Thread(task, "Skin Deep film");
                thread.setDaemon(true);
                thread.setPriority(1);
                return thread;
            });
        }
        return writers;
    }

    private static void write(int[] pixels, int width, int height, Path path) throws IOException {
        int factor = (width + 720 - 1) / 720;
        int w = Math.max(1, width / factor);
        int h = Math.max(1, height / factor);
        BufferedImage image = new BufferedImage(w, h, 1);
        int samples = factor * factor;
        for (int y = 0; y < h; ++y) {
            for (int x = 0; x < w; ++x) {
                int r = 0;
                int g = 0;
                int b = 0;
                for (int dy = 0; dy < factor; ++dy) {
                    int row = (height - 1 - (y * factor + dy)) * width;
                    for (int dx = 0; dx < factor; ++dx) {
                        int pixel = pixels[row + x * factor + dx];
                        r += pixel & 0xFF;
                        g += pixel >> 8 & 0xFF;
                        b += pixel >> 16 & 0xFF;
                    }
                }
                image.setRGB(x, y, r / samples << 16 | g / samples << 8 | b / samples);
            }
        }
        Files.createDirectories(path.getParent(), new FileAttribute[0]);
        ImageIO.write((RenderedImage)image, "png", path.toFile());
    }

    static {
        PENDING = new AtomicInteger();
        region = Region.ALL;
        TIMES = new ArrayList<String>();
        frameNanos = new long[1024];
    }

    record Region(float x0, float y0, float x1, float y1) {
        static final Region ALL = new Region(0.0f, 0.0f, 1.0f, 1.0f);
        static final Region ARM = new Region(0.44f, 0.3f, 1.0f, 1.0f);
        static final Region BODY = new Region(0.3f, 0.3f, 0.7f, 1.0f);
    }
}

