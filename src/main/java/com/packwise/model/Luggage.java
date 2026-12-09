package com.packwise.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Abstract base class for all luggage containers.
 * Composed of Dimensions; aggregates the PackableItems currently packed inside it.
 */
public abstract class Luggage {
    private final String id;
    private final String name;
    private final Dimensions dimensions;
    private final double maxCapacityL;
    private final double emptyWeightKg;
    private final List<PackableItem> items = new ArrayList<>();

    protected Luggage(String id, String name, Dimensions dimensions, double maxCapacityL, double emptyWeightKg) {
        // TODO: validate input
        this.id = id;
        this.name = name;
        this.dimensions = dimensions;
        this.maxCapacityL = maxCapacityL;
        this.emptyWeightKg = emptyWeightKg;
    }

    /** PERSONAL_ITEM, CARRY_ON or CHECKED_BAG. */
    public abstract String getCategory();

    /** True for bags that travel in the cabin. */
    public abstract boolean isCabinBag();

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public Dimensions getDimensions() {
        return dimensions;
    }

    public double getMaxCapacityL() {
        return maxCapacityL;
    }

    public double getEmptyWeightKg() {
        return emptyWeightKg;
    }

    public List<PackableItem> getItems() {
        // TODO: return a read-only view
        return items;
    }

    public void addItem(PackableItem item) {
        // TODO
        throw new UnsupportedOperationException("TODO");
    }

    public Optional<PackableItem> removeItemById(String itemId) {
        // TODO
        throw new UnsupportedOperationException("TODO");
    }

    public double getUsedVolumeL() {
        // TODO: sum of item volumes
        throw new UnsupportedOperationException("TODO");
    }

    public double getTotalWeightKg() {
        // TODO: empty weight + item weights
        throw new UnsupportedOperationException("TODO");
    }

    public double getFillPercentage() {
        // TODO
        throw new UnsupportedOperationException("TODO");
    }

    public boolean isOverflowing() {
        // TODO
        throw new UnsupportedOperationException("TODO");
    }
}
