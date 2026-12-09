package com.packwise;

import com.packwise.model.CapacityStatus;
import com.packwise.model.ItemTag;
import com.packwise.model.Luggage;
import com.packwise.model.PackableItem;
import com.packwise.model.Season;
import com.packwise.model.TripPurpose;
import com.packwise.service.DataRepository;
import com.packwise.service.TripSession;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.EnumSet;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Use-case level tests: each test drives the TripSession facade the way a user would.
 */
class PackWiseTest {

    private TripSession session;

    @BeforeEach
    void setUp() {
        session = new TripSession(new DataRepository());
    }

    @Test
    void starterListGeneratesItemsForTripContext() {
        session.createTrip("JP", Season.WINTER, TripPurpose.BUSINESS, 5, "NORMAL");
        List<PackableItem> unpacked = session.getCurrentTrip().getUnpackedItems();

        assertFalse(unpacked.isEmpty(), "Starter packing list should not be empty.");
        assertTrue(unpacked.stream().anyMatch(i -> i.getName().contains("Winter Coat")),
                "Winter trip should include a winter coat.");
        assertTrue(unpacked.stream().anyMatch(i -> i.getName().contains("Laptop")),
                "Business trip should include a laptop.");
    }

    @Test
    void overpackingPersonalItemMakesItOverflow() {
        session.createTrip("US", Season.SUMMER, TripPurpose.TOURISM, 3, "NORMAL");
        PackableItem bulky = session.addCustomItem("Bulky Gear", "Custom", 3.0, 20.0, 0,
                EnumSet.noneOf(ItemTag.class), "personal-1");

        Luggage personal = session.getCurrentTrip().findLuggageById("personal-1").orElseThrow();
        assertTrue(personal.isOverflowing());
        assertEquals(CapacityStatus.OVERFLOW, personal.getCapacityStatus());

        // Resizing the item down should clear the overflow
        session.updateItemSizing(bulky.getId(), 2.0, 10.0, 0);
        assertFalse(personal.isOverflowing());
    }

    @Test
    void airlineTiersStartWithTheBagsTheyInclude() {
        assertStartingBags("BUDGET", 1);
        assertStartingBags("NORMAL", 2);
        assertStartingBags("PREMIUM", 3);
        assertStartingBags("TRANSPACIFIC", 4);
        assertTrue(session.getCurrentTrip().findLuggageById("checked-2").isPresent());
    }

    private void assertStartingBags(String tier, int expectedBags) {
        session.createTrip("US", Season.SUMMER, TripPurpose.TOURISM, 3, tier);
        assertEquals(expectedBags, session.getCurrentTrip().getLuggageContainers().size(), tier);
        assertFalse(session.getCurrentTrip().exceedsBaggageAllowance(), tier);
    }

    @Test
    void addingExtraLuggageExceedsTheAllowanceEvenWhenEmpty() {
        session.createTrip("US", Season.SUMMER, TripPurpose.TOURISM, 3, "BUDGET");

        Luggage extra = session.addExtraLuggage("CARRY_ON");
        assertEquals("carryon-1", extra.getId());
        assertTrue(session.getCurrentTrip().exceedsBaggageAllowance());

        session.removeLuggage(extra.getId());
        assertFalse(session.getCurrentTrip().exceedsBaggageAllowance());
    }

    @Test
    void removingABagReturnsItsItemsToTheToPackList() {
        session.createTrip("US", Season.SUMMER, TripPurpose.TOURISM, 3, "NORMAL");
        Luggage second = session.addExtraLuggage("CARRY_ON");
        assertEquals("carryon-2", second.getId());
        assertEquals("Carry-On Spinner #2 (38L)", second.getName());
        PackableItem shoes = session.addCustomItem("Sneakers", "Footwear", 0.9, 4.0, 0,
                EnumSet.noneOf(ItemTag.class), second.getId());

        session.removeLuggage(second.getId());

        assertTrue(session.getCurrentTrip().getUnpackedItems().contains(shoes));
        assertTrue(session.getCurrentTrip().findLuggageById("carryon-2").isEmpty());
    }

    @Test
    void movingAndRemovingItems() {
        session.createTrip("UK", Season.SPRING, TripPurpose.BUSINESS, 2, "NORMAL");
        PackableItem item = session.addCustomItem("Scarf", "Clothing", 0.2, 0.5, 0,
                EnumSet.noneOf(ItemTag.class), "UNPACKED");

        session.moveItem(item.getId(), "carryon-1");
        assertTrue(session.getCurrentTrip().findLuggageById("carryon-1").orElseThrow()
                .findItemById(item.getId()).isPresent());

        session.removeItem(item.getId());
        assertTrue(session.getCurrentTrip().findItem(item.getId()).isEmpty());
    }
}
