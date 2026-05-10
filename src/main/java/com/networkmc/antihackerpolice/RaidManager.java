package com.networkmc.antihackerpolice;

import com.networkmc.antihackerpolice.utils.VaultHook;
import net.kyori.adventure.bossbar.BossBar;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;
import com.networkmc.antihackerpolice.utils.RankData;

import java.io.File;
import java.io.IOException;
import java.util.*;

public class RaidManager {
    private final AntiHackerPolice plugin;
    private final Map<UUID, RaidData> activeRaids = new HashMap<>();
    private final Map<UUID, Long> cooldowns = new HashMap<>();
    private final Map<UUID, BossBar> bossBars = new HashMap<>();
    private final Map<UUID, Integer> policeBadges = new HashMap<>();
    private final Map<UUID, Integer> policeScores = new HashMap<>();
    
    private int nextBadgeNumber = 1;
    private File dataFile;
    private FileConfiguration dataConfig;

    public RaidManager(AntiHackerPolice plugin) {
        this.plugin = plugin;
        loadData();
        startTimer();
    }

    public void startRaid(Player player) {
        UUID uuid = player.getUniqueId();
        
        if (activeRaids.containsKey(uuid)) {
            player.sendMessage(plugin.getConfigManager().getMessage("already_in_raid"));
            return;
        }

        long currentTime = System.currentTimeMillis();
        if (cooldowns.containsKey(uuid)) {
            long unlockTime = cooldowns.get(uuid);
            if (currentTime < unlockTime) {
                long leftSeconds = (unlockTime - currentTime) / 1000;
                String timeStr = formatTime((int) leftSeconds);
                player.sendMessage(plugin.getConfigManager().getMessage("cooldown_active").replace("%time%", timeStr));
                return;
            }
        }

        List<Player> validTargets = new ArrayList<>();
        for (Player p : Bukkit.getOnlinePlayers()) {
            if (!p.getUniqueId().equals(uuid) && p.getGameMode() == GameMode.SURVIVAL && !p.hasPermission("antihackerpolice.admin")) {
                validTargets.add(p);
            }
        }

        if (validTargets.isEmpty()) {
            player.sendMessage(plugin.getConfigManager().getMessage("no_players_to_spectate"));
            return;
        }

        validTargets.sort((p1, p2) -> Integer.compare(
            plugin.getSuspicionManager().getSuspicion(p2.getUniqueId()),
            plugin.getSuspicionManager().getSuspicion(p1.getUniqueId())
        ));

        int badge = getOrCreateBadge(uuid);
        String raidId = generateRaidId();
        
        RankData rankData = plugin.getConfigManager().getRankData(getScore(uuid));
        int duration = rankData.getDuration();

        RaidData data = new RaidData(uuid, raidId, badge, player.getLocation(), player.getGameMode(), duration);
        activeRaids.put(uuid, data);
        
        player.setGameMode(GameMode.SPECTATOR);

        String msg = plugin.getConfigManager().getMessage("raid_started")
                .replace("%minutes%", String.valueOf(duration / 60))
                .replace("%badge%", String.valueOf(badge))
                .replace("%raidId%", raidId);
        player.sendMessage(msg);

        BossBar bar = BossBar.bossBar(Component.text("Cargando..."), 1.0f, BossBar.Color.RED, BossBar.Overlay.PROGRESS);
        player.showBossBar(bar);
        bossBars.put(uuid, bar);
        
        player.addPotionEffect(new PotionEffect(PotionEffectType.NIGHT_VISION, PotionEffect.INFINITE_DURATION, 0, false, false, false));
        
        int topCount = Math.min(3, validTargets.size());
        Player initialTarget = validTargets.get(new Random().nextInt(topCount));
        player.teleport(initialTarget);
        
        updateBossBar(player, data);
        saveData();
        
        sendDiscordWebhook("El policía #" + badge + " (" + player.getName() + ") ha iniciado la incursión " + raidId + ".");
    }

