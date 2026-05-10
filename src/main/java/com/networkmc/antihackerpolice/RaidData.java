package com.networkmc.antihackerpolice;

import org.bukkit.GameMode;
import org.bukkit.Location;

import java.util.UUID;

public class RaidData {
    private final UUID playerUuid;
    private final String raidId;
    private final int badgeNumber;
    private Location originalLocation;
    private GameMode originalGameMode;
    private int remainingTime;
    private int teleportsUsed;

    public RaidData(UUID playerUuid, String raidId, int badgeNumber, Location originalLocation, GameMode originalGameMode, int durationSeconds) {
        this.playerUuid = playerUuid;
        this.raidId = raidId;
        this.badgeNumber = badgeNumber;
        this.originalLocation = originalLocation;
        this.originalGameMode = originalGameMode;
        this.remainingTime = durationSeconds;
        this.teleportsUsed = 0;
    }

    public UUID getPlayerUuid() { return playerUuid; }
    public String getRaidId() { return raidId; }
    public int getBadgeNumber() { return badgeNumber; }
    public Location getOriginalLocation() { return originalLocation; }
    public GameMode getOriginalGameMode() { return originalGameMode; }
    
    public int getRemainingTime() { return remainingTime; }
    public void decrementTime() { this.remainingTime--; }
    
    public int getTeleportsUsed() { return teleportsUsed; }
    public void incrementTeleports() { this.teleportsUsed++; }

    public void setOriginalLocation(Location loc) { this.originalLocation = loc; }
    public void setOriginalGameMode(GameMode gm) { this.originalGameMode = gm; }
    public void setRemainingTime(int time) { this.remainingTime = time; }
    public void setTeleportsUsed(int used) { this.teleportsUsed = used; }
}
