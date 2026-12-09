package com.packwise;

import com.packwise.policy.AirlineLimitRule;
import com.packwise.policy.ComplianceFinding;
import com.packwise.policy.CustomsProhibitionRule;
import com.packwise.policy.SecurityRule;
import com.packwise.service.CapacityObserver;
import com.packwise.service.CatalogRepository;
import com.packwise.service.ComplianceObserver;
import com.packwise.service.DataRepository;
import com.packwise.service.LuggageRecommender;
import com.packwise.service.TravelTipsGenerator;
import com.packwise.service.TripSession;

import java.util.ArrayList;
import java.util.List;

/**
 * Wires a TripSession with every observer, the way the application will.
 */
final class TestFixture {
    final CatalogRepository catalog = new DataRepository();
    final TripSession session = new TripSession(catalog);
    final CapacityObserver capacityObserver = new CapacityObserver();
    final ComplianceObserver complianceObserver = new ComplianceObserver(List.of(
            new AirlineLimitRule(), new SecurityRule(), new CustomsProhibitionRule()));
    final LuggageRecommender luggageRecommender = new LuggageRecommender();
    final TravelTipsGenerator tipsGenerator = new TravelTipsGenerator();

    TestFixture() {
        session.registerObserver(capacityObserver);
        session.registerObserver(complianceObserver);
        session.registerObserver(luggageRecommender);
        session.registerObserver(tipsGenerator);
    }

    List<ComplianceFinding> allFindings() {
        List<ComplianceFinding> all = new ArrayList<>(capacityObserver.getLatestFindings());
        all.addAll(complianceObserver.getLatestFindings());
        return all;
    }
}
