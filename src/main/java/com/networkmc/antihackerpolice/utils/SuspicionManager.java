package com.networkmc.antihackerpolice.utils;

import org.bukkit.Material;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class SuspicionManager implements Listener {
    private final Map<UUID, Integer> suspicionScores = new HashMap<>();

    public SuspicionManager(JavaPlugin plugin) {
        // Reducir la sospecha periódicamente (decay) cada minuto
        new BukkitRunnable() {
            @Override
            public void run() {
                suspicionScores.replaceAll((uuid, score) -> Math.max(0, score - 5));
                suspicionScores.entrySet().removeIf(entry -> entry.getValue() <= 0);
            }
        }.runTaskTimer(plugin, 1200L, 1200L); // 1200 ticks = 1 minuto
    }

    public void addSuspicion(UUID uuid, int amount) {
        suspicionScores.put(uuid, suspicionScores.getOrDefault(uuid, 0) + amount);
    }

    public int getSuspicion(UUID uuid) {
        return suspicionScores.getOrDefault(uuid, 0);
    }

    @EventHandler
    public void onBlockBreak(BlockBreakEvent event) {
        Material type = event.getBlock().getType();
        if (type == Material.DIAMOND_ORE || type == Material.DEEPSLATE_DIAMOND_ORE || type == Material.ANCIENT_DEBRIS) {
            addSuspicion(event.getPlayer().getUniqueId(), 10);
        } else if (type == Material.GOLD_ORE || type == Material.DEEPSLATE_GOLD_ORE || type == Material.NETHER_GOLD_ORE) {
            addSuspicion(event.getPlayer().getUniqueId(), 2);
        }
    }

    @EventHandler
    public void onEntityDeath(EntityDeathEvent event) {
        if (event.getEntity().getKiller() != null) {
            Player killer = event.getEntity().getKiller();
            if (event.getEntityType() == EntityType.PLAYER) {
                addSuspicion(killer.getUniqueId(), 20);
            } else {
                addSuspicion(killer.getUniqueId(), 1);
            }
        }
    }
}
