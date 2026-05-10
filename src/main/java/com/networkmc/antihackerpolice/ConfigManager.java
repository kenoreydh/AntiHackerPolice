package com.networkmc.antihackerpolice;

import org.bukkit.ChatColor;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.ConfigurationSection;
import com.networkmc.antihackerpolice.utils.RankData;

public class ConfigManager {
    private final AntiHackerPolice plugin;
    private FileConfiguration config;

    public ConfigManager(AntiHackerPolice plugin) {
        this.plugin = plugin;
        plugin.saveDefaultConfig();
        this.config = plugin.getConfig();
    }

    public void reloadConfig() {
        plugin.reloadConfig();
        this.config = plugin.getConfig();
    }

    public RankData getRankData(int score) {
        if (!config.contains("ranks")) {
            return new RankData("&7Cadete", 
                config.getDouble("settings.base_payout", 50.0), 
                config.getInt("settings.max_random_teleports", 2), 
                config.getInt("settings.raid_duration_seconds", 300), 
                config.getInt("settings.raid_cooldown_seconds", 1800));
        }

        ConfigurationSection ranksSection = config.getConfigurationSection("ranks");
        RankData highestRank = null;
        int highestPoints = -1;

        for (String key : ranksSection.getKeys(false)) {
            int needed = config.getInt("ranks." + key + ".points_needed", 0);
            if (score >= needed && needed > highestPoints) {
                highestPoints = needed;
                String name = config.getString("ranks." + key + ".name", "&7Cadete");
                double payout = config.getDouble("ranks." + key + ".base_payout", 50.0);
                int tps = config.getInt("ranks." + key + ".tps", 2);
                int duration = config.getInt("ranks." + key + ".duration", 300);
                int cooldown = config.getInt("ranks." + key + ".cooldown", 1800);
                highestRank = new RankData(name, payout, tps, duration, cooldown);
            }
        }

        if (highestRank != null) {
            return highestRank;
        }

        return new RankData("&7Cadete", 50.0, 2, 300, 1800);
    }

    public String getDiscordWebhookUrl() {
        return config.getString("settings.discord_webhook_url", "");
    }

    public String getMessage(String path) {
        String prefix = config.getString("messages.prefix", "&8[&9Policia&8] &7");
        String msg = config.getString("messages." + path, "&cMessage not found: " + path);
        return ChatColor.translateAlternateColorCodes('&', prefix + msg);
    }

    public String getRawMessage(String path) {
        String msg = config.getString("messages." + path, "");
        return ChatColor.translateAlternateColorCodes('&', msg);
    }
}
