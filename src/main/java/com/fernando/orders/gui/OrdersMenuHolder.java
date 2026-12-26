package com.fernando.orders.gui;

import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;

import java.util.HashMap;
import java.util.Map;

/**
 * Siparis menusunun tutucusu; slot -> siparis id eslemesini tutar.
 */
public class OrdersMenuHolder implements InventoryHolder {

    private final Map<Integer, Integer> slotToOrder = new HashMap<>();
    private Inventory inventory;
    private int page;

    @Override
    public Inventory getInventory() {
        return inventory;
    }

    public void setInventory(Inventory inventory) {
        this.inventory = inventory;
    }

    public Map<Integer, Integer> getSlotToOrder() {
        return slotToOrder;
    }

    public int getPage() {
        return page;
    }

    public void setPage(int page) {
        this.page = page;
    }
}