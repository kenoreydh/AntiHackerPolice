package com.networkmc.antihackerpolice.utils;

public class RankData {
    private final String name;
    private final double basePayout;
    private final int tps;
    private final int duration;
    private final int cooldown;

    public RankData(String name, double basePayout, int tps, int duration, int cooldown) {
        this.name = name;
        this.basePayout = basePayout;
        this.tps = tps;
        this.duration = duration;
        this.cooldown = cooldown;
    }

    public String getName() { return name; }
    public double getBasePayout() { return basePayout; }
    public int getTps() { return tps; }
    public int getDuration() { return duration; }
    public int getCooldown() { return cooldown; }
}
