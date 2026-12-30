package fr.skindepth;

import fr.skindepth.skin.SkinTexture;
import fr.skindepth.skin.SkinTextureLoader;
import fr.skindepth.skin.SkinModelLayout;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.profile.PlayerTextures;

import java.net.URI;
import java.net.URL;
import java.util.Locale;
import java.util.concurrent.CompletionException;

public final class SkinDeepPlugin extends JavaPlugin {
    private final SkinTextureLoader textureLoader = new SkinTextureLoader();

    @Override
    public void onEnable() {
        getLogger().info("SkinDeep " + getPluginMeta().getVersion() + " enabled.");
        if (getCommand("skindeep") != null) getCommand("skindeep").setExecutor(this::handleCommand);
    }

    @Override
    public void onDisable() {
        getLogger().info("SkinDeep disabled.");
    }

    private boolean handleCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0) {
            sender.sendMessage(ChatColor.GOLD + "SkinDeep " + ChatColor.GRAY + getPluginMeta().getVersion());
            sender.sendMessage(ChatColor.YELLOW + "/skindeep inspect [joueur]" + ChatColor.GRAY + " - analyse le skin d'un joueur connecté");
            sender.sendMessage(ChatColor.GRAY + "Le rendu 3D est encore en développement.");
            return true;
        }

        if (!args[0].equalsIgnoreCase("inspect")) {
            sender.sendMessage(ChatColor.RED + "Sous-commande inconnue. Utilise /skindeep inspect [joueur].");
            return true;
        }

        Player target;
        if (args.length >= 2) {
            target = Bukkit.getPlayerExact(args[1]);
            if (target == null) {
                sender.sendMessage(ChatColor.RED + "Ce joueur n'est pas connecté.");
                return true;
            }
        } else if (sender instanceof Player player) {
            target = player;
        } else {
            sender.sendMessage(ChatColor.RED + "Depuis la console, précise un joueur : /skindeep inspect <joueur>.");
            return true;
        }

        PlayerTextures textures = target.getPlayerProfile().getTextures();
        URL skinUrl = textures.getSkin();
        PlayerTextures.SkinModel skinModel = textures.getSkinModel();
        if (skinUrl == null) {
            sender.sendMessage(ChatColor.RED + "Aucun skin personnalisé n'est disponible pour " + target.getName() + ".");
            return true;
        }

        String targetName = target.getName();
        sender.sendMessage(ChatColor.YELLOW + "Analyse du skin de " + targetName + " en cours...");
        URI skinUri;
        try {
            skinUri = skinUrl.toURI();
        } catch (Exception exception) {
            sender.sendMessage(ChatColor.RED + "L'adresse du skin est invalide.");
            return true;
        }

        textureLoader.load(skinUri).whenComplete((texture, error) -> Bukkit.getScheduler().runTask(this, () -> {
            if (!isEnabled()) return;
            if (error != null) {
                Throwable cause = error instanceof CompletionException && error.getCause() != null ? error.getCause() : error;
                getLogger().warning("Échec de lecture du skin de " + targetName + " : " + cause.getMessage());
                sender.sendMessage(ChatColor.RED + "Impossible de lire ce skin : " + cause.getMessage());
                return;
            }
            sendTextureReport(sender, targetName, texture, skinModel);
        }));
        return true;
    }

    private void sendTextureReport(CommandSender sender, String playerName, SkinTexture texture,
                                   PlayerTextures.SkinModel skinModel) {
        sender.sendMessage(ChatColor.GREEN + "Skin de " + playerName + " chargé avec succès.");
        sender.sendMessage(ChatColor.GRAY + "Texture : " + texture.width() + "x" + texture.height());
        sender.sendMessage(ChatColor.GRAY + "Pixels non transparents : " + ChatColor.WHITE + String.format(Locale.ROOT, "%,d", texture.opaquePixelCount()));

        boolean legacy = texture.height() == 32;
        boolean slimArms = !legacy && skinModel == PlayerTextures.SkinModel.SLIM;
        SkinModelLayout layout = legacy
                ? SkinModelLayout.legacy()
                : SkinModelLayout.modern(slimArms);
        var mappedPixels = layout.mapVisiblePixels(texture);
        long basePixels = mappedPixels.stream()
                .filter(pixel -> pixel.face().layer() == SkinModelLayout.Layer.BASE)
                .count();
        long outerPixels = mappedPixels.size() - basePixels;
        sender.sendMessage(ChatColor.GRAY + "Format : " + (layout.isLegacy() ? "ancien 64x32" : "moderne 64x64"));
        sender.sendMessage(ChatColor.GRAY + "Pixels associés au modèle : " + ChatColor.WHITE + String.format(Locale.ROOT, "%,d", mappedPixels.size()));
        sender.sendMessage(ChatColor.GRAY + "Couche principale : " + ChatColor.WHITE + String.format(Locale.ROOT, "%,d", basePixels)
                + ChatColor.GRAY + " | Couche extérieure : " + ChatColor.WHITE + String.format(Locale.ROOT, "%,d", outerPixels));
        sender.sendMessage(ChatColor.GRAY + "Modèle : " + ChatColor.WHITE
                + (legacy ? "ancien modèle" : slimArms ? "Alex (bras fins)" : "Steve (bras classiques)"));
        sender.sendMessage(ChatColor.YELLOW + "Le rendu 3D reste à implémenter.");
    }
}
