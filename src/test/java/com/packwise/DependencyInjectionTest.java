package com.packwise;

import com.packwise.model.ItemFactory;
import com.packwise.model.ItemTag;
import com.packwise.model.PackableItem;
import com.packwise.model.PackableItemFactory;
import com.packwise.model.Season;
import com.packwise.model.Trip;
import com.packwise.model.TripPurpose;
import com.packwise.persistence.TripSnapshot;
import com.packwise.policy.AirlinePolicyFactory;
import com.packwise.service.DataRepository;
import com.packwise.service.PackingStrategyFactory;
import com.packwise.service.TripHistory;
import com.packwise.service.TripSession;
import org.junit.jupiter.api.Test;

import java.util.EnumSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Every item is built by the ItemFactory that PackWiseApplication passes in, never by a hard-wired
 * static call, so another ItemFactory can be plugged in without changing TripSession (Dependency Inversion).
 */
class DependencyInjectionTest {

    /** An ItemFactory that counts its calls and delegates to the real one. */
    private static final class CountingItemFactory implements ItemFactory {
        private final ItemFactory real = new PackableItemFactory();
        int calls;

        @Override
        public PackableItem create(String id, String itemType, String name, String category, double weightKg,
                                   double volumeL, int liquidMl, int batteryMah, Set<ItemTag> tags) {
            calls++;
            return real.create(id, itemType, name, category, weightKg, volumeL, liquidMl, batteryMah, tags);
        }
    }

    private final DataRepository catalog = new DataRepository();
    private final AirlinePolicyFactory policies = new AirlinePolicyFactory();
    private final CountingItemFactory items = new CountingItemFactory();
    private final TripSession session = new TripSession(catalog, policies, new PackingStrategyFactory(), items,
            new TripHistory());

    @Test
    void starterListIsBuiltWithTheInjectedFactory() {
        session.createTrip("JP", Season.WINTER, TripPurpose.BUSINESS, 3, "NORMAL");

        assertEquals(catalog.getItemTemplates().size(), items.calls,
                "Every catalog item on the starter list comes from the injected factory.");
    }

    @Test
    void travelerItemsAreBuiltWithTheInjectedFactory() {
        session.createTrip("JP", Season.WINTER, TripPurpose.BUSINESS, 3, "NORMAL");
        int before = items.calls;

        session.addCustomItem("BATTERY", "Power Bank", "Tech", 0.4, 0.5, 0, 20000,
                EnumSet.noneOf(ItemTag.class), "UNPACKED");

        assertEquals(before + 1, items.calls);
    }

    @Test
    void savedTripsAreRebuiltWithTheGivenFactory() {
        Trip original = session.createTrip("JP", Season.WINTER, TripPurpose.BUSINESS, 3, "NORMAL");
        int itemCount = original.getAllItems().size();
        CountingItemFactory loader = new CountingItemFactory();

        Trip restored = TripSnapshot.from(original).toTrip(catalog, policies, loader);

        assertEquals(itemCount, loader.calls);
        assertEquals(itemCount, restored.getAllItems().size());
        assertTrue(restored.getUnpackedItems().stream().anyMatch(PackableItem::isRecommended));
    }
}
