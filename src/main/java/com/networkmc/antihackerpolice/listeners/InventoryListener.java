package com.networkmc.antihackerpolice.listeners;

import com.networkmc.antihackerpolice.AntiHackerPolice;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.ItemStack;

public class InventoryListener implements Listener {
    private final AntiHackerPolice plugin;

    public InventoryListener(AntiHackerPolice plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (event.getView().getTitle().equals("§8Comisaría de Policía")) {
            event.setCancelled(true);
            if (!(event.getWhoClicked() instanceof Player)) return;
            Player player = (Player) event.getWhoClicked();

            ItemStack item = event.getCurrentItem();
            if (item == null || !item.hasItemMeta()) return;

            Material type = item.getType();
            if (type == Material.IRON_SWORD) {
                player.closeInventory();
                plugin.getRaidManager().startRaid(player);
            } else if (type == Material.BARRIER) {
                player.closeInventory();
                plugin.getRaidManager().stopRaid(player);
            } else if (type == Material.ENDER_PEARL) {
                player.closeInventory();
                plugin.getRaidManager().randomTeleport(player);
            }
        }
    }
}
