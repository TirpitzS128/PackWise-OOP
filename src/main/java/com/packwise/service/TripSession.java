package com.packwise.service;

import com.packwise.model.CarryOn;
import com.packwise.model.CheckedBag;
import com.packwise.model.Destination;
import com.packwise.model.ItemFactory;
import com.packwise.model.ItemSize;
import com.packwise.model.ItemTag;
import com.packwise.model.Luggage;
import com.packwise.model.PackableItem;
import com.packwise.model.PersonalItem;
import com.packwise.model.Season;
import com.packwise.model.Trip;
import com.packwise.model.TripMemento;
import com.packwise.model.TripPurpose;
import com.packwise.policy.AirlinePolicy;
import com.packwise.policy.AirlinePolicyProvider;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.function.Supplier;

/**
 * Facade over the packing subsystem, Subject in the Observer pattern, and the place where
 * Memento snapshots are taken for undo.
 *
 * Facade: callers (ApiController, tests) make one simple call such as createTrip() or moveItem();
 * TripSession hides the many objects involved (catalog, factories, Trip, Luggage, PackingStrategy,
 * history, observers).
 *
 * Observer: after every change it notifies all registered TripObservers.
 *
 * Memento: before every change to the trip's contents it asks the Trip (Originator) for a
 * TripMemento and gives it to the TripHistory (Caretaker); undo() restores the last one.
 *
 * Dependency Inversion: it depends only on abstractions (CatalogRepository, AirlinePolicyProvider,
 * PackingStrategyProvider, ItemFactory, TripObserver), all passed in by PackWiseApplication.
 */
public class TripSession {
    private final CatalogRepository catalog;
    private final AirlinePolicyProvider airlinePolicies;
    private final PackingStrategyProvider packingStrategies;
    private final ItemFactory itemFactory;
    private final TripHistory history;
    private final List<TripObserver> observers = new ArrayList<>();
    private Trip currentTrip;

    public TripSession(CatalogRepository catalog, AirlinePolicyProvider airlinePolicies,
                       PackingStrategyProvider packingStrategies, ItemFactory itemFactory, TripHistory history) {
        if (catalog == null || airlinePolicies == null || packingStrategies == null || itemFactory == null
                || history == null) {
            throw new IllegalArgumentException(
                    "TripSession needs a catalog, policies, strategies, an item factory and a history.");
        }
        this.catalog = catalog;
        this.airlinePolicies = airlinePolicies;
        this.packingStrategies = packingStrategies;
        this.itemFactory = itemFactory;
        this.history = history;
    }

    public void registerObserver(TripObserver observer) {
        if (observer == null) {
            throw new IllegalArgumentException("Observer cannot be null.");
        }
        observers.add(observer);
        if (currentTrip != null) {
            observer.onTripUpdated(currentTrip);
        }
    }

    public void removeObserver(TripObserver observer) {
        observers.remove(observer);
    }

    public Trip createTrip(String destinationCode, Season season, TripPurpose purpose,
                           int durationDays, String airlineTierCode) {
        Destination destination = catalog.findDestinationByCode(destinationCode)
                .orElseThrow(() -> new IllegalArgumentException("Unknown destination: " + destinationCode));
        AirlinePolicy policy = airlinePolicies.fromCode(airlineTierCode);

        Trip trip = new Trip(destination, season, purpose, durationDays, policy);
        // Start with exactly the bags the airline tier includes
        addBags(trip, PersonalItem.CATEGORY, policy.getPersonalItemAllowance().getMaxCount());
        addBags(trip, CarryOn.CATEGORY, policy.getCarryOnAllowance().getMaxCount());
        addBags(trip, CheckedBag.CATEGORY, policy.getCheckedBagAllowance().getMaxCount());

        PackingStrategy strategy = packingStrategies.forPurpose(purpose);
        List<PackableItem> starterItems = strategy.generateStarterList(
                destination, season, durationDays, catalog.getItemTemplates(), itemFactory);
        for (PackableItem item : starterItems) {
            trip.addUnpackedItem(item);
        }

        openTrip(trip);
        return trip;
    }

