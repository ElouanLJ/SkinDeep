package fr.skindepth;

import fr.skindepth.skin.SkinDeepRenderer;
import fr.skindepth.skin.SkinModelLayout;
import fr.skindepth.skin.SkinTexture;
import fr.skindepth.skin.SkinTextureLoader;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Locale;
import java.util.concurrent.CompletionException;

public final class SkinDeepPlugin extends JavaPlugin implements Listener, TabCompleter {
    private SkinTextureLoader textureLoader;
    private SkinDeepRenderer renderer;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        renderer = new SkinDeepRenderer(this);
        textureLoader = new SkinTextureLoader(getDataFolder().toPath().resolve("skins"));
        Bukkit.getPluginManager().registerEvents(this, this);
        getLogger().info("SkinDeep " + getPluginMeta().getVersion() + " enabled.");
        getLogger().info("Source des skins : services officiels Mojang uniquement.");
        if (getCommand("skindeep") != null) {\n            getCommand("skindeep").setExecutor(this::handleCommand);\n            getCommand("skindeep").setTabCompleter(this);\n        }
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


    @Override
    public java.util.List<String> onTabComplete(CommandSender sender, Command command,
                                                 String alias, String[] args) {
        if (args.length == 1) {
            java.util.List<String> subcommands = new java.util.ArrayList<>(
                    java.util.List.of("toggle"));
            if (sender.hasPermission("skindeep.admin")) {
                subcommands.addAll(java.util.List.of("inspect", "render", "testvoxels", "clear", "pack"));
            }
            return filterCompletions(subcommands, args[0]);
        }
        if (args.length == 2 && sender.hasPermission("skindeep.admin")
                && java.util.Set.of("inspect", "render", "testvoxels", "clear")
                .contains(args[0].toLowerCase(Locale.ROOT))) {
            return filterCompletions(Bukkit.getOnlinePlayers().stream()
                    .map(Player::getName).sorted(String.CASE_INSENSITIVE_ORDER).toList(), args[1]);
        }
        return java.util.Collections.emptyList();
    }

    private java.util.List<String> filterCompletions(java.util.List<String> candidates, String input) {
        String prefix = input.toLowerCase(Locale.ROOT);
        return candidates.stream()
                .filter(candidate -> candidate.toLowerCase(Locale.ROOT).startsWith(prefix))
                .toList();
    }

    private boolean handleCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0) {
            sender.sendMessage(ChatColor.GOLD + "SkinDeep " + ChatColor.GRAY + getPluginMeta().getVersion());
            sender.sendMessage(ChatColor.YELLOW + "/skindeep toggle" + ChatColor.GRAY + " - active ou désactive ton rendu voxel");
            sender.sendMessage(ChatColor.YELLOW + "/skindeep inspect [joueur]" + ChatColor.GRAY + " - analyse un skin");
            sender.sendMessage(ChatColor.YELLOW + "/skindeep render [joueur]" + ChatColor.GRAY + " - affiche les cubes du skin");
            sender.sendMessage(ChatColor.YELLOW + "/skindeep testvoxels [joueur]" + ChatColor.GRAY + " - génère un mannequin entièrement bleu sans charger de skin");
            sender.sendMessage(ChatColor.YELLOW + "/skindeep clear [joueur]" + ChatColor.GRAY + " - recompose le skin");
            sender.sendMessage(ChatColor.YELLOW + "/skindeep pack" + ChatColor.GRAY + " - envoie le resource pack aux joueurs");
            return true;
        }

        if (!args[0].equalsIgnoreCase("toggle") && !sender.hasPermission("skindeep.admin")) {
            sender.sendMessage(ChatColor.RED + "Tu n'as pas la permission d'utiliser cette sous-commande.");
            return true;
        }

        switch (args[0].toLowerCase(Locale.ROOT)) {
            case "toggle" -> {
                if (!(sender instanceof Player player)) {
                    sender.sendMessage(ChatColor.RED + "Cette commande doit être utilisée en jeu.");
                    break;
                }
                if (renderer.isRendered(player.getUniqueId())) {
                    if (renderer.reassemble(player.getUniqueId())) {
                        sender.sendMessage(ChatColor.GREEN + "Désactivation du mode voxel...");
                    }
                } else {
                    loadSkin(sender, player, true);
                }
            }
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
        sender.sendMessage(ChatColor.YELLOW + "Récupération du profil Minecraft officiel de " + targetName + "...");

        textureLoader.loadByUsername(targetName).whenComplete((resolved, error) ->
                Bukkit.getScheduler().runTask(this, () -> {
                    if (!isEnabled()) return;
                    if (error != null) {
                        Throwable cause = error instanceof CompletionException && error.getCause() != null
                                ? error.getCause() : error;
                        getLogger().warning("Échec de récupération du skin Mojang pour " + targetName
                                + " : " + cause.getMessage());
                        sender.sendMessage(ChatColor.RED + "Impossible de récupérer le skin officiel de "
                                + targetName + " : " + cause.getMessage());
                        return;
                    }
                    processSkin(sender, target, render, resolved.texture(), resolved.slimArms());
                }));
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