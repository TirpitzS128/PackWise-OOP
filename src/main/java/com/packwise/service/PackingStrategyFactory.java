package com.packwise.service;

import com.packwise.model.TripPurpose;

/**
 * Factory that picks the PackingStrategy for a trip purpose.
 * Keeps the PackingStrategy interface free of references to its own implementations.
 * One factory object is created by PackWiseApplication and injected into TripSession.
 */
public class PackingStrategyFactory implements PackingStrategyProvider {

    @Override
    public PackingStrategy forPurpose(TripPurpose purpose) {
        if (purpose == null) {
            throw new IllegalArgumentException("Trip purpose is required.");
        }
        return switch (purpose) {
            case BUSINESS -> new BusinessPackingStrategy();
            case TOURISM -> new TourismPackingStrategy();
            case OUTDOOR -> new OutdoorPackingStrategy();
        };
    }
}
