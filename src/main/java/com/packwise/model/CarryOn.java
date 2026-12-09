package com.packwise.model;

/**
 * Overhead-bin carry-on suitcase (default 38L). Travels in the cabin.
 */
public class CarryOn extends Luggage {
    public static final String CATEGORY = "CARRY_ON";

    public CarryOn(String id, String name, Dimensions dimensions, double maxCapacityL, double emptyWeightKg) {
        super(id, name, dimensions, maxCapacityL, emptyWeightKg);
    }

    // TODO: static createDefault(int number) for the preset bag

    @Override
    public String getCategory() {
        return CATEGORY;
    }

    @Override
    public boolean isCabinBag() {
        return true;
    }
}
