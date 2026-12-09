package com.packwise.service;

import com.packwise.model.CarryOn;
import com.packwise.model.CheckedBag;
import com.packwise.model.Destination;
import com.packwise.model.ItemTag;
import com.packwise.model.Luggage;
import com.packwise.model.PackableItem;
import com.packwise.model.PackableItemFactory;
import com.packwise.model.PersonalItem;
import com.packwise.model.Season;
import com.packwise.model.Trip;
import com.packwise.model.TripPurpose;
import com.packwise.policy.AirlinePolicy;
import com.packwise.policy.AirlinePolicyFactory;

import java.util.List;
import java.util.Set;

/**
 * Facade over the packing subsystem.
 *
 * Callers (tests now, the web API later) make one simple call such as createTrip() or moveItem();
 * TripSession hides the many objects involved (CatalogRepository, AirlinePolicyFactory, Trip,
 * Luggage subclasses, PackableItemFactory, PackingStrategyFactory, PackingStrategy).
 *
 * It depends only on the CatalogRepository abstraction, not on where the data comes from
 * (Dependency Inversion).
 */
public class TripSession {
    private final CatalogRepository catalog;
    private Trip currentTrip;

    public TripSession(CatalogRepository catalog) {
        if (catalog == null) {
            throw new IllegalArgumentException("A catalog repository is required.");
        }
        this.catalog = catalog;
    }

    public Trip createTrip(String destinationCode, Season season, TripPurpose purpose,
                           int durationDays, String airlineTierCode) {
        Destination destination = catalog.findDestinationByCode(destinationCode)
                .orElseThrow(() -> new IllegalArgumentException("Unknown destination: " + destinationCode));
        AirlinePolicy policy = AirlinePolicyFactory.fromCode(airlineTierCode);

        Trip trip = new Trip(destination, season, purpose, durationDays, policy);
        // Start with exactly the bags the airline tier includes
        addBags(trip, PersonalItem.CATEGORY, policy.getPersonalItemAllowance().getMaxCount());
        addBags(trip, CarryOn.CATEGORY, policy.getCarryOnAllowance().getMaxCount());
        addBags(trip, CheckedBag.CATEGORY, policy.getCheckedBagAllowance().getMaxCount());

        PackingStrategy strategy = PackingStrategyFactory.forPurpose(purpose);
        List<PackableItem> starterItems = strategy.generateStarterList(
                destination, season, durationDays, catalog.getItemTemplates());
        for (PackableItem item : starterItems) {
            trip.addUnpackedItem(item);
        }

        this.currentTrip = trip;
        return trip;
    }

    /** Adds a bag beyond the tier's allowance (e.g. a second carry-on); the extra-luggage warning turns on. */
    public Luggage addExtraLuggage(String category) {
        Luggage bag = requireTrip().addNewLuggage(category);
        return bag;
    }

    /** Removes a bag; its items go back to the "To pack" list. */
    public void removeLuggage(String luggageId) {
        requireTrip().removeLuggage(luggageId)
                .orElseThrow(() -> new IllegalArgumentException("Luggage not found: " + luggageId));
    }

    /** Adds a general item; liquids and batteries are detected from liquidMl and the tags. */
    public PackableItem addCustomItem(String name, String category, double weightKg, double volumeL,
                                      int liquidMl, Set<ItemTag> tags, String targetContainerId) {
        return addCustomItem(null, name, category, weightKg, volumeL, liquidMl, 0, tags, targetContainerId);
    }

    /** Adds an item of the given type (GENERAL, LIQUID, BATTERY or FOOD). */
    public PackableItem addCustomItem(String itemType, String name, String category, double weightKg, double volumeL,
                                      int liquidMl, int batteryMah, Set<ItemTag> tags, String targetContainerId) {
        Trip trip = requireTrip();
        PackableItem item = PackableItemFactory.create(itemType, name, category, weightKg, volumeL,
                liquidMl, batteryMah, tags);
        trip.addItem(item, targetContainerId);
        return item;
    }

    public void updateItemSizing(String itemId, double weightKg, double volumeL, Integer liquidMl) {
        updateItemSizing(itemId, weightKg, volumeL, liquidMl, null);
    }

    /** Changes an item's size; liquidMl and batteryMah are optional (null keeps the current value). */
    public void updateItemSizing(String itemId, double weightKg, double volumeL, Integer liquidMl,
                                 Integer batteryMah) {
        PackableItem item = requireTrip().findItem(itemId)
                .orElseThrow(() -> new IllegalArgumentException("Item not found: " + itemId));
        item.setWeightKg(weightKg);
        item.setVolumeL(volumeL);
        if (liquidMl != null) {
            item.setLiquidMl(liquidMl);
        }
        if (batteryMah != null) {
            item.setBatteryMah(batteryMah);
        }
    }

    public void removeItem(String itemId) {
        requireTrip().removeItem(itemId)
                .orElseThrow(() -> new IllegalArgumentException("Item not found: " + itemId));
    }

    public void moveItem(String itemId, String targetContainerId) {
        requireTrip().moveItem(itemId, targetContainerId);
    }

    public Trip getCurrentTrip() {
        return currentTrip;
    }

    private static void addBags(Trip trip, String category, int count) {
        for (int i = 0; i < count; i++) {
            trip.addNewLuggage(category);
        }
    }

    private Trip requireTrip() {
        if (currentTrip == null) {
            throw new IllegalStateException("No trip has been created yet.");
        }
        return currentTrip;
    }
}
