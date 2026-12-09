package com.packwise.model;

/**
 * Under-seat personal item (e.g., 16L daypack). Always travels in the cabin.
 */
public class PersonalItem extends Luggage {
    public static final String CATEGORY = "PERSONAL_ITEM";

    public PersonalItem(String id, String name, Dimensions dimensions, double maxCapacityL, double emptyWeightKg) {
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
