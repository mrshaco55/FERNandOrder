package com.fernando.orders.manager;

import com.fernando.orders.FernandOOrders;
import com.fernando.orders.model.Order;
import com.fernando.orders.rpg.Rarity;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;

import java.io.File;
import java.io.IOException;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Siparislerin tutulmasi ve orders.yml dosyasina kaydedilmesinden sorumludur.
 */
public class OrderManager {

    private final FernandOOrders plugin;
    private final File file;
    private final Map<Integer, Order> orders = new LinkedHashMap<>();
    private int nextId = 1;

    public OrderManager(FernandOOrders plugin) {
        this.plugin = plugin;
        this.file = new File(plugin.getDataFolder(), "orders.yml");
    }

    public void loadOrders() {
        orders.clear();
        if (!file.exists()) {
            return;
        }
        YamlConfiguration yaml = YamlConfiguration.loadConfiguration(file);
        nextId = yaml.getInt("next-id", 1);

        ConfigurationSection section = yaml.getConfigurationSection("orders");
        if (section != null) {
            for (String key : section.getKeys(false)) {
                ConfigurationSection orderSection = section.getConfigurationSection(key);
                if (orderSection == null) {
                    continue;
                }
                try {
                    Order order = Order.load(orderSection);
                    orders.put(order.getId(), order);
                } catch (Exception ex) {
                    plugin.getLogger().warning("Siparis yuklenemedi: " + key + " (" + ex.getMessage() + ")");
                }
            }
        }
        plugin.getLogger().info(orders.size() + " siparis yuklendi.");
    }

    public void saveOrders() {
        YamlConfiguration yaml = new YamlConfiguration();
        yaml.set("next-id", nextId);
        for (Order order : orders.values()) {
            order.save(yaml.createSection("orders." + order.getId()));
        }
        try {
            yaml.save(file);
        } catch (IOException ex) {
            plugin.getLogger().severe("orders.yml kaydedilemedi!");
            ex.printStackTrace();
        }
    }

    public Order create(Player creator, Material item, int amount, double reward, Rarity rarity) {
        int id = nextId++;
        Order order = new Order(id, creator.getUniqueId(), creator.getName(), item, amount, reward,
                rarity, System.currentTimeMillis());
        orders.put(id, order);
        saveOrders();
        return order;
    }

    public void remove(int id) {
        orders.remove(id);
        saveOrders();
    }

    public Order get(int id) {
        return orders.get(id);
    }

    public Collection<Order> all() {
        return Collections.unmodifiableCollection(orders.values());
    }

    public List<Order> allSorted() {
        return orders.values().stream()
                .sorted(Comparator.comparingInt(Order::getId))
                .collect(Collectors.toList());
    }

    public long activeCount(UUID player) {
        return orders.values().stream()
                .filter(order -> order.getCreator().equals(player))
                .count();
    }
}