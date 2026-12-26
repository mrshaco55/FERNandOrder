package com.fernando.orders.command;

import com.fernando.orders.FernandOOrders;
import com.fernando.orders.model.Order;
import com.fernando.orders.service.OrderService;
import com.fernando.orders.util.Text;
import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabExecutor;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

/**
 * /order komutu (alias: /orders, /siparis)
 */
public class OrderCommand implements TabExecutor {

    private final FernandOOrders plugin;

    public OrderCommand(FernandOOrders plugin) {
        this.plugin = plugin;
    }

    private OrderService service() {
        return plugin.getOrderService();
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0) {
            if (sender instanceof Player player && plugin.getConfig().getBoolean("settings.gui-enabled", true)) {
                plugin.getOrdersMenu().open(player, 0);
            } else {
                service().listOrders(sender);
            }
            return true;
        }

        String sub = args[0].toLowerCase(Locale.ROOT);
        switch (sub) {
            case "help", "yardim", "yardım" -> sendHelp(sender);
            case "create", "olustur", "oluştur", "ac", "aç" -> handleCreate(sender, args);
            case "list", "liste" -> service().listOrders(sender);
            case "accept", "kabul" -> handleAccept(sender, args);
            case "deliver", "teslim" -> handleDeliver(sender, args);
            case "cancel", "iptal" -> handleCancel(sender, args);
            case "delete", "sil" -> handleDelete(sender, args);
            case "reload", "yenile" -> handleReload(sender);
            case "menu", "menü" -> {
                if (sender instanceof Player player) {
                    plugin.getOrdersMenu().open(player, 0);
                } else {
                    service().msg(sender, "&cBu komutu sadece oyuncular kullanabilir.");
                }
            }
            default -> sendHelp(sender);
        }
        return true;
    }

    private void handleCreate(CommandSender sender, String[] args) {
        if (!(sender instanceof Player player)) {
            service().msg(sender, "&cBu komutu sadece oyuncular kullanabilir.");
            return;
        }
        if (!player.hasPermission("fernando.orders.use")) {
            service().noPerm(player);
            return;
        }
        if (args.length < 3) {
            service().msg(player, "&cKullanim: &f/order create <item> <miktar> [odul]");
            service().msg(player, "&7Ornek: &f/order create bread 32 100");
            return;
        }

        Material material = Material.matchMaterial(args[1].toUpperCase(Locale.ROOT));
        if (material == null || !material.isItem()) {
            service().msg(player, "&cGecersiz item: &f" + args[1]);
            return;
        }

        int amount;
        try {
            amount = Integer.parseInt(args[2]);
        } catch (NumberFormatException ex) {
            service().msg(player, "&cMiktar bir sayi olmali: &f" + args[2]);
            return;
        }
        int maxAmount = plugin.getConfig().getInt("settings.max-item-amount", 2304);
        if (amount < 1 || amount > maxAmount) {
            service().msg(player, "&cMiktar &f1 &cile &f" + maxAmount + " &carasinda olmali!");
            return;
        }

        double reward = 0;
        if (args.length >= 4) {
            try {
                reward = Double.parseDouble(args[3]);
            } catch (NumberFormatException ex) {
                service().msg(player, "&cOdul bir sayi olmali: &f" + args[3]);
                return;
            }
            if (reward < 0) {
                reward = 0;
            }
        }

        service().createOrder(player, material, amount, reward);
    }

    private void handleAccept(CommandSender sender, String[] args) {
        if (!(sender instanceof Player player)) {
            service().msg(sender, "&cBu komutu sadece oyuncular kullanabilir.");
            return;
        }
        if (!player.hasPermission("fernando.orders.use")) {
            service().noPerm(player);
            return;
        }
        Order order = findOrder(sender, args);
        if (order == null) {
            return;
        }
        service().acceptOrder(player, order);
    }

    private void handleDeliver(CommandSender sender, String[] args) {
        if (!(sender instanceof Player player)) {
            service().msg(sender, "&cBu komutu sadece oyuncular kullanabilir.");
            return;
        }
        if (!player.hasPermission("fernando.orders.use")) {
            service().noPerm(player);
            return;
        }
        Order order = findOrder(sender, args);
        if (order == null) {
            return;
        }
        service().deliverOrder(player, order);
    }

    private void handleCancel(CommandSender sender, String[] args) {
        if (sender instanceof Player player && !player.hasPermission("fernando.orders.use")) {
            service().noPerm(player);
            return;
        }
        Order order = findOrder(sender, args);
        if (order == null) {
            return;
        }
        service().cancelOrder(sender, order, sender.hasPermission("fernando.orders.admin"));
    }

    private void handleDelete(CommandSender sender, String[] args) {
        if (!sender.hasPermission("fernando.orders.admin")) {
            service().noPerm(sender);
            return;
        }
        Order order = findOrder(sender, args);
        if (order == null) {
            return;
        }
        service().deleteOrder(sender, order);
    }

    private void handleReload(CommandSender sender) {
        if (!sender.hasPermission("fernando.orders.admin")) {
            service().noPerm(sender);
            return;
        }
        plugin.reloadConfig();
        plugin.getOrderManager().loadOrders();
        service().msg(sender, "&aAyarlar ve siparisler yenilendi.");
    }

    private Order findOrder(CommandSender sender, String[] args) {
        if (args.length < 2) {
            service().msg(sender, "&cKullanim: &f/order " + args[0].toLowerCase(Locale.ROOT) + " <id>");
            return null;
        }
        int id;
        try {
            id = Integer.parseInt(args[1]);
        } catch (NumberFormatException ex) {
            service().msg(sender, "&cId bir sayi olmali: &f" + args[1]);
            return null;
        }
        Order order = plugin.getOrderManager().get(id);
        if (order == null) {
            service().msg(sender, "&cBoyle bir siparis yok: &f#" + id);
            return null;
        }
        return order;
    }

    private void sendHelp(CommandSender sender) {
        sender.sendMessage(Text.color("&8&m----------&r &6FernandO-Orders &8&m----------"));
        sender.sendMessage(Text.color("&f/order &8- &7Siparis menusunu acar"));
        sender.sendMessage(Text.color("&f/order create <item> <miktar> [odul] &8- &7Siparis olustur"));
        sender.sendMessage(Text.color("&f/order list &8- &7Acik siparisleri listele"));
        sender.sendMessage(Text.color("&f/order accept <id> &8- &7Siparisi kabul et"));
        sender.sendMessage(Text.color("&f/order deliver <id> &8- &7Siparisi teslim et"));
        sender.sendMessage(Text.color("&f/order cancel <id> &8- &7Siparisini iptal et"));
        if (sender.hasPermission("fernando.orders.admin")) {
            sender.sendMessage(Text.color("&f/order delete <id> &8- &7Siparisi zorla sil &c(admin)"));
            sender.sendMessage(Text.color("&f/order reload &8- &7Ayarlari yenile &c(admin)"));
        }
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length == 1) {
            List<String> subs = new ArrayList<>(Arrays.asList(
                    "create", "list", "accept", "deliver", "cancel", "menu", "help"));
            if (sender.hasPermission("fernando.orders.admin")) {
                subs.add("delete");
                subs.add("reload");
            }
            return filter(subs, args[0]);
        }

        if (args.length == 2) {
            String sub = args[0].toLowerCase(Locale.ROOT);
            switch (sub) {
                case "accept", "kabul", "deliver", "teslim", "cancel", "iptal", "delete", "sil" -> {
                    List<String> ids = plugin.getOrderManager().allSorted().stream()
                            .map(order -> String.valueOf(order.getId()))
                            .collect(Collectors.toList());
                    return filter(ids, args[1]);
                }
                case "create", "olustur", "oluştur", "ac", "aç" -> {
                    String prefix = args[1].toUpperCase(Locale.ROOT);
                    List<String> materials = Arrays.stream(Material.values())
                            .filter(Material::isItem)
                            .map(Enum::name)
                            .filter(name -> name.startsWith(prefix))
                            .map(name -> name.toLowerCase(Locale.ROOT))
                            .limit(80)
                            .collect(Collectors.toList());
                    return filter(materials, args[1]);
                }
                default -> {
                    return Collections.emptyList();
                }
            }
        }
        return Collections.emptyList();
    }

    private List<String> filter(List<String> options, String input) {
        String lower = input.toLowerCase(Locale.ROOT);
        return options.stream()
                .filter(option -> option.toLowerCase(Locale.ROOT).startsWith(lower))
                .collect(Collectors.toList());
    }
}