package com.fernando.orders.rpg;

import com.fernando.orders.util.Text;

import java.util.Locale;

/**
 * Siparis zorluk seviyeleri (RPG).
 * Zorluk arttikca kazanilan itibar artar, yuksek zorluklar itibar ister.
 */
public enum Rarity {

    KOLAY("&a", "Kolay", 1.0, 0),
    ORTA("&9", "Orta", 2.0, 0),
    ZOR("&5", "Zor", 3.0, 50),
    EFSANEVI("&6", "Efsanevi", 5.0, 200);

    private final String color;
    private final String displayName;
    private final double defaultMultiplier;
    private final int defaultMinReputation;

    Rarity(String color, String displayName, double defaultMultiplier, int defaultMinReputation) {
        this.color = color;
        this.displayName = displayName;
        this.defaultMultiplier = defaultMultiplier;
        this.defaultMinReputation = defaultMinReputation;
    }

    public String getColor() {
        return color;
    }

    public String getDisplayName() {
        return displayName;
    }

    public double getDefaultMultiplier() {
        return defaultMultiplier;
    }

    public int getDefaultMinReputation() {
        return defaultMinReputation;
    }

    /** "&aKolay" gibi renklendirilmis gorunum. */
    public String colored() {
        return Text.color(color + displayName);
    }

    /**
     * Oyuncu girdisinden zorluk cozer: tam ad, kisaltma veya Ingilizce karsilik.
     * Bulunamazsa null doner.
     */
    public static Rarity match(String input) {
        if (input == null || input.isBlank()) {
            return null;
        }
        String normalized = input.trim().toUpperCase(Locale.ROOT);
        switch (normalized) {
            case "EASY":
                return KOLAY;
            case "NORMAL":
            case "MEDIUM":
                return ORTA;
            case "HARD":
                return ZOR;
            case "LEGEND":
            case "LEGENDARY":
                return EFSANEVI;
            default:
                break;
        }
        for (Rarity rarity : values()) {
            if (rarity.name().equals(normalized)) {
                return rarity;
            }
            // "efs" -> EFSANEVI, "kol" -> KOLAY gibi kisaltmalar
            if (normalized.length() >= 2 && rarity.name().startsWith(normalized)) {
                return rarity;
            }
        }
        return null;
    }
}
