package com.packwise.web;

import com.packwise.model.ItemFactory;
import com.packwise.model.PackableItemFactory;
import com.packwise.model.Season;
import com.packwise.model.TripPurpose;
import com.packwise.persistence.JsonFileTripStore;
import com.packwise.persistence.TripAutoSaver;
import com.packwise.persistence.TripSnapshot;
import com.packwise.persistence.TripStore;
import com.packwise.policy.AirlineLimitRule;
import com.packwise.policy.AirlinePolicyFactory;
import com.packwise.policy.AirlinePolicyProvider;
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
import io.javalin.Javalin;
import io.javalin.http.staticfiles.Location;

import java.nio.file.Path;
import java.util.List;
import java.util.Optional;

/**
 * Instantiable application object (composition root) that owns the PackWise object graph
 * and manages the lifecycle of the local Javalin server.
 */
public class PackWiseApplication {
    private final int port;
    private final Path dataFile;
    private ApiController controller;
    private Javalin server;

    public PackWiseApplication(int port, Path dataFile) {
        this.port = port;
        this.dataFile = dataFile;
    }

    /** Creates and wires all domain, policy, persistence, and web objects. */
    public ApiController build() {
        CatalogRepository catalog = new DataRepository();
        AirlinePolicyProvider airlinePolicies = new AirlinePolicyFactory();
        ItemFactory itemFactory = new PackableItemFactory();
        TripStore tripStore = new JsonFileTripStore(dataFile);
        TripSession session = new TripSession(catalog, airlinePolicies, new PackingStrategyFactory(), itemFactory,
                new TripHistory());

        CapacityObserver capacityObserver = new CapacityObserver();
        ComplianceObserver complianceObserver = new ComplianceObserver(List.of(
                new AirlineLimitRule(),
                new SecurityRule(),
                new CustomsProhibitionRule(),
                new TravelDocumentRule()
        ));
        LuggageRecommender luggageRecommender = new LuggageRecommender();
        TravelTipsGenerator tipsGenerator = new TravelTipsGenerator();

        session.registerObserver(capacityObserver);
        session.registerObserver(complianceObserver);
        session.registerObserver(luggageRecommender);
        session.registerObserver(tipsGenerator);
        session.registerObserver(new TripAutoSaver(tripStore));

        openSavedOrDefaultTrip(session, catalog, airlinePolicies, itemFactory, tripStore);

        List<FindingProvider> findingProviders = List.of(capacityObserver, complianceObserver);
        ResponsePresenter presenter = new ResponsePresenter(
                session, catalog, airlinePolicies, findingProviders, luggageRecommender, tipsGenerator);
        ReadinessChecker readinessChecker = new ReadinessChecker(findingProviders);

        this.controller = new ApiController(session, presenter, readinessChecker);
        return this.controller;
    }

    /** Builds the application if needed and starts the local Javalin server. */
    public void start() {
        if (controller == null) {
            build();
        }
        server = Javalin.create(config -> config.staticFiles.add("/public", Location.CLASSPATH));
        controller.registerRoutes(server);
        server.start(port);
        System.out.println("PackWise is running! Open http://localhost:" + port + " in your browser.");
        System.out.println("Your trip is saved to " + dataFile);
    }

    public void stop() {
        if (server != null) {
            server.stop();
        }
    }

    public ApiController getController() {
        return controller;
    }

    private void openSavedOrDefaultTrip(TripSession session, CatalogRepository catalog,
                                        AirlinePolicyProvider airlinePolicies, ItemFactory itemFactory,
                                        TripStore tripStore) {
        try {
            Optional<TripSnapshot> saved = tripStore.load();
            if (saved.isPresent()) {
                session.openTrip(saved.get().toTrip(catalog, airlinePolicies, itemFactory));
                System.out.println("PackWise: reopened your saved trip.");
                return;
            }
        } catch (RuntimeException e) {
            System.err.println("PackWise: could not reopen the saved trip (" + e.getMessage() + "). Starting a new one.");
        }
        session.createTrip("JP", Season.WINTER, TripPurpose.BUSINESS, 5, "NORMAL");
    }
}
