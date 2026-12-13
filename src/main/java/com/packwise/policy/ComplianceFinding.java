package com.packwise.policy;

/**
 * Represents a single compliance issue, warning, or advisory tip produced by a ComplianceRule or the CapacityObserver.
 * A finding blocks departure when its severity does (PROHIBITED, ERROR), or when the rule that made it
 * says so explicitly (e.g. a passport that is not packed yet is only a WARNING while packing,
 * but the traveler still cannot leave without it).
 */
public class ComplianceFinding {
    private final ComplianceSeverity severity;
    private final String category;
    private final String bagId;
    private final String itemId;
    private final String message;
    private final boolean departureBlocker;

    public ComplianceFinding(ComplianceSeverity severity, String category, String bagId, String itemId, String message) {
        this(severity, category, bagId, itemId, message, severity.blocksDeparture());
    }

    public ComplianceFinding(ComplianceSeverity severity, String category, String bagId, String itemId, String message,
                             boolean departureBlocker) {
        this.severity = severity;
        this.category = category;
        this.bagId = bagId;
        this.itemId = itemId;
        this.message = message;
        this.departureBlocker = departureBlocker || severity.blocksDeparture();
    }

    public ComplianceSeverity getSeverity() {
        return severity;
    }

    public String getCategory() {
        return category;
    }

    public String getBagId() {
        return bagId;
    }

    public String getItemId() {
        return itemId;
    }

    public String getMessage() {
        return message;
    }

    /** True when the traveler must fix this before departure. */
    public boolean isDepartureBlocker() {
        return departureBlocker;
    }
}
