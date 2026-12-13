package com.packwise.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Memento: a snapshot of what a Trip holds (the "To pack" list and every bag with its items)
 * at one moment. It keeps its own copies, so later changes to the trip cannot alter it.
 * It is opaque: only Trip (same package) can read it, through package-private methods;
 * the TripHistory caretaker just stores and returns it.
 */
public final class TripMemento {
    private final List<PackableItem> unpackedItems;
    private final List<Luggage> luggage;

    TripMemento(List<PackableItem> unpackedItems, List<Luggage> luggage) {
        this.unpackedItems = copyItems(unpackedItems);
        this.luggage = copyBags(luggage);
    }

    /** Fresh copies, so restoring never shares objects with the memento. */
    List<PackableItem> copyOfUnpackedItems() {
        return copyItems(unpackedItems);
    }

    List<Luggage> copyOfLuggage() {
        return copyBags(luggage);
    }

    private static List<PackableItem> copyItems(List<PackableItem> items) {
        List<PackableItem> copies = new ArrayList<>(items.size());
        for (PackableItem item : items) {
            copies.add(item.copy());
        }
        return copies;
    }

    private static List<Luggage> copyBags(List<Luggage> bags) {
        List<Luggage> copies = new ArrayList<>(bags.size());
        for (Luggage bag : bags) {
            copies.add(bag.copy());
        }
        return copies;
    }
}
