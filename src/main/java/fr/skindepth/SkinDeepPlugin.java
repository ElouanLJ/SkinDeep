package fr.skindepth;

import fr.skindepth.skin.ArmorVoxelGeometry;
import fr.skindepth.skin.SkinDeepRenderer;
import fr.skindepth.skin.SkinModelLayout;
import fr.skindepth.skin.SkinTexture;
import fr.skindepth.skin.SkinTextureLoader;
import fr.skindepth.skin.SkinVoxelGeometry;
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

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CompletionException;
import java.util.concurrent.ConcurrentHashMap;

public final class SkinDeepPlugin extends JavaPlugin implements Listener {
    private SkinTextureLoader textureLoader;
    private SkinDeepRenderer renderer;
    private final Set<UUID> loading = ConcurrentHashMap.newKeySet();

    @Override
    public void onEnable() {
        saveDefaultConfig();
        // Upgrade the previous default cap so a fully equipped voxel model fits.
        if (getConfig().getInt("renderer.maximum-pixels", 2400) == 2400) {
            getConfig().set("renderer.maximum-pixels", 3600);
            saveConfig();
        }
        renderer = new SkinDeepRenderer(this);
        textureLoader = new SkinTextureLoader(getDataFolder().toPath().resolve("skins"));
        Bukkit.getPluginManager().registerEvents(this, this);
        if (getCommand("skindeep") != null) {
            getCommand("skindeep").setExecutor(this::handleToggle);
            getCommand("skindeep").setTabCompleter((sender, command, alias, args) -> {
                if (args.length != 1) return List.of();
                String typed = args[0].toLowerCase(Locale.ROOT);
                return "toggle".startsWith(typed) ? List.of("toggle") : List.of();
            });
        }
        getLogger().info("SkinDeep enabled. Official Mojang skin source.");
    }

    @Override
    public void onDisable() {
        if (renderer != null) renderer.clearAll();
        loading.clear();
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        Bukkit.getScheduler().runTask(this, () -> renderer.updateViewer(
                event.getPlayer(),
                getConfig().getBoolean("renderer.hide-original-player", true)));
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        loading.remove(event.getPlayer().getUniqueId());
        renderer.clear(event.getPlayer().getUniqueId());
    }

    private boolean handleToggle(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage(ChatColor.RED + "Cette commande doit être utilisée en jeu.");
            return true;
        }
        if (args.length != 1 || !args[0].equalsIgnoreCase("toggle")) {
            sender.sendMessage(ChatColor.RED + "Utilisation : /skindeep toggle");
            return true;
        }

        UUID playerId = player.getUniqueId();
        if (renderer.isRendered(playerId)) {
            if (renderer.reassemble(playerId)) {
                sender.sendMessage(ChatColor.GREEN + "Désactivation du mode voxel...");
            }
            return true;
        }
        if (!loading.add(playerId)) {
            player.sendMessage(ChatColor.YELLOW + "Ton skin est déjà en cours de chargement.");
            return true;
        }

        loadAndRender(player);
        return true;
    }

    private void loadAndRender(Player player) {
        String playerName = player.getName();
        UUID playerId = player.getUniqueId();
        player.sendMessage(ChatColor.YELLOW + "Récupération de ton skin Minecraft...");

        textureLoader.loadByUsername(playerName).whenComplete((resolved, error) ->
                Bukkit.getScheduler().runTask(this, () -> {
                    loading.remove(playerId);
                    if (!isEnabled() || !player.isOnline()) return;
                    if (error != null) {
                        Throwable cause = error instanceof CompletionException && error.getCause() != null
                                ? error.getCause() : error;
                        getLogger().warning("Skin load failed for " + playerName + ": " + cause.getMessage());
                        player.sendMessage(ChatColor.RED + "Impossible de récupérer ton skin : "
                                + cause.getMessage());
                        return;
                    }
                    renderSkin(player, resolved.texture(), resolved.slimArms());
                }));
    }

    private void renderSkin(Player player, SkinTexture texture, boolean slimArms) {
        SkinModelLayout layout = texture.height() == 32
                ? SkinModelLayout.legacy() : SkinModelLayout.modern(slimArms);
        List<SkinVoxelGeometry.Voxel> voxels = new ArrayList<>(
                SkinVoxelGeometry.solidVoxels(layout, texture));
        voxels.addAll(ArmorVoxelGeometry.fromInventory(player.getInventory()));
        int maximumPixels = Math.max(1, getConfig().getInt("renderer.maximum-pixels", 2400));

        try {
            int count = renderer.render(player, layout, voxels, maximumPixels,
                    getConfig().getBoolean("renderer.hide-original-player", true));
            player.sendMessage(ChatColor.GREEN + "Mode voxel activé : " + count + " voxels aux couleurs de ton skin.");
        } catch (IllegalArgumentException exception) {
            player.sendMessage(ChatColor.RED + exception.getMessage());
        } catch (RuntimeException exception) {
            getLogger().severe("Voxel rendering failed for " + player.getName() + ": " + exception);
            player.sendMessage(ChatColor.RED + "Erreur pendant la création du rendu. Consulte la console.");
        }
    }
}
