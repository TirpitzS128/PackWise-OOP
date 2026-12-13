package com.packwise.service;

import com.packwise.model.Trip;
import com.packwise.policy.ComplianceFinding;
import com.packwise.policy.ComplianceSeverity;

import java.util.ArrayList;
import java.util.List;

/**
 * Decides whether a Trip is ready for departure. It only aggregates: every finding that blocks departure
 * (decided by the rule that made it) becomes a blocker, warnings become heads-ups, and the Trip supplies
 * its own packing counts. Adding a new rule needs no change here (Open/Closed).
 */
public class ReadinessChecker {
    public static final String READY_HEADLINE = "Ready to Go!";
    public static final String NOT_READY_HEADLINE = "Not Ready Yet";

    private final List<FindingProvider> findingProviders;

    public ReadinessChecker(List<FindingProvider> findingProviders) {
        this.findingProviders = List.copyOf(findingProviders);
    }

    public ReadinessReport evaluate(Trip trip) {
        if (trip == null) {
            return new ReadinessReport(false, NOT_READY_HEADLINE, 0, 0,
                    List.of("No trip has been configured yet."), List.of());
        }

        List<String> blockers = new ArrayList<>();
        List<String> warnings = new ArrayList<>();
        for (FindingProvider provider : findingProviders) {
            for (ComplianceFinding finding : provider.getLatestFindings()) {
                String line = finding.getCategory() + ": " + finding.getMessage();
                if (finding.isDepartureBlocker()) {
                    blockers.add(line);
                } else if (finding.getSeverity() == ComplianceSeverity.WARNING) {
                    warnings.add(line);
                }
            }
        }

        int packedCount = trip.getPackedItemCount();
        int recommendedLeft = trip.getUnpackedRecommendedCount();
        if (packedCount == 0) {
            blockers.add("No items have been packed into your luggage yet.");
        }
        if (recommendedLeft > 0) {
            warnings.add(recommendedLeft + " recommended item" + (recommendedLeft == 1 ? "" : "s")
                    + " still in your \"To pack\" list.");
        }

        boolean ready = blockers.isEmpty();
        return new ReadinessReport(ready, ready ? READY_HEADLINE : NOT_READY_HEADLINE, packedCount, recommendedLeft,
                List.copyOf(blockers), List.copyOf(warnings));
    }
}
