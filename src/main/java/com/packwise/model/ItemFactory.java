package com.packwise.model;

import java.util.Set;

/**
 * Creates PackableItems of the right kind for an item type. TripSession, the packing strategies
 * and the save-file loader depend on this interface, not on the concrete PackableItemFactory
 * (Dependency Inversion).
 */
public interface ItemFactory {

    /** Creates an item with a known id (blank id = new random id). A blank type is inferred from the data. */
    PackableItem create(String id, String itemType, String name, String category, double weightKg,
                        double volumeL, int liquidMl, int batteryMah, Set<ItemTag> tags);

    /** Creates a new item with a fresh id. */
    default PackableItem create(String itemType, String name, String category, double weightKg, double volumeL,
                                int liquidMl, int batteryMah, Set<ItemTag> tags) {
        return create(null, itemType, name, category, weightKg, volumeL, liquidMl, batteryMah, tags);
    }
}