    /** Makes an existing trip (for example one loaded from disk) the active trip. Undo history starts fresh. */
    public void openTrip(Trip trip) {
        if (trip == null) {
            throw new IllegalArgumentException("Trip cannot be null.");
        }
        this.currentTrip = trip;
        history.clear();
        notifyObservers();
    }

    /** Adds a bag beyond the tier's allowance (e.g. a second carry-on); the extra-luggage warning turns on. */
    public Luggage addExtraLuggage(String category) {
        return change(() -> currentTrip.addNewLuggage(category));
    }

    /** Removes a bag; its items go back to the "To pack" list. */
    public void removeLuggage(String luggageId) {
        change(() -> currentTrip.removeLuggage(luggageId)
                .orElseThrow(() -> new IllegalArgumentException("Luggage not found: " + luggageId)));
    }

    /** Adds a general item; liquids and batteries are detected from liquidMl and the tags. */
    public PackableItem addCustomItem(String name, String category, double weightKg, double volumeL,
                                      int liquidMl, Set<ItemTag> tags, String targetContainerId) {
        return addCustomItem(null, name, category, weightKg, volumeL, liquidMl, 0, tags, targetContainerId);
    }

    /** Adds an item of the given type (GENERAL, LIQUID, BATTERY, FOOD or DOCUMENT). */
    public PackableItem addCustomItem(String itemType, String name, String category, double weightKg, double volumeL,
                                      int liquidMl, int batteryMah, Set<ItemTag> tags, String targetContainerId) {
        PackableItem item = itemFactory.create(itemType, name, category, weightKg, volumeL,
                liquidMl, batteryMah, tags);
        item.markAddedByTraveler();
        return change(() -> {
            currentTrip.addItem(item, targetContainerId);
            return item;
        });
    }

    public void updateItemSizing(String itemId, double weightKg, double volumeL, Integer liquidMl) {
        updateItemSizing(itemId, weightKg, volumeL, liquidMl, null);
    }

    /** Changes an item's size; liquidMl and batteryMah are optional (null keeps the current value). */
    public void updateItemSizing(String itemId, double weightKg, double volumeL, Integer liquidMl,
                                 Integer batteryMah) {
        ItemSize size = new ItemSize(weightKg, volumeL, liquidMl, batteryMah);
        change(() -> {
            PackableItem item = currentTrip.findItem(itemId)
                    .orElseThrow(() -> new IllegalArgumentException("Item not found: " + itemId));
            item.resize(size);
            return item;
        });
    }

    public void removeItem(String itemId) {
        change(() -> currentTrip.removeItem(itemId)
                .orElseThrow(() -> new IllegalArgumentException("Item not found: " + itemId)));
    }

    public void moveItem(String itemId, String targetContainerId) {
        change(() -> {
            currentTrip.moveItem(itemId, targetContainerId);
            return null;
        });
    }

    /** Undoes the last change to the trip's items or bags. */
    public void undo() {
        Trip trip = requireTrip();
        TripMemento previous = history.undo()
                .orElseThrow(() -> new IllegalStateException("Nothing to undo."));
        trip.restore(previous);
        notifyObservers();
    }

    public boolean canUndo() {
        return history.canUndo();
    }

    public Trip getCurrentTrip() {
        return currentTrip;
    }

    /**
     * Runs one change to the trip: snapshots the trip first, applies the change, then records the
     * snapshot for undo and notifies observers. A change that fails is not recorded.
     */
    private <T> T change(Supplier<T> action) {
        TripMemento before = requireTrip().createMemento();
        T result = action.get();
        history.save(before);
        notifyObservers();
        return result;
    }

    private void notifyObservers() {
        for (TripObserver observer : observers) {
            observer.onTripUpdated(currentTrip);
        }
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
