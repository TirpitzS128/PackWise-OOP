package com.packwise.policy;

import com.packwise.model.Luggage;
import com.packwise.model.PackableItem;
import com.packwise.model.Trip;

import java.util.ArrayList;
import java.util.List;

/**
 * Enforces that a Passport is always included and packed in a cabin bag when travelling abroad.
 */
public class TravelDocumentRule implements ComplianceRule {

    public static boolean isPassportItem(PackableItem item) {
        return item != null && item.getName() != null
                && item.getName().toLowerCase().contains("passport");
    }

    public static boolean isPassportPackedInCabin(Trip trip) {
        if (trip == null) {
            return false;
        }
        for (Luggage bag : trip.getLuggageContainers()) {
            if (bag.isCabinBag()) {
                for (PackableItem item : bag.getItems()) {
                    if (isPassportItem(item)) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    @Override
    public List<ComplianceFinding> evaluate(Trip trip) {
        List<ComplianceFinding> findings = new ArrayList<>();

        boolean inCabin = false;
        String checkedBagId = null;
        String checkedPassportId = null;
        String unpackedPassportId = null;

        for (Luggage bag : trip.getLuggageContainers()) {
            for (PackableItem item : bag.getItems()) {
                if (isPassportItem(item)) {
                    if (bag.isCabinBag()) {
                        inCabin = true;
                    } else {
                        checkedBagId = bag.getId();
                        checkedPassportId = item.getId();
                    }
                }
            }
        }

        for (PackableItem item : trip.getUnpackedItems()) {
            if (isPassportItem(item)) {
                unpackedPassportId = item.getId();
            }
        }

        if (checkedPassportId != null && !inCabin) {
            findings.add(new ComplianceFinding(
                    ComplianceSeverity.ERROR,
                    "Travel Document (Passport)",
                    checkedBagId,
                    checkedPassportId,
                    "Do not pack your Passport in Checked Luggage — move it to your Personal Item or Carry-On."
            ));
        } else if (!inCabin && unpackedPassportId == null) {
            findings.add(new ComplianceFinding(
                    ComplianceSeverity.ERROR,
                    "Travel Document (Passport)",
                    null,
                    null,
                    "Passport is required for travelling abroad — add and pack your Passport in a cabin bag."
            ));
        } else if (!inCabin) {
            findings.add(new ComplianceFinding(
                    ComplianceSeverity.WARNING,
                    "Travel Document (Passport)",
                    null,
                    unpackedPassportId,
                    "Passport is required for travelling abroad — pack it into your Personal Item or Carry-On before leaving."
            ));
        }

        return findings;
    }
}
