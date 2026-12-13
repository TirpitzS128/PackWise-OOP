package com.packwise.service;

import com.packwise.model.TripPurpose;

/**
 * Where TripSession gets the PackingStrategy for a trip purpose. TripSession depends on this
 * interface, not on the concrete PackingStrategyFactory (Dependency Inversion).
 */
public interface PackingStrategyProvider {

    PackingStrategy forPurpose(TripPurpose purpose);
}
