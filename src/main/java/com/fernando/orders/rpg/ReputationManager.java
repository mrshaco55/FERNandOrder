package com.fernando.orders.rpg;

import com.fernando.orders.FernandOOrders;
import com.fernando.orders.service.OrderService;
import com.fernando.orders.util.Text;
import org.bukkit.Bukkit;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;

import java.io.File;
import java.io.IOException;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.TreeMap;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * RPG kismi: itibar, unvanlar ve oyuncu profilleri (players.yml).
 */
public class ReputationManager {

    private final FernandOOrders plugin;
    private final File file;
    private final Map<UUID, PlayerProfile> profiles = new HashMap<>();
    private final TreeMap<Long, String> levels = new TreeMap<>();

    public ReputationManager(FernandOOrders plugin) {
        this.plugin = plugin;
        this.file = new File(plugin.getDataFolder(), "players.yml");
    }

    public void load() {
        loadLevels();
        profiles.clear();
        if (!file.exists()) {
            return;
        }
        YamlConfiguration yaml = YamlConfiguration.loadConfiguration(file);
        ConfigurationSection section = yaml.getConfigurationSection("players");
        if (section != null) {
            for (String key : section.getKeys(false)) {
                ConfigurationSection profileSection = section.getConfigurationSection(key);
                if (profileSection == null) {
                    continue;
                }
                try {
                    UUID uuid = UUID.fromString(key);
                    profiles.put(uuid, PlayerProfile.load(uuid, profileSection));
                } catch (Exception ex) {
                    plugin.getLogger().warning("Profil yuklenemedi: " + key + " (" + ex.getMessage() + ")");
                }
            }
        }
        plugin.getLogger().info(profiles.size() + " oyuncu profili yuklendi.");
    }

    public void save() {
        YamlConfiguration yaml = new YamlConfiguration();
        for (Map.Entry<UUID, PlayerProfile> entry : profiles.entrySet()) {
            entry.getValue().save(yaml.createSection("players." + entry.getKey()));
        }
        try {
            yaml.save(file);
        } catch (IOException ex) {
            plugin.getLogger().severe("players.yml kaydedilemedi!");
            ex.printStackTrace();
        }
    }

    private void loadLevels() {
        levels.clear();
        ConfigurationSection section = plugin.getConfig().getConfigurationSection("rpg.levels");
        if (section != null) {
            for (String key : section.getKeys(false)) {
                try {
                    levels.put(Long.parseLong(key), section.getString(key, "Gezgin"));
                } catch (NumberFormatException ignored) {
                }
            }
        }
        if (levels.isEmpty()) {
            levels.put(0L, "Gezgin");
        }
    }

    /** Config'deki RPG ayarlarini yeniden okur. */
    public void reload() {
        loadLevels();
    }

    // ---- Ayarlar ----

    public boolean rpgEnabled() {
        return plugin.getConfig().getBoolean("rpg.enabled", true);
    }

    public int baseReputation() {
        return plugin.getConfig().getInt("rpg.base-reputation", 10);
    }

    public int speedBonusMinutes() {
        return plugin.getConfig().getInt("rpg.speed-bonus-minutes", 10);
    }

    public int speedBonusReputation() {
        return plugin.getConfig().getInt("rpg.speed-bonus-reputation", 5);
    }

    public double multiplier(Rarity rarity) {
        return plugin.getConfig().getDouble("rpg.rarities." + rarity.name() + ".multiplier", rarity.getDefaultMultiplier());
    }

    public int minReputation(Rarity rarity) {
        return plugin.getConfig().getInt("rpg.rarities." + rarity.name() + ".min-reputation", rarity.getDefaultMinReputation());
    }


    // ---- Profiller ----

    public PlayerProfile profile(UUID uuid) {
        return profiles.computeIfAbsent(uuid, id -> new PlayerProfile(id, null));
    }

    public PlayerProfile profile(Player player) {
        PlayerProfile profile = profile(player.getUniqueId());
        profile.setName(player.getName());
        return profile;
    }

    public PlayerProfile findByName(String name) {
        for (PlayerProfile profile : profiles.values()) {
            if (name.equalsIgnoreCase(profile.getName())) {
                return profile;
            }
        }
        return null;
    }

    public List<String> knownNames() {
        return profiles.values().stream()
                .map(PlayerProfile::getName)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }

    public List<PlayerProfile> top(int limit) {
        return profiles.values().stream()
                .filter(profile -> profile.getReputation() > 0)
                .sorted(Comparator.comparingLong(PlayerProfile::getReputation).reversed())
                .limit(limit)
                .collect(Collectors.toList());
    }

    // ---- Unvanlar ----

    public String title(long reputation) {
        Map.Entry<Long, String> entry = levels.floorEntry(reputation);
        return entry == null ? "Gezgin" : entry.getValue();
    }

    /** Bir sonraki unvan icin gereken itibar, en ust seviyedeyse null. */
    public Long nextLevelThreshold(long reputation) {
        Map.Entry<Long, String> entry = levels.higherEntry(reputation);
        return entry == null ? null : entry.getKey();
    }

    /** Oyuncuya itibar ekler, unvan atlamissa sunucuya duyurur. */
    public void addReputation(Player player, long amount, boolean speedBonus) {
        if (!rpgEnabled() || amount <= 0) {
            return;
        }
        PlayerProfile profile = profile(player);
        long before = profile.getReputation();
        profile.addReputation(amount);

        OrderService service = plugin.getOrderService();
        service.msg(player, "&d+" + amount + " itibar &8(&7Toplam: &f" + profile.getReputation() + "&8)"
                + (speedBonus ? " &b(Hizli teslimat bonusu dahil)" : ""));

        String beforeTitle = title(before);
        String afterTitle = title(profile.getReputation());
        if (!beforeTitle.equals(afterTitle)) {
            Bukkit.broadcastMessage(Text.color("&8[&dUnvan&8] &f" + player.getName()
                    + " &dyeni unvanina ulasti: &d" + afterTitle + "!"));
        }
        save();
    }

    public void countCreatedOrder(Player player) {
        profile(player).incrementCreatedOrders();
        save();
    }

    public void countDelivery(Player player, double earnedMoney) {
        PlayerProfile profile = profile(player);
        profile.incrementCompletedDeliveries();
        profile.addEarnedMoney(earnedMoney);
        save();
    }
}

    /** Bir teslimat icin kazanilacak temel itibar (zorluk carpani uygulanmis). */
    public long deliveryReputation(Rarity rarity) {
        return Math.round(baseReputation() * multiplier(rarity));
    }
