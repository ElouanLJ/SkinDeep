package fr.skindepth;

import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.plugin.java.JavaPlugin;

public final class SkinDeepPlugin extends JavaPlugin {
    @Override
    public void onEnable() {
        getLogger().info("SkinDeep " + getPluginMeta().getVersion() + " enabled.");
        if (getCommand("skindeep") != null) {
            getCommand("skindeep").setExecutor(this::handleCommand);
        }
    }

    @Override
    public void onDisable() {
        getLogger().info("SkinDeep disabled.");
    }

    private boolean handleCommand(CommandSender sender, Command command, String label, String[] args) {
        sender.sendMessage(ChatColor.GOLD + "SkinDeep " + ChatColor.GRAY + getPluginMeta().getVersion());
        sender.sendMessage(ChatColor.YELLOW + "Moteur de rendu : " + ChatColor.RED + "en développement");
        sender.sendMessage(ChatColor.GRAY + "Cette version initialise le plugin ; aucune transformation n'est encore activée.");
        return true;
    }
}
