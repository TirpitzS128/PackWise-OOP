package com.packwise.model;

/**
 * New measurements for an item, as entered by the traveler.
 * liquidMl and batteryMah are optional (null = keep the current value) and only matter
 * to the kinds of item that have them; every item applies the parts that concern it.
 */
public record ItemSize(double weightKg, double volumeL, Integer liquidMl, Integer batteryMah) {

    public ItemSize {
        if (weightKg < 0 || volumeL < 0) {
            throw new IllegalArgumentException("Weight and volume cannot be negative.");
        }
        if ((liquidMl != null && liquidMl < 0) || (batteryMah != null && batteryMah < 0)) {
            throw new IllegalArgumentException("Liquid ml and battery mAh cannot be negative.");
        }
    }

    /** Only weight and volume change. */
    public static ItemSize of(double weightKg, double volumeL) {
        return new ItemSize(weightKg, volumeL, null, null);
    }
}
