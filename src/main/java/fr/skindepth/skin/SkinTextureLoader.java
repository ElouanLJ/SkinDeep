package fr.skindepth.skin;

import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.Iterator;
import java.util.Locale;
import java.util.concurrent.CompletableFuture;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Loads official Minecraft Java skins through Mojang profile services only. */
public final class SkinTextureLoader {
    private static final int MAX_BYTES = 2 * 1024 * 1024;
    private static final Duration CACHE_LIFETIME = Duration.ofHours(6);
    private static final Pattern UUID = Pattern.compile("\\\"id\\\"\\s*:\\s*\\\"([a-fA-F0-9]{32})\\\"");
    private static final Pattern TEXTURES_VALUE = Pattern.compile(
            "\\\"name\\\"\\s*:\\s*\\\"textures\\\"\\s*,\\s*\\\"value\\\"\\s*:\\s*\\\"([A-Za-z0-9+/=]+)\\\"");
    private static final Pattern TEXTURE_URL = Pattern.compile(
            "\\\"url\\\"\\s*:\\s*\\\"https?://textures\\.minecraft\\.net/texture/([a-fA-F0-9]+)\\\"");
    private static final Pattern SLIM_MODEL = Pattern.compile(
            "\\\"metadata\\\"\\s*:\\s*\\{\\s*\\\"model\\\"\\s*:\\s*\\\"slim\\\"",
            Pattern.CASE_INSENSITIVE);

