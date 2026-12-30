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
import java.util.Base64;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.CompletableFuture;

/** Downloads and decodes the PNG texture exposed by a Paper player profile. */
public final class SkinTextureLoader {
    private static final int MAX_BYTES = 2 * 1024 * 1024;
    private static final HttpClient HTTP = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(5))
            .followRedirects(HttpClient.Redirect.NEVER)
            .build();

    public record ResolvedSkin(SkinTexture texture, boolean slimArms) {}

    /**
     * Resolves a Java username through Mojang, reads its current public skin texture,
     * and downloads the PNG. This is the same current account skin shown by NameMC.
     */
    public CompletableFuture<ResolvedSkin> loadByUsername(String username) {
        if (username == null || !username.matches("[A-Za-z0-9_]{1,16}")) {
            return CompletableFuture.failedFuture(
                    new IllegalArgumentException("Pseudo Minecraft invalide."));
        }

        URI nameUri = URI.create("https://api.mojang.com/users/profiles/minecraft/" + username);
        return getText(nameUri).thenCompose(profileByName -> {
            Matcher idMatcher = Pattern.compile("\\\"id\\\"\\s*:\\s*\\\"([0-9a-fA-F]{32})\\\"")
                    .matcher(profileByName);
            if (!idMatcher.find()) {
                return CompletableFuture.failedFuture(
                        new IllegalStateException("Aucun compte Minecraft Java public trouvé pour " + username + "."));
            }

            URI sessionUri = URI.create(
                    "https://sessionserver.mojang.com/session/minecraft/profile/" + idMatcher.group(1));
            return getText(sessionUri).thenCompose(sessionProfile -> {
                Matcher valueMatcher = Pattern.compile("\\\"value\\\"\\s*:\\s*\\\"([A-Za-z0-9+/=]+)\\\"")
                        .matcher(sessionProfile);
                if (!valueMatcher.find()) {
                    return CompletableFuture.failedFuture(
                            new IllegalStateException("Le profil Minecraft ne contient pas de texture de skin."));
                }

                final String textureData;
                try {
                    textureData = new String(Base64.getDecoder().decode(valueMatcher.group(1)),
                            StandardCharsets.UTF_8);
                } catch (IllegalArgumentException exception) {
                    return CompletableFuture.failedFuture(
                            new IllegalStateException("Données de texture Minecraft invalides.", exception));
                }

                Matcher urlMatcher = Pattern.compile(
                        "\\\"url\\\"\\s*:\\s*\\\"(https://textures\\.minecraft\\.net/texture/[0-9a-fA-F]+)\\\"")
                        .matcher(textureData);
                if (!urlMatcher.find()) {
                    return CompletableFuture.failedFuture(
                            new IllegalStateException("Aucun skin personnalisé public n'est défini sur ce compte."));
                }
                boolean slim = Pattern.compile("\\\"model\\\"\\s*:\\s*\\\"slim\\\"")
                        .matcher(textureData).find();
                return load(URI.create(urlMatcher.group(1)))
                        .thenApply(texture -> new ResolvedSkin(texture, slim));
            });
        });
    }

    private CompletableFuture<String> getText(URI uri) {
        HttpRequest request = HttpRequest.newBuilder(uri)
                .timeout(Duration.ofSeconds(10))
                .header("User-Agent", "SkinDeep-Paper/0.1")
                .GET()
                .build();
        return HTTP.sendAsync(request, HttpResponse.BodyHandlers.ofInputStream())
                .thenApply(response -> {
                    try (InputStream body = response.body()) {
                        if (response.statusCode() != 200) {
                            throw new IllegalStateException("Le service Minecraft a répondu HTTP "
                                    + response.statusCode() + ".");
                        }
                        byte[] bytes = body.readNBytes(128 * 1024 + 1);
                        if (bytes.length == 0 || bytes.length > 128 * 1024) {
                            throw new IllegalStateException("Réponse du profil Minecraft invalide.");
                        }
                        return new String(bytes, StandardCharsets.UTF_8);
                    } catch (IOException exception) {
                        throw new IllegalStateException("Impossible de lire le profil Minecraft.", exception);
                    }
                });
    }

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
