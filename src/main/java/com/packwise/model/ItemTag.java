package com.packwise.model;

/**
 * Labels on a PackableItem. Regulatory tags (LIQUID, LITHIUM_BATTERY, PROHIBITED_FOOD, TRAVEL_DOCUMENT)
 * drive the compliance rules; RECOMMENDED and CUSTOM record where an item on the list came from.
 */
public enum ItemTag {
    /** Suggested by the packing strategy for this trip's season and purpose. */
    RECOMMENDED,
    /** Added by the traveler (not from the catalog). */
    CUSTOM,
    LIQUID,
    LITHIUM_BATTERY,
    PROHIBITED_FOOD,
    /** Passport or other travel document that must travel in a cabin bag. */
    TRAVEL_DOCUMENT,
    FRAGILE,
    ESSENTIAL
}
