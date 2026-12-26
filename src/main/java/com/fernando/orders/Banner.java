package com.fernando.orders;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.ConsoleCommandSender;

import java.util.HashMap;
import java.util.Map;

/**
 * Sunucu acilirken konsola buyuk ASCII banner yazdirir.
 * by FERNan256556
 */
public final class Banner {

    private static final String[] FERNANDO = {
            "███████╗███████╗██████╗ ███╗   ██╗ █████╗ ███╗   ██╗██████╗  ██████╗ ",
            "██╔════╝██╔════╝██╔══██╗████╗  ██║██╔══██╗████╗  ██║██╔══██╗██╔═══██╗",
            "█████╗  █████╗  ██████╔╝██╔██╗ ██║███████║██╔██╗ ██║██║  ██║██║   ██║",
            "██╔══╝  ██╔══╝  ██╔══██╗██║╚██╗██║██╔══██║██║╚██╗██║██║  ██║██║   ██║",
            "██║     ███████╗██║  ██║██║ ╚████║██║  ██║██║ ╚████║██████╔╝╚██████╔╝",
            "╚═╝     ╚══════╝╚═╝  ╚═╝╚═╝  ╚═══╝╚═╝  ╚═╝╚═╝  ╚═══╝╚═════╝  ╚═════╝ "
    };

    private static final String[] ORDERS = {
            " ██████╗ ██████╗ ██████╗ ███████╗██████╗ ███████╗",
            "██╔═══██╗██╔══██╗██╔══██╗██╔════╝██╔══██╗██╔════╝",
            "██║   ██║██║  ██║██║  ██║█████╗  ██████╔╝███████╗",
            "██║   ██║██║  ██║██║  ██║██╔══╝  ██╔══██╗╚════██║",
            "╚██████╔╝██████╔╝██████╔╝███████╗██║  ██║███████║",
            " ╚═════╝ ╚═╝  ╚═╝╚═╝     ╚══════╝╚═╝  ╚═╝╚══════╝"
    };

    /** "by FERNan256556" yazisi icin 5 satirlik blok font. */
    private static final Map<Character, String[]> FONT = new HashMap<>();

    static {
        FONT.put('b', new String[]{"█    ", "█    ", "████ ", "█   █", "████ "});
        FONT.put('y', new String[]{"█   █", "█   █", " ███ ", "   █ ", "███  "});
        FONT.put('F', new String[]{"█████", "█    ", "████ ", "█    ", "█    "});
        FONT.put('E', new String[]{"█████", "█    ", "████ ", "█    ", "█████"});
        FONT.put('R', new String[]{"████ ", "█   █", "████ ", "█  █ ", "█   █"});
        FONT.put('N', new String[]{"█   █", "██  █", "█ █ █", "█  ██", "█   █"});
        FONT.put('A', new String[]{" ███ ", "█   █", "█████", "█   █", "█   █"});
        FONT.put('2', new String[]{"█████", "    █", "█████", "█    ", "█████"});
        FONT.put('5', new String[]{"█████", "█    ", "█████", "    █", "█████"});
        FONT.put('6', new String[]{"█████", "█    ", "█████", "█   █", "█████"});
        FONT.put(' ', new String[]{"     ", "     ", "     ", "     ", "     "});
    }

    private Banner() {
    }

    public static void print(FernandOOrders plugin) {
        ConsoleCommandSender console = Bukkit.getConsoleSender();

        String gold = ChatColor.GOLD.toString();
        String green = ChatColor.GREEN.toString();
        String yellow = ChatColor.YELLOW.toString();
        String gray = ChatColor.DARK_GRAY.toString();
        String white = ChatColor.WHITE.toString();

        console.sendMessage(" ");
        for (String line : FERNANDO) {
            console.sendMessage(gold + line);
        }
        for (String line : ORDERS) {
            console.sendMessage(green + line);
        }
        console.sendMessage(gray + " ═══════════════════════════════════════════════════════════════════════════");
        for (String line : renderBig("by FERNan256556")) {
            console.sendMessage(yellow + line);
        }
        console.sendMessage(gray + " ═══════════════════════════════════════════════════════════════════════════");
        console.sendMessage(" ");
        console.sendMessage(gray + "   ➤ " + white + "Eklenti  : " + yellow + "FernandO-Orders");
        console.sendMessage(gray + "   ➤ " + white + "Versiyon : " + yellow + plugin.getDescription().getVersion());
        console.sendMessage(gray + "   ➤ " + white + "Yapimci  : " + yellow + "FERNan256556");
        console.sendMessage(gray + "   ➤ " + white + "Durum    : " + green + "Siparis sistemi aktif!");
        console.sendMessage(" ");
    }

    private static String[] renderBig(String text) {
        StringBuilder[] rows = new StringBuilder[5];
        for (int i = 0; i < rows.length; i++) {
            rows[i] = new StringBuilder();
        }
        for (char c : text.toCharArray()) {
            String[] glyph = FONT.get(c);
            if (glyph == null) {
                glyph = FONT.get(Character.toUpperCase(c));
            }
            if (glyph == null) {
                glyph = FONT.get(' ');
            }
            for (int r = 0; r < rows.length; r++) {
                rows[r].append(glyph[r]).append(' ');
            }
        }
        String[] out = new String[rows.length];
        for (int r = 0; r < rows.length; r++) {
            out[r] = rows[r].toString();
        }
        return out;
    }
}