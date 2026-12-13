package com.packwise.policy;

import com.packwise.model.ItemTag;
import com.packwise.model.Luggage;
import com.packwise.model.PackableItem;
import com.packwise.model.Trip;

import java.util.List;
import java.util.Optional;

/**
 * Enforces that a passport (any item tagged TRAVEL_DOCUMENT) is on the trip and packed in a cabin bag.
 * Items are recognised by their tag, not their name, so a custom "Passport / Travel Document" item counts too.
 */
public class TravelDocumentRule implements ComplianceRule {
    public static final String CATEGORY = "Travel Document (Passport)";

    @Override
    public List<ComplianceFinding> evaluate(Trip trip) {
        if (trip.hasCabinItemTagged(ItemTag.TRAVEL_DOCUMENT)) {
            return List.of();
        }

        Optional<Luggage> holdBag = findHoldBagWithDocument(trip);
        if (holdBag.isPresent()) {
            String itemId = findDocument(holdBag.get().getItems()).map(PackableItem::getId).orElse(null);
            return List.of(new ComplianceFinding(ComplianceSeverity.ERROR, CATEGORY, holdBag.get().getId(), itemId,
                    "Do not pack your Passport in Checked Luggage — move it to your Personal Item or Carry-On."));
        }

        Optional<PackableItem> unpacked = findDocument(trip.getUnpackedItems());
        if (unpacked.isPresent()) {
            // Fine while packing, but the traveler cannot depart until it is in a cabin bag
            return List.of(new ComplianceFinding(ComplianceSeverity.WARNING, CATEGORY, null, unpacked.get().getId(),
                    "Passport is required for travelling abroad — pack it into your Personal Item or Carry-On before leaving.",
                    true));
        }

        return List.of(new ComplianceFinding(ComplianceSeverity.ERROR, CATEGORY, null, null,
                "Passport is required for travelling abroad — add and pack your Passport in a cabin bag."));
    }

    private static Optional<Luggage> findHoldBagWithDocument(Trip trip) {
        return trip.getLuggageContainers().stream()
                .filter(bag -> !bag.isCabinBag())
                .filter(bag -> findDocument(bag.getItems()).isPresent())
                .findFirst();
    }

    private static Optional<PackableItem> findDocument(List<PackableItem> items) {
        return items.stream().filter(item -> item.hasTag(ItemTag.TRAVEL_DOCUMENT)).findFirst();
    }
}