    public void endRaid(Player player, boolean pay) {
        UUID uuid = player.getUniqueId();
        RaidData data = activeRaids.remove(uuid);
        if (data == null) return;

        BossBar bar = bossBars.remove(uuid);
        if (bar != null) {
            player.hideBossBar(bar);
        }

        player.removePotionEffect(PotionEffectType.NIGHT_VISION);
        player.teleport(data.getOriginalLocation());
        player.setGameMode(data.getOriginalGameMode());

        RankData rankData = plugin.getConfigManager().getRankData(getScore(uuid));
        int cdSeconds = rankData.getCooldown();
        cooldowns.put(uuid, System.currentTimeMillis() + (cdSeconds * 1000L));

        if (pay && VaultHook.getEconomy() != null) {
            double amount = rankData.getBasePayout();
            VaultHook.getEconomy().depositPlayer(player, amount);
            player.sendMessage(plugin.getConfigManager().getMessage("raid_ended").replace("%amount%", String.format("%.2f", amount)));
        }

        saveData();
        sendDiscordWebhook("El policía #" + data.getBadgeNumber() + " (" + player.getName() + ") ha terminado la incursión " + data.getRaidId() + ".");
    }

    public void stopRaid(Player player) {
        UUID uuid = player.getUniqueId();
        RaidData data = activeRaids.get(uuid);
        if (data == null) {
            player.sendMessage(plugin.getConfigManager().getMessage("not_in_raid"));
            return;
        }

        RankData rankData = plugin.getConfigManager().getRankData(getScore(uuid));
        int duration = rankData.getDuration();
        int spent = duration - data.getRemainingTime();
        double fraction = Math.min(1.0, Math.max(0.0, (double) spent / duration));
        double payout = rankData.getBasePayout() * fraction;

        endRaid(player, false);

        if (VaultHook.getEconomy() != null) {
            VaultHook.getEconomy().depositPlayer(player, payout);
            player.sendMessage(plugin.getConfigManager().getMessage("raid_stopped_early").replace("%amount%", String.format("%.2f", payout)));
        }
    }

    public RaidData getRaidData(UUID uuid) {
        return activeRaids.get(uuid);
    }

    public boolean isRaidActive(UUID uuid) {
        return activeRaids.containsKey(uuid);
    }

    public void randomTeleport(Player player) {
        RaidData data = activeRaids.get(player.getUniqueId());
        if (data == null) {
            player.sendMessage(plugin.getConfigManager().getMessage("not_in_raid"));
            return;
        }

        RankData rankData = plugin.getConfigManager().getRankData(getScore(player.getUniqueId()));
        int maxTps = rankData.getTps();
        if (data.getTeleportsUsed() >= maxTps) {
            player.sendMessage(plugin.getConfigManager().getMessage("teleport_out_of_uses"));
            return;
        }

        List<Player> validTargets = new ArrayList<>();
        for (Player p : Bukkit.getOnlinePlayers()) {
            if (!p.getUniqueId().equals(player.getUniqueId()) && p.getGameMode() == GameMode.SURVIVAL && !p.hasPermission("antihackerpolice.admin")) {
                validTargets.add(p);
            }
        }

        if (validTargets.isEmpty()) {
            player.sendMessage(plugin.getConfigManager().getMessage("teleport_no_players"));
            return;
        }

        validTargets.sort((p1, p2) -> Integer.compare(
            plugin.getSuspicionManager().getSuspicion(p2.getUniqueId()),
            plugin.getSuspicionManager().getSuspicion(p1.getUniqueId())
        ));

        int topCount = Math.min(3, validTargets.size());
        Player target = validTargets.get(new Random().nextInt(topCount));
        player.teleport(target);
        data.incrementTeleports();

        int left = maxTps - data.getTeleportsUsed();
        player.sendMessage(plugin.getConfigManager().getMessage("teleport_used").replace("%left%", String.valueOf(left)));
    }

