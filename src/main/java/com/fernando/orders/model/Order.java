package com.fernando.orders.model;

import com.fernando.orders.rpg.Rarity;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;

import java.util.UUID;

/**
 * Bir sipariyi temsil eden sinif.
 */
public class Order {

    private final int id;
    private final UUID creator;
    private final String creatorName;
    private final Material item;
    private final int amount;
    private final double reward;
    private final Rarity rarity;
    private final long createdAt;

    private UUID acceptor;
    private String acceptorName;

    public Order(int id, UUID creator, String creatorName, Material item, int amount, double reward,
                 Rarity rarity, long createdAt) {
        this.id = id;
        this.creator = creator;
        this.creatorName = creatorName;
        this.item = item;
        this.amount = amount;
        this.reward = reward;
        this.rarity = rarity == null ? Rarity.KOLAY : rarity;
        this.createdAt = createdAt;
    }

    public int getId() {
        return id;
    }

    public UUID getCreator() {
        return creator;
    }

    public String getCreatorName() {
        return creatorName;
    }

    public Material getItem() {
        return item;
    }

    public int getAmount() {
        return amount;
    }

    public double getReward() {
        return reward;
    }

    public Rarity getRarity() {
        return rarity;
    }

    public long getCreatedAt() {
        return createdAt;
    }

    public UUID getAcceptor() {
        return acceptor;
    }

    public String getAcceptorName() {
        return acceptorName;
    }

    public boolean isAccepted() {
        return acceptor != null;
    }

    public void setAcceptor(UUID acceptor, String acceptorName) {
        this.acceptor = acceptor;
        this.acceptorName = acceptorName;
    }

    public void save(ConfigurationSection section) {
        section.set("creator", creator.toString());
        section.set("creator-name", creatorName);
        section.set("item", item.name());
        section.set("amount", amount);
        section.set("reward", reward);
        section.set("rarity", rarity.name());
        section.set("created-at", createdAt);
        section.set("acceptor", acceptor == null ? null : acceptor.toString());
        section.set("acceptor-name", acceptorName);
    }

    public static Order load(ConfigurationSection section) {
        int id = Integer.parseInt(section.getName());
        UUID creator = UUID.fromString(section.getString("creator"));
        String creatorName = section.getString("creator-name", "Bilinmiyor");
        Material item = Material.matchMaterial(section.getString("item", "STONE"));
        int amount = section.getInt("amount", 1);
        double reward = section.getDouble("reward", 0.0);
        Rarity rarity = Rarity.match(section.getString("rarity", "KOLAY"));
        long createdAt = section.getLong("created-at", System.currentTimeMillis());

        Order order = new Order(id, creator, creatorName, item == null ? Material.STONE : item, amount, reward,
                rarity, createdAt);

        String acceptor = section.getString("acceptor");
        if (acceptor != null && !acceptor.isEmpty()) {
            order.setAcceptor(UUID.fromString(acceptor), section.getString("acceptor-name"));
        }
        return order;
    }
}