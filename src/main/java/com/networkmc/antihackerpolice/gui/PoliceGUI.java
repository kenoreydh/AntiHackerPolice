package com.networkmc.antihackerpolice.gui;

import com.networkmc.antihackerpolice.AntiHackerPolice;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.Arrays;
import java.util.Map;
import java.util.UUID;
import java.util.List;
import java.util.ArrayList;

public class PoliceGUI {

    public static void openMenu(Player player, AntiHackerPolice plugin) {
        Inventory inv = Bukkit.createInventory(null, 27, "§8Comisaría de Policía");

        // Borde
        ItemStack glass = new ItemStack(Material.BLACK_STAINED_GLASS_PANE);
        ItemMeta glassMeta = glass.getItemMeta();
        glassMeta.setDisplayName(" ");
        glass.setItemMeta(glassMeta);
        for (int i = 0; i < 27; i++) {
            inv.setItem(i, glass);
        }

        // Iniciar Patrulla
        ItemStack start = new ItemStack(Material.IRON_SWORD);
        ItemMeta startMeta = start.getItemMeta();
        startMeta.setDisplayName("§aIniciar Patrulla");
        startMeta.setLore(Arrays.asList("§7Haz clic para iniciar tu", "§7turno de vigilancia (5 min)."));
        start.setItemMeta(startMeta);
        inv.setItem(11, start);

        // Detener Patrulla
        ItemStack stop = new ItemStack(Material.BARRIER);
        ItemMeta stopMeta = stop.getItemMeta();
        stopMeta.setDisplayName("§cDetener Patrulla");
        stopMeta.setLore(Arrays.asList("§7Haz clic para cancelar", "§7tu turno de vigilancia."));
        stop.setItemMeta(stopMeta);
        inv.setItem(15, stop);

        // TP Aleatorio
        ItemStack tp = new ItemStack(Material.ENDER_PEARL);
        ItemMeta tpMeta = tp.getItemMeta();
        tpMeta.setDisplayName("§dTP a Sospechoso");
        tpMeta.setLore(Arrays.asList("§7Teletransporte a un jugador", "§7aleatorio (Límite: 2 usos)."));
        tp.setItemMeta(tpMeta);
        inv.setItem(13, tp);

        // Estadísticas Propias
        ItemStack stats = new ItemStack(Material.PLAYER_HEAD);
        ItemMeta statsMeta = stats.getItemMeta();
        statsMeta.setDisplayName("§eMis Estadísticas");
        int myScore = plugin.getRaidManager().getScore(player.getUniqueId());
        com.networkmc.antihackerpolice.utils.RankData miRango = plugin.getConfigManager().getRankData(myScore);
        statsMeta.setLore(Arrays.asList(
            "§7Rango Actual: " + org.bukkit.ChatColor.translateAlternateColorCodes('&', miRango.getName()),
            "§7Reportes válidos: §e" + myScore,
            "§7Paga actual: §a$" + miRango.getBasePayout()
        ));
        stats.setItemMeta(statsMeta);
        inv.setItem(22, stats);

        // Top 10
        ItemStack top = new ItemStack(Material.NETHER_STAR);
        ItemMeta topMeta = top.getItemMeta();
        topMeta.setDisplayName("§bTop 10 Policías");
        List<String> topLore = new ArrayList<>();
        topLore.add("§7Los oficiales con más reportes:");
        
        List<Map.Entry<UUID, Integer>> sorted = new ArrayList<>(plugin.getRaidManager().getTopScores().entrySet());
        sorted.sort((a, b) -> b.getValue().compareTo(a.getValue()));
        for (int i = 0; i < Math.min(10, sorted.size()); i++) {
            Map.Entry<UUID, Integer> entry = sorted.get(i);
            org.bukkit.OfflinePlayer p = Bukkit.getOfflinePlayer(entry.getKey());
            String name = p.getName() != null ? p.getName() : "Desconocido";
            topLore.add("§e" + (i + 1) + ". §b" + name + " §7- " + entry.getValue());
        }
        if (sorted.isEmpty()) {
            topLore.add("§cAún no hay reportes.");
        }
        
        topMeta.setLore(topLore);
        top.setItemMeta(topMeta);
        inv.setItem(4, top);

        // Bounties
        ItemStack bounties = new ItemStack(Material.OAK_SIGN);
        ItemMeta bountiesMeta = bounties.getItemMeta();
        bountiesMeta.setDisplayName("§cLos Más Buscados");
        List<String> bLore = new ArrayList<>();
        bLore.add("§7Recompensas activas:");
        List<com.networkmc.antihackerpolice.utils.BountyManager.Bounty> active = plugin.getBountyManager().getActiveBounties();
        if (active.isEmpty()) {
            bLore.add("§aNo hay jugadores buscados.");
        } else {
            for (int i = 0; i < Math.min(5, active.size()); i++) {
                com.networkmc.antihackerpolice.utils.BountyManager.Bounty b = active.get(i);
                bLore.add("§c" + b.getTarget() + " §7- §a$" + b.getAmount());
                bLore.add("  §8Motivo: §7" + b.getReason());
            }
        }
        bountiesMeta.setLore(bLore);
        bounties.setItemMeta(bountiesMeta);
        inv.setItem(26, bounties);

        player.openInventory(inv);
    }
}
