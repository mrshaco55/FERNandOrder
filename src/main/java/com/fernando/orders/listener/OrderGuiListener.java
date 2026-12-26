package com.fernando.orders.listener;

import com.fernando.orders.FernandOOrders;
import com.fernando.orders.gui.OrdersMenuHolder;
import com.fernando.orders.model.Order;
import com.fernando.orders.service.OrderService;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.inventory.Inventory;

/**
 * Siparis menusundeki tiklamalari ve suruklemeleri yonetir.
 */
public class OrderGuiListener implements Listener {

    private final FernandOOrders plugin;

    public OrderGuiListener(FernandOOrders plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onClick(InventoryClickEvent event) {
        if (!(event.getInventory().getHolder() instanceof OrdersMenuHolder holder)) {
            return;
        }
        event.setCancelled(true);

        if (!(event.getWhoClicked() instanceof Player player)) {
            return;
        }

        Inventory top = event.getView().getTopInventory();
        // Oyuncunun kendi envanterine tiklamasi (zaten iptal edildi)
        if (event.getClickedInventory() == null || event.getClickedInventory() != top) {
            return;
        }

        int slot = event.getSlot();
        int size = top.getSize();

        // Alt satir: navigasyon
        if (slot >= size - 9) {
            if (slot == size - 9 && holder.getPage() > 0) {
                plugin.getOrdersMenu().open(player, holder.getPage() - 1);
            } else if (slot == size - 1) {
                plugin.getOrdersMenu().open(player, holder.getPage() + 1);
            }
            return;
        }

        Integer orderId = holder.getSlotToOrder().get(slot);
        if (orderId == null) {
            return;
        }
        Order order = plugin.getOrderManager().get(orderId);
        if (order == null) {
            // Siparis bu arada silinmis, menuyu tazele
            plugin.getOrdersMenu().open(player, holder.getPage());
            return;
        }

        OrderService service = plugin.getOrderService();
        boolean admin = player.hasPermission("fernando.orders.admin");

        // Sag tik: sahibi veya admin iptal eder
        if (event.isRightClick()) {
            if (player.getUniqueId().equals(order.getCreator()) || admin) {
                service.cancelOrder(player, order, admin);
                plugin.getOrdersMenu().open(player, holder.getPage());
            } else {
                service.msg(player, "&cBu siparisi sadece sahibi iptal edebilir.");
            }
            return;
        }

        // Sol tik: kabul et / teslim et
        if (event.isLeftClick()) {
            if (!order.isAccepted()) {
                service.acceptOrder(player, order);
            } else if (order.getAcceptor().equals(player.getUniqueId())) {
                service.deliverOrder(player, order);
            } else {
                service.msg(player, "&cBu siparis baskasi tarafindan kabul edilmis.");
                return;
            }
            plugin.getOrdersMenu().open(player, holder.getPage());
        }
    }

    @EventHandler
    public void onDrag(InventoryDragEvent event) {
        if (event.getInventory().getHolder() instanceof OrdersMenuHolder) {
            event.setCancelled(true);
        }
    }
}
