package com.fernando.orders.util;

import org.bukkit.ChatColor;
import org.bukkit.Material;

/**
 * Renk ve metin yardimcilari.
 */
public final class Text {

    private Text() {
    }

    public static String color(String text) {
        return ChatColor.translateAlternateColorCodes('&', text);
    }

    /**
     * Material adini okunakli hale getirir: GOLDEN_APPLE -> Golden Apple
     */
    public static String pretty(Material material) {
        String[] parts = material.name().toLowerCase().split("_");
        StringBuilder builder = new StringBuilder();
        for (String part : parts) {
            if (part.isEmpty()) {
                continue;
            }
            if (builder.length() > 0) {
                builder.append(' ');
            }
            builder.append(Character.toUpperCase(part.charAt(0))).append(part.substring(1));
        }
        return builder.toString();
    }
}