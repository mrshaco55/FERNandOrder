package com.fernando.orders;

import com.fernando.orders.command.OrderCommand;
import com.fernando.orders.gui.OrdersMenu;
import com.fernando.orders.hook.EconomyHook;
import com.fernando.orders.listener.OrderGuiListener;
import com.fernando.orders.manager.OrderManager;
import com.fernando.orders.rpg.ReputationManager;
import com.fernando.orders.service.OrderService;
import org.bukkit.command.PluginCommand;
import org.bukkit.plugin.java.JavaPlugin;

/**
 * FernandO-Orders - SMP sunuculari icin oyuncu siparis sistemi.
 *
 * @author FERNan256556
 */
public final class FernandOOrders extends JavaPlugin {

    private static FernandOOrders instance;

    private OrderManager orderManager;
    private ReputationManager reputationManager;
    private OrderService orderService;
    private EconomyHook economyHook;
    private OrdersMenu ordersMenu;

    @Override
    public void onEnable() {
        instance = this;

        saveDefaultConfig();

        this.economyHook = new EconomyHook(this);
        this.economyHook.hook();

        this.orderManager = new OrderManager(this);
        this.orderManager.loadOrders();

        this.reputationManager = new ReputationManager(this);
        this.reputationManager.load();

        this.orderService = new OrderService(this);
        this.ordersMenu = new OrdersMenu(this);

        OrderCommand orderCommand = new OrderCommand(this);
        PluginCommand command = getCommand("order");
        if (command != null) {
            command.setExecutor(orderCommand);
            command.setTabCompleter(orderCommand);
        }

        getServer().getPluginManager().registerEvents(new OrderGuiListener(this), this);

        Banner.print(this);
    }

    @Override
    public void onDisable() {
        if (orderManager != null) {
            orderManager.saveOrders();
        }
        if (reputationManager != null) {
            reputationManager.save();
        }
    }

    public static FernandOOrders getInstance() {
        return instance;
    }

    public OrderManager getOrderManager() {
        return orderManager;
    }

    public ReputationManager getReputationManager() {
        return reputationManager;
    }

    public OrderService getOrderService() {
        return orderService;
    }

    public EconomyHook getEconomyHook() {
        return economyHook;
    }

    public OrdersMenu getOrdersMenu() {
        return ordersMenu;
    }
}