package com.packwise;

import com.packwise.model.ItemTag;
import com.packwise.model.Luggage;
import com.packwise.model.PackableItem;
import com.packwise.model.Season;
import com.packwise.model.TripPurpose;
import com.packwise.model.CapacityStatus;
import com.packwise.policy.ComplianceFinding;
import com.packwise.policy.ComplianceSeverity;
import com.packwise.policy.TravelDocumentRule;
import com.packwise.service.ReadinessReport;
import com.packwise.service.TripSession;
import com.packwise.web.dto.TripView;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.EnumSet;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Use-case level tests: each test drives TripSession the way the GUI does and checks
 * what the observers report back.
 */
class PackWiseTest {

    private TestFixture app;
    private TripSession session;

    @BeforeEach
    void setUp() {
        app = new TestFixture();
        session = app.session;
    }

    @Test
    void starterListGeneratesItemsForTripContext() {
        session.createTrip("JP", Season.WINTER, TripPurpose.BUSINESS, 5, "NORMAL");
        List<PackableItem> unpacked = session.getCurrentTrip().getUnpackedItems();

        assertFalse(unpacked.isEmpty(), "Starter packing list should not be empty.");
        assertTrue(unpacked.stream().anyMatch(i -> i.getName().contains("Winter Coat") && i.isRecommended()),
                "Winter coat should be tagged RECOMMENDED on a winter trip.");
        assertTrue(unpacked.stream().anyMatch(i -> i.getName().contains("Laptop") && i.isRecommended()),
                "Laptop should be tagged RECOMMENDED on a business trip.");
        assertTrue(unpacked.stream().anyMatch(i -> i.getName().contains("Swimwear") && !i.isRecommended()),
                "Non-matching catalog items (like Swimwear in winter) should still appear without RECOMMENDED tag.");
    }

    @Test
    void overpackingPersonalItemTriggersOverflowAlert() {
        session.createTrip("US", Season.SUMMER, TripPurpose.TOURISM, 3, "NORMAL");
        PackableItem bulky = session.addCustomItem("Bulky Gear", "Custom", 3.0, 20.0, 0,
                EnumSet.noneOf(ItemTag.class), "personal-1");

        Luggage personal = session.getCurrentTrip().findLuggageById("personal-1").orElseThrow();
        assertTrue(personal.isOverflowing());
        assertEquals(CapacityStatus.OVERFLOW, personal.getCapacityStatus());

        assertTrue(app.allFindings().stream()
                .anyMatch(f -> f.getCategory().contains("Overflow") && "personal-1".equals(f.getBagId())));

        // Resizing the item down should clear the overflow
        session.updateItemSizing(bulky.getId(), 2.0, 10.0, 0);
        assertFalse(personal.isOverflowing());
        assertFalse(app.allFindings().stream().anyMatch(f -> f.getCategory().contains("Overflow")));
    }

    @Test
    void securityRuleFlagsOver100mlLiquidInCabinAndLithiumBatteryInChecked() {
        session.createTrip("UK", Season.FALL, TripPurpose.TOURISM, 4, "PREMIUM");

        PackableItem cologne = session.addCustomItem("Cologne 150ml", "Toiletries", 0.3, 0.3, 150,
                EnumSet.of(ItemTag.LIQUID), "carryon-1");
        PackableItem battery = session.addCustomItem("Spare Power Bank", "Tech", 0.4, 0.5, 0,
                EnumSet.of(ItemTag.LITHIUM_BATTERY), "checked-1");

        List<ComplianceFinding> findings = app.allFindings();
        assertTrue(findings.stream().anyMatch(f -> f.getSeverity() == ComplianceSeverity.ERROR
                && f.getCategory().contains("Liquids")));
        assertTrue(findings.stream().anyMatch(f -> f.getSeverity() == ComplianceSeverity.ERROR
                && f.getCategory().contains("Lithium Battery")));

        // Swapping them into the right bags resolves both security errors
        session.moveItem(cologne.getId(), "checked-1");
        session.moveItem(battery.getId(), "carryon-1");

        List<ComplianceFinding> afterSwap = app.allFindings();
        assertFalse(afterSwap.stream().anyMatch(f -> f.getCategory().contains("Liquids")));
        assertFalse(afterSwap.stream().anyMatch(f -> f.getCategory().contains("Lithium Battery")));
    }

