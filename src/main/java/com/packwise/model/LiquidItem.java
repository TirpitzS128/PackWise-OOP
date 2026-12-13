package com.packwise.model;

import java.util.Set;

/**
 * Specialized PackableItem for liquids, gels and aerosols that carry a millilitre volume.
 * Always tagged LIQUID so the security rule checks it.
 */
public class LiquidItem extends PackableItem {
    public static final String TYPE = "LIQUID";

    private int liquidMl;

    public LiquidItem(String name, String category, double weightKg, double volumeL, int liquidMl, Set<ItemTag> tags) {
        this(null, name, category, weightKg, volumeL, liquidMl, tags);
    }

    public LiquidItem(String id, String name, String category, double weightKg, double volumeL, int liquidMl,
                      Set<ItemTag> tags) {
        super(id, name, category, weightKg, volumeL, withTag(tags, ItemTag.LIQUID));
        this.liquidMl = requireNonNegative(liquidMl, "Liquid ml");
    }

    @Override
    public int getLiquidMl() {
        return liquidMl;
    }

    @Override
    protected void resizeContents(ItemSize size) {
        if (size.liquidMl() != null) {
            this.liquidMl = size.liquidMl();
        }
    }

    @Override
    public LiquidItem copy() {
        return new LiquidItem(getId(), getName(), getCategory(), getWeightKg(), getVolumeL(), liquidMl, getTags());
    }

    @Override
    public String getItemType() {
        return TYPE;
    }
}
