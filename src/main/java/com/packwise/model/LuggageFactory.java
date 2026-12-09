package com.packwise.model;

/**
 * Factory for the preset bags. Creates the n-th bag of a category.
 * Bag ids always look like "<prefix>-<number>" (personal-1, carryon-2, checked-1, ...).
 */
public final class LuggageFactory {
    private LuggageFactory() {
    }

    public static Luggage create(String category, int number) {
        return switch (normalize(category)) {
            case PersonalItem.CATEGORY -> PersonalItem.createDefault(number);
            case CarryOn.CATEGORY -> CarryOn.createDefault(number);
            case CheckedBag.CATEGORY -> CheckedBag.createDefault(number);
            default -> throw new IllegalArgumentException("Unknown bag category: " + category);
        };
    }

    public static String idFor(String category, int number) {
        String prefix = switch (normalize(category)) {
            case PersonalItem.CATEGORY -> PersonalItem.ID_PREFIX;
            case CarryOn.CATEGORY -> CarryOn.ID_PREFIX;
            case CheckedBag.CATEGORY -> CheckedBag.ID_PREFIX;
            default -> throw new IllegalArgumentException("Unknown bag category: " + category);
        };
        return prefix + "-" + number;
    }

    private static String normalize(String category) {
        if (category == null || category.isBlank()) {
            throw new IllegalArgumentException("Bag category is required.");
        }
        return category.trim().toUpperCase();
    }
}