    @Test
    void customsRuleProhibitsMeatEnteringJapan() {
        session.createTrip("JP", Season.SPRING, TripPurpose.TOURISM, 5, "PREMIUM");
        // The FOOD item type tags the item as restricted food on its own
        session.addCustomItem("FOOD", "Beef Jerky", "Food", 0.2, 0.4, 0, 0,
                EnumSet.noneOf(ItemTag.class), "checked-1");

        assertTrue(app.allFindings().stream()
                .anyMatch(f -> f.getSeverity() == ComplianceSeverity.PROHIBITED
                        && f.getCategory().contains("Japan")));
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
        assertFalse(app.allFindings().stream().anyMatch(f -> f.getCategory().equals("Extra Luggage Warning")), tier);
    }

    @Test
    void addingExtraLuggageTriggersAlwaysOnWarningEvenWhenEmpty() {
        session.createTrip("US", Season.SUMMER, TripPurpose.TOURISM, 3, "BUDGET");

        // An empty carry-on on a Budget ticket is already above the allowance
        Luggage extra = session.addExtraLuggage("CARRY_ON");
        assertEquals("carryon-1", extra.getId());
        assertTrue(session.getCurrentTrip().exceedsBaggageAllowance());
        assertTrue(app.allFindings().stream()
                .anyMatch(f -> f.getSeverity() == ComplianceSeverity.WARNING
                        && f.getCategory().equals("Extra Luggage Warning")
                        && f.getMessage().contains("Budget Airline")
                        && f.getMessage().contains("Carry-Ons: 1/0")));

        // Removing the extra bag clears the warning
        session.removeLuggage(extra.getId());
        assertFalse(session.getCurrentTrip().exceedsBaggageAllowance());
        assertFalse(app.allFindings().stream().anyMatch(f -> f.getCategory().equals("Extra Luggage Warning")));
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
    void batteryOver27000MahIsProhibitedAndSeasonalTipsAppear() {
        session.createTrip("JP", Season.WINTER, TripPurpose.BUSINESS, 5, "NORMAL");
        PackableItem bank = session.addCustomItem("BATTERY", "Oversized Power Bank", "Battery", 0.8, 0.7, 0, 30000,
                EnumSet.noneOf(ItemTag.class), "carryon-1");

        assertTrue(app.allFindings().stream()
                .anyMatch(f -> f.getSeverity() == ComplianceSeverity.PROHIBITED
                        && f.getMessage().contains("27,000 mAh")));
        List<String> tips = app.tipsGenerator.getTips();
        assertTrue(tips.stream().anyMatch(t -> t.contains("In the winter, pack dense")));
        assertTrue(tips.stream().anyMatch(t -> t.startsWith("Power banks must be under 27,000 mAh")));

        // Resizing the battery below the limit clears the finding
        session.updateItemSizing(bank.getId(), 0.8, 0.7, null, 20000);
        assertFalse(app.allFindings().stream().anyMatch(f -> f.getMessage().contains("27,000 mAh")));
    }

    @Test
    void airlineWeightLimitComesFromTheBagsOwnAllowance() {
        session.createTrip("US", Season.SUMMER, TripPurpose.TOURISM, 3, "BUDGET");
        // Budget personal item limit is 7 kg; backpack itself weighs 0.7 kg
        session.addCustomItem("Heavy Books", "Custom", 6.5, 4.0, 0,
                EnumSet.noneOf(ItemTag.class), "personal-1");

        assertTrue(app.allFindings().stream()
                .anyMatch(f -> f.getCategory().equals("Airline Weight") && "personal-1".equals(f.getBagId())));
    }

    @Test
    void removingAnItemDeletesItFromTheTrip() {
        session.createTrip("UK", Season.SPRING, TripPurpose.BUSINESS, 2, "NORMAL");
        PackableItem item = session.addCustomItem("Scarf", "Clothing", 0.2, 0.5, 0,
                EnumSet.noneOf(ItemTag.class), "carryon-1");

        session.removeItem(item.getId());

        assertTrue(session.getCurrentTrip().findItem(item.getId()).isEmpty());
    }

    @Test
    void luggageRecommenderSuggestsWaterproofBagAndPurposeFeatureForOutdoorTrips() {
        session.createTrip("AU", Season.SUMMER, TripPurpose.OUTDOOR, 4, "NORMAL");

        List<String> features = app.luggageRecommender.getRecommendedFeatures();
        assertTrue(features.stream().anyMatch(f -> f.contains("Waterproof")));
        assertTrue(features.contains(TripPurpose.OUTDOOR.getLuggageFeature().orElseThrow()));
    }

    @Test
    void luggageRecommenderSizesBagToPackingList() {
        session.createTrip("UK", Season.SUMMER, TripPurpose.TOURISM, 1, "NORMAL");
        session.addCustomItem("Huge Duffel Contents", "Custom", 5.0, 40.0, 0,
                EnumSet.noneOf(ItemTag.class), "UNPACKED");

        assertTrue(app.luggageRecommender.getRecommendedBagType().startsWith("Checked Suitcase"));
    }

    @Test
    void tipsGeneratorAddsFragileAndCustomsTips() {
        session.createTrip("JP", Season.WINTER, TripPurpose.BUSINESS, 3, "PREMIUM");
        session.addCustomItem("Glass Vase", "Gift", 1.0, 2.0, 0, EnumSet.of(ItemTag.FRAGILE), "checked-1");

        List<String> tips = app.tipsGenerator.getTips();
        assertTrue(tips.stream().anyMatch(t -> t.contains("fragile")));
        assertTrue(tips.stream().anyMatch(t -> t.startsWith("No meat products allowed without declaration (Japan)")));
    }

    // ---------- Travel documents & departure readiness ----------

    private PackableItem cataloguePassport() {
        return session.getCurrentTrip().getUnpackedItems().stream()
                .filter(i -> i.hasTag(ItemTag.TRAVEL_DOCUMENT)).findFirst().orElseThrow();
    }

    private ReadinessReport readiness() {
        return app.readinessChecker.evaluate(session.getCurrentTrip());
    }

    @Test
    void unpackedPassportIsAWarningWhilePackingButBlocksDeparture() {
        session.createTrip("JP", Season.SPRING, TripPurpose.TOURISM, 3, "NORMAL");
        session.moveItem(session.getCurrentTrip().getUnpackedItems().get(1).getId(), "carryon-1");

        assertTrue(app.allFindings().stream().anyMatch(f -> f.getCategory().equals(TravelDocumentRule.CATEGORY)
                && f.getSeverity() == ComplianceSeverity.WARNING && f.isDepartureBlocker()));
        ReadinessReport report = readiness();
        assertFalse(report.ready());
        assertEquals(1L, report.blockers().stream().filter(b -> b.contains("Passport")).count(),
                "The passport is reported once, as a blocker.");
        assertTrue(report.warnings().stream().noneMatch(w -> w.contains("Passport")));
    }

    @Test
    void passportInCheckedBagIsAnErrorAndBlocksDeparture() {
        session.createTrip("JP", Season.SPRING, TripPurpose.TOURISM, 3, "PREMIUM");
        PackableItem passport = cataloguePassport();
        session.moveItem(passport.getId(), "checked-1");

        assertTrue(app.allFindings().stream().anyMatch(f -> f.getSeverity() == ComplianceSeverity.ERROR
                && f.getCategory().equals(TravelDocumentRule.CATEGORY) && "checked-1".equals(f.getBagId())));
        assertFalse(readiness().ready());

        session.moveItem(passport.getId(), "personal-1");
        assertTrue(readiness().ready(), "Passport in a cabin bag and nothing else wrong: ready to go.");
    }

    @Test
    void travelerAddedDocumentCountsAsThePassport() {
        session.createTrip("JP", Season.SPRING, TripPurpose.TOURISM, 3, "NORMAL");
        session.removeItem(cataloguePassport().getId());
        assertTrue(app.allFindings().stream().anyMatch(f -> f.getSeverity() == ComplianceSeverity.ERROR
                && f.getCategory().equals(TravelDocumentRule.CATEGORY)), "No passport at all is an error.");

        PackableItem myPassport = session.addCustomItem("DOCUMENT", "My Passport", null, 0.1, 0.2, 0, 0,
                EnumSet.noneOf(ItemTag.class), "personal-1");

        assertTrue(myPassport.hasTag(ItemTag.TRAVEL_DOCUMENT));
        assertTrue(app.allFindings().stream().noneMatch(f -> f.getCategory().equals(TravelDocumentRule.CATEGORY)));
        assertTrue(readiness().ready());
    }

    @Test
    void anItemNamedPassportIsNotATravelDocumentUnlessTaggedSo() {
        session.createTrip("JP", Season.SPRING, TripPurpose.TOURISM, 3, "NORMAL");
        session.addCustomItem("Passport Holder Wallet", "Accessories", 0.1, 0.2, 0,
                EnumSet.noneOf(ItemTag.class), "personal-1");

        assertFalse(readiness().ready(), "A wallet called 'Passport Holder' is not the passport itself.");
    }

    @Test
    void readinessCountsAreSuppliedByTheTrip() {
        session.createTrip("JP", Season.SPRING, TripPurpose.TOURISM, 3, "NORMAL");
        ReadinessReport before = readiness();
        assertEquals(0, before.packedItemCount());
        assertTrue(before.blockers().contains("No items have been packed into your luggage yet."));
        assertEquals(session.getCurrentTrip().getUnpackedRecommendedCount(), before.unpackedItemCount());

        session.moveItem(cataloguePassport().getId(), "personal-1");
        ReadinessReport after = readiness();
        assertEquals(1, after.packedItemCount());
        assertEquals(before.unpackedItemCount() - 1, after.unpackedItemCount());
    }

    // ---------- Planned items drive the luggage advice ----------

    @Test
    void travelerAddedItemsOfAnyTypeCountTowardTheRecommendedBag() {
        session.createTrip("UK", Season.SUMMER, TripPurpose.TOURISM, 1, "NORMAL");
        double before = session.getCurrentTrip().getPlannedVolumeL();

        PackableItem shampoo = session.addCustomItem("LIQUID", "Big Shampoo", "Liquid", 1.0, 25.0, 500, 0,
                EnumSet.noneOf(ItemTag.class), "UNPACKED");

        assertTrue(shampoo.isPlanned() && !shampoo.isRecommended());
        assertEquals(before + 25.0, session.getCurrentTrip().getPlannedVolumeL(), 0.001);
        assertTrue(app.luggageRecommender.getRecommendedBagType().startsWith("Checked Suitcase"));
    }

    @Test
    void optionalCatalogItemsAreNotPlannedUntilPacked() {
        session.createTrip("JP", Season.WINTER, TripPurpose.BUSINESS, 5, "NORMAL");
        PackableItem swimwear = session.getCurrentTrip().getUnpackedItems().stream()
                .filter(i -> i.getName().contains("Swimwear")).findFirst().orElseThrow();
        double before = session.getCurrentTrip().getPlannedVolumeL();
        assertFalse(swimwear.isPlanned());

        session.moveItem(swimwear.getId(), "carryon-1");

        assertEquals(before + swimwear.getVolumeL(), session.getCurrentTrip().getPlannedVolumeL(), 0.001);
    }

    // ---------- One meaning of "your packing list" everywhere ----------

    @Test
    void tipsBadgeAndAdvisorAllUseThePlannedItems() {
        session.createTrip("JP", Season.WINTER, TripPurpose.BUSINESS, 5, "NORMAL");
        double planned = session.getCurrentTrip().getPlannedVolumeL();
        double everything = session.getCurrentTrip().getAllItems().stream()
                .mapToDouble(PackableItem::getVolumeL).sum();
        assertTrue(planned < everything, "Optional catalog suggestions are not part of the plan.");

        String backpackTip = app.tipsGenerator.getTips().stream()
                .filter(t -> t.startsWith("A 16L personal backpack")).findFirst().orElseThrow();
        assertTrue(backpackTip.contains(String.format("%.1f L", planned)), backpackTip);

        TripView view = app.controller.getState().trip();
        assertEquals(planned, view.plannedVolumeL(), 0.001);
        assertEquals(session.getCurrentTrip().getPlannedWeightKg(), view.plannedWeightKg(), 0.001);
    }

    @Test
    void packingAnOptionalSuggestionAddsItToThePlan() {
        session.createTrip("JP", Season.WINTER, TripPurpose.BUSINESS, 5, "NORMAL");
        PackableItem optional = session.getCurrentTrip().getUnpackedItems().stream()
                .filter(i -> !i.isPlanned()).findFirst().orElseThrow();
        double before = session.getCurrentTrip().getPlannedWeightKg();

        session.moveItem(optional.getId(), "carryon-1");

        assertEquals(before + optional.getWeightKg(), session.getCurrentTrip().getPlannedWeightKg(), 0.001);
    }

    @Test
    void optionalSuggestionsDoNotTriggerFragileOrBatteryAdvice() {
        session.createTrip("AU", Season.SUMMER, TripPurpose.OUTDOOR, 4, "NORMAL");
        // Remove every planned fragile or battery item; optional ones (laptop, tablet, ...) stay on the list
        session.getCurrentTrip().getUnpackedItems().stream()
                .filter(i -> i.isPlanned() && (i.hasTag(ItemTag.FRAGILE) || i.hasTag(ItemTag.LITHIUM_BATTERY)))
                .map(PackableItem::getId).toList()
                .forEach(session::removeItem);
        assertTrue(session.getCurrentTrip().getUnpackedItems().stream().anyMatch(i -> i.hasTag(ItemTag.FRAGILE)),
                "Optional fragile suggestions are still on the list.");

        assertTrue(app.tipsGenerator.getTips().stream().noneMatch(t -> t.contains("fragile")));
        assertTrue(app.tipsGenerator.getTips().stream().noneMatch(t -> t.startsWith("Power banks")));
        assertFalse(app.luggageRecommender.getRecommendedFeatures().contains("Hard-Shell / Padded Protection"));
        assertFalse(app.luggageRecommender.getRecommendedFeatures().contains("Quick-Access Cabin Tech Pocket"));

        // Packing an optional fragile item makes it part of the plan, so the advice comes back
        PackableItem laptop = session.getCurrentTrip().getUnpackedItems().stream()
                .filter(i -> i.getName().startsWith("Laptop")).findFirst().orElseThrow();
        session.moveItem(laptop.getId(), "carryon-1");
        assertTrue(app.tipsGenerator.getTips().stream().anyMatch(t -> t.startsWith("You are bringing fragile items")));
        assertTrue(app.luggageRecommender.getRecommendedFeatures().contains("Hard-Shell / Padded Protection"));
        assertTrue(app.luggageRecommender.getRecommendedFeatures().contains("Quick-Access Cabin Tech Pocket"));
    }
}
