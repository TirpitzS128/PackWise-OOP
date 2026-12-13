package com.packwise.service;

import com.packwise.model.Destination;
import com.packwise.model.ItemFactory;
import com.packwise.model.ItemTemplate;
import com.packwise.model.PackableItem;
import com.packwise.model.Season;
import com.packwise.model.TripPurpose;

import java.util.ArrayList;
import java.util.List;

/**
 * Template Method: builds the full "To pack" catalog list for a trip,
 * tagging context-matching items (and purpose-specific extras) as RECOMMENDED
 * and placing them at the top while keeping all other catalog items available below.
 */
public abstract class AbstractPackingStrategy implements PackingStrategy {

    protected abstract TripPurpose targetPurpose();

    @Override
    public final List<PackableItem> generateStarterList(Destination destination, Season season, int durationDays,
                                                        List<ItemTemplate> catalog, ItemFactory itemFactory) {
        List<PackableItem> recommended = new ArrayList<>();
        List<PackableItem> optional = new ArrayList<>();
        TripPurpose purpose = targetPurpose();

        for (ItemTemplate template : catalog) {
            PackableItem item = template.toPackableItem(durationDays, itemFactory);
            if (template.matches(season, purpose)) {
                item.markRecommended();
                recommended.add(item);
            } else {
                optional.add(item);
            }
        }

        List<PackableItem> extras = new ArrayList<>();
        addPurposeSpecificExtras(destination, season, durationDays, extras);
        for (PackableItem extra : extras) {
            extra.markRecommended();
            recommended.add(extra);
        }

        List<PackableItem> result = new ArrayList<>(recommended.size() + optional.size());
        result.addAll(recommended);
        result.addAll(optional);
        return result;
    }

    /** Hook for subclasses; adds nothing by default. */
    protected void addPurposeSpecificExtras(Destination destination, Season season, int durationDays,
                                            List<PackableItem> items) {
    }
}
