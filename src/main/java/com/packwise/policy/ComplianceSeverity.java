package com.packwise.policy;

/**
 * How serious a ComplianceFinding is. Each severity knows whether it stops the traveler from departing.
 */
public enum ComplianceSeverity {
    PROHIBITED(true),
    ERROR(true),
    WARNING(false),
    TIP(false);

    private final boolean blocksDeparture;

    ComplianceSeverity(boolean blocksDeparture) {
        this.blocksDeparture = blocksDeparture;
    }

    public boolean blocksDeparture() {
        return blocksDeparture;
    }
}