    private void startTimer() {
        new BukkitRunnable() {
            @Override
            public void run() {
                List<UUID> toEnd = new ArrayList<>();
                for (Map.Entry<UUID, RaidData> entry : activeRaids.entrySet()) {
                    RaidData data = entry.getValue();
                    data.decrementTime();

                    Player p = Bukkit.getPlayer(entry.getKey());
                    if (p != null) {
                        updateBossBar(p, data);
                    }

                    if (data.getRemainingTime() <= 0) {
                        toEnd.add(entry.getKey());
                    }
                }

                for (UUID uuid : toEnd) {
                    Player p = Bukkit.getPlayer(uuid);
                    if (p != null) {
                        endRaid(p, true);
                    } else {
                        // Si se desconectó, guardamos que ya terminó para cuando vuelva
                        RaidData data = activeRaids.remove(uuid);
                        if(data != null) {
                            bossBars.remove(uuid);
                            RankData rData = plugin.getConfigManager().getRankData(getScore(uuid));
                            int cdSeconds = rData.getCooldown();
                            cooldowns.put(uuid, System.currentTimeMillis() + (cdSeconds * 1000L));
                            
                            if (VaultHook.getEconomy() != null) {
                                VaultHook.getEconomy().depositPlayer(Bukkit.getOfflinePlayer(uuid), rData.getBasePayout());
                            }
                            
                            // Guardamos que debe ser devuelto a survival en su ubicación al conectar
                            dataConfig.set("restore_on_join." + uuid.toString() + ".loc", data.getOriginalLocation());
                            dataConfig.set("restore_on_join." + uuid.toString() + ".gm", data.getOriginalGameMode().name());
                            try {
                                dataConfig.save(dataFile);
                            } catch(IOException ignored) {}
                        }
                    }
                }
            }
        }.runTaskTimer(plugin, 20L, 20L);
    }

    private void updateBossBar(Player player, RaidData data) {
        BossBar bar = bossBars.get(player.getUniqueId());
        if (bar != null) {
            String timeStr = formatTime(data.getRemainingTime());
            String title = plugin.getConfigManager().getRawMessage("raid_bossbar").replace("%time%", timeStr);
            bar.name(Component.text(title));
            
            RankData rData = plugin.getConfigManager().getRankData(getScore(player.getUniqueId()));
            float progress = (float) data.getRemainingTime() / rData.getDuration();
            progress = Math.max(0.0f, Math.min(1.0f, progress));
            bar.progress(progress);
        }
    }

    public void handleQuit(Player player) {
        UUID uuid = player.getUniqueId();
        if (activeRaids.containsKey(uuid)) {
            RaidData data = activeRaids.get(uuid);
            // Save state to data.yml
            dataConfig.set("active_raids." + uuid + ".raidId", data.getRaidId());
            dataConfig.set("active_raids." + uuid + ".badge", data.getBadgeNumber());
            dataConfig.set("active_raids." + uuid + ".loc", data.getOriginalLocation());
            dataConfig.set("active_raids." + uuid + ".gm", data.getOriginalGameMode().name());
            dataConfig.set("active_raids." + uuid + ".time", data.getRemainingTime());
            dataConfig.set("active_raids." + uuid + ".tps", data.getTeleportsUsed());
            saveData();
            
            BossBar bar = bossBars.remove(uuid);
            if (bar != null) player.hideBossBar(bar);
        }
    }

    public void handleJoin(Player player) {
        UUID uuid = player.getUniqueId();
        if (dataConfig.contains("restore_on_join." + uuid)) {
            Location loc = dataConfig.getLocation("restore_on_join." + uuid + ".loc");
            String gmStr = dataConfig.getString("restore_on_join." + uuid + ".gm", "SURVIVAL");
            player.teleport(loc);
            player.setGameMode(GameMode.valueOf(gmStr));
            dataConfig.set("restore_on_join." + uuid, null);
            saveData();
        } else if (dataConfig.contains("active_raids." + uuid)) {
            // Restore active raid
            String path = "active_raids." + uuid + ".";
            String raidId = dataConfig.getString(path + "raidId");
            int badge = dataConfig.getInt(path + "badge");
            Location loc = dataConfig.getLocation(path + "loc");
            GameMode gm = GameMode.valueOf(dataConfig.getString(path + "gm", "SURVIVAL"));
            int time = dataConfig.getInt(path + "time");
            int tps = dataConfig.getInt(path + "tps");

            RaidData data = new RaidData(uuid, raidId, badge, loc, gm, time);
            data.setTeleportsUsed(tps);
            activeRaids.put(uuid, data);
            
            BossBar bar = BossBar.bossBar(Component.text("Cargando..."), 1.0f, BossBar.Color.RED, BossBar.Overlay.PROGRESS);
            player.showBossBar(bar);
            bossBars.put(uuid, bar);
            
            updateBossBar(player, data);
            dataConfig.set("active_raids." + uuid, null);
            saveData();
        }
    }

