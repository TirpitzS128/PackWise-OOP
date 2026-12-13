package com.packwise.model;

import java.util.EnumSet;
import java.util.Set;

/**
 * Factory that creates the right PackableItem subtype (general, LiquidItem, BatteryItem, food or travel document)
 * so callers and the GUI only supply the attributes that matter for that type.
 * One factory object is created by PackWiseApplication and passed to the classes that need it.
 */
public class PackableItemFactory implements ItemFactory {
    public static final String TYPE_FOOD = "FOOD";
    public static final String TYPE_DOCUMENT = "DOCUMENT";

    @Override
    public PackableItem create(String id, String itemType, String name, String category, double weightKg,
                               double volumeL, int liquidMl, int batteryMah, Set<ItemTag> tags) {
        String type = (itemType == null || itemType.isBlank()) ? PackableItem.TYPE : itemType.trim().toUpperCase();
        Set<ItemTag> tagSet = (tags == null || tags.isEmpty()) ? EnumSet.noneOf(ItemTag.class) : EnumSet.copyOf(tags);

        return switch (type) {
            case LiquidItem.TYPE -> new LiquidItem(id, name, category, weightKg, volumeL, liquidMl, tagSet);
            case BatteryItem.TYPE -> new BatteryItem(id, name, category, weightKg, volumeL, batteryMah, tagSet);
            case TYPE_FOOD -> {
                tagSet.add(ItemTag.PROHIBITED_FOOD);
                String foodCategory = (category == null || category.isBlank()) ? "Food" : category;
                yield new PackableItem(id, name, foodCategory, weightKg, volumeL, tagSet);
            }
            case TYPE_DOCUMENT -> {
                tagSet.add(ItemTag.TRAVEL_DOCUMENT);
                tagSet.add(ItemTag.ESSENTIAL);
                String docCategory = (category == null || category.isBlank()) ? "Documents" : category;
                yield new PackableItem(id, name, docCategory, weightKg, volumeL, tagSet);
            }
            default -> {
                if (liquidMl > 0 || tagSet.contains(ItemTag.LIQUID)) {
                    yield new LiquidItem(id, name, category, weightKg, volumeL, liquidMl, tagSet);
                }
                if (batteryMah > 0 || tagSet.contains(ItemTag.LITHIUM_BATTERY)) {
                    yield new BatteryItem(id, name, category, weightKg, volumeL, batteryMah, tagSet);
                }
                yield new PackableItem(id, name, category, weightKg, volumeL, tagSet);
            }
        };
    }
}
