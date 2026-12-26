package com.fernando.orders.gui;

import com.fernando.orders.FernandOOrders;
import com.fernando.orders.model.Order;
import com.fernando.orders.rpg.PlayerProfile;
import com.fernando.orders.rpg.ReputationManager;
import com.fernando.orders.util.Text;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.SkullMeta;

import java.util.ArrayList;
import java.util.List;

/**
 * Siparis menusu (GUI). Siparisler sayfalanan bir envanterde gosterilir.
 *
 * Sol tik  -> acik siparisi kabul et / kabul ettigini teslim et
 * Sag tik -> sahibi (veya admin) siparisi iptal eder
 * Alt satir -> sayfa gecisleri ve siparis olusturma bilgisi
 */
public class OrdersMenu {

    private final FernandOOrders plugin;

    public OrdersMenu(FernandOOrders plugin) {
        this.plugin = plugin;
    }

    /**
     * Oyuncuya siparis menusunun verilen sayfasini acar.
     */
    public void open(Player player, int page) {
        int size = menuSize();
        int perPage = size - 9; // alt satir navigasyona ayrildi

        List<Order> orders = plugin.getOrderManager().allSorted();
        int maxPage = orders.isEmpty() ? 0 : (orders.size() - 1) / perPage;
        page = Math.max(0, Math.min(page, maxPage));

        OrdersMenuHolder holder = new OrdersMenuHolder();
        Inventory inventory = Bukkit.createInventory(holder, size,
                Text.color("&8⚔ &6Siparis Tahtasi &8(&7Sayfa &f" + (page + 1) + "&7/&f" + (maxPage + 1) + "&8)"));
        holder.setInventory(inventory);
        holder.setPage(page);

        // Alt satir: doldurma + navigasyon
        ItemStack filler = item(Material.GRAY_STAINED_GLASS_PANE, 1, "", null);
        for (int i = size - 9; i < size; i++) {
            inventory.setItem(i, filler);
        }
        inventory.setItem(size - 9, page > 0
                ? item(Material.ARROW, 1, "&e<< Onceki Sayfa", null)
                : filler);
        inventory.setItem(size - 1, page < maxPage
                ? item(Material.ARROW, 1, "&eSonraki Sayfa >>", null)
                : filler);

        List<String> infoLore = new ArrayList<>();
        infoLore.add("&7Kendi siparisini acmak icin:");
        infoLore.add("&f/order create <item> <miktar> [odul]");
        infoLore.add("");
        infoLore.add("&7Ornek: &f/order create bread 32 100");
        inventory.setItem(size - 5, item(Material.BOOK, 1, "&9Siparis Olustur", infoLore));

        // RPG: oyuncunun profil kafasi
        if (plugin.getReputationManager().rpgEnabled()) {
            inventory.setItem(size - 4, profileHead(player));
        }

        // Siparisler
        int start = page * perPage;
        for (int i = 0; i < perPage && start + i < orders.size(); i++) {
            Order order = orders.get(start + i);
            holder.getSlotToOrder().put(i, order.getId());
            inventory.setItem(i, orderItem(order, player));
        }

        player.openInventory(inventory);
    }

    private ItemStack orderItem(Order order, Player viewer) {
        boolean owner = order.getCreator().equals(viewer.getUniqueId());
        boolean acceptedByViewer = order.isAccepted() && order.getAcceptor().equals(viewer.getUniqueId());

        ReputationManager rpg = plugin.getReputationManager();

        List<String> lore = new ArrayList<>();
        lore.add("&8Siparis #" + order.getId());
        lore.add("&7Sahip: &f" + order.getCreatorName());
        lore.add("&7Odul: &e" + plugin.getEconomyHook().format(order.getReward()));
        if (rpg.rpgEnabled()) {
            lore.add("&7Zorluk: " + order.getRarity().colored());
            long rep = rpg.deliveryReputation(order.getRarity());
            lore.add("&7Itibar: &d+" + rep + " &8(&dHizli teslim: +" + (rep + rpg.speedBonusReputation()) + "&8)");
        }
        if (order.isAccepted()) {
            lore.add("&7Durum: &eKabul eden: &f" + order.getAcceptorName());
        } else {
            lore.add("&7Durum: &aAcik");
        }
        lore.add("");
        if (!order.isAccepted()) {
            lore.add("&aKabul etmek icin sol tikla!");
        } else if (acceptedByViewer) {
            lore.add("&aTeslim etmek icin sol tikla!");
        } else {
            lore.add("&cBaskasi tarafindan kabul edildi.");
        }
        if (owner || viewer.hasPermission("fernando.orders.admin")) {
            lore.add("&cIptal etmek icin sag tikla.");
        }

        int displayAmount = Math.max(1, Math.min(64, order.getAmount()));
        String nameColor = rpg.rpgEnabled() ? order.getRarity().getColor() : "&f";
        return item(order.getItem(), displayAmount,
                nameColor + order.getAmount() + "x " + Text.pretty(order.getItem()), lore);
    }

    private ItemStack item(Material material, int amount, String name, List<String> lore) {
        ItemStack stack = new ItemStack(material, amount);
        ItemMeta meta = stack.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(Text.color(name));
            if (lore != null) {
                List<String> colored = new ArrayList<>(lore.size());
                for (String line : lore) {
                    colored.add(Text.color(line));
                }
                meta.setLore(colored);
            }
            stack.setItemMeta(meta);
        }
        return stack;
    }

    private ItemStack profileHead(Player player) {
        ReputationManager rpg = plugin.getReputationManager();
        PlayerProfile profile = rpg.profile(player);
        long reputation = profile.getReputation();
        Long next = rpg.nextLevelThreshold(reputation);

        ItemStack head = new ItemStack(Material.PLAYER_HEAD);
        SkullMeta meta = (SkullMeta) head.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(Text.color("&dProfilin"));
            meta.setOwningPlayer(player);
            List<String> lore = new ArrayList<>();
            lore.add("&7Unvan: &d" + rpg.title(reputation));
            lore.add("&7Itibar: &f" + reputation
                    + (next == null ? " &8(&dMAX&8)" : " &8(&7Sonraki unvan: &f" + next + "&8)"));
            lore.add("&7Tamamlanan teslimat: &f" + profile.getCompletedDeliveries());
            lore.add("");
            lore.add("&7Detay: &f/order stats");
            List<String> colored = new ArrayList<>(lore.size());
            for (String line : lore) {
                colored.add(Text.color(line));
            }
            meta.setLore(colored);
            head.setItemMeta(meta);
        }
        return head;
    }

    private int menuSize() {
        int size = plugin.getConfig().getInt("settings.gui-size", 54);
        if (size < 18 || size > 54 || size % 9 != 0) {
            size = 54;
        }
        return size;
    }
}