    private int getOrCreateBadge(UUID uuid) {
        if (policeBadges.containsKey(uuid)) return policeBadges.get(uuid);
        int badge = nextBadgeNumber++;
        policeBadges.put(uuid, badge);
        dataConfig.set("badges." + uuid, badge);
        dataConfig.set("next_badge", nextBadgeNumber);
        saveData();
        return badge;
    }

    private String generateRaidId() {
        String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
        StringBuilder sb = new StringBuilder("INC-");
        Random rnd = new Random();
        for (int i = 0; i < 4; i++) {
            sb.append(chars.charAt(rnd.nextInt(chars.length())));
        }
        return sb.toString();
    }

    private String formatTime(int seconds) {
        int m = seconds / 60;
        int s = seconds % 60;
        return String.format("%02d:%02d", m, s);
    }

    private void loadData() {
        dataFile = new File(plugin.getDataFolder(), "data.yml");
        if (!dataFile.exists()) {
            dataFile.getParentFile().mkdirs();
            try {
                dataFile.createNewFile();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        dataConfig = YamlConfiguration.loadConfiguration(dataFile);
        nextBadgeNumber = dataConfig.getInt("next_badge", 1);
        
        if (dataConfig.contains("badges")) {
            for (String key : dataConfig.getConfigurationSection("badges").getKeys(false)) {
                policeBadges.put(UUID.fromString(key), dataConfig.getInt("badges." + key));
            }
        }
        
        if (dataConfig.contains("cooldowns")) {
            for (String key : dataConfig.getConfigurationSection("cooldowns").getKeys(false)) {
                cooldowns.put(UUID.fromString(key), dataConfig.getLong("cooldowns." + key));
            }
        }
        
        if (dataConfig.contains("scores")) {
            for (String key : dataConfig.getConfigurationSection("scores").getKeys(false)) {
                policeScores.put(UUID.fromString(key), dataConfig.getInt("scores." + key));
            }
        }
    }

    public void saveData() {
        dataConfig.set("cooldowns", null);
        for (Map.Entry<UUID, Long> entry : cooldowns.entrySet()) {
            if (entry.getValue() > System.currentTimeMillis()) {
                dataConfig.set("cooldowns." + entry.getKey(), entry.getValue());
            }
        }
        dataConfig.set("scores", null);
        for (Map.Entry<UUID, Integer> entry : policeScores.entrySet()) {
            dataConfig.set("scores." + entry.getKey(), entry.getValue());
        }
        
        try {
            dataConfig.save(dataFile);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void disable() {
        for (UUID uuid : new ArrayList<>(activeRaids.keySet())) {
            Player p = Bukkit.getPlayer(uuid);
            if (p != null) {
                handleQuit(p);
            }
        }
        saveData();
    }
    
    public void addScore(UUID uuid, int amount) {
        int current = policeScores.getOrDefault(uuid, 0);
        policeScores.put(uuid, current + amount);
        saveData();
    }
    
    public int getScore(UUID uuid) {
        return policeScores.getOrDefault(uuid, 0);
    }
    
    public Map<UUID, Integer> getTopScores() {
        return policeScores;
    }

    private void sendDiscordWebhook(String message) {
        String urlStr = plugin.getConfigManager().getDiscordWebhookUrl();
        if (urlStr == null || urlStr.isEmpty()) return;
        
        Bukkit.getScheduler().runTaskAsynchronously(plugin, () -> {
            try {
                java.net.URL url = new java.net.URL(urlStr);
                java.net.HttpURLConnection conn = (java.net.HttpURLConnection) url.openConnection();
                conn.setRequestMethod("POST");
                conn.setRequestProperty("Content-Type", "application/json");
                conn.setDoOutput(true);
                
                String json = "{\"content\": \"" + message.replace("\"", "\\\"") + "\"}";
                try(java.io.OutputStream os = conn.getOutputStream()) {
                    byte[] input = json.getBytes("utf-8");
                    os.write(input, 0, input.length);           
                }
                conn.getResponseCode();
            } catch (Exception ignored) {}
        });
    }
}
