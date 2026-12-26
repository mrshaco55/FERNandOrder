package com.fernando.orders.service;

import com.fernando.orders.FernandOOrders;
import com.fernando.orders.hook.EconomyHook;
import com.fernando.orders.manager.OrderManager;
import com.fernando.orders.model.Order;
import com.fernando.orders.rpg.Rarity;
import com.fernando.orders.rpg.ReputationManager;
import com.fernando.orders.util.Text;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.List;
import java.util.Map;

/**
 * Siparis islemlerinin (olustur, kabul, teslim, iptal) is mantigi.
 */
public class OrderService {

    public static final String PREFIX = "&8[&6FernandO&8-&eOrders&8] &7";

    private final FernandOOrders plugin;

    public OrderService(FernandOOrders plugin) {
        this.plugin = plugin;
    }

    public void msg(CommandSender to, String message) {
        to.sendMessage(Text.color(PREFIX + message));
    }

    public void noPerm(CommandSender to) {
        msg(to, "&cBu komut icin yetkin yok!");
    }

    public void createOrder(Player player, Material material, int amount, double reward, Rarity rarity) {
        OrderManager manager = plugin.getOrderManager();
        EconomyHook economy = plugin.getEconomyHook();
        ReputationManager rpg = plugin.getReputationManager();

        int maxActive = plugin.getConfig().getInt("settings.max-active-orders", 3);
        if (!player.hasPermission("fernando.orders.admin") && manager.activeCount(player.getUniqueId()) >= maxActive) {
            msg(player, "&cEn fazla &f" + maxActive + "&c aktif siparisin olabilir!");
            return;
        }

        // RPG: yuksek zorluklar itibar ister
        if (rpg.rpgEnabled()) {
            int minReputation = rpg.minReputation(rarity);
            long reputation = rpg.profile(player.getUniqueId()).getReputation();
            if (reputation < minReputation) {
                msg(player, rarity.colored() + " &csiparis acmak icin en az &f" + minReputation
                        + " &citibar gerekli! &8(&7Sende: &f" + reputation + "&8)");
                return;
            }
        }

        if (reward > 0) {
            if (!economy.isEnabled()) {
                msg(player, "&cOdullu siparis icin sunucuda &fVault&c + ekonomi eklentisi gerekli.");
                msg(player, "&cOdulsuz acmak icin: &f/order create " + material.name().toLowerCase() + " " + amount);
                return;
            }
            if (!economy.has(player, reward)) {
                msg(player, "&cOdul icin yeterli paran yok! Gerekli: &f" + economy.format(reward));
                return;
            }
            economy.withdraw(player, reward);
        }

        Order order = manager.create(player, material, amount, reward, rarity);
        if (rpg.rpgEnabled()) {
            rpg.countCreatedOrder(player);
        }

        String rarityTag = rpg.rpgEnabled() ? rarity.colored() + " " : "";
        msg(player, "&aSiparis olusturuldu! &8(&7#" + order.getId() + "&8) " + rarityTag + "&f" + amount + "x "
                + Text.pretty(material) + " &7| Odul: &e" + economy.format(reward));

        String rewardText = reward > 0 ? " &7| Odul: &e" + economy.format(reward) : "";
        Bukkit.broadcastMessage(Text.color("&8[&6Siparis&8] " + rarityTag + "&f" + player.getName() + " &7ariyor: &f"
                + amount + "x " + Text.pretty(material) + rewardText
                + " &8- &f/order accept " + order.getId()));
    }

    public void acceptOrder(Player player, Order order) {
        if (order.getCreator().equals(player.getUniqueId())) {
            msg(player, "&cKendi siparisini kabul edemezsin!");
            return;
        }
        if (order.isAccepted()) {
            if (order.getAcceptor().equals(player.getUniqueId())) {
                msg(player, "&cBu siparisi zaten kabul ettin! Teslim etmek icin: &f/order deliver " + order.getId());
            } else {
                msg(player, "&cBu siparis baskasi tarafindan kabul edilmis.");
            }
            return;
        }

        order.setAcceptor(player.getUniqueId(), player.getName());
        plugin.getOrderManager().saveOrders();

        msg(player, "&aSiparisi kabul ettin! &f" + order.getAmount() + "x " + Text.pretty(order.getItem())
                + " &7topla ve &f/order deliver " + order.getId() + " &7ile teslim et.");

        Player creator = Bukkit.getPlayer(order.getCreator());
        if (creator != null) {
            msg(creator, "&f" + player.getName() + " &7siparisini kabul etti. &8(&7#" + order.getId() + "&8)");
        }
    }

