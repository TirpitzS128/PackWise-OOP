package com.packwise.policy;

import java.util.List;

/**
 * Where airline tier policies come from. High-level classes (TripSession, ResponsePresenter,
 * TripSnapshot) depend on this interface, not on the concrete AirlinePolicyFactory (Dependency Inversion).
 */
public interface AirlinePolicyProvider {

    /** The policy for a tier code (case-insensitive); a missing code means the default tier. */
    AirlinePolicy fromCode(String tierCode);

    /** All tiers in display order. */
    List<AirlinePolicy> getAllTiers();
}