    private static final HttpClient HTTP = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(8))
            .followRedirects(HttpClient.Redirect.NORMAL)
            .build();

    private final Path cacheDirectory;

    public record ResolvedSkin(SkinTexture texture, boolean slimArms) {}

    public SkinTextureLoader(Path cacheDirectory) {
        this.cacheDirectory = cacheDirectory;
    }

    /** Resolves username -> Mojang UUID -> official session profile -> official texture PNG. */
    public CompletableFuture<ResolvedSkin> loadByUsername(String username) {
        if (username == null || !username.matches("[A-Za-z0-9_]{1,16}")) {
            return CompletableFuture.failedFuture(new IllegalArgumentException("Pseudo Minecraft invalide."));
        }

        String key = username.toLowerCase(Locale.ROOT);
        try {
            Path png = cacheDirectory.resolve(key + ".png");
            Path metadata = cacheDirectory.resolve(key + ".meta");
            if (Files.isRegularFile(png) && Files.isRegularFile(metadata)
                    && Files.getLastModifiedTime(png).toInstant().plus(CACHE_LIFETIME).isAfter(Instant.now())) {
                String model = Files.readString(metadata, StandardCharsets.UTF_8).trim();
                return CompletableFuture.supplyAsync(() -> {
                    try {
                        return new ResolvedSkin(decode(Files.readAllBytes(png)), model.equals("slim"));
                    } catch (IOException exception) {
                        throw new IllegalStateException("Le skin mis en cache est illisible.", exception);
                    }
                });
            }
        } catch (IOException exception) {
            return CompletableFuture.failedFuture(
                    new IllegalStateException("Impossible de lire le cache des skins.", exception));
        }

        URI uuidUri = URI.create("https://api.mojang.com/users/profiles/minecraft/" + username);
        return getText(uuidUri, 64 * 1024).thenCompose(profileJson -> {
            Matcher uuidMatcher = UUID.matcher(profileJson);
            if (!uuidMatcher.find()) {
                return CompletableFuture.failedFuture(new IllegalStateException(
                        "Mojang n'a trouvé aucun compte Premium correspondant à " + username + "."));
            }
            String uuid = uuidMatcher.group(1);
            URI sessionUri = URI.create(
                    "https://sessionserver.mojang.com/session/minecraft/profile/" + uuid + "?unsigned=false");
            return getText(sessionUri, 256 * 1024).thenCompose(sessionJson -> {
                Matcher valueMatcher = TEXTURES_VALUE.matcher(sessionJson);
                if (!valueMatcher.find()) {
                    return CompletableFuture.failedFuture(new IllegalStateException(
                            "Le profil Mojang ne contient aucune texture de skin."));
                }
                try {
                    String decoded = new String(Base64.getDecoder().decode(valueMatcher.group(1)),
                            StandardCharsets.UTF_8);
                    Matcher urlMatcher = TEXTURE_URL.matcher(decoded);
                    if (!urlMatcher.find()) {
                        return CompletableFuture.failedFuture(new IllegalStateException(
                                "Mojang n'a fourni aucune URL de skin officielle."));
                    }
                    boolean slim = SLIM_MODEL.matcher(decoded).find();
                    // Mojang has historically returned texture URLs with either http or https.\n                    // Always download over HTTPS, regardless of the scheme in the signed profile.\n                    URI textureUri = URI.create("https://textures.minecraft.net/texture/" + urlMatcher.group(1));\n                    return downloadPng(textureUri).thenApply(bytes -> {
                        try {
                            SkinTexture texture = decode(bytes);
                            saveCache(key, bytes, slim);
                            return new ResolvedSkin(texture, slim);
                        } catch (IOException exception) {
                            throw new IllegalStateException("Le PNG du skin Mojang est invalide.", exception);
                        }
                    });
                } catch (IllegalArgumentException exception) {
                    return CompletableFuture.failedFuture(new IllegalStateException(
                            "Les données de texture Mojang sont illisibles.", exception));
                }
            });
        });
    }

    private CompletableFuture<String> getText(URI uri, int maximumBytes) {
        HttpRequest request = HttpRequest.newBuilder(uri).timeout(Duration.ofSeconds(15))
                .header("User-Agent", "SkinDeep/0.1 (Paper Minecraft plugin)")
                .header("Accept", "application/json").GET().build();
        return HTTP.sendAsync(request, HttpResponse.BodyHandlers.ofInputStream()).thenApply(response -> {
            try (InputStream body = response.body()) {
                if (response.statusCode() != 200) {
                    throw new IllegalStateException("Le service Mojang a répondu HTTP " + response.statusCode() + ".");
                }
                byte[] bytes = body.readNBytes(maximumBytes + 1);
                if (bytes.length == 0 || bytes.length > maximumBytes) {
                    throw new IllegalStateException("Réponse Mojang vide ou trop volumineuse.");
                }
                return new String(bytes, StandardCharsets.UTF_8);
            } catch (IOException exception) {
                throw new IllegalStateException("Impossible de lire la réponse Mojang.", exception);
            }
        });
    }

    private CompletableFuture<byte[]> downloadPng(URI uri) {
        HttpRequest request = HttpRequest.newBuilder(uri).timeout(Duration.ofSeconds(15))
                .header("User-Agent", "SkinDeep/0.1").header("Accept", "image/png").GET().build();
        return HTTP.sendAsync(request, HttpResponse.BodyHandlers.ofInputStream()).thenApply(response -> {
            try (InputStream body = response.body()) {
                if (response.statusCode() != 200) {
                    throw new IllegalStateException("Le serveur de textures Minecraft a répondu HTTP "
                            + response.statusCode() + ".");
                }
                byte[] bytes = body.readNBytes(MAX_BYTES + 1);
                if (bytes.length == 0 || bytes.length > MAX_BYTES) {
                    throw new IllegalStateException("Taille du skin invalide (maximum 2 Mio).");
                }
                return bytes;
            } catch (IOException exception) {
                throw new IllegalStateException("Impossible de télécharger le PNG du skin.", exception);
            }
        });
    }

    private void saveCache(String key, byte[] png, boolean slim) {
        try {
            Files.createDirectories(cacheDirectory);
            Files.write(cacheDirectory.resolve(key + ".png"), png);
            Files.writeString(cacheDirectory.resolve(key + ".meta"), slim ? "slim" : "classic",
                    StandardCharsets.UTF_8);
        } catch (IOException ignored) {
            // The cache is optional; the downloaded skin remains usable.
        }
    }

    private SkinTexture decode(byte[] bytes) throws IOException {
        try (ImageInputStream input = javax.imageio.ImageIO.createImageInputStream(
                new ByteArrayInputStream(bytes))) {
            if (input == null) throw new IOException("Flux PNG illisible.");
            Iterator<ImageReader> readers = javax.imageio.ImageIO.getImageReaders(input);
            if (!readers.hasNext()) throw new IOException("Le fichier reçu n'est pas une image reconnue.");
            ImageReader reader = readers.next();
            try {
                reader.setInput(input, true, true);
                int width = reader.getWidth(0);
                int height = reader.getHeight(0);
                if (width != 64 || (height != 64 && height != 32)) {
                    throw new IOException("Dimensions du skin non prises en charge : " + width + "x" + height);
                }
                return new SkinTexture(reader.read(0));
            } finally {
                reader.dispose();
            }
        }
    }
}
