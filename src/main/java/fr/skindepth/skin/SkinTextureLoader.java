package fr.skindepth.skin;

import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Iterator;
import java.util.concurrent.CompletableFuture;

/** Downloads and decodes the PNG texture exposed by a Paper player profile. */
public final class SkinTextureLoader {
    private static final int MAX_BYTES = 2 * 1024 * 1024;
    private static final HttpClient HTTP = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(5))
            .followRedirects(HttpClient.Redirect.NEVER)
            .build();

    public CompletableFuture<SkinTexture> load(URI skinUri) {
        HttpRequest request = HttpRequest.newBuilder(skinUri)
                .timeout(Duration.ofSeconds(10))
                .header("User-Agent", "SkinDeep-Paper/0.1")
                .GET()
                .build();

        return HTTP.sendAsync(request, HttpResponse.BodyHandlers.ofInputStream())
                .thenApply(response -> {
                    try (InputStream body = response.body()) {
                        if (response.statusCode() != 200) {
                            throw new IllegalStateException("Le serveur de skin a répondu HTTP " + response.statusCode());
                        }
                        byte[] bytes = body.readNBytes(MAX_BYTES + 1);
                        if (bytes.length == 0 || bytes.length > MAX_BYTES) {
                            throw new IllegalStateException("Taille de texture invalide (maximum 2 Mio).");
                        }
                        return decode(bytes);
                    } catch (IOException exception) {
                        throw new IllegalStateException("Impossible de lire ou décoder la texture PNG.", exception);
                    }
                });
    }

    private SkinTexture decode(byte[] bytes) throws IOException {
        try (ImageInputStream input = ImageIO.createImageInputStream(new ByteArrayInputStream(bytes))) {
            if (input == null) throw new IOException("Flux PNG illisible.");
            Iterator<ImageReader> readers = ImageIO.getImageReaders(input);
            if (!readers.hasNext()) throw new IOException("Format d'image non reconnu.");
            ImageReader reader = readers.next();
            try {
                reader.setInput(input, true, true);
                int width = reader.getWidth(0);
                int height = reader.getHeight(0);
                if (width != 64 || (height != 64 && height != 32)) {
                    throw new IOException("Dimensions de skin non prises en charge : " + width + "x" + height);
                }
                return new SkinTexture(reader.read(0));
            } finally {
                reader.dispose();
            }
        }
    }
}
