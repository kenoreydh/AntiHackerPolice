package com.networkmc.antihackerpolice.utils;

import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class BountyManager {
    private final File file;
    private FileConfiguration config;
    private final List<Bounty> activeBounties = new ArrayList<>();

    public BountyManager(JavaPlugin plugin) {
        this.file = new File(plugin.getDataFolder(), "bounties.yml");
        load();
    }

    private void load() {
        if (!file.exists()) {
            try {
                file.getParentFile().mkdirs();
                file.createNewFile();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        config = YamlConfiguration.loadConfiguration(file);
        activeBounties.clear();
        if (config.contains("bounties")) {
            for (String key : config.getConfigurationSection("bounties").getKeys(false)) {
                String target = config.getString("bounties." + key + ".target");
                String reason = config.getString("bounties." + key + ".reason");
                double amount = config.getDouble("bounties." + key + ".amount");
                activeBounties.add(new Bounty(target, reason, amount));
            }
        }
    }

    public void save() {
        config.set("bounties", null);
        for (int i = 0; i < activeBounties.size(); i++) {
            Bounty b = activeBounties.get(i);
            config.set("bounties.b" + i + ".target", b.getTarget());
            config.set("bounties.b" + i + ".reason", b.getReason());
            config.set("bounties.b" + i + ".amount", b.getAmount());
        }
        try {
            config.save(file);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void addBounty(String target, String reason, double amount) {
        activeBounties.add(new Bounty(target, reason, amount));
        save();
    }

    public void removeBounty(String target) {
        activeBounties.removeIf(b -> b.getTarget().equalsIgnoreCase(target));
        save();
    }

    public List<Bounty> getActiveBounties() {
        return activeBounties;
    }

    public static class Bounty {
        private final String target;
        private final String reason;
        private final double amount;

        public Bounty(String target, String reason, double amount) {
            this.target = target;
            this.reason = reason;
            this.amount = amount;
        }

        public String getTarget() { return target; }
        public String getReason() { return reason; }
        public double getAmount() { return amount; }
    }
}
