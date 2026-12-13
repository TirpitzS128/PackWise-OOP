package com.packwise.service;

import com.packwise.model.Destination;
import com.packwise.model.ItemFactory;
import com.packwise.model.ItemTemplate;
import com.packwise.model.PackableItem;
import com.packwise.model.Season;

import java.util.List;

/**
 * Strategy interface for generating a starter packing list based on trip context.
 * Concrete strategies are chosen at runtime by a PackingStrategyProvider (PackingStrategyFactory).
 * Catalog items are built with the ItemFactory the caller passes in.
 */
public interface PackingStrategy {
    List<PackableItem> generateStarterList(Destination destination, Season season, int durationDays,
                                           List<ItemTemplate> catalog, ItemFactory itemFactory);
}
