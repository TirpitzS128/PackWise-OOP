package com.packwise.service;

import java.util.List;

/**
 * Immutable summary returned by ReadinessChecker telling the traveler whether they are ready to go.
 */
public record ReadinessReport(
        boolean ready,
        String headline,
        int packedItemCount,
        int unpackedItemCount,
        List<String> blockers,
        List<String> warnings
) {
}
