package com.packwise.model;

/**
 * Cargo-hold checked suitcase (default 72L). Not accessible during flight.
 */
public class CheckedBag extends Luggage {
    public static final String CATEGORY = "CHECKED_BAG";

    public CheckedBag(String id, String name, Dimensions dimensions, double maxCapacityL, double emptyWeightKg) {
        super(id, name, dimensions, maxCapacityL, emptyWeightKg);
    }

    // TODO: static createDefault(int number) for the preset bag

    @Override
    public String getCategory() {
        return CATEGORY;
    }

    @Override
    public boolean isCabinBag() {
        return false;
    }
}
