package com.packwise;

import com.packwise.model.BatteryItem;
import com.packwise.model.CapacityStatus;
import com.packwise.model.CarryOn;
import com.packwise.model.CheckedBag;
import com.packwise.model.Destination;
import com.packwise.model.ItemTag;
import com.packwise.model.LiquidItem;
import com.packwise.model.Luggage;
import com.packwise.model.PackableItem;
import com.packwise.model.PackableItemFactory;
import com.packwise.model.PersonalItem;
import com.packwise.model.Season;
import com.packwise.model.Trip;
import com.packwise.model.TripPurpose;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.EnumSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Unit tests for the model classes and the item / luggage factories.
 */
class TripTest {

    private Trip trip;
    private PackableItem shirt;

    @BeforeEach
    void setUp() {
        Destination destination = new Destination("XX", "Testland", List.of(Season.SPRING), List.of(),
                List.of(ItemTag.PROHIBITED_FOOD), "No meat.", "Bring a map.");
        trip = new Trip(destination, Season.SPRING, TripPurpose.TOURISM, 3);
        trip.addLuggage(PersonalItem.createDefault(1));
        trip.addLuggage(CarryOn.createDefault(1));
        trip.addLuggage(CheckedBag.createDefault(1));
        shirt = new PackableItem("Shirt", "Clothing", 0.25, 1.0, 0, EnumSet.noneOf(ItemTag.class));
        trip.addUnpackedItem(shirt);
    }

    @Test
    void moveItemPutsItemInTargetBagOnly() {
        trip.moveItem(shirt.getId(), "carryon-1");

        assertTrue(trip.getUnpackedItems().isEmpty());
        assertTrue(trip.findLuggageById("carryon-1").orElseThrow().findItemById(shirt.getId()).isPresent());

        trip.moveItem(shirt.getId(), Trip.UNPACKED_ID);
        assertEquals(1, trip.getUnpackedItems().size());
    }

    @Test
    void moveToUnknownBagFailsWithoutLosingTheItem() {
        assertThrows(IllegalArgumentException.class, () -> trip.moveItem(shirt.getId(), "no-such-bag"));
        assertTrue(trip.findItem(shirt.getId()).isPresent(), "The item must still be in the trip.");
    }

    @Test
    void duplicateBagIdsAreRejected() {
        assertThrows(IllegalArgumentException.class, () -> trip.addLuggage(CarryOn.createDefault(1)));
    }

    @Test
    void newBagsTakeTheSmallestFreeNumber() {
        assertEquals("carryon-2", trip.addNewLuggage("CARRY_ON").getId());
        assertEquals("carryon-3", trip.addNewLuggage("CARRY_ON").getId());
        trip.removeLuggage("carryon-2");
        assertEquals("carryon-2", trip.addNewLuggage("CARRY_ON").getId());
    }

    @Test
    void removingABagReturnsItsItemsToTheToPackList() {
        trip.moveItem(shirt.getId(), "checked-1");
        trip.removeLuggage("checked-1");

        assertTrue(trip.getUnpackedItems().contains(shirt));
        assertTrue(trip.findLuggageById("checked-1").isEmpty());
    }

    @Test
    void tripDurationMustBeWithinLimits() {
        Destination d = trip.getDestination();
        assertThrows(IllegalArgumentException.class, () -> new Trip(d, Season.SPRING, TripPurpose.TOURISM, 0));
        assertThrows(IllegalArgumentException.class, () -> new Trip(d, Season.SPRING, TripPurpose.TOURISM, 61));
    }

    @Test
    void capacityStatusFollowsTheFillPercentage() {
        Luggage personal = trip.findLuggageById("personal-1").orElseThrow();
        PackableItem tent = new PackableItem("Tent", "Outdoor", 2.0, 14.0, 0, Set.of());
        personal.addItem(tent);
        assertEquals(CapacityStatus.TIGHT, personal.getCapacityStatus(), "14 L of 16 L is 87.5%.");

        tent.setVolumeL(20.0);
        assertEquals(CapacityStatus.OVERFLOW, personal.getCapacityStatus());
        assertTrue(personal.isOverflowing());
        assertEquals(2.7, personal.getTotalWeightKg(), "Empty bag 0.7 kg + 2 kg tent.");
    }

    @Test
    void itemFactoryPicksTheSubclassFromTheItemType() {
        PackableItem bank = PackableItemFactory.create("BATTERY", "Power Bank", "Tech", 0.4, 0.5, 0, 20000, Set.of());
        assertInstanceOf(BatteryItem.class, bank);
        assertTrue(bank.hasTag(ItemTag.LITHIUM_BATTERY));
        assertEquals(20000, bank.getBatteryMah());

        assertInstanceOf(LiquidItem.class, PackableItemFactory.create("LIQUID", "Shampoo", "Toiletries", 0.3, 0.3, 150, 0, Set.of()));
        assertTrue(PackableItemFactory.create("FOOD", "Jerky", null, 0.2, 0.4, 0, 0, Set.of()).hasTag(ItemTag.PROHIBITED_FOOD));
        // A plain item has no battery to resize
        assertThrows(IllegalArgumentException.class, () -> shirt.setBatteryMah(1000));
    }
}
