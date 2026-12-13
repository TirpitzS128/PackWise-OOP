package com.packwise.model;

import java.util.Collections;
import java.util.EnumSet;
import java.util.Set;
import java.util.UUID;

/**
 * An item that can be packed into a Luggage container: clothing, shoes, gear, documents, food.
 * Subclasses add their own data: LiquidItem (millilitres) and BatteryItem (mAh).
 *
 * Every item can be resized and copied, so any PackableItem can stand in for another (Liskov):
 * resize() is a Template Method that always updates weight and volume, then lets the subclass
 * update its own extra measurement; copy() is a Prototype each subclass implements.
 */
public class PackableItem {
    /** Item type reported by plain items; subclasses report their own. */
    public static final String TYPE = "GENERAL";

    private final String id;
    private final String name;
    private final String category;
    private double weightKg;
    private double volumeL;
    private final Set<ItemTag> tags;

    public PackableItem(String name, String category, double weightKg, double volumeL, Set<ItemTag> tags) {
        this(null, name, category, weightKg, volumeL, tags);
    }

    /** Creates an item with a known id (e.g. when reloading a saved trip); a blank id gets a new random one. */
    public PackableItem(String id, String name, String category, double weightKg, double volumeL, Set<ItemTag> tags) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Item name cannot be blank.");
        }
        if (weightKg < 0 || volumeL < 0) {
            throw new IllegalArgumentException("Weight and volume cannot be negative.");
        }
        this.id = (id == null || id.isBlank()) ? UUID.randomUUID().toString().substring(0, 8) : id;
        this.name = name.trim();
        this.category = (category == null || category.isBlank()) ? "Custom" : category.trim();
        this.weightKg = round2(weightKg);
        this.volumeL = round2(volumeL);
        this.tags = (tags == null || tags.isEmpty()) ? EnumSet.noneOf(ItemTag.class) : EnumSet.copyOf(tags);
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

    /** GENERAL, LIQUID or BATTERY; tells the GUI which extra fields the item has. */
    public String getItemType() {
        return TYPE;
    }

    public double getWeightKg() {
        return weightKg;
    }

    public double getVolumeL() {
        return volumeL;
    }

    /** Millilitres of liquid in the item; plain items contain none. */
    public int getLiquidMl() {
        return 0;
    }

    /** Battery capacity in mAh; plain items have no battery. */
    public int getBatteryMah() {
        return 0;
    }

    /**
     * Template Method: applies new measurements. Weight and volume always change;
     * resizeContents() lets a subclass apply its own extra measurement.
     */
    public final void resize(ItemSize size) {
        this.weightKg = round2(size.weightKg());
        this.volumeL = round2(size.volumeL());
        resizeContents(size);
    }

    /** Hook for subclasses with an extra measurement; plain items have nothing more to change. */
    protected void resizeContents(ItemSize size) {
    }

    /** Prototype: an independent copy with the same id and state (used by Trip mementos). */
    public PackableItem copy() {
        return new PackableItem(id, name, category, weightKg, volumeL, tags);
    }

    public Set<ItemTag> getTags() {
        return Collections.unmodifiableSet(tags);
    }

    public boolean hasTag(ItemTag tag) {
        return tags.contains(tag);
    }

    /** Marks the item as suggested by the packing strategy for this trip. */
    public void markRecommended() {
        tags.add(ItemTag.RECOMMENDED);
    }

    public boolean isRecommended() {
        return tags.contains(ItemTag.RECOMMENDED);
    }

    /** Marks the item as added by the traveler rather than taken from the catalog. */
    public void markAddedByTraveler() {
        tags.add(ItemTag.CUSTOM);
    }

    /** True when the traveler plans to bring the item: it was recommended or they added it themselves. */
    public boolean isPlanned() {
        return isRecommended() || tags.contains(ItemTag.CUSTOM);
    }

    /** Copy of the tags with one required tag added; used by item subclasses. */
    protected static Set<ItemTag> withTag(Set<ItemTag> tags, ItemTag required) {
        Set<ItemTag> copy = (tags == null || tags.isEmpty()) ? EnumSet.noneOf(ItemTag.class) : EnumSet.copyOf(tags);
        copy.add(required);
        return copy;
    }

    protected static int requireNonNegative(int value, String what) {
        if (value < 0) {
            throw new IllegalArgumentException(what + " cannot be negative.");
        }
        return value;
    }

    private static double round2(double value) {
        return Math.round(value * 100.0) / 100.0;
    }
}
