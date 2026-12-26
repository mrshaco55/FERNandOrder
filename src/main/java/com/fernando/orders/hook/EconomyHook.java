package com.fernando.orders.hook;

import com.fernando.orders.FernandOOrders;
import net.milkbowl.vault.economy.Economy;
import org.bukkit.OfflinePlayer;
import org.bukkit.plugin.RegisteredServiceProvider;

/**
 * Vault uzerinden ekonomi baglantisi (yumuşak bagimlilik).
 * Vault yoksa odul sistemi devre disi kalir, eklenti calismaya devam eder.
 */
public class EconomyHook {

    private final FernandOOrders plugin;
    private Economy economy;

    public EconomyHook(FernandOOrders plugin) {
        this.plugin = plugin;
    }

    public void hook() {
        if (plugin.getServer().getPluginManager().getPlugin("Vault") == null) {
            plugin.getLogger().info("Vault bulunamadi - odul sistemi devre disi (siparisler odulsuz acilir).");
            return;
        }
        RegisteredServiceProvider<Economy> registration =
                plugin.getServer().getServicesManager().getRegistration(Economy.class);
        if (registration == null) {
            plugin.getLogger().warning("Vault kurulu ama ekonomi saglayicisi yok - odul sistemi devre disi.");
            return;
        }
        this.economy = registration.getProvider();
        plugin.getLogger().info("Ekonomi baglandi: " + economy.getName());
    }

    public boolean isEnabled() {
        return economy != null;
    }

    public boolean has(OfflinePlayer player, double amount) {
        return economy.has(player, amount);
    }

    public boolean withdraw(OfflinePlayer player, double amount) {
        return economy.withdrawPlayer(player, amount).transactionSuccess();
    }

    public void deposit(OfflinePlayer player, double amount) {
        economy.depositPlayer(player, amount);
    }

    public String format(double amount) {
        if (amount <= 0) {
            return "Yok";
        }
        return isEnabled() ? economy.format(amount) : String.format("%.2f", amount);
    }
}