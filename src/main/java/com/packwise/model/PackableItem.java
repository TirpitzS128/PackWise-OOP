package com.packwise.model;

import java.util.Set;

/**
 * An individual item that can be packed into a Luggage container.
 * The user can change its weight and volume by hand.
 */
public class PackableItem {
    private final String id;
    private String name;
    private String category;
    private double weightKg;
    private double volumeL;
    private int liquidMl;
    private final Set<ItemTag> tags;

    public PackableItem(String name, String category, double weightKg, double volumeL, int liquidMl, Set<ItemTag> tags) {
        // TODO: validate input, generate a short random id, copy the tags, tag liquids
        this.id = null;
        this.name = name;
        this.category = category;
        this.weightKg = weightKg;
        this.volumeL = volumeL;
        this.liquidMl = liquidMl;
        this.tags = tags;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getCategory() {
        return category;
    }

    public double getWeightKg() {
        return weightKg;
    }

    public void setWeightKg(double weightKg) {
        // TODO: reject negative values
        this.weightKg = weightKg;
    }

    public double getVolumeL() {
        return volumeL;
    }

    public void setVolumeL(double volumeL) {
        // TODO: reject negative values
        this.volumeL = volumeL;
    }

    public int getLiquidMl() {
        return liquidMl;
    }

    public Set<ItemTag> getTags() {
        return tags;
    }

    public boolean hasTag(ItemTag tag) {
        // TODO
        throw new UnsupportedOperationException("TODO");
    }
}
