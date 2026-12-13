package com.packwise;

import com.packwise.model.ItemTag;
import com.packwise.model.PackableItemFactory;
import com.packwise.model.Luggage;
import com.packwise.model.PackableItem;
import com.packwise.model.Season;
import com.packwise.model.Trip;
import com.packwise.model.TripMemento;
import com.packwise.model.TripPurpose;
import com.packwise.policy.AirlinePolicy;
import com.packwise.policy.AirlinePolicyProvider;
import com.packwise.policy.PremiumAirlinePolicy;
import com.packwise.service.DataRepository;
import com.packwise.service.PackingStrategyFactory;
import com.packwise.service.TripHistory;
import com.packwise.service.TripSession;
import com.packwise.web.dto.StateResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.EnumSet;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Memento (Trip = Originator, TripMemento = Memento, TripHistory = Caretaker) and dependency injection.
 */
class UndoTest {

    private TestFixture app;
    private TripSession session;

    @BeforeEach
    void setUp() {
        app = new TestFixture();
        session = app.session;
        session.createTrip("JP", Season.SPRING, TripPurpose.TOURISM, 3, "PREMIUM");
    }

    private Trip trip() {
        return session.getCurrentTrip();
    }

    @Test
    void tripRestoresItselfFromItsMemento() {
        PackableItem first = trip().getUnpackedItems().get(0);
        TripMemento memento = trip().createMemento();

        trip().moveItem(first.getId(), "carryon-1");
        trip().addNewLuggage("CARRY_ON");
        trip().restore(memento);

        assertEquals(3, trip().getLuggageContainers().size());
        assertTrue(trip().findLuggageById("carryon-1").orElseThrow().getItems().isEmpty());
        assertEquals(first.getId(), trip().getUnpackedItems().get(0).getId());
    }

    @Test
    void mementoIsNotChangedByLaterEdits() {
        PackableItem first = trip().getUnpackedItems().get(0);
        double originalWeight = first.getWeightKg();
        TripMemento memento = trip().createMemento();

        session.updateItemSizing(first.getId(), 9.0, 9.0, null, null);
        trip().restore(memento);

        assertEquals(originalWeight, trip().findItem(first.getId()).orElseThrow().getWeightKg());
        // Restoring twice from the same memento still works (it hands out fresh copies)
        session.updateItemSizing(first.getId(), 7.0, 7.0, null, null);
        trip().restore(memento);
        assertEquals(originalWeight, trip().findItem(first.getId()).orElseThrow().getWeightKg());
    }

    @Test
    void undoReversesEachKindOfChangeInOrder() {
        int unpackedAtStart = trip().getUnpackedItems().size();
        PackableItem tent = session.addCustomItem("Tent", "Outdoor", 2.0, 12.0, 0,
                EnumSet.noneOf(ItemTag.class), "UNPACKED");
        session.moveItem(tent.getId(), "checked-1");
        session.updateItemSizing(tent.getId(), 3.0, 14.0, null, null);
        session.removeLuggage("checked-1");

        session.undo(); // bag back, tent still inside it
        assertTrue(trip().findLuggageById("checked-1").orElseThrow().findItemById(tent.getId()).isPresent());
        session.undo(); // size back
        assertEquals(2.0, trip().findItem(tent.getId()).orElseThrow().getWeightKg());
        session.undo(); // back in "To pack"
        assertTrue(trip().getUnpackedItems().stream().anyMatch(i -> i.getId().equals(tent.getId())));
        session.undo(); // never added
        assertTrue(trip().findItem(tent.getId()).isEmpty());
        assertEquals(unpackedAtStart, trip().getUnpackedItems().size());
        assertFalse(session.canUndo());
    }

    @Test
    void undoNotifiesObserversSoChecksAreRecalculated() {
        PackableItem passport = trip().getUnpackedItems().stream()
                .filter(i -> i.hasTag(ItemTag.TRAVEL_DOCUMENT)).findFirst().orElseThrow();
        session.moveItem(passport.getId(), "checked-1");
        assertTrue(app.allFindings().stream().anyMatch(f -> "checked-1".equals(f.getBagId())));

        session.undo();

        assertFalse(app.allFindings().stream().anyMatch(f -> "checked-1".equals(f.getBagId())));
    }

    @Test
    void failedChangesAreNotRecorded() {
        assertThrows(IllegalArgumentException.class, () -> session.moveItem("no-such-item", "carryon-1"));
        assertThrows(IllegalArgumentException.class, () -> session.removeLuggage("no-such-bag"));
        assertFalse(session.canUndo());
        assertThrows(IllegalStateException.class, () -> session.undo());
    }

    @Test
    void aNewTripStartsWithAnEmptyHistory() {
        session.addExtraLuggage("CARRY_ON");
        assertTrue(session.canUndo());

        session.createTrip("UK", Season.FALL, TripPurpose.BUSINESS, 2, "NORMAL");

        assertFalse(session.canUndo());
    }

    @Test
    void historyKeepsOnlyTheMostRecentSteps() {
        TripHistory history = new TripHistory(2);
        TripMemento a = trip().createMemento();
        TripMemento b = trip().createMemento();
        TripMemento c = trip().createMemento();
        history.save(a);
        history.save(b);
        history.save(c);

        assertEquals(c, history.undo().orElseThrow());
        assertEquals(b, history.undo().orElseThrow());
        assertTrue(history.undo().isEmpty(), "The oldest step was dropped.");
    }

    @Test
    void canUndoReachesTheGui() {
        StateResponse fresh = app.controller.getState();
        assertFalse(fresh.trip().canUndo());

        session.addExtraLuggage("PERSONAL_ITEM");
        StateResponse after = app.controller.undo();

        assertEquals(3, after.trip().luggageContainers().size());
        assertFalse(after.trip().canUndo());
    }

    @Test
    void tripSessionWorksWithAnyAirlinePolicyProvider() {
        // Dependency Inversion: a different provider can be plugged in without changing TripSession
        AirlinePolicy premium = new PremiumAirlinePolicy();
        AirlinePolicyProvider alwaysPremium = new AirlinePolicyProvider() {
            @Override
            public AirlinePolicy fromCode(String tierCode) {
                return premium;
            }

            @Override
            public List<AirlinePolicy> getAllTiers() {
                return List.of(premium);
            }
        };
        TripSession custom = new TripSession(new DataRepository(), alwaysPremium,
                new PackingStrategyFactory(), new PackableItemFactory(), new TripHistory());

        Trip trip = custom.createTrip("JP", Season.WINTER, TripPurpose.BUSINESS, 3, "BUDGET");

        assertEquals(premium, trip.getAirlinePolicy());
        List<Luggage> bags = trip.getLuggageContainers();
        assertEquals(3, bags.size(), "Premium includes a personal item, a carry-on and a checked bag.");
    }
}
