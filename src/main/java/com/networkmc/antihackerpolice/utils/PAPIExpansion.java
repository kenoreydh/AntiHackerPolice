package com.networkmc.antihackerpolice.utils;

import com.networkmc.antihackerpolice.AntiHackerPolice;
import me.clip.placeholderapi.expansion.PlaceholderExpansion;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class PAPIExpansion extends PlaceholderExpansion {

    private final AntiHackerPolice plugin;

    public PAPIExpansion(AntiHackerPolice plugin) {
        this.plugin = plugin;
    }

    @Override
    public String getIdentifier() {
        return "antihackerpolice";
    }

    @Override
    public String getAuthor() {
        return "Antigravity";
    }

    @Override
    public String getVersion() {
        return plugin.getDescription().getVersion();
    }

    @Override
    public boolean persist() {
        return true;
    }

    @Override
    public String onRequest(OfflinePlayer player, String params) {
        if (params.equalsIgnoreCase("score")) {
            if (player == null) return "0";
            return String.valueOf(plugin.getRaidManager().getScore(player.getUniqueId()));
        }

        if (params.startsWith("top_name_") || params.startsWith("top_score_")) {
            int position = 1;
            try {
                String[] parts = params.split("_");
                position = Integer.parseInt(parts[2]);
            } catch (Exception e) {
                return "";
            }

            if (position < 1) position = 1;

            List<Map.Entry<UUID, Integer>> sorted = new ArrayList<>(plugin.getRaidManager().getTopScores().entrySet());
            sorted.sort((a, b) -> b.getValue().compareTo(a.getValue()));

            if (sorted.size() < position) {
                if (params.startsWith("top_name_")) return "Nadie";
                if (params.startsWith("top_score_")) return "0";
            } else {
                Map.Entry<UUID, Integer> entry = sorted.get(position - 1);
                if (params.startsWith("top_name_")) {
                    OfflinePlayer p = Bukkit.getOfflinePlayer(entry.getKey());
                    return p.getName() != null ? p.getName() : "Desconocido";
                }
                if (params.startsWith("top_score_")) {
                    return String.valueOf(entry.getValue());
                }
            }
        }

        return null;
    }
}
