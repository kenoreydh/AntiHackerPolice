package com.networkmc.antihackerpolice;

import com.networkmc.antihackerpolice.commands.PoliceAdminCommand;
import com.networkmc.antihackerpolice.commands.PoliceCommand;
import com.networkmc.antihackerpolice.listeners.PlayerListener;
import com.networkmc.antihackerpolice.utils.PAPIExpansion;
import com.networkmc.antihackerpolice.utils.SuspicionManager;
import com.networkmc.antihackerpolice.utils.BountyManager;
import com.networkmc.antihackerpolice.utils.VaultHook;
import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;

public class AntiHackerPolice extends JavaPlugin {
    private ConfigManager configManager;
    private RaidManager raidManager;
    private SuspicionManager suspicionManager;
    private BountyManager bountyManager;

    @Override
    public void onEnable() {
        if (!VaultHook.setupEconomy()) {
            getLogger().severe("Vault no encontrado o no hay un plugin de economia activo. El plugin se desactivará.");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }

        this.configManager = new ConfigManager(this);
        this.raidManager = new RaidManager(this);
        this.suspicionManager = new SuspicionManager(this);
        this.bountyManager = new BountyManager(this);

        PoliceCommand policeCommand = new PoliceCommand(this);
        getCommand("policia").setExecutor(policeCommand);
        getCommand("policia").setTabCompleter(policeCommand);

        PoliceAdminCommand policeAdminCommand = new PoliceAdminCommand(this);
        getCommand("modpagar").setExecutor(policeAdminCommand);
        getCommand("modpagar").setTabCompleter(policeAdminCommand);

        getServer().getPluginManager().registerEvents(new PlayerListener(this), this);
        getServer().getPluginManager().registerEvents(new com.networkmc.antihackerpolice.listeners.InventoryListener(this), this);
        getServer().getPluginManager().registerEvents(this.suspicionManager, this);

        if (Bukkit.getPluginManager().getPlugin("PlaceholderAPI") != null) {
            new PAPIExpansion(this).register();
            getLogger().info("PlaceholderAPI encontrado. Integración activada.");
        }

        getLogger().info("AntiHackerPolice ha sido activado correctamente.");
    }

    @Override
    public void onDisable() {
        if (raidManager != null) {
            raidManager.disable();
        }
        getLogger().info("AntiHackerPolice ha sido desactivado.");
    }

    public ConfigManager getConfigManager() {
        return configManager;
    }

    public RaidManager getRaidManager() {
        return raidManager;
    }

    public SuspicionManager getSuspicionManager() {
        return suspicionManager;
    }

    public BountyManager getBountyManager() {
        return bountyManager;
    }
}
