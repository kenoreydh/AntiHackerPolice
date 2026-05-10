package com.networkmc.antihackerpolice.commands;

import com.networkmc.antihackerpolice.AntiHackerPolice;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class PoliceCommand implements CommandExecutor, TabCompleter {
    private final AntiHackerPolice plugin;

    public PoliceCommand(AntiHackerPolice plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage("Solo jugadores pueden usar esto.");
            return true;
        }

        Player player = (Player) sender;

        if (args.length == 0) {
            com.networkmc.antihackerpolice.gui.PoliceGUI.openMenu(player, plugin);
            return true;
        }

        if (args[0].equalsIgnoreCase("help") || args[0].equalsIgnoreCase("ayuda")) {
            player.sendMessage("§8=== §9Ayuda de Policia §8===");
            if (player.hasPermission("antihackerpolice.use")) {
                player.sendMessage("§e/policia iniciar §7- Inicia tu patrulla anti-hackers.");
                player.sendMessage("§e/policia detener §7- Detiene tu patrulla actual.");
                player.sendMessage("§e/policia tp §7- Te teletransporta a un jugador aleatorio.");
            }
            if (player.hasPermission("antihackerpolice.admin")) {
                player.sendMessage("§e/policia recargar §7- Recarga la configuración del plugin.");
                player.sendMessage("§e/modpagar <Jugador> <Incursion> <Monto> §7- Paga a un policía por reporte válido.");
            }
            if (!player.hasPermission("antihackerpolice.use") && !player.hasPermission("antihackerpolice.admin")) {
                player.sendMessage(plugin.getConfigManager().getMessage("no_permission"));
            }
            return true;
        }

        if (args[0].equalsIgnoreCase("iniciar")) {
            if (!player.hasPermission("antihackerpolice.use")) {
                player.sendMessage(plugin.getConfigManager().getMessage("no_permission"));
                return true;
            }
            plugin.getRaidManager().startRaid(player);
            return true;
        }

        if (args[0].equalsIgnoreCase("tp")) {
            if (!player.hasPermission("antihackerpolice.use")) {
                player.sendMessage(plugin.getConfigManager().getMessage("no_permission"));
                return true;
            }
            plugin.getRaidManager().randomTeleport(player);
            return true;
        }
        
        if (args[0].equalsIgnoreCase("detener")) {
            if (!player.hasPermission("antihackerpolice.use")) {
                player.sendMessage(plugin.getConfigManager().getMessage("no_permission"));
                return true;
            }
            plugin.getRaidManager().stopRaid(player);
            return true;
        }
        
        if (args[0].equalsIgnoreCase("top")) {
            player.sendMessage("§8=== §bTop 10 Policías §8===");
            java.util.List<java.util.Map.Entry<java.util.UUID, Integer>> sorted = new java.util.ArrayList<>(plugin.getRaidManager().getTopScores().entrySet());
            sorted.sort((a, b) -> b.getValue().compareTo(a.getValue()));
            for (int i = 0; i < Math.min(10, sorted.size()); i++) {
                java.util.Map.Entry<java.util.UUID, Integer> entry = sorted.get(i);
                org.bukkit.OfflinePlayer p = org.bukkit.Bukkit.getOfflinePlayer(entry.getKey());
                String name = p.getName() != null ? p.getName() : "Desconocido";
                player.sendMessage("§e" + (i + 1) + ". §b" + name + " §7- " + entry.getValue() + " reportes");
            }
            if (sorted.isEmpty()) player.sendMessage("§cAún no hay reportes.");
            return true;
        }

        if (args[0].equalsIgnoreCase("stats")) {
            int score = plugin.getRaidManager().getScore(player.getUniqueId());
            com.networkmc.antihackerpolice.utils.RankData r = plugin.getConfigManager().getRankData(score);
            player.sendMessage("§8=== §eTus Estadísticas §8===");
            player.sendMessage("§7Rango: " + org.bukkit.ChatColor.translateAlternateColorCodes('&', r.getName()));
            player.sendMessage("§7Reportes válidos: §e" + score);
            player.sendMessage("§7Paga por patrulla: §a$" + r.getBasePayout());
            return true;
        }
        
        if (args[0].equalsIgnoreCase("recargar")) {
            if (!player.hasPermission("antihackerpolice.admin")) {
                player.sendMessage(plugin.getConfigManager().getMessage("no_permission"));
                return true;
            }
            plugin.getConfigManager().reloadConfig();
            player.sendMessage("§aConfiguración recargada.");
            return true;
        }

        player.sendMessage(plugin.getConfigManager().getMessage("invalid_args"));
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        List<String> completions = new ArrayList<>();
        if (args.length == 1) {
            if (sender.hasPermission("antihackerpolice.use")) {
                completions.addAll(Arrays.asList("iniciar", "detener", "tp", "help", "ayuda", "top", "stats"));
            }
            if (sender.hasPermission("antihackerpolice.admin")) {
                completions.add("recargar");
            }
            
            List<String> result = new ArrayList<>();
            for (String s : completions) {
                if (s.toLowerCase().startsWith(args[0].toLowerCase())) {
                    result.add(s);
                }
            }
            return result;
        }
        return new ArrayList<>(); // Vacío para argumentos adicionales
    }
}
