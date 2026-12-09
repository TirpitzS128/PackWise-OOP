package com.packwise.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Curated local destination profile with climate metadata and customs prohibitions.
 */
public class Destination {
    private String code;
    private String name;
    private List<Season> rainySeasons = new ArrayList<>();
    private List<Season> coldSeasons = new ArrayList<>();
    private List<ItemTag> prohibitedTags = new ArrayList<>();
    private String customsSummary;
    private String advisoryTip;

    public Destination() {
    }

    // TODO: full constructor and getters

    public boolean isRainyIn(Season season) {
        // TODO
        throw new UnsupportedOperationException("TODO");
    }

    public boolean isColdIn(Season season) {
        // TODO
        throw new UnsupportedOperationException("TODO");
    }

    public boolean prohibits(ItemTag tag) {
        // TODO
        throw new UnsupportedOperationException("TODO");
    }
}
