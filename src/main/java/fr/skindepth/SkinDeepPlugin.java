package fr.skindepth;

import fr.skindepth.skin.SkinDeepRenderer;
import fr.skindepth.skin.SkinModelLayout;
import fr.skindepth.skin.SkinTexture;
import fr.skindepth.skin.SkinTextureLoader;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.profile.PlayerTextures;

import java.awt.image.BufferedImage;
import java.net.InetAddress;
import java.net.URI;
import java.net.URL;
import java.util.Locale;
import java.util.concurrent.CompletionException;

public final class SkinDeepPlugin extends JavaPlugin implements Listener {
    private final SkinTextureLoader textureLoader = new SkinTextureLoader();
    private SkinDeepRenderer renderer;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        renderer = new SkinDeepRenderer(this);
        Bukkit.getPluginManager().registerEvents(this, this);
        getLogger().info("SkinDeep " + getPluginMeta().getVersion() + " enabled.");
        getLogger().info(isEaglerApiAvailable()
                ? "API Eaglercraft détectée : lecture directe des skins activée."
                : "API Eaglercraft absente : utilisation des textures exposées par Bukkit.");
        if (getCommand("skindeep") != null) getCommand("skindeep").setExecutor(this::handleCommand);
    }

    @Override
    public void onDisable() {
        if (renderer != null) renderer.clearAll();
        getLogger().info("SkinDeep disabled.");
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        Bukkit.getScheduler().runTask(this, () -> renderer.updateViewer(
                event.getPlayer(),
                getConfig().getBoolean("renderer.hide-original-player", true)));
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        renderer.clear(event.getPlayer().getUniqueId());
    }

    private boolean handleCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0) {
            sender.sendMessage(ChatColor.GOLD + "SkinDeep " + ChatColor.GRAY + getPluginMeta().getVersion());
            sender.sendMessage(ChatColor.YELLOW + "/skindeep inspect [joueur]" + ChatColor.GRAY + " - analyse un skin");
            sender.sendMessage(ChatColor.YELLOW + "/skindeep render [joueur]" + ChatColor.GRAY + " - affiche les cubes du skin");
            sender.sendMessage(ChatColor.YELLOW + "/skindeep testvoxels [joueur]" + ChatColor.GRAY + " - génère un mannequin entièrement bleu sans charger de skin");
            sender.sendMessage(ChatColor.YELLOW + "/skindeep inspecturl <url-https> [joueur]" + ChatColor.GRAY + " - analyse un skin depuis une URL PNG");
            sender.sendMessage(ChatColor.YELLOW + "/skindeep renderurl <url-https> [joueur]" + ChatColor.GRAY + " - affiche un skin depuis une URL PNG");
            sender.sendMessage(ChatColor.YELLOW + "/skindeep clear [joueur]" + ChatColor.GRAY + " - recompose le skin");
            sender.sendMessage(ChatColor.YELLOW + "/skindeep pack" + ChatColor.GRAY + " - envoie le resource pack aux joueurs");
            return true;
        }

        switch (args[0].toLowerCase(Locale.ROOT)) {
            case "inspect" -> {
                Player target = findTarget(sender, args, 1);
                if (target != null) loadSkin(sender, target, false);
            }
            case "render" -> {
                Player target = findTarget(sender, args, 1);
                if (target != null) loadSkin(sender, target, true);
            }
            case "testvoxels" -> {
                Player target = findTarget(sender, args, 1);
                if (target != null) renderBlueTest(sender, target);
            }
            case "inspecturl", "renderurl" -> {
                if (args.length < 2 || args.length > 3) {
                    sender.sendMessage(ChatColor.RED + "Utilisation : /skindeep " + args[0].toLowerCase(Locale.ROOT)
                            + " <url-https> [joueur]");
                    return true;
                }
                Player target = findTarget(sender, args, 2);
                if (target != null) {
                    loadSkinFromUrl(sender, target, args[1], args[0].equalsIgnoreCase("renderurl"));
                }
            }
            case "clear" -> {
                Player target = findTarget(sender, args, 1);
                if (target != null) {
                    if (renderer.reassemble(target.getUniqueId())) {
                        sender.sendMessage(ChatColor.GREEN + "Recomposition du skin de "
                                + target.getName() + "...");
                    } else {
                        sender.sendMessage(ChatColor.YELLOW + "Aucun rendu actif pour "
                                + target.getName() + ".");
                    }
                }
            }
            case "pack" -> sendResourcePack(sender);
            default -> sender.sendMessage(ChatColor.RED + "Sous-commande inconnue. Utilise /skindeep.");
        }
        return true;
    }

    private void loadSkinFromUrl(CommandSender sender, Player target, String rawUrl, boolean render) {
        final URI uri;
        try {
            uri = URI.create(rawUrl);
            if (!"https".equalsIgnoreCase(uri.getScheme()) || uri.getHost() == null
                    || uri.getUserInfo() != null || uri.getFragment() != null) {
                throw new IllegalArgumentException("Une URL HTTPS directe vers un fichier PNG est requise.");
            }
            for (InetAddress address : InetAddress.getAllByName(uri.getHost())) {
                if (address.isAnyLocalAddress() || address.isLoopbackAddress() || address.isLinkLocalAddress()
                        || address.isSiteLocalAddress() || address.isMulticastAddress()) {
                    throw new IllegalArgumentException("Adresse de serveur non autorisee.");
                }
            }
        } catch (Exception exception) {
            sender.sendMessage(ChatColor.RED + "URL de skin invalide : " + exception.getMessage());
            return;
        }

        sender.sendMessage(ChatColor.YELLOW + "Telechargement du skin depuis une URL HTTPS...");
        textureLoader.load(uri).whenComplete((texture, error) ->
                Bukkit.getScheduler().runTask(this, () -> {
                    if (!isEnabled()) return;
                    if (error != null) {
                        Throwable cause = error instanceof CompletionException && error.getCause() != null
                                ? error.getCause() : error;
                        getLogger().warning("Echec du chargement du skin URL pour " + target.getName()
                                + " : " + cause.getMessage());
                        sender.sendMessage(ChatColor.RED + "Impossible de charger ce skin : " + cause.getMessage());
                        return;
                    }
                    processSkin(sender, target, render, texture, false);
                }));
    }
    private Player findTarget(CommandSender sender, String[] args, int targetIndex) {
        if (args.length > targetIndex) {
            Player target = Bukkit.getPlayerExact(args[targetIndex]);
            if (target == null) sender.sendMessage(ChatColor.RED + "Ce joueur n'est pas connecté.");
            return target;
        }
        if (sender instanceof Player player) return player;
        sender.sendMessage(ChatColor.RED + "Depuis la console, précise un joueur.");
        return null;
    }

    private void loadSkin(CommandSender sender, Player target, boolean render) {
        String targetName = target.getName();

        SkinTexture eaglerTexture = loadEaglerSkinReflectively(target);
        if (eaglerTexture != null) {
            sender.sendMessage(ChatColor.YELLOW + "Lecture du skin Eaglercraft de " + targetName + "...");
            processSkin(sender, target, render, eaglerTexture, isEaglerSlimModel(target));
            return;
        }

        PlayerTextures textures = target.getPlayerProfile().getTextures();
        URL skinUrl = textures.getSkin();
        if (skinUrl == null) {
            sender.sendMessage(ChatColor.YELLOW + "Recherche automatique du skin public de " + targetName + "...");
            textureLoader.loadByUsername(targetName).whenComplete((resolved, error) ->
                    Bukkit.getScheduler().runTask(this, () -> {
                        if (!isEnabled()) return;
                        if (error != null) {
                            Throwable cause = error instanceof CompletionException && error.getCause() != null
                                    ? error.getCause() : error;
                            getLogger().warning("Échec de la recherche du skin Minecraft pour " + targetName
                                    + " : " + cause.getMessage());
                            sender.sendMessage(ChatColor.RED + "Impossible de récupérer le skin de "
                                    + targetName + " : " + cause.getMessage());
                            sender.sendMessage(ChatColor.GRAY + "Le pseudo doit correspondre à un compte Minecraft Java public.");
                            return;
                        }
                        processSkin(sender, target, render, resolved.texture(), resolved.slimArms());
                    }));
            return;
        }

        sender.sendMessage(ChatColor.YELLOW + "Chargement du skin de " + targetName + "...");
        URI skinUri;
        try {
            skinUri = skinUrl.toURI();
        } catch (Exception exception) {
            sender.sendMessage(ChatColor.RED + "L'adresse du skin est invalide.");
            return;
        }

        boolean slimArms = textures.getSkinModel() == PlayerTextures.SkinModel.SLIM;
        textureLoader.load(skinUri).whenComplete((texture, error) ->
                Bukkit.getScheduler().runTask(this, () -> {
                    if (!isEnabled()) return;
                    if (error != null) {
                        Throwable cause = error instanceof CompletionException && error.getCause() != null
                                ? error.getCause() : error;
                        getLogger().warning("Échec de lecture du skin de " + targetName + " : " + cause.getMessage());
                        sender.sendMessage(ChatColor.RED + "Impossible de lire ce skin : " + cause.getMessage());
                        return;
                    }
                    processSkin(sender, target, render, texture, slimArms);
                }));
    }


    // L'intégration Eagler est réflexive : l'API reste facultative.
    private boolean isEaglerApiAvailable() {
        try {
            Class.forName("net.lax1dude.eaglercraft.backend.server.api.bukkit.EaglerXServerAPI",
                    false, getClass().getClassLoader());
            return true;
        } catch (ClassNotFoundException | LinkageError exception) {
            return false;
        }
    }

    private Object getEaglerSkinObject(Player target) throws ReflectiveOperationException {
        ClassLoader loader = getClass().getClassLoader();
        Class<?> apiClass = Class.forName(
                "net.lax1dude.eaglercraft.backend.server.api.bukkit.EaglerXServerAPI", true, loader);
        Object api = apiClass.getMethod("instance").invoke(null);
        Object eaglerPlayer = apiClass.getMethod("getEaglerPlayer", Player.class).invoke(api, target);
        if (eaglerPlayer == null) return null;
        Object optionalSkin = eaglerPlayer.getClass().getMethod("getEaglerSkin").invoke(eaglerPlayer);
        return optionalSkin == null ? null : optionalSkin.getClass().getMethod("orNull").invoke(optionalSkin);
    }

    private SkinTexture loadEaglerSkinReflectively(Player target) {
        try {
            Object skin = getEaglerSkinObject(target);
            if (skin == null || !(boolean) skin.getClass().getMethod("isSkinCustom").invoke(skin)) return null;
            byte[] pixels = (byte[]) skin.getClass()
                    .getMethod("getCustomSkinPixels_ABGR8_64x64").invoke(skin);
            return SkinTexture.fromAbgr(pixels);
        } catch (ClassNotFoundException exception) {
            return null;
        } catch (ReflectiveOperationException | LinkageError | RuntimeException exception) {
            getLogger().warning("Lecture du skin Eagler impossible pour " + target.getName()
                    + " : " + exception.getMessage());
            return null;
        }
    }

    private boolean isEaglerSlimModel(Player target) {
        try {
            Object skin = getEaglerSkinObject(target);
            if (skin == null) return false;
            Object model = skin.getClass().getMethod("getCustomSkinModelId").invoke(skin);
            return model != null && "ALEX".equalsIgnoreCase(model.toString());
        } catch (ReflectiveOperationException | LinkageError | RuntimeException exception) {
            return false;
        }
    }

    private void renderBlueTest(CommandSender sender, Player target) {
        // This path deliberately bypasses Bukkit profiles, Eagler APIs and Mojang skin lookup.
        SkinModelLayout layout = SkinModelLayout.modern(false);
        var pixels = SkinModelLayout.solidBlueTestPixels(layout);
        int maximumPixels = Math.max(
                getConfig().getInt("renderer.maximum-pixels", 1400), pixels.size());
        renderSkin(sender, target, layout, pixels, maximumPixels);
        sender.sendMessage(ChatColor.AQUA
                + "Mode test : mannequin bleu généré sans récupérer ni analyser de skin.");
    }

    private void processSkin(CommandSender sender, Player target, boolean render,
                             SkinTexture texture, boolean slimArms) {
        SkinModelLayout layout = layoutFor(texture, slimArms);
        var mappedPixels = layout.mapVisiblePixels(texture);
        if (render) renderSkin(sender, target, layout, mappedPixels);
        else sendTextureReport(sender, target.getName(), texture, layout, mappedPixels);
    }

    private SkinModelLayout layoutFor(SkinTexture texture, boolean slimArms) {
        boolean legacy = texture.height() == 32;
        return legacy ? SkinModelLayout.legacy() : SkinModelLayout.modern(slimArms);
    }

    private void renderSkin(CommandSender sender, Player target, SkinModelLayout layout,
                            java.util.List<SkinModelLayout.FacePixel> pixels) {
        int maximumPixels = Math.max(1, getConfig().getInt("renderer.maximum-pixels", 1400));
        renderSkin(sender, target, layout, pixels, maximumPixels);
    }

    private void renderSkin(CommandSender sender, Player target, SkinModelLayout layout,
                            java.util.List<SkinModelLayout.FacePixel> pixels, int maximumPixels) {
        try {
            int count = renderer.render(target, layout, pixels, maximumPixels,
                    getConfig().getBoolean("renderer.hide-original-player", true));
            sender.sendMessage(ChatColor.GREEN + "Rendu créé : " + ChatColor.WHITE + count
                    + ChatColor.GREEN + " cubes pour " + target.getName() + ".");
            sender.sendMessage(ChatColor.GRAY + "Le joueur original est "
                    + (getConfig().getBoolean("renderer.hide-original-player", true) ? "masqué" : "visible")
                    + " pour les autres joueurs.");
        } catch (IllegalArgumentException exception) {
            sender.sendMessage(ChatColor.RED + exception.getMessage());
        } catch (RuntimeException exception) {
            getLogger().severe("Impossible de créer le rendu de " + target.getName() + " : " + exception);
            sender.sendMessage(ChatColor.RED + "Erreur pendant la création du rendu. Consulte la console.");
        }
    }

    private void sendResourcePack(CommandSender sender) {
        String packUrl = getConfig().getString("resource-pack-url", "").trim();
        if (packUrl.isEmpty()) {
            sender.sendMessage(ChatColor.RED + "Aucune URL de resource pack configurée dans plugins/SkinDeep/config.yml.");
            return;
        }
        for (Player viewer : Bukkit.getOnlinePlayers()) viewer.setResourcePack(packUrl);
        sender.sendMessage(ChatColor.GREEN + "Resource pack envoyé aux joueurs connectés.");
    }

    private void sendTextureReport(CommandSender sender, String playerName, SkinTexture texture,
                                   SkinModelLayout layout,
                                   java.util.List<SkinModelLayout.FacePixel> mappedPixels) {
        sender.sendMessage(ChatColor.GREEN + "Skin de " + playerName + " chargé avec succès.");
        sender.sendMessage(ChatColor.GRAY + "Texture : " + texture.width() + "x" + texture.height());
        sender.sendMessage(ChatColor.GRAY + "Pixels non transparents : " + ChatColor.WHITE
                + String.format(Locale.ROOT, "%,d", texture.opaquePixelCount()));
        long basePixels = mappedPixels.stream()
                .filter(pixel -> pixel.face().layer() == SkinModelLayout.Layer.BASE).count();
        long outerPixels = mappedPixels.size() - basePixels;
        sender.sendMessage(ChatColor.GRAY + "Format : "
                + (layout.isLegacy() ? "ancien 64x32" : "moderne 64x64"));
        sender.sendMessage(ChatColor.GRAY + "Pixels associés au modèle : " + ChatColor.WHITE
                + String.format(Locale.ROOT, "%,d", mappedPixels.size()));
        sender.sendMessage(ChatColor.GRAY + "Couche principale : " + ChatColor.WHITE
                + String.format(Locale.ROOT, "%,d", basePixels)
                + ChatColor.GRAY + " | Couche extérieure : " + ChatColor.WHITE
                + String.format(Locale.ROOT, "%,d", outerPixels));
        sender.sendMessage(ChatColor.GRAY + "Modèle : " + ChatColor.WHITE
                + (layout.isLegacy() ? "ancien modèle" : layout.slimArms() ? "Alex (bras fins)" : "Steve (bras classiques)"));
    }
}