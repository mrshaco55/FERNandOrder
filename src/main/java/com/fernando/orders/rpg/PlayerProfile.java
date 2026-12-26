package com.fernando.orders.rpg;

import org.bukkit.configuration.ConfigurationSection;

import java.util.UUID;

/**
 * Bir oyuncunun RPG profili: itibar, unvan ilerlemesi ve istatistikler.
 */
public class PlayerProfile {

    private final UUID uuid;
    private String name;
    private long reputation;
    private int completedDeliveries;
    private int createdOrders;
    private double earnedMoney;

    public PlayerProfile(UUID uuid, String name) {
        this.uuid = uuid;
        this.name = name;
    }

    public UUID getUuid() {
        return uuid;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public long getReputation() {
        return reputation;
    }

    public void addReputation(long amount) {
        this.reputation += amount;
    }

    public int getCompletedDeliveries() {
        return completedDeliveries;
    }

    public void incrementCompletedDeliveries() {
        this.completedDeliveries++;
    }

    public int getCreatedOrders() {
        return createdOrders;
    }

    public void incrementCreatedOrders() {
        this.createdOrders++;
    }

    public double getEarnedMoney() {
        return earnedMoney;
    }

    public void addEarnedMoney(double amount) {
        this.earnedMoney += amount;
    }

    public void save(ConfigurationSection section) {
        section.set("name", name);
        section.set("reputation", reputation);
        section.set("completed-deliveries", completedDeliveries);
        section.set("created-orders", createdOrders);
        section.set("earned-money", earnedMoney);
    }

    public static PlayerProfile load(UUID uuid, ConfigurationSection section) {
        PlayerProfile profile = new PlayerProfile(uuid, section.getString("name"));
        profile.reputation = section.getLong("reputation", 0);
        profile.completedDeliveries = section.getInt("completed-deliveries", 0);
        profile.createdOrders = section.getInt("created-orders", 0);
        profile.earnedMoney = section.getDouble("earned-money", 0.0);
        return profile;
    }
}
