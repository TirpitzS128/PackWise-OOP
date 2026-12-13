package com.packwise;

import com.packwise.model.ItemFactory;
import com.packwise.model.PackableItemFactory;
import com.packwise.policy.AirlineLimitRule;
import com.packwise.policy.AirlinePolicyFactory;
import com.packwise.policy.ComplianceFinding;
import com.packwise.policy.CustomsProhibitionRule;
import com.packwise.policy.SecurityRule;
import com.packwise.policy.TravelDocumentRule;
import com.packwise.service.CapacityObserver;
import com.packwise.service.CatalogRepository;
import com.packwise.service.ComplianceObserver;
import com.packwise.service.DataRepository;
import com.packwise.service.FindingProvider;
import com.packwise.service.LuggageRecommender;
import com.packwise.service.PackingStrategyFactory;
import com.packwise.service.ReadinessChecker;
import com.packwise.service.TravelTipsGenerator;
import com.packwise.service.TripHistory;
import com.packwise.service.TripSession;
import com.packwise.web.ApiController;
import com.packwise.web.ResponsePresenter;

import java.util.ArrayList;
import java.util.List;

/**
 * Wires the same objects Main wires, without starting a web server.
 */
final class TestFixture {
    final CatalogRepository catalog = new DataRepository();
    final AirlinePolicyFactory airlinePolicies = new AirlinePolicyFactory();
    final ItemFactory itemFactory = new PackableItemFactory();
    final TripSession session = new TripSession(catalog, airlinePolicies, new PackingStrategyFactory(), itemFactory,
            new TripHistory());
    final CapacityObserver capacityObserver = new CapacityObserver();
    final ComplianceObserver complianceObserver = new ComplianceObserver(List.of(
            new AirlineLimitRule(), new SecurityRule(), new CustomsProhibitionRule(), new TravelDocumentRule()));
    final LuggageRecommender luggageRecommender = new LuggageRecommender();
    final TravelTipsGenerator tipsGenerator = new TravelTipsGenerator();
    final ReadinessChecker readinessChecker;
    final ApiController controller;

    TestFixture() {
        session.registerObserver(capacityObserver);
        session.registerObserver(complianceObserver);
        session.registerObserver(luggageRecommender);
        session.registerObserver(tipsGenerator);
        List<FindingProvider> providers = List.of(capacityObserver, complianceObserver);
        ResponsePresenter presenter = new ResponsePresenter(
                session, catalog, airlinePolicies, providers, luggageRecommender, tipsGenerator);
        readinessChecker = new ReadinessChecker(providers);
        controller = new ApiController(session, presenter, readinessChecker);
    }

    List<ComplianceFinding> allFindings() {
        List<ComplianceFinding> all = new ArrayList<>(capacityObserver.getLatestFindings());
        all.addAll(complianceObserver.getLatestFindings());
        return all;
    }
}
