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
import java.time.Duration;
import java.util.Base64;
import java.util.Iterator;
import java.util.concurrent.CompletableFuture;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Loads public player skins exclusively from NameMC profile pages and image CDN. */
public final class SkinTextureLoader {
    private static final int MAX_BYTES = 2 * 1024 * 1024;
    private static final Pattern SKIN_ID = Pattern.compile(
            "(?:/skin/|[?&]skin=|/texture/|texture\\.namemc\\.com/[a-fA-F0-9]{2}/[a-fA-F0-9]{2}/)"
                    + "([a-fA-F0-9]{16})(?:\\.png)?",
            Pattern.CASE_INSENSITIVE);
    private static final Pattern SLIM_MODEL = Pattern.compile(
            "[?&]model=slim(?:&|[\\\"' ])", Pattern.CASE_INSENSITIVE);
    private static final HttpClient HTTP = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(8))
            .followRedirects(HttpClient.Redirect.NORMAL)
            .build();

    public record ResolvedSkin(SkinTexture texture, boolean slimArms) {}

    /**
     * Looks up the player's NameMC skin-history page, extracts its first displayed skin ID,
     * and downloads the original PNG from NameMC's texture CDN.
     */
    public CompletableFuture<ResolvedSkin> loadByUsername(String username) {
        if (username == null || !username.matches("[A-Za-z0-9_]{1,16}")) {
            return CompletableFuture.failedFuture(
                    new IllegalArgumentException("Pseudo Minecraft invalide."));
        }

        URI profileUri = URI.create("https://namemc.com/minecraft-skins/profile/" + username);
        return getText(profileUri, 2 * 1024 * 1024).thenCompose(html -> {
            Matcher idMatcher = SKIN_ID.matcher(html);
            if (idMatcher.find()) return downloadProfileSkin(html, idMatcher.group(1));

            // NameMC profile URLs sometimes use a numeric disambiguation suffix.
            URI suffixedProfileUri = URI.create("https://namemc.com/minecraft-skins/profile/" + username + ".1");
            return getText(suffixedProfileUri, 2 * 1024 * 1024).thenCompose(suffixedHtml -> {
                Matcher suffixedMatcher = SKIN_ID.matcher(suffixedHtml);
                if (!suffixedMatcher.find()) {
                    return CompletableFuture.failedFuture(new IllegalStateException(
                            "NameMC n'a affiché aucun identifiant de skin pour " + username
                                    + ". Vérifie que le profil existe et qu'un skin y est visible."));
                }
                return downloadProfileSkin(suffixedHtml, suffixedMatcher.group(1));
            });
        });
    }

    private CompletableFuture<ResolvedSkin> downloadProfileSkin(String html, String rawSkinId) {
        String skinId = rawSkinId.toLowerCase(java.util.Locale.ROOT);
        boolean slim = SLIM_MODEL.matcher(html).find();
        String textureUrl = "https://texture.namemc.com/"
                + skinId.substring(0, 2) + "/"
                + skinId.substring(2, 4) + "/"
                + skinId + ".png";
        return loadPng(URI.create(textureUrl))
                .thenApply(texture -> new ResolvedSkin(texture, slim));
    }

    private CompletableFuture<String> getText(URI uri, int maximumBytes) {
        HttpRequest request = HttpRequest.newBuilder(uri)
                .timeout(Duration.ofSeconds(15))
                .header("User-Agent", "Mozilla/5.0 (compatible; SkinDeep/0.1; Minecraft plugin)")
                .header("Accept", "text/html,application/xhtml+xml")
                .header("Accept-Language", "en-US,en;q=0.9,fr;q=0.8")
                .GET()
                .build();
        return HTTP.sendAsync(request, HttpResponse.BodyHandlers.ofInputStream())
                .thenApply(response -> {
                    try (InputStream body = response.body()) {
                        if (response.statusCode() != 200) {
                            throw new IllegalStateException("NameMC a répondu HTTP "
                                    + response.statusCode() + ".");
                        }
                        byte[] bytes = body.readNBytes(maximumBytes + 1);
                        if (bytes.length == 0 || bytes.length > maximumBytes) {
                            throw new IllegalStateException("La page NameMC est vide ou trop volumineuse.");
                        }
                        return new String(bytes, java.nio.charset.StandardCharsets.UTF_8);
                    } catch (IOException exception) {
                        throw new IllegalStateException("Impossible de lire la page NameMC.", exception);
                    }
                });
    }

    private CompletableFuture<SkinTexture> loadPng(URI uri) {
        HttpRequest request = HttpRequest.newBuilder(uri)
                .timeout(Duration.ofSeconds(15))
                .header("User-Agent", "Mozilla/5.0 (compatible; SkinDeep/0.1)")
                .header("Referer", "https://namemc.com/")
                .GET()
                .build();
        return HTTP.sendAsync(request, HttpResponse.BodyHandlers.ofInputStream())
                .thenApply(response -> {
                    try (InputStream body = response.body()) {
                        if (response.statusCode() != 200) {
                            throw new IllegalStateException("Le CDN de NameMC a répondu HTTP "
                                    + response.statusCode() + ".");
                        }
                        byte[] bytes = body.readNBytes(MAX_BYTES + 1);
                        if (bytes.length == 0 || bytes.length > MAX_BYTES) {
                            throw new IllegalStateException("Taille du skin invalide (maximum 2 Mio).");
                        }
                        return decode(bytes);
                    } catch (IOException exception) {
                        throw new IllegalStateException("Impossible de télécharger le PNG NameMC.", exception);
                    }
                });
    }

    private SkinTexture decode(byte[] bytes) throws IOException {
        try (ImageInputStream input = javax.imageio.ImageIO.createImageInputStream(
                new ByteArrayInputStream(bytes))) {
            if (input == null) throw new IOException("Flux PNG illisible.");
            Iterator<ImageReader> readers = javax.imageio.ImageIO.getImageReaders(input);
            if (!readers.hasNext()) throw new IOException("Le fichier NameMC n'est pas une image reconnue.");
            ImageReader reader = readers.next();
            try {
                reader.setInput(input, true, true);
                int width = reader.getWidth(0);
                int height = reader.getHeight(0);
                if (width != 64 || (height != 64 && height != 32)) {
                    throw new IOException("Dimensions du skin NameMC non prises en charge : "
                            + width + "x" + height);
                }
                return new SkinTexture(reader.read(0));
            } finally {
                reader.dispose();
            }
        }
    }
}
