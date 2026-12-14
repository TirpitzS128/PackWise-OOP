# PackWise — Object-Oriented Travel Packing & Compliance Assistant

* **Course:** Object-Oriented Programming Final Project — **Group 9** (`Shuo Cao sw6529`, `Jason Wang qw2343`, `Eric Wu ew2725`)
* **GitHub Repository:** [https://github.com/TirpitzS128/PackWise-OOP](https://github.com/TirpitzS128/PackWise-OOP)
* **Final Project Report (PDF & DOCX):** [`docs/PackWise_Final_Report.pdf`](docs/PackWise_Final_Report.pdf) · [`docs/PackWise_Final_Report.docx`](docs/PackWise_Final_Report.docx)

PackWise is a self-contained, locally run Object-Oriented Java application with a lightweight HTML/CSS/JS GUI. It generates context-aware starter packing lists, lets users pack items into separate luggage containers (`PersonalItem`, `CarryOn`, `CheckedBag`) with live **"Risk of Overflow!"** warnings, and validates bags against airline tier policies (`Budget`, `Normal`, `Premium`, `Transpacific`), aviation security rules, and destination customs bans.

---

## Quick Setup & Run (For Graders & Teammates)

All dependencies (Javalin, Jackson, SLF4J, JUnit 5) are managed automatically via **`pom.xml`** and the included **Maven Wrapper (`mvnw` / `mvnw.cmd`)**. You only need **Java 21+** installed—no manual Maven or JAR setup required.

### 1. Check Java Version
```bash
java -version   # Requires Java 21 or higher
```
*(macOS with Homebrew: `brew install openjdk@21`)*

### 2. Run Unit Tests
**macOS / Linux:**
```bash
./mvnw test
```
**Windows (PowerShell / CMD):**
```cmd
mvnw.cmd test
```

### 3. Start the Application
**macOS / Linux:**
```bash
./mvnw clean compile exec:java
```
**Windows (PowerShell / CMD):**
```cmd
mvnw.cmd clean compile exec:java
```
Then open **[http://localhost:8080](http://localhost:8080)** in your browser. Stop the server with **Ctrl+C**.

### 4. Where Your Trip Is Saved
PackWise saves your trip automatically after every change and reopens it the next time you start the app.
* **Location:** `~/.packwise/trip.json` (on Windows: `C:\Users\<you>\.packwise\trip.json`). The exact path is printed when the server starts.
* **Start fresh:** stop the server and delete that file; the app reopens on the example trip.
* **Use another file:** `./mvnw clean compile exec:java -Dpackwise.dataFile=/path/to/trip.json`

---

## Project Architecture & OOP Highlights

```text
src/main/java/com/packwise/
├── model/      # Trip (+ TripMemento), Destination, Dimensions, PackableItem (LiquidItem, BatteryItem) + ItemSize, ItemTemplate, CapacityStatus, abstract Luggage (PersonalItem, CarryOn, CheckedBag), ItemFactory + PackableItemFactory, LuggageFactory
├── policy/     # Abstract AirlinePolicy (Budget, Normal, Premium, Transpacific) + BaggageAllowance, AirlinePolicyProvider + AirlinePolicyFactory, ComplianceRule (AirlineLimitRule, SecurityRule, CustomsProhibitionRule, TravelDocumentRule), ComplianceFinding + ComplianceSeverity
├── persistence/# TripStore + JsonFileTripStore, TripSnapshot (+ LuggageSnapshot, ItemSnapshot), TripAutoSaver
├── service/    # TripSession, TripObserver (CapacityObserver, ComplianceObserver, LuggageRecommender, TravelTipsGenerator), FindingProvider / LuggageAdviceProvider / TipProvider, CatalogRepository/DataRepository, PackingStrategy + PackingStrategyProvider/PackingStrategyFactory, TripHistory, ReadinessChecker + ReadinessReport
└── web/        # Main (entry point), PackWiseApplication (composition root + server lifecycle), ApiController, ResponsePresenter, dto/ request & response records
src/main/resources/public/js/
                # PackWiseGUI (the webpage object), ApiClient, ItemMenu, UiFormat, main.js
src/main/resources/public/js/views/
                # TripForm, AddItemForm, TripSummaryView, UnpackedListView, BagColumnView, ItemCardView,
                # DragDropController, CompliancePanel, AdvicePanel, ReadinessPanel, Toast
```

* **GUI as an object:** the webpage is one `PackWiseGUI` object (`js/packwise-gui.js`). Its private fields are the page components; each public method is one use case (`configureTrip`, `addItem`, `editItemSize`, `removeItem`, `moveItem`, `viewComplianceAndTips`, `addExtraLuggage`, `removeLuggage`, `checkReadiness`, `undo`). It talks to the server only through an `ApiClient` object. The page is composed of small view objects in `js/views/` (`TripForm`, `AddItemForm`, `BagColumnView`, `ItemCardView`, `DragDropController`, `CompliancePanel`, `ReadinessPanel`, ...), each drawing one part of the page; they report user actions back to the `PackWiseGUI` use-case methods through callbacks, so only `PackWiseGUI` talks to the server.
* **Item hierarchy (Liskov & Interface Segregation):** `PackableItem` holds only what every item has; `LiquidItem` adds `liquidMl` and `BatteryItem` adds `batteryMah`. Any item can be resized through the base type: `resize(ItemSize)` is a Template Method that always updates weight and volume, then calls the `resizeContents` hook each subclass overrides for its own measurement, so no method throws "not supported" for some subtypes.
* **Inheritance & Polymorphism:** `Luggage` hierarchy (`PersonalItem`, `CarryOn`, `CheckedBag`); each bag picks its own `BaggageAllowance` from the `AirlinePolicy` hierarchy (`BudgetAirlinePolicy`, `StandardAirlinePolicy`, `PremiumAirlinePolicy`, `TranspacificAirlinePolicy`), so no class switches on bag type.
* **Composition & Aggregation:** `Trip` is composed of its `Luggage`; `Luggage` is composed of `Dimensions` and aggregates the `PackableItem`s packed in it.
* **Strategy + Template Method:** `PackingStrategy` implementations (`BusinessPackingStrategy`, `TourismPackingStrategy`, `OutdoorPackingStrategy`) share the `AbstractPackingStrategy` skeleton; `PackingStrategyFactory` chooses one per trip purpose.
* **Factory (creational):** `AirlinePolicyFactory`, `PackingStrategyFactory`, `PackableItemFactory`, `LuggageFactory` and each bag's `createDefault(number)`. `AirlinePolicyFactory`, `PackingStrategyFactory` and `PackableItemFactory` are objects behind the `AirlinePolicyProvider`, `PackingStrategyProvider` and `ItemFactory` interfaces, created once in `PackWiseApplication` and injected (the item factory is handed on to the packing strategies, catalog templates and the save-file loader).
* **Prototype (creational):** `PackableItem.copy()` and `Luggage.copy()` make independent copies; each subclass copies itself (`LiquidItem.copy()`, `CarryOn.emptyCopy()`, ...).
* **Memento (behavioral):** Undo. `Trip` is the Originator (`createMemento()`, `restore(TripMemento)`), `TripMemento` is the opaque snapshot (only `Trip` can read it), and `TripHistory` is the Caretaker that stacks mementos without looking inside. `TripSession` takes a memento before every change and `undo()` restores the last one.
* **Flyweight (structural):** `AirlinePolicyFactory` keeps a pool with one shared, immutable `AirlinePolicy` per tier and returns it to every trip instead of creating new objects.
* **Facade (structural):** `TripSession` gives callers one simple method per action (`createTrip`, `addCustomItem`, `moveItem`, `undo`, ...) and hides the catalog, factories, strategy, `Trip`, bags and observers behind it.
* **Observer Pattern:** `TripSession` notifies every registered `TripObserver` (`CapacityObserver`, `ComplianceObserver`, `LuggageRecommender`, `TravelTipsGenerator`, `TripAutoSaver`) whenever items are added, resized, moved or removed.
* **Information Expert & encapsulation:** `Trip` answers questions about itself (`hasCabinItemTagged`, `getPackedItemCount`, `getUnpackedRecommendedCount`, `getPlannedItems` / `getPlannedVolumeL` / `getPlannedWeightKg` / `hasPlannedItemTagged` (packed items plus recommended or self-added items; optional suggestions are left out, and the luggage advisor, travel tips and totals badge all use this same definition), `MAX_LUGGAGE`, which the GUI also reads from the server). Items expose intent-revealing methods (`markRecommended`, `markAddedByTraveler`, `isPlanned`) instead of a public tag setter, so a plain item can never be tagged as a liquid or battery behind the subclasses' backs.
* **Departure readiness:** each `ComplianceRule` decides whether its findings block departure (`ComplianceSeverity.blocksDeparture()`, or an explicit flag such as the unpacked-passport warning). `ReadinessChecker` only aggregates findings and the `Trip`'s counts, so adding a rule needs no change to it (OCP). The passport is any item tagged `TRAVEL_DOCUMENT` (catalog passport or a "Passport / Travel Document" item the traveler adds), never matched by name.
* **Persistence:** `TripAutoSaver` (an observer) saves a `TripSnapshot` through the `TripStore` interface after every change; `JsonFileTripStore` writes it atomically to a local JSON file, and `PackWiseApplication` reopens it on startup.
* **SOLID:** small single-purpose classes (SRP); new rules, bags or tiers are added as new classes (OCP); subclasses are fully substitutable (LSP); purpose-specific advice lives in `TripPurpose`, so adding a purpose needs no if-chain edits (OCP); small interfaces `TripObserver`, `FindingProvider`, `LuggageAdviceProvider`, `TipProvider`, `ComplianceRule`, `CatalogRepository` (ISP); `TripSession` and `ResponsePresenter` depend only on abstractions (`CatalogRepository`, `AirlinePolicyProvider`, `PackingStrategyProvider`, `ItemFactory`, the provider interfaces), wired in `PackWiseApplication` with constructor injection only (DIP); `LiquidItem` and `BatteryItem` can replace `PackableItem` anywhere (LSP).
* **UML Documentation & High-Resolution PNG / SVG Diagrams:**
  * [Final Project Report (Vector PDF)](docs/PackWise_Final_Report.pdf) · [Editable Word Report (DOCX)](docs/PackWise_Final_Report.docx)
  * [Use Cases & Descriptions (`UC-01`..`UC-08`)](docs/uml/use-cases.md) ([PNG](docs/uml/images/use-case-diagram.png) · [SVG](docs/uml/images/use-case-diagram.svg))
  * [Sequence Diagrams (`SD-01`..`SD-08`)](docs/uml/sequence-diagrams.md):
    * [SD-01 Configure Trip](docs/uml/images/rendered/sd-01.png) · [SD-02 Add Custom Item](docs/uml/images/rendered/sd-02.png) · [SD-03 Edit Item Size](docs/uml/images/rendered/sd-03.png) · [SD-04 Remove Item](docs/uml/images/rendered/sd-04.png) · [SD-05 Move / Pack Item](docs/uml/images/rendered/sd-05.png) · [SD-06 Add Extra Luggage](docs/uml/images/rendered/sd-06.png) · [SD-07 Remove Luggage](docs/uml/images/rendered/sd-07.png) · [SD-08 Check Departure Readiness](docs/uml/images/rendered/sd-08.png)
  * [Class Diagrams (`CD-0`..`CD-12` & Layer Views)](docs/uml/class-diagram.md):
    1. [Layer Overview 1 — Unified Architectural Overview (PNG)](docs/uml/images/class-diagram.png)
    2. [Layer Overview 2 — Domain Entities & Compliance Policy (PNG)](docs/uml/images/cd-layer-2-domain-policy.png)
    3. [Layer Overview 3 — Service, Observers, Strategy & Persistence (PNG)](docs/uml/images/cd-layer-3-service-persistence.png)
    4. [Layer Overview 4 — Browser GUI Boundary & Web Controller (PNG)](docs/uml/images/cd-layer-4-boundary-web.png)
    5. Detailed Package Views: [CD-0](docs/uml/images/rendered/cd-00.png) · [CD-1](docs/uml/images/rendered/cd-01.png) · [CD-2](docs/uml/images/rendered/cd-02.png) · [CD-3](docs/uml/images/rendered/cd-03.png) · [CD-4](docs/uml/images/rendered/cd-04.png) · [CD-5](docs/uml/images/rendered/cd-05.png) · [CD-6](docs/uml/images/rendered/cd-06.png) · [CD-7](docs/uml/images/rendered/cd-07.png) · [CD-8](docs/uml/images/rendered/cd-08.png) · [CD-9](docs/uml/images/rendered/cd-09.png) · [CD-10](docs/uml/images/rendered/cd-10.png) · [CD-11](docs/uml/images/rendered/cd-11.png) · [CD-12](docs/uml/images/rendered/cd-12.png)
