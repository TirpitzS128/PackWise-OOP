package com.packwise.model;

import java.util.Set;

/**
 * Specialized PackableItem for power banks and lithium-battery devices with a mAh capacity rating.
 * Always tagged LITHIUM_BATTERY so the security rule checks where it is packed.
 */
public class BatteryItem extends PackableItem {
    public static final String TYPE = "BATTERY";

    private int batteryMah;

    public BatteryItem(String name, String category, double weightKg, double volumeL, int batteryMah, Set<ItemTag> tags) {
        this(null, name, category, weightKg, volumeL, batteryMah, tags);
    }

    public BatteryItem(String id, String name, String category, double weightKg, double volumeL, int batteryMah,
                       Set<ItemTag> tags) {
        super(id, name, category, weightKg, volumeL, withTag(tags, ItemTag.LITHIUM_BATTERY));
        this.batteryMah = requireNonNegative(batteryMah, "Battery capacity (mAh)");
    }

    @Override
    public int getBatteryMah() {
        return batteryMah;
    }

    @Override
    protected void resizeContents(ItemSize size) {
        if (size.batteryMah() != null) {
            this.batteryMah = size.batteryMah();
        }
    }

    @Override
    public BatteryItem copy() {
        return new BatteryItem(getId(), getName(), getCategory(), getWeightKg(), getVolumeL(), batteryMah, getTags());
    }

    @Override
    public String getItemType() {
        return TYPE;
    }
}
