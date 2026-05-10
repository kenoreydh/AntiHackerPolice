package com.networkmc.antihackerpolice.commands;

import com.networkmc.antihackerpolice.AntiHackerPolice;
import com.networkmc.antihackerpolice.utils.VaultHook;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

public class PoliceAdminCommand implements CommandExecutor, TabCompleter {
    private final AntiHackerPolice plugin;

    public PoliceAdminCommand(AntiHackerPolice plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission("antihackerpolice.admin")) {
            sender.sendMessage(plugin.getConfigManager().getMessage("no_permission"));
            return true;
        }

        if (args.length >= 1 && args[0].equalsIgnoreCase("bounty")) {
            if (args.length >= 3 && args[1].equalsIgnoreCase("remove")) {
                String target = args[2];
                plugin.getBountyManager().removeBounty(target);
                sender.sendMessage("§aRecompensa sobre " + target + " eliminada.");
                return true;
            }
            if (args.length >= 4 && args[1].equalsIgnoreCase("add")) {
                String target = args[2];
                double amt;
                try {
                    amt = Double.parseDouble(args[3]);
                } catch (Exception e) {
                    sender.sendMessage("§cCantidad inválida.");
                    return true;
                }
                StringBuilder reason = new StringBuilder();
                for (int i = 4; i < args.length; i++) {
                    reason.append(args[i]).append(" ");
                }
                plugin.getBountyManager().addBounty(target, reason.toString().trim(), amt);
                sender.sendMessage("§aRecompensa de §e$" + amt + " §aañadida sobre §e" + target + "§a.");
                return true;
            }
            sender.sendMessage("§cUso: /modpagar bounty add <Jugador> <Cantidad> <Motivo>");
            sender.sendMessage("§cUso: /modpagar bounty remove <Jugador>");
            return true;
        }

        if (args.length < 3) {
            sender.sendMessage(plugin.getConfigManager().getMessage("admin_pay_usage"));
            return true;
        }

        String playerName = args[0];
        String raidId = args[1];
        double amount;

        try {
            amount = Double.parseDouble(args[2]);
        } catch (NumberFormatException e) {
            sender.sendMessage(plugin.getConfigManager().getMessage("admin_pay_usage"));
            return true;
        }

        Player target = Bukkit.getPlayer(playerName);
        if (target == null) {
            sender.sendMessage(plugin.getConfigManager().getMessage("player_not_found"));
            return true;
        }

        if (VaultHook.getEconomy() != null) {
            VaultHook.getEconomy().depositPlayer(target, amount);
            
            plugin.getRaidManager().addScore(target.getUniqueId(), 1);
            
            String msgTarget = plugin.getConfigManager().getMessage("admin_pay_received")
                    .replace("%amount%", String.valueOf(amount))
                    .replace("%raidId%", raidId);
            target.sendMessage(msgTarget);
            
            String msgSender = plugin.getConfigManager().getMessage("admin_pay_success")
                    .replace("%amount%", String.valueOf(amount))
                    .replace("%player%", target.getName())
                    .replace("%raidId%", raidId);
            sender.sendMessage(msgSender);
        } else {
            sender.sendMessage("§cVault no está conectado. No se pudo pagar.");
        }

        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (!sender.hasPermission("antihackerpolice.admin")) {
            return new ArrayList<>();
        }
        
        if (args.length == 1) {
            List<String> list = new ArrayList<>();
            list.add("bounty"); // Sugerir bounty
            return list;
        } else if (args.length == 2) {
            if (args[0].equalsIgnoreCase("bounty")) {
                return java.util.Arrays.asList("add", "remove");
            }
            List<String> list = new ArrayList<>();
            list.add("<NºIncursion>");
            return list;
        } else if (args.length == 3) {
            if (args[0].equalsIgnoreCase("bounty")) return null; // Sugerir jugador
            List<String> list = new ArrayList<>();
            list.add("<Cantidad>");
            return list;
        } else if (args.length == 4 && args[0].equalsIgnoreCase("bounty") && args[1].equalsIgnoreCase("add")) {
            return java.util.Arrays.asList("<Cantidad>");
        } else if (args.length == 5 && args[0].equalsIgnoreCase("bounty") && args[1].equalsIgnoreCase("add")) {
            return java.util.Arrays.asList("<Motivo>");
        }
        
        return new ArrayList<>(); // Para argumentos > 3, no sugerir nada
    }
}