    public void deliverOrder(Player player, Order order) {
        if (order.getCreator().equals(player.getUniqueId())) {
            msg(player, "&cKendi siparisini kendin teslim edemezsin!");
            return;
        }
        if (order.isAccepted() && !order.getAcceptor().equals(player.getUniqueId())) {
            msg(player, "&cBu siparisi kabul eden kisi sen degilsin.");
            return;
        }

        int have = countItems(player, order.getItem());
        if (have < order.getAmount()) {
            msg(player, "&cYeterli itemin yok! Gerekli: &f" + order.getAmount() + "x "
                    + Text.pretty(order.getItem()) + "&c, sende: &f" + have);
            return;
        }

        Player orderCreator = Bukkit.getPlayer(order.getCreator());
        if (orderCreator == null) {
            msg(player, "&cSiparis sahibi su an cevrimdisi, itemler kaybolmasin diye teslimat yapilamiyor.");
            return;
        }

        removeItems(player, order.getItem(), order.getAmount());

        // Itemleri siparis sahibine ver, sigmayanlari yanina dusur
        Map<Integer, ItemStack> leftover = orderCreator.getInventory()
                .addItem(new ItemStack(order.getItem(), order.getAmount()));
        for (ItemStack rest : leftover.values()) {
            orderCreator.getWorld().dropItemNaturally(orderCreator.getLocation(), rest);
        }

        EconomyHook economy = plugin.getEconomyHook();
        if (order.getReward() > 0 && economy.isEnabled()) {
            economy.deposit(player, order.getReward());
        }

        // RPG: istatistikler + itibar hesabi
        ReputationManager rpg = plugin.getReputationManager();
        rpg.countDelivery(player, order.getReward());
        long reputation = rpg.deliveryReputation(order.getRarity());
        boolean fast = (System.currentTimeMillis() - order.getCreatedAt()) <= rpg.speedBonusMinutes() * 60_000L;
        if (fast) {
            reputation += rpg.speedBonusReputation();
        }

        plugin.getOrderManager().remove(order.getId());

        msg(player, "&aTeslimat tamamlandi! &f" + order.getAmount() + "x " + Text.pretty(order.getItem())
                + " &7teslim ettin." + (order.getReward() > 0 ? " &7Odul: &e" + economy.format(order.getReward()) : ""));

        msg(orderCreator, "&aSiparisin teslim edildi! &f" + order.getAmount() + "x "
                + Text.pretty(order.getItem()) + " &8(&7" + player.getName() + " tarafindan&8)");

        rpg.addReputation(player, reputation, fast);
    }

    public void deleteOrder(CommandSender sender, Order order) {
        plugin.getOrderManager().remove(order.getId());
        msg(sender, "&7Siparis silindi. &8(&7#" + order.getId() + "&8) &7Odul iadesi yapilmadi.");

        boolean senderIsCreator = sender instanceof Player player && player.getUniqueId().equals(order.getCreator());
        if (!senderIsCreator) {
            Player creator = Bukkit.getPlayer(order.getCreator());
            if (creator != null) {
                msg(creator, "&cSiparisin bir admin tarafindan silindi. &8(&7#" + order.getId() + "&8)");
            }
        }
    }

    public void cancelOrder(CommandSender sender, Order order, boolean admin) {
        boolean isOwner = sender instanceof Player player && player.getUniqueId().equals(order.getCreator());
        if (!admin && !isOwner) {
            msg(sender, "&cBu siparisi sadece sahibi iptal edebilir.");
            return;
        }

        EconomyHook economy = plugin.getEconomyHook();
        boolean refunded = false;
        if (order.getReward() > 0 && economy.isEnabled()) {
            economy.deposit(Bukkit.getOfflinePlayer(order.getCreator()), order.getReward());
            refunded = true;
        }

        plugin.getOrderManager().remove(order.getId());
        msg(sender, "&7Siparis kaldirildi. &8(&7#" + order.getId() + "&8)"
                + (refunded ? " &7Odul sahibine iade edildi." : ""));

        if (!isOwner) {
            Player orderCreator = Bukkit.getPlayer(order.getCreator());
            if (orderCreator != null) {
                msg(orderCreator, "&7Siparisin kaldirildi. &8(&7#" + order.getId() + "&8)"
                        + (refunded ? " &7Odulun iade edildi." : ""));
            }
        }
    }

    public void listOrders(CommandSender sender) {
        List<Order> orders = plugin.getOrderManager().allSorted();
        if (orders.isEmpty()) {
            msg(sender, "&7Su an acik siparis yok. Bir tane ac: &f/order create <item> <miktar> [odul]");
            return;
        }

        EconomyHook economy = plugin.getEconomyHook();
        ReputationManager rpg = plugin.getReputationManager();
        sender.sendMessage(Text.color("&8&m----------&r &6Siparisler &8(&e" + orders.size() + "&8) &m----------"));
        for (Order order : orders) {
            String status = order.isAccepted()
                    ? "&8[&eKabul: " + order.getAcceptorName() + "&8]"
                    : "&8[&aAcik&8]";
            String rarityTag = rpg.rpgEnabled() ? " &8[" + order.getRarity().colored() + "&8]" : "";
            sender.sendMessage(Text.color("&e#" + order.getId() + rarityTag
                    + " &f" + order.getAmount() + "x " + Text.pretty(order.getItem())
                    + " &8| &7Sahip: &f" + order.getCreatorName()
                    + " &8| &7Odul: &e" + economy.format(order.getReward())
                    + " " + status));
        }
    }

    private int countItems(Player player, Material material) {
        int count = 0;
        for (ItemStack item : player.getInventory().getStorageContents()) {
            if (item != null && item.getType() == material && !item.hasItemMeta()) {
                count += item.getAmount();
            }
        }
        return count;
    }

    private void removeItems(Player player, Material material, int amount) {
        ItemStack[] contents = player.getInventory().getStorageContents();
        int left = amount;
        for (int i = 0; i < contents.length && left > 0; i++) {
            ItemStack item = contents[i];
            if (item == null || item.getType() != material || item.hasItemMeta()) {
                continue;
            }
            int take = Math.min(left, item.getAmount());
            left -= take;
            if (take >= item.getAmount()) {
                contents[i] = null;
            } else {
                item.setAmount(item.getAmount() - take);
            }
        }
        player.getInventory().setStorageContents(contents);
    }
}