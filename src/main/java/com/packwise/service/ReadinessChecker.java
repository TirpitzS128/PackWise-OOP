package com.packwise.service;

import com.packwise.model.ItemTag;
import com.packwise.model.Luggage;
import com.packwise.model.Trip;
import com.packwise.policy.ComplianceFinding;
import com.packwise.policy.ComplianceSeverity;
import com.packwise.policy.TravelDocumentRule;

import java.util.ArrayList;
import java.util.List;

/**
 * Evaluates whether the active Trip is ready for departure based on all compliance findings,
 * packed item count, and mandatory passport check.
 */
public class ReadinessChecker {
    private final TripSession session;
    private final List<FindingProvider> findingProviders;

    public ReadinessChecker(TripSession session, List<FindingProvider> findingProviders) {
        this.session = session;
        this.findingProviders = List.copyOf(findingProviders);
    }

    public ReadinessReport evaluate() {
        Trip trip = session.getCurrentTrip();
        if (trip == null) {
            return new ReadinessReport(false, "Not Ready Yet", 0, 0,
                    List.of("No trip has been configured yet."), List.of());
        }

        List<String> blockers = new ArrayList<>();
        List<String> warnings = new ArrayList<>();

        for (FindingProvider provider : findingProviders) {
            for (ComplianceFinding finding : provider.getLatestFindings()) {
                if (finding.getSeverity() == ComplianceSeverity.PROHIBITED
                        || finding.getSeverity() == ComplianceSeverity.ERROR) {
                    blockers.add(finding.getCategory() + ": " + finding.getMessage());
                } else if (finding.getSeverity() == ComplianceSeverity.WARNING) {
                    // Passport-unpacked warning is promoted to a blocker below; don't show it twice
                    if (!finding.getCategory().contains("Passport")) {
                        warnings.add(finding.getCategory() + ": " + finding.getMessage());
                    }
                }
            }
        }

        int packedCount = 0;
        for (Luggage bag : trip.getLuggageContainers()) {
            packedCount += bag.getItems().size();
        }
        int unpackedCount = (int) trip.getUnpackedItems().stream()
                .filter(i -> i.hasTag(ItemTag.RECOMMENDED))
                .count();

        if (packedCount == 0) {
            blockers.add("No items have been packed into your luggage yet.");
        }

        if (!TravelDocumentRule.isPassportPackedInCabin(trip)) {
            boolean alreadyMentioned = blockers.stream().anyMatch(b -> b.contains("Passport"));
            if (!alreadyMentioned) {
                blockers.add("Passport is required for travelling abroad — pack it in your Personal Item or Carry-On.");
            }
        }

        if (unpackedCount > 0) {
            warnings.add(unpackedCount + " recommended item" + (unpackedCount == 1 ? "" : "s")
                    + " still in your \"To pack\" list.");
        }

        boolean ready = blockers.isEmpty();
        String headline = ready ? "Ready to Go!" : "Not Ready Yet";
        return new ReadinessReport(ready, headline, packedCount, unpackedCount,
                List.copyOf(blockers), List.copyOf(warnings));
    }
}
