package com.packwise.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Aggregate root holding the user's trip configuration, the unpacked "to pack" list,
 * and the luggage containers. All changes to where an item lives go through this class.
 */
public class Trip {
    /** Container id the GUI will use for the "To pack" list. */
    public static final String UNPACKED_ID = "UNPACKED";

    private final Destination destination;
    private final Season season;
    private final TripPurpose purpose;
    private final int durationDays;
    private final List<PackableItem> unpackedItems = new ArrayList<>();
    private final List<Luggage> luggageContainers = new ArrayList<>();

    public Trip(Destination destination, Season season, TripPurpose purpose, int durationDays) {
        // TODO: validate input (no nulls, sensible duration)
        this.destination = destination;
        this.season = season;
        this.purpose = purpose;
        this.durationDays = durationDays;
    }

    public Destination getDestination() {
        return destination;
    }

    public Season getSeason() {
        return season;
    }

    public TripPurpose getPurpose() {
        return purpose;
    }

    public int getDurationDays() {
        return durationDays;
    }

    public void addLuggage(Luggage luggage) {
        // TODO
        throw new UnsupportedOperationException("TODO");
    }

    public void addUnpackedItem(PackableItem item) {
        // TODO
        throw new UnsupportedOperationException("TODO");
    }

    public Optional<Luggage> findLuggageById(String luggageId) {
        // TODO
        throw new UnsupportedOperationException("TODO");
    }

    public Optional<PackableItem> findItem(String itemId) {
        // TODO: search the "To pack" list and every bag
        throw new UnsupportedOperationException("TODO");
    }

    /** Moves an item to a bag, or back to the "To pack" list. */
    public void moveItem(String itemId, String targetContainerId) {
        // TODO
        throw new UnsupportedOperationException("TODO");
    }
}
