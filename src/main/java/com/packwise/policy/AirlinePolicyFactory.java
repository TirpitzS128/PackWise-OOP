package com.packwise.policy;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Factory + Flyweight for airline tier policies.
 * Policies hold only constant data, so every Trip can safely share the same object.
 * The factory keeps a pool of the policies it has already created and returns the
 * existing object instead of creating a new one each time.
 * One factory object is created by PackWiseApplication and passed to the classes that need it.
 */
public class AirlinePolicyFactory implements AirlinePolicyProvider {
    public static final String DEFAULT_TIER = "NORMAL";
    private static final List<String> TIER_CODES = List.of("BUDGET", "NORMAL", "PREMIUM", "TRANSPACIFIC");
    /** Older name for the NORMAL tier, still accepted. */
    private static final String STANDARD_ALIAS = "STANDARD";

    private final Map<String, AirlinePolicy> pool = new ConcurrentHashMap<>();

    @Override
    public AirlinePolicy fromCode(String tierCode) {
        String code = (tierCode == null || tierCode.isBlank()) ? DEFAULT_TIER : tierCode.trim().toUpperCase();
        if (STANDARD_ALIAS.equals(code)) {
            code = DEFAULT_TIER;
        }
        if (!TIER_CODES.contains(code)) {
            throw new IllegalArgumentException("Unknown airline tier: " + tierCode);
        }
        return pool.computeIfAbsent(code, this::create);
    }

    @Override
    public List<AirlinePolicy> getAllTiers() {
        List<AirlinePolicy> tiers = new ArrayList<>();
        for (String code : TIER_CODES) {
            tiers.add(fromCode(code));
        }
        return tiers;
    }

    private AirlinePolicy create(String code) {
        return switch (code) {
            case "BUDGET" -> new BudgetAirlinePolicy();
            case "PREMIUM" -> new PremiumAirlinePolicy();
            case "TRANSPACIFIC" -> new TranspacificAirlinePolicy();
            default -> new StandardAirlinePolicy();
        };
    }
}
