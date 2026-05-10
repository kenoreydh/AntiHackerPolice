package com.networkmc.antihackerpolice.listeners;

import com.networkmc.antihackerpolice.AntiHackerPolice;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;

public class PlayerListener implements Listener {
    private final AntiHackerPolice plugin;

    public PlayerListener(AntiHackerPolice plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        plugin.getRaidManager().handleQuit(event.getPlayer());
    }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        plugin.getRaidManager().handleJoin(event.getPlayer());
    }

    @EventHandler
    public void onCommand(PlayerCommandPreprocessEvent event) {
        Player player = event.getPlayer();
        if (plugin.getRaidManager().isRaidActive(player.getUniqueId())) {
            String msg = event.getMessage().toLowerCase();
            // Permite los comandos del plugin y msg basicos si quieres
            // Aqui bloqueamos todos excepto /policia
            if (!msg.startsWith("/policia") && !msg.startsWith("/police")) {
                event.setCancelled(true);
                player.sendMessage(plugin.getConfigManager().getMessage("command_blocked"));
            }
        }
    }
}
