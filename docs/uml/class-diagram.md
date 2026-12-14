# PackWise — Class Diagrams

## Cohesive Layer Class Diagrams (Full-Bleed Landscape Views)

Class Diagram 1 shows the main classes of all six packages and their key relationships. Class Diagrams 2–4 list every attribute and operation with its parameter and return types. The detailed views `CD-0` through `CD-12` below show every class and every relationship with its multiplicities.

1. **Class Diagram 1 — Unified Architectural Overview (`all` packages)**
   ![Class Diagram 1 — Architectural Overview](images/class-diagram.png)
2. **Class Diagram 2 — Domain Entities & Compliance Policy Layer (`model` + `policy`)**
   ![Class Diagram 2 — Domain & Policy Layer](images/cd-layer-2-domain-policy.png)
3. **Class Diagram 3 — Application Service, Observers, Strategy & Persistence Layer (`service` + `persistence`)**
   ![Class Diagram 3 — Service & Persistence Layer](images/cd-layer-3-service-persistence.png)
4. **Class Diagram 4 — Browser GUI Boundary & Web Controller Layer (`gui` + `web`)**
   ![Class Diagram 4 — Browser GUI & Web Layer](images/cd-layer-4-boundary-web.png)

---

## Detailed Mermaid Package Reference (`CD-0` through `CD-12`)

| View  | Package     | Contents                                                                |
| ----- | ----------- | ----------------------------------------------------------------------- |
| CD-0  | all         | Packages and their key classes                                          |
| CD-1  | model       | Trip, its snapshot (TripMemento), destination, bags and the bag factory |
| CD-2  | model       | Items, item sizes, the item factory and catalog item templates          |
| CD-3  | policy      | Airline tiers, the tier factory and baggage allowances                  |
| CD-4  | policy      | Compliance rules and their findings                                     |
| CD-5  | service     | TripSession, undo history and the readiness check                       |
| CD-6  | service     | The trip observers and the interfaces they provide                      |
| CD-7  | service     | Packing strategies and the catalog                                      |
| CD-8  | persistence | Saving and reopening the trip                                           |
| CD-9  | web         | Application start-up, the API controller and the response presenter     |
| CD-10 | web         | Request and response objects                                            |
| CD-11 | gui         | The page object, server access and helpers                              |
| CD-12 | gui         | The view objects that make up the page                                  |

Boxes with empty compartments are classes shown in full in another view.

## CD-0 Overview (packages and key classes)

```mermaid
classDiagram
  direction LR
  namespace gui {
    class PackWiseGUI
    class ApiClient
    class GuiViews
  }
  namespace web {
    class PackWiseApplication
    class ApiController
    class ResponsePresenter
  }
  namespace service {
    class TripSession
    class TripHistory
    class TripObserver {
      <<interface>>
    }
    class PackingStrategyProvider {
      <<interface>>
    }
    class PackingStrategy {
      <<interface>>
    }
    class CatalogRepository {
      <<interface>>
    }
    class ReadinessChecker
  }
  namespace model {
    class Trip
    class TripMemento
    class Luggage {
      <<abstract>>
    }
    class PackableItem
    class ItemFactory {
      <<interface>>
    }
  }
  namespace policy {
    class AirlinePolicyProvider {
      <<interface>>
    }
    class AirlinePolicy {
      <<abstract>>
    }
    class ComplianceRule {
      <<interface>>
    }
  }
  namespace persistence {
    class TripStore {
      <<interface>>
    }
    class TripAutoSaver
  }
  note for GuiViews "TripForm, AddItemForm, BagColumnView,\nItemCardView, DragDropController,\nCompliancePanel, AdvicePanel,\nReadinessPanel, UnpackedListView, Toast"
  PackWiseGUI "1" --> "1" ApiClient
  PackWiseGUI "1" *-- "1..*" GuiViews
  ApiClient ..> ApiController : HTTP / JSON
  PackWiseApplication ..> ApiController : «create»
  ApiController --> TripSession
  ApiController --> ResponsePresenter
  ApiController --> ReadinessChecker
  TripSession --> CatalogRepository
  TripSession --> AirlinePolicyProvider
  TripSession --> PackingStrategyProvider
  TripSession --> ItemFactory
  TripSession --> TripHistory
  TripSession o-- "0..*" TripObserver
  TripSession --> "0..1" Trip
  PackingStrategyProvider ..> PackingStrategy : «create»
  TripHistory o-- "0..*" TripMemento
  Trip ..> TripMemento : «create»
  Trip *-- "0..5" Luggage
  Trip o-- "0..*" PackableItem
  Luggage o-- "0..*" PackableItem
  Trip --> "1" AirlinePolicy
  AirlinePolicyProvider ..> AirlinePolicy : «create»
  TripObserver <|.. TripAutoSaver
  TripAutoSaver --> TripStore
  ComplianceRule ..> Trip : evaluates
```

## CD-1 Model: trip and luggage

```mermaid
classDiagram
  direction TB
  namespace TripAndSnapshot {
    class Trip {
      +UNPACKED_ID : String$
      +MIN_DURATION_DAYS : int$
      +MAX_DURATION_DAYS : int$
      +MAX_LUGGAGE : int$
      -destination : Destination
      -season : Season
      -purpose : TripPurpose
      -durationDays : int
      -airlinePolicy : AirlinePolicy
      -unpackedItems : List~PackableItem~
      -luggageContainers : List~Luggage~
      +Trip(destination: Destination, season: Season, purpose: TripPurpose, durationDays: int, airlinePolicy: AirlinePolicy)
      +getDestination() Destination
      +getSeason() Season
      +getPurpose() TripPurpose
      +getDurationDays() int
      +getAirlinePolicy() AirlinePolicy
      +getUnpackedItems() List~PackableItem~
      +getLuggageContainers() List~Luggage~
      +addLuggage(luggage: Luggage)
      +createMemento() TripMemento
      +restore(memento: TripMemento)
      +addUnpackedItem(item: PackableItem)
      +addItem(item: PackableItem, containerId: String)
      +addNewLuggage(category: String) Luggage
      +removeLuggage(luggageId: String) Optional~Luggage~
      +findLuggageById(luggageId: String) Optional~Luggage~
      +findItem(itemId: String) Optional~PackableItem~
      +removeItem(itemId: String) Optional~PackableItem~
      +moveItem(itemId: String, targetContainerId: String)
      +getAllItems() List~PackableItem~
      +countBagsPerAllowance() Map~BaggageAllowance, Integer~
      +exceedsBaggageAllowance() boolean
      +hasCabinItemTagged(tag: ItemTag) boolean
      +getPackedItemCount() int
      +getUnpackedRecommendedCount() int
      +getPlannedVolumeL() double
      +getPlannedWeightKg() double
      +getPlannedItems() List~PackableItem~
      +hasPlannedItemTagged(tag: ItemTag) boolean
      +needsWeatherProtection() boolean
      -round2(value: double)$ double
      -removeUnpackedItemById(itemId: String) Optional~PackableItem~
      -getLuggageOrThrow(luggageId: String) Luggage
      -isUnpackedList(containerId: String)$ boolean
    }
    class TripMemento {
      -unpackedItems : List~PackableItem~
      -luggage : List~Luggage~
      ~TripMemento(unpackedItems: List~PackableItem~, luggage: List~Luggage~)
      ~copyOfUnpackedItems() List~PackableItem~
      ~copyOfLuggage() List~Luggage~
      -copyItems(items: List~PackableItem~)$ List~PackableItem~
      -copyBags(bags: List~Luggage~)$ List~Luggage~
    }
    class Destination {
      -code : String
      -name : String
      -rainySeasons : List~Season~
      -coldSeasons : List~Season~
      -prohibitedTags : List~ItemTag~
      -customsSummary : String
      -advisoryTip : String
      +Destination()
      +Destination(code: String, name: String, rainySeasons: List~Season~, coldSeasons: List~Season~, prohibitedTags: List~ItemTag~, customsSummary: String, advisoryTip: String)
      +getCode() String
      +getName() String
      +getRainySeasons() List~Season~
      +getColdSeasons() List~Season~
      +getProhibitedTags() List~ItemTag~
      +getCustomsSummary() String
      +getAdvisoryTip() String
      +isRainyIn(season: Season) boolean
      +isColdIn(season: Season) boolean
      +prohibits(tag: ItemTag) boolean
    }
  }
  namespace Bags {
    class Luggage {
      <<abstract>>
      +TIGHT_THRESHOLD_PERCENT : double$
      +FULL_PERCENT : double$
      -id : String
      -name : String
      -dimensions : Dimensions
      -maxCapacityL : double
      -emptyWeightKg : double
      -items : List~PackableItem~
      #Luggage(id: String, name: String, dimensions: Dimensions, maxCapacityL: double, emptyWeightKg: double)
      +getCategory()* String
      +isCabinBag()* boolean
      +getAllowance(policy: AirlinePolicy)* BaggageAllowance
      #emptyCopy()* Luggage
      +copy() Luggage
      +getId() String
      +getName() String
      +getDimensions() Dimensions
      +getMaxCapacityL() double
      +getEmptyWeightKg() double
      +getItems() List~PackableItem~
      +isEmpty() boolean
      +addItem(item: PackableItem)
      +removeItemById(itemId: String) Optional~PackableItem~
      +findItemById(itemId: String) Optional~PackableItem~
      +getUsedVolumeL() double
      +getItemsWeightKg() double
      +getTotalWeightKg() double
      +getFillPercentage() double
      +isOverflowing() boolean
      +getCapacityStatus() CapacityStatus
      #numberSuffix(number: int)$ String
      #requirePositive(number: int)$ int
      -round2(value: double)$ double
    }
    class PersonalItem {
      +CATEGORY : String$
      +ID_PREFIX : String$
      +PersonalItem(id: String, name: String, dimensions: Dimensions, maxCapacityL: double, emptyWeightKg: double)
      +createDefault(number: int)$ PersonalItem
      #emptyCopy() PersonalItem
      +getCategory() String
      +isCabinBag() boolean
      +getAllowance(policy: AirlinePolicy) BaggageAllowance
    }
    class CarryOn {
      +CATEGORY : String$
      +ID_PREFIX : String$
      +CarryOn(id: String, name: String, dimensions: Dimensions, maxCapacityL: double, emptyWeightKg: double)
      +createDefault(number: int)$ CarryOn
      #emptyCopy() CarryOn
      +getCategory() String
      +isCabinBag() boolean
      +getAllowance(policy: AirlinePolicy) BaggageAllowance
    }
    class CheckedBag {
      +CATEGORY : String$
      +ID_PREFIX : String$
      +CheckedBag(id: String, name: String, dimensions: Dimensions, maxCapacityL: double, emptyWeightKg: double)
      +createDefault(number: int)$ CheckedBag
      #emptyCopy() CheckedBag
      +getCategory() String
      +isCabinBag() boolean
      +getAllowance(policy: AirlinePolicy) BaggageAllowance
    }
    class LuggageFactory {
      -LuggageFactory()
      +create(category: String, number: int)$ Luggage
      +idFor(category: String, number: int)$ String
      +restore(category: String, id: String)$ Luggage
      -normalize(category: String)$ String
    }
    class Dimensions {
      -heightCm : double
      -widthCm : double
      -depthCm : double
      +Dimensions(heightCm: double, widthCm: double, depthCm: double)
      +getHeightCm() double
      +getWidthCm() double
      +getDepthCm() double
      +getLinearCm() double
      +fitsWithin(maxAllowed: Dimensions) boolean
      +formatted() String
    }
  }
  namespace Enumerations {
    class Season {
      <<enumeration>>
      SPRING
      SUMMER
      FALL
      WINTER
      -packingTip : String
      +getPackingTip() String
    }
    class TripPurpose {
      <<enumeration>>
      BUSINESS
      TOURISM
      OUTDOOR
      -luggageFeature : String
      -weatherExposed : boolean
      +getLuggageFeature() Optional~String~
      +isWeatherExposed() boolean
    }
    class CapacityStatus {
      <<enumeration>>
      SAFE
      TIGHT
      OVERFLOW
    }
  }
  class PackableItem
  class AirlinePolicy
  Trip "1" *-- "0..5" Luggage : luggageContainers
  Trip "1" o-- "0..*" PackableItem : unpackedItems
  Trip "0..*" --> "1" Destination : destination
  Trip "0..*" --> "1" AirlinePolicy : airlinePolicy
  Trip ..> TripMemento : «create»
  TripMemento "1" *-- "0..*" Luggage : copies of bags
  TripMemento "1" *-- "0..*" PackableItem : copies of items
  Trip ..> LuggageFactory : uses
  Luggage <|-- PersonalItem
  Luggage <|-- CarryOn
  Luggage <|-- CheckedBag
  Luggage "1" *-- "1" Dimensions : dimensions
  Luggage "0..1" o-- "0..*" PackableItem : items
  LuggageFactory ..> PersonalItem : «create»
  LuggageFactory ..> CarryOn : «create»
  LuggageFactory ..> CheckedBag : «create»
  note for Trip "Originator (Memento); owns its bags"
  note for TripMemento "Memento: only Trip can read it"
  classDef external fill:#f2f2f2,stroke:#999,color:#555,stroke-dasharray:4 3
  cssClass "PackableItem,AirlinePolicy" external
```

## CD-2 Model: items and item factory

```mermaid
classDiagram
  direction TB
  namespace Items {
    class PackableItem {
      +TYPE : String$
      -id : String
      -name : String
      -category : String
      -weightKg : double
      -volumeL : double
      -tags : Set~ItemTag~
      +PackableItem(id: String, name: String, category: String, weightKg: double, volumeL: double, tags: Set~ItemTag~)
      +PackableItem(name: String, category: String, weightKg: double, volumeL: double, tags: Set~ItemTag~)
      +getId() String
      +getName() String
      +getCategory() String
      +getItemType() String
      +getWeightKg() double
      +getVolumeL() double
      +getLiquidMl() int
      +getBatteryMah() int
      +resize(size: ItemSize)
      #resizeContents(size: ItemSize)
      +copy() PackableItem
      +getTags() Set~ItemTag~
      +hasTag(tag: ItemTag) boolean
      +markRecommended()
      +isRecommended() boolean
      +markAddedByTraveler()
      +isPlanned() boolean
      #withTag(tags: Set~ItemTag~, required: ItemTag)$ Set~ItemTag~
      #requireNonNegative(value: int, what: String)$ int
      -round2(value: double)$ double
    }
    class LiquidItem {
      +TYPE : String$
      -liquidMl : int
      +LiquidItem(name: String, category: String, weightKg: double, volumeL: double, liquidMl: int, tags: Set~ItemTag~)
      +LiquidItem(id: String, name: String, category: String, weightKg: double, volumeL: double, liquidMl: int, tags: Set~ItemTag~)
      +getLiquidMl() int
      #resizeContents(size: ItemSize)
      +copy() LiquidItem
      +getItemType() String
    }
    class BatteryItem {
      +TYPE : String$
      -batteryMah : int
      +BatteryItem(name: String, category: String, weightKg: double, volumeL: double, batteryMah: int, tags: Set~ItemTag~)
      +BatteryItem(id: String, name: String, category: String, weightKg: double, volumeL: double, batteryMah: int, tags: Set~ItemTag~)
      +getBatteryMah() int
      #resizeContents(size: ItemSize)
      +copy() BatteryItem
      +getItemType() String
    }
    class ItemSize {
      <<record>>
      -weightKg : double
      -volumeL : double
      -liquidMl : Integer
      -batteryMah : Integer
      +ItemSize(weightKg: double, volumeL: double, liquidMl: Integer, batteryMah: Integer)
      +weightKg() double
      +volumeL() double
      +liquidMl() Integer
      +batteryMah() Integer
      +of(weightKg: double, volumeL: double)$ ItemSize
    }
  }
  namespace Creation {
    class ItemFactory {
      <<interface>>
      +create(id: String, itemType: String, name: String, category: String, weightKg: double, volumeL: double, liquidMl: int, batteryMah: int, tags: Set~ItemTag~) PackableItem
      +create(itemType: String, name: String, category: String, weightKg: double, volumeL: double, liquidMl: int, batteryMah: int, tags: Set~ItemTag~) PackableItem
    }
    class PackableItemFactory {
      +TYPE_FOOD : String$
      +TYPE_DOCUMENT : String$
      +create(id: String, itemType: String, name: String, category: String, weightKg: double, volumeL: double, liquidMl: int, batteryMah: int, tags: Set~ItemTag~) PackableItem
    }
    class ItemTemplate {
      +ANY : String$
      +MAX_SCALED_DAYS : int$
      -id : String
      -name : String
      -category : String
      -weightKg : double
      -volumeL : double
      -liquidMl : int
      -batteryMah : int
      -tags : List~String~
      -seasons : List~String~
      -purposes : List~String~
      -scalesWithDays : boolean
      -ItemTemplate()
      +ItemTemplate(id: String, name: String, category: String, weightKg: double, volumeL: double, liquidMl: int, batteryMah: int, tags: List~String~, seasons: List~String~, purposes: List~String~, scalesWithDays: boolean)
      +getId() String
      +getName() String
      +getCategory() String
      +getWeightKg() double
      +getVolumeL() double
      +getLiquidMl() int
      +getBatteryMah() int
      +getTags() List~String~
      +getSeasons() List~String~
      +getPurposes() List~String~
      +isScalesWithDays() boolean
      +matches(season: Season, purpose: TripPurpose) boolean
      +toPackableItem(durationDays: int, itemFactory: ItemFactory) PackableItem
    }
  }
  namespace Enumerations {
    class ItemTag {
      <<enumeration>>
      RECOMMENDED
      CUSTOM
      LIQUID
      LITHIUM_BATTERY
      PROHIBITED_FOOD
      TRAVEL_DOCUMENT
      FRAGILE
      ESSENTIAL
    }
  }
  PackableItem <|-- LiquidItem
  PackableItem <|-- BatteryItem
  PackableItem ..> ItemSize : resize(size)
  ItemFactory <|.. PackableItemFactory
  PackableItemFactory ..> PackableItem : «create»
  PackableItemFactory ..> LiquidItem : «create»
  PackableItemFactory ..> BatteryItem : «create»
  ItemTemplate ..> ItemFactory : uses
  note for PackableItem "resize() is a Template Method; copy() is a Prototype"
```

## CD-3 Policy: airline tiers

```mermaid
classDiagram
  direction TB
  namespace Factory {
    class AirlinePolicyProvider {
      <<interface>>
      +fromCode(tierCode: String) AirlinePolicy
      +getAllTiers() List~AirlinePolicy~
    }
    class AirlinePolicyFactory {
      +DEFAULT_TIER : String$
      -TIER_CODES : List~String~$
      -STANDARD_ALIAS : String$
      -pool : Map~String, AirlinePolicy~
      +fromCode(tierCode: String) AirlinePolicy
      +getAllTiers() List~AirlinePolicy~
      -create(code: String) AirlinePolicy
    }
  }
  namespace Tiers {
    class AirlinePolicy {
      <<abstract>>
      +getTierCode()* String
      +getTierName()* String
      +getDescription()* String
      +getPersonalItemAllowance()* BaggageAllowance
      +getCarryOnAllowance()* BaggageAllowance
      +getCheckedBagAllowance()* BaggageAllowance
    }
    class BudgetAirlinePolicy {
      -PERSONAL_ITEM : BaggageAllowance$
      -CARRY_ON : BaggageAllowance$
      -CHECKED_BAG : BaggageAllowance$
      +getTierCode() String
      +getTierName() String
      +getDescription() String
      +getPersonalItemAllowance() BaggageAllowance
      +getCarryOnAllowance() BaggageAllowance
      +getCheckedBagAllowance() BaggageAllowance
    }
    class StandardAirlinePolicy {
      -PERSONAL_ITEM : BaggageAllowance$
      -CARRY_ON : BaggageAllowance$
      -CHECKED_BAG : BaggageAllowance$
      +getTierCode() String
      +getTierName() String
      +getDescription() String
      +getPersonalItemAllowance() BaggageAllowance
      +getCarryOnAllowance() BaggageAllowance
      +getCheckedBagAllowance() BaggageAllowance
    }
    class PremiumAirlinePolicy {
      -PERSONAL_ITEM : BaggageAllowance$
      -CARRY_ON : BaggageAllowance$
      -CHECKED_BAG : BaggageAllowance$
      +getTierCode() String
      +getTierName() String
      +getDescription() String
      +getPersonalItemAllowance() BaggageAllowance
      +getCarryOnAllowance() BaggageAllowance
      +getCheckedBagAllowance() BaggageAllowance
    }
    class TranspacificAirlinePolicy {
      -PERSONAL_ITEM : BaggageAllowance$
      -CARRY_ON : BaggageAllowance$
      -CHECKED_BAG : BaggageAllowance$
      +getTierCode() String
      +getTierName() String
      +getDescription() String
      +getPersonalItemAllowance() BaggageAllowance
      +getCarryOnAllowance() BaggageAllowance
      +getCheckedBagAllowance() BaggageAllowance
    }
    class BaggageAllowance {
      -bagType : String
      -maxCount : int
      -maxWeightKg : double
      -maxDimensions : Dimensions
      +BaggageAllowance(bagType: String, maxCount: int, maxWeightKg: double, maxDimensions: Dimensions)
      +getBagType() String
      +getMaxCount() int
      +getMaxWeightKg() double
      +getMaxDimensions() Dimensions
    }
  }
  class Dimensions
  AirlinePolicyProvider <|.. AirlinePolicyFactory
  AirlinePolicyFactory "1" o-- "0..4" AirlinePolicy : pool
  AirlinePolicy <|-- BudgetAirlinePolicy
  AirlinePolicy <|-- StandardAirlinePolicy
  AirlinePolicy <|-- PremiumAirlinePolicy
  AirlinePolicy <|-- TranspacificAirlinePolicy
  AirlinePolicy ..> BaggageAllowance : returns
  BudgetAirlinePolicy "1" *-- "3" BaggageAllowance
  StandardAirlinePolicy "1" *-- "3" BaggageAllowance
  PremiumAirlinePolicy "1" *-- "3" BaggageAllowance
  TranspacificAirlinePolicy "1" *-- "3" BaggageAllowance
  BaggageAllowance "1" *-- "1" Dimensions : maxDimensions
  note for AirlinePolicyFactory "Factory + Flyweight: one shared policy object per tier"
  classDef external fill:#f2f2f2,stroke:#999,color:#555,stroke-dasharray:4 3
  cssClass "Dimensions" external
```

## CD-4 Policy: compliance rules

```mermaid
classDiagram
  direction TB
  namespace Rules {
    class ComplianceRule {
      <<interface>>
      +evaluate(trip: Trip) List~ComplianceFinding~
    }
    class AirlineLimitRule {
      +evaluate(trip: Trip) List~ComplianceFinding~
      -checkBagLimits(bag: Luggage, allowance: BaggageAllowance, policy: AirlinePolicy, findings: List~ComplianceFinding~)
      -checkBagCounts(trip: Trip, policy: AirlinePolicy, findings: List~ComplianceFinding~)
    }
    class SecurityRule {
      +MAX_CABIN_LIQUID_ML : int$
      +MAX_BATTERY_MAH : int$
      +evaluate(trip: Trip) List~ComplianceFinding~
      -checkBatteryCapacity(item: PackableItem, bagId: String, findings: List~ComplianceFinding~)
    }
    class CustomsProhibitionRule {
      +evaluate(trip: Trip) List~ComplianceFinding~
      -checkItem(item: PackableItem, bagId: String, locationName: String, destination: Destination, findings: List~ComplianceFinding~)
    }
    class TravelDocumentRule {
      +CATEGORY : String$
      +evaluate(trip: Trip) List~ComplianceFinding~
      -findHoldBagWithDocument(trip: Trip)$ Optional~Luggage~
      -findDocument(items: List~PackableItem~)$ Optional~PackableItem~
    }
  }
  namespace Findings {
    class ComplianceFinding {
      -severity : ComplianceSeverity
      -category : String
      -bagId : String
      -itemId : String
      -message : String
      -departureBlocker : boolean
      +ComplianceFinding(severity: ComplianceSeverity, category: String, bagId: String, itemId: String, message: String)
      +ComplianceFinding(severity: ComplianceSeverity, category: String, bagId: String, itemId: String, message: String, departureBlocker: boolean)
      +getSeverity() ComplianceSeverity
      +getCategory() String
      +getBagId() String
      +getItemId() String
      +getMessage() String
      +isDepartureBlocker() boolean
    }
    class ComplianceSeverity {
      <<enumeration>>
      PROHIBITED
      ERROR
      WARNING
      TIP
      -blocksDeparture : boolean
      +blocksDeparture() boolean
    }
  }
  class Trip
  ComplianceRule <|.. AirlineLimitRule
  ComplianceRule <|.. SecurityRule
  ComplianceRule <|.. CustomsProhibitionRule
  ComplianceRule <|.. TravelDocumentRule
  ComplianceRule ..> Trip : evaluate(trip)
  ComplianceRule ..> ComplianceFinding : «create»
  ComplianceFinding --> "1" ComplianceSeverity : severity
  classDef external fill:#f2f2f2,stroke:#999,color:#555,stroke-dasharray:4 3
  cssClass "Trip" external
```

## CD-5 Service: session, undo and readiness

```mermaid
classDiagram
  direction TB
  namespace Session {
    class TripSession {
      -catalog : CatalogRepository
      -airlinePolicies : AirlinePolicyProvider
      -packingStrategies : PackingStrategyProvider
      -itemFactory : ItemFactory
      -history : TripHistory
      -observers : List~TripObserver~
      -currentTrip : Trip
      +TripSession(catalog: CatalogRepository, airlinePolicies: AirlinePolicyProvider, packingStrategies: PackingStrategyProvider, itemFactory: ItemFactory, history: TripHistory)
      +registerObserver(observer: TripObserver)
      +removeObserver(observer: TripObserver)
      +createTrip(destinationCode: String, season: Season, purpose: TripPurpose, durationDays: int, airlineTierCode: String) Trip
      +openTrip(trip: Trip)
      +addExtraLuggage(category: String) Luggage
      +removeLuggage(luggageId: String)
      +addCustomItem(name: String, category: String, weightKg: double, volumeL: double, liquidMl: int, tags: Set~ItemTag~, targetContainerId: String) PackableItem
      +addCustomItem(itemType: String, name: String, category: String, weightKg: double, volumeL: double, liquidMl: int, batteryMah: int, tags: Set~ItemTag~, targetContainerId: String) PackableItem
      +updateItemSizing(itemId: String, weightKg: double, volumeL: double, liquidMl: Integer)
      +updateItemSizing(itemId: String, weightKg: double, volumeL: double, liquidMl: Integer, batteryMah: Integer)
      +removeItem(itemId: String)
      +moveItem(itemId: String, targetContainerId: String)
      +undo()
      +canUndo() boolean
      +getCurrentTrip() Trip
      -change(action: Supplier~T~) T
      -notifyObservers()
      -addBags(trip: Trip, category: String, count: int)$
      -requireTrip() Trip
    }
    class TripHistory {
      +DEFAULT_LIMIT : int$
      -mementos : Deque~TripMemento~
      -limit : int
      +TripHistory()
      +TripHistory(limit: int)
      +save(memento: TripMemento)
      +undo() Optional~TripMemento~
      +canUndo() boolean
      +clear()
    }
  }
  namespace Readiness {
    class ReadinessChecker {
      +READY_HEADLINE : String$
      +NOT_READY_HEADLINE : String$
      -findingProviders : List~FindingProvider~
      +ReadinessChecker(findingProviders: List~FindingProvider~)
      +evaluate(trip: Trip) ReadinessReport
    }
    class ReadinessReport {
      <<record>>
      -ready : boolean
      -headline : String
      -packedItemCount : int
      -unpackedItemCount : int
      -blockers : List~String~
      -warnings : List~String~
      +ReadinessReport(ready: boolean, headline: String, packedItemCount: int, unpackedItemCount: int, blockers: List~String~, warnings: List~String~)
      +ready() boolean
      +headline() String
      +packedItemCount() int
      +unpackedItemCount() int
      +blockers() List~String~
      +warnings() List~String~
    }
  }
  class Trip
  class TripMemento
  class CatalogRepository
  class AirlinePolicyProvider
  class PackingStrategyProvider
  class ItemFactory
  class TripObserver
  class FindingProvider
  TripSession "1" --> "1" CatalogRepository : catalog
  TripSession "1" --> "1" AirlinePolicyProvider : airlinePolicies
  TripSession "1" --> "1" PackingStrategyProvider : packingStrategies
  TripSession "1" --> "1" ItemFactory : itemFactory
  TripSession "1" --> "1" TripHistory : history
  TripSession "1" o-- "0..*" TripObserver : observers
  TripSession "1" --> "0..1" Trip : currentTrip
  TripHistory "1" o-- "0..30" TripMemento : mementos
  ReadinessChecker "1" o-- "0..*" FindingProvider : findingProviders
  ReadinessChecker ..> Trip : evaluate(trip)
  ReadinessChecker ..> ReadinessReport : «create»
  note for TripSession "Facade + Subject (Observer); snapshots the trip before every change"
  note for TripHistory "Caretaker (Memento)"
  classDef external fill:#f2f2f2,stroke:#999,color:#555,stroke-dasharray:4 3
  cssClass "Trip,TripMemento,CatalogRepository,AirlinePolicyProvider,PackingStrategyProvider,ItemFactory,TripObserver,FindingProvider" external
```

## CD-6 Service: observers

```mermaid
classDiagram
  direction TB
  namespace Interfaces {
    class TripObserver {
      <<interface>>
      +onTripUpdated(trip: Trip)
    }
    class FindingProvider {
      <<interface>>
      +getLatestFindings() List~ComplianceFinding~
    }
    class LuggageAdviceProvider {
      <<interface>>
      +getRecommendedBagType() String
      +getRecommendedFeatures() List~String~
    }
    class TipProvider {
      <<interface>>
      +getTips() List~String~
    }
  }
  namespace Observers {
    class CapacityObserver {
      -latestFindings : List~ComplianceFinding~
      +onTripUpdated(trip: Trip)
      +getLatestFindings() List~ComplianceFinding~
    }
    class ComplianceObserver {
      -rules : List~ComplianceRule~
      -latestFindings : List~ComplianceFinding~
      +ComplianceObserver(rules: List~ComplianceRule~)
      +onTripUpdated(trip: Trip)
      +getLatestFindings() List~ComplianceFinding~
    }
    class LuggageRecommender {
      +PERSONAL_ITEM_MAX_L : double$
      +CARRY_ON_MAX_L : double$
      +HEADROOM_FACTOR : double$
      -recommendedBagType : String
      -recommendedFeatures : List~String~
      +onTripUpdated(trip: Trip)
      +getRecommendedBagType() String
      +getRecommendedFeatures() List~String~
      -chooseBagType(totalVolumeL: double) String
      -chooseFeatures(trip: Trip) List~String~
    }
    class TravelTipsGenerator {
      +PERSONAL_BACKPACK_L : double$
      -tips : List~String~
      +onTripUpdated(trip: Trip)
      +getTips() List~String~
    }
  }
  class Trip
  class ComplianceRule
  class ComplianceFinding
  TripObserver <|.. CapacityObserver
  TripObserver <|.. ComplianceObserver
  TripObserver <|.. LuggageRecommender
  TripObserver <|.. TravelTipsGenerator
  FindingProvider <|.. CapacityObserver
  FindingProvider <|.. ComplianceObserver
  LuggageAdviceProvider <|.. LuggageRecommender
  TipProvider <|.. TravelTipsGenerator
  TripObserver ..> Trip : onTripUpdated(trip)
  ComplianceObserver "1" o-- "1..*" ComplianceRule : rules
  CapacityObserver "1" o-- "0..*" ComplianceFinding : latestFindings
  ComplianceObserver "1" o-- "0..*" ComplianceFinding : latestFindings
  note for TripObserver "TripAutoSaver (CD-8) is the fifth observer"
  classDef external fill:#f2f2f2,stroke:#999,color:#555,stroke-dasharray:4 3
  cssClass "Trip,ComplianceRule,ComplianceFinding" external
```

## CD-7 Service: packing strategies and catalog

```mermaid
classDiagram
  direction TB
  namespace Strategies {
    class PackingStrategyProvider {
      <<interface>>
      +forPurpose(purpose: TripPurpose) PackingStrategy
    }
    class PackingStrategyFactory {
      +forPurpose(purpose: TripPurpose) PackingStrategy
    }
    class PackingStrategy {
      <<interface>>
      +generateStarterList(destination: Destination, season: Season, durationDays: int, catalog: List~ItemTemplate~, itemFactory: ItemFactory) List~PackableItem~
    }
    class AbstractPackingStrategy {
      <<abstract>>
      #targetPurpose()* TripPurpose
      +generateStarterList(destination: Destination, season: Season, durationDays: int, catalog: List~ItemTemplate~, itemFactory: ItemFactory) List~PackableItem~
      #addPurposeSpecificExtras(destination: Destination, season: Season, durationDays: int, items: List~PackableItem~)
    }
    class BusinessPackingStrategy {
      #targetPurpose() TripPurpose
      #addPurposeSpecificExtras(destination: Destination, season: Season, durationDays: int, items: List~PackableItem~)
    }
    class TourismPackingStrategy {
      #targetPurpose() TripPurpose
      #addPurposeSpecificExtras(destination: Destination, season: Season, durationDays: int, items: List~PackableItem~)
    }
    class OutdoorPackingStrategy {
      #targetPurpose() TripPurpose
      #addPurposeSpecificExtras(destination: Destination, season: Season, durationDays: int, items: List~PackableItem~)
    }
  }
  namespace Catalog {
    class CatalogRepository {
      <<interface>>
      +getDestinations() List~Destination~
      +findDestinationByCode(code: String) Optional~Destination~
      +getItemTemplates() List~ItemTemplate~
    }
    class DataRepository {
      -DESTINATIONS_PATH : String$
      -ITEMS_PATH : String$
      -destinations : List~Destination~
      -itemTemplates : List~ItemTemplate~
      +DataRepository()
      +getDestinations() List~Destination~
      +findDestinationByCode(code: String) Optional~Destination~
      +getItemTemplates() List~ItemTemplate~
      -loadList(mapper: ObjectMapper, resourcePath: String, typeRef: TypeReference~List_T~) List~T~
    }
  }
  class ItemTemplate
  class Destination
  class ItemFactory
  class PackableItem
  PackingStrategyProvider <|.. PackingStrategyFactory
  PackingStrategyFactory ..> PackingStrategy : «create»
  PackingStrategy <|.. AbstractPackingStrategy
  AbstractPackingStrategy <|-- BusinessPackingStrategy
  AbstractPackingStrategy <|-- TourismPackingStrategy
  AbstractPackingStrategy <|-- OutdoorPackingStrategy
  AbstractPackingStrategy ..> ItemTemplate : uses
  AbstractPackingStrategy ..> ItemFactory : uses
  AbstractPackingStrategy ..> PackableItem : «create»
  CatalogRepository <|.. DataRepository
  DataRepository "1" *-- "0..*" Destination : destinations
  DataRepository "1" *-- "0..*" ItemTemplate : itemTemplates
  note for AbstractPackingStrategy "Strategy + Template Method"
  classDef external fill:#f2f2f2,stroke:#999,color:#555,stroke-dasharray:4 3
  cssClass "ItemTemplate,Destination,ItemFactory,PackableItem" external
```

## CD-8 Persistence

```mermaid
classDiagram
  direction TB
  namespace Saving {
    class TripStore {
      <<interface>>
      +save(snapshot: TripSnapshot)
      +load() Optional~TripSnapshot~
    }
    class JsonFileTripStore {
      -file : Path
      -mapper : ObjectMapper
      +JsonFileTripStore(file: Path)
      +getFile() Path
      +save(snapshot: TripSnapshot)
      +load() Optional~TripSnapshot~
      -moveIntoPlace(temp: Path)
    }
    class TripAutoSaver {
      -store : TripStore
      +TripAutoSaver(store: TripStore)
      +onTripUpdated(trip: Trip)
    }
  }
  namespace Snapshots {
    class TripSnapshot {
      <<record>>
      -destinationCode : String
      -season : Season
      -purpose : TripPurpose
      -durationDays : int
      -airlineTier : String
      -unpackedItems : List~ItemSnapshot~
      -luggage : List~LuggageSnapshot~
      +TripSnapshot(destinationCode: String, season: Season, purpose: TripPurpose, durationDays: int, airlineTier: String, unpackedItems: List~ItemSnapshot~, luggage: List~LuggageSnapshot~)
      +destinationCode() String
      +season() Season
      +purpose() TripPurpose
      +durationDays() int
      +airlineTier() String
      +unpackedItems() List~ItemSnapshot~
      +luggage() List~LuggageSnapshot~
      +from(trip: Trip)$ TripSnapshot
      +toTrip(catalog: CatalogRepository, airlinePolicies: AirlinePolicyProvider, itemFactory: ItemFactory) Trip
    }
    class LuggageSnapshot {
      <<record>>
      -id : String
      -category : String
      -items : List~ItemSnapshot~
      +LuggageSnapshot(id: String, category: String, items: List~ItemSnapshot~)
      +id() String
      +category() String
      +items() List~ItemSnapshot~
      +from(bag: Luggage)$ LuggageSnapshot
      +toLuggage(itemFactory: ItemFactory) Luggage
    }
    class ItemSnapshot {
      <<record>>
      -id : String
      -itemType : String
      -name : String
      -category : String
      -weightKg : double
      -volumeL : double
      -liquidMl : int
      -batteryMah : int
      -tags : Set~ItemTag~
      +ItemSnapshot(id: String, itemType: String, name: String, category: String, weightKg: double, volumeL: double, liquidMl: int, batteryMah: int, tags: Set~ItemTag~)
      +id() String
      +itemType() String
      +name() String
      +category() String
      +weightKg() double
      +volumeL() double
      +liquidMl() int
      +batteryMah() int
      +tags() Set~ItemTag~
      +from(item: PackableItem)$ ItemSnapshot
      +toItem(itemFactory: ItemFactory) PackableItem
    }
  }
  class TripObserver
  class Trip
  class Luggage
  class PackableItem
  class CatalogRepository
  class AirlinePolicyProvider
  class ItemFactory
  class LuggageFactory
  TripStore <|.. JsonFileTripStore
  TripObserver <|.. TripAutoSaver
  TripAutoSaver "1" --> "1" TripStore : store
  TripAutoSaver ..> TripSnapshot : «create» from(trip)
  TripStore ..> TripSnapshot : saves / loads
  TripSnapshot "1" *-- "0..*" ItemSnapshot : unpackedItems
  TripSnapshot "1" *-- "0..*" LuggageSnapshot : luggage
  LuggageSnapshot "1" *-- "0..*" ItemSnapshot : items
  TripSnapshot ..> Trip : from() / toTrip()
  TripSnapshot ..> CatalogRepository : uses
  TripSnapshot ..> AirlinePolicyProvider : uses
  LuggageSnapshot ..> Luggage : from() / toLuggage()
  LuggageSnapshot ..> LuggageFactory : uses
  ItemSnapshot ..> PackableItem : from() / toItem()
  ItemSnapshot ..> ItemFactory : uses
  classDef external fill:#f2f2f2,stroke:#999,color:#555,stroke-dasharray:4 3
  cssClass "TripObserver,Trip,Luggage,PackableItem,CatalogRepository,AirlinePolicyProvider,ItemFactory,LuggageFactory" external
```

## CD-9 Web: server classes

```mermaid
classDiagram
  direction TB
  namespace Server {
    class Main {
      +PORT : int$
      +DATA_FILE_PROPERTY : String$
      +main(args: String[])$
      +buildApplication(dataFile: Path)$ ApiController
      -resolveDataFile()$ Path
    }
    class PackWiseApplication {
      -port : int
      -dataFile : Path
      -controller : ApiController
      -server : Javalin
      +PackWiseApplication(port: int, dataFile: Path)
      +build() ApiController
      +start()
      +stop()
      +getController() ApiController
      -openSavedOrDefaultTrip(session: TripSession, catalog: CatalogRepository, airlinePolicies: AirlinePolicyProvider, itemFactory: ItemFactory, tripStore: TripStore)
    }
    class ApiController {
      -session : TripSession
      -presenter : ResponsePresenter
      -readinessChecker : ReadinessChecker
      +ApiController(session: TripSession, presenter: ResponsePresenter, readinessChecker: ReadinessChecker)
      +registerRoutes(app: Javalin)
      +getCatalog() CatalogResponse
      +getState() StateResponse
      +checkReadiness() ReadinessReport
      +createTrip(req: CreateTripRequest) StateResponse
      +addItem(req: AddItemRequest) StateResponse
      +updateItem(itemId: String, req: UpdateItemRequest) StateResponse
      +deleteItem(itemId: String) StateResponse
      +moveItem(itemId: String, req: MoveItemRequest) StateResponse
      +addLuggage(req: AddLuggageRequest) StateResponse
      +undo() StateResponse
      +removeLuggage(luggageId: String) StateResponse
    }
    class ResponsePresenter {
      -session : TripSession
      -catalog : CatalogRepository
      -airlinePolicies : AirlinePolicyProvider
      -findingProviders : List~FindingProvider~
      -luggageAdvice : LuggageAdviceProvider
      -tipProvider : TipProvider
      +ResponsePresenter(session: TripSession, catalog: CatalogRepository, airlinePolicies: AirlinePolicyProvider, findingProviders: List~FindingProvider~, luggageAdvice: LuggageAdviceProvider, tipProvider: TipProvider)
      +presentState() StateResponse
      +presentCatalog() CatalogResponse
      -collectFindings() List~ComplianceFinding~
    }
  }
  class TripSession
  class ReadinessChecker
  class CatalogRepository
  class AirlinePolicyProvider
  class FindingProvider
  class LuggageAdviceProvider
  class TipProvider
  class StateResponse
  class CatalogResponse
  class ReadinessReport
  class ErrorResponse
  Main ..> PackWiseApplication : «create»
  PackWiseApplication "1" --> "0..1" ApiController : controller
  PackWiseApplication ..> TripSession : «create» and wires
  PackWiseApplication ..> ResponsePresenter : «create»
  PackWiseApplication ..> ReadinessChecker : «create»
  ApiController "1" --> "1" TripSession : session
  ApiController "1" --> "1" ResponsePresenter : presenter
  ApiController "1" --> "1" ReadinessChecker : readinessChecker
  ApiController ..> ReadinessReport : returns
  ApiController ..> ErrorResponse : «create» on error
  ResponsePresenter "1" --> "1" TripSession : session
  ResponsePresenter "1" --> "1" CatalogRepository : catalog
  ResponsePresenter "1" --> "1" AirlinePolicyProvider : airlinePolicies
  ResponsePresenter "1" o-- "0..*" FindingProvider : findingProviders
  ResponsePresenter "1" --> "1" LuggageAdviceProvider : luggageAdvice
  ResponsePresenter "1" --> "1" TipProvider : tipProvider
  ResponsePresenter ..> StateResponse : «create»
  ResponsePresenter ..> CatalogResponse : «create»
  note for PackWiseApplication "Composition root: creates and wires every object"
  classDef external fill:#f2f2f2,stroke:#999,color:#555,stroke-dasharray:4 3
  cssClass "TripSession,ReadinessChecker,CatalogRepository,AirlinePolicyProvider,FindingProvider,LuggageAdviceProvider,TipProvider,StateResponse,CatalogResponse,ReadinessReport,ErrorResponse" external
```

## CD-10 Web: request and response objects

```mermaid
classDiagram
  direction TB
  namespace Requests {
    class CreateTripRequest {
      <<record>>
      -destinationCode : String
      -season : String
      -purpose : String
      -durationDays : int
      -airlineTier : String
      +CreateTripRequest(destinationCode: String, season: String, purpose: String, durationDays: int, airlineTier: String)
      +destinationCode() String
      +season() String
      +purpose() String
      +durationDays() int
      +airlineTier() String
      +toSeason() Season
      +toPurpose() TripPurpose
    }
    class AddItemRequest {
      <<record>>
      -itemType : String
      -name : String
      -category : String
      -weightKg : double
      -volumeL : double
      -liquidMl : int
      -batteryMah : int
      -tags : List~String~
      -targetBagId : String
      +AddItemRequest(itemType: String, name: String, category: String, weightKg: double, volumeL: double, liquidMl: int, batteryMah: int, tags: List~String~, targetBagId: String)
      +itemType() String
      +name() String
      +category() String
      +weightKg() double
      +volumeL() double
      +liquidMl() int
      +batteryMah() int
      +tags() List~String~
      +targetBagId() String
      +toItemTags() Set~ItemTag~
    }
    class UpdateItemRequest {
      <<record>>
      -weightKg : double
      -volumeL : double
      -liquidMl : Integer
      -batteryMah : Integer
      +UpdateItemRequest(weightKg: double, volumeL: double, liquidMl: Integer, batteryMah: Integer)
      +weightKg() double
      +volumeL() double
      +liquidMl() Integer
      +batteryMah() Integer
    }
    class MoveItemRequest {
      <<record>>
      -targetContainerId : String
      +MoveItemRequest(targetContainerId: String)
      +targetContainerId() String
    }
    class AddLuggageRequest {
      <<record>>
      -category : String
      +AddLuggageRequest(category: String)
      +category() String
    }
    class EnumParser {
      -EnumParser()
      ~parse(type: Class~E~, value: String, fieldLabel: String)$ E
    }
  }
  namespace Responses {
    class StateResponse {
      <<record>>
      -trip : TripView
      -findings : List~ComplianceFinding~
      -advisory : AdvisoryView
      +StateResponse(trip: TripView, findings: List~ComplianceFinding~, advisory: AdvisoryView)
      +trip() TripView
      +findings() List~ComplianceFinding~
      +advisory() AdvisoryView
    }
    class TripView {
      <<record>>
      -destination : Destination
      -season : Season
      -purpose : TripPurpose
      -durationDays : int
      -airlinePolicy : AirlinePolicy
      -aboveAllowedAmount : boolean
      -maxLuggage : int
      -canUndo : boolean
      -plannedVolumeL : double
      -plannedWeightKg : double
      -unpackedItems : List~PackableItem~
      -luggageContainers : List~LuggageView~
      +TripView(destination: Destination, season: Season, purpose: TripPurpose, durationDays: int, airlinePolicy: AirlinePolicy, aboveAllowedAmount: boolean, maxLuggage: int, canUndo: boolean, plannedVolumeL: double, plannedWeightKg: double, unpackedItems: List~PackableItem~, luggageContainers: List~LuggageView~)
      +destination() Destination
      +season() Season
      +purpose() TripPurpose
      +durationDays() int
      +airlinePolicy() AirlinePolicy
      +aboveAllowedAmount() boolean
      +maxLuggage() int
      +canUndo() boolean
      +plannedVolumeL() double
      +plannedWeightKg() double
      +unpackedItems() List~PackableItem~
      +luggageContainers() List~LuggageView~
      +from(trip: Trip, canUndo: boolean)$ TripView
    }
    class LuggageView {
      <<record>>
      -id : String
      -name : String
      -category : String
      -cabinBag : boolean
      -dimensions : String
      -maxCapacityL : double
      -usedVolumeL : double
      -fillPercentage : double
      -capacityStatus : CapacityStatus
      -overflowing : boolean
      -emptyWeightKg : double
      -totalWeightKg : double
      -airlineWeightLimitKg : double
      -items : List~PackableItem~
      +LuggageView(id: String, name: String, category: String, cabinBag: boolean, dimensions: String, maxCapacityL: double, usedVolumeL: double, fillPercentage: double, capacityStatus: CapacityStatus, overflowing: boolean, emptyWeightKg: double, totalWeightKg: double, airlineWeightLimitKg: double, items: List~PackableItem~)
      +id() String
      +name() String
      +category() String
      +cabinBag() boolean
      +dimensions() String
      +maxCapacityL() double
      +usedVolumeL() double
      +fillPercentage() double
      +capacityStatus() CapacityStatus
      +overflowing() boolean
      +emptyWeightKg() double
      +totalWeightKg() double
      +airlineWeightLimitKg() double
      +items() List~PackableItem~
      +from(bag: Luggage, policy: AirlinePolicy)$ LuggageView
    }
    class AdvisoryView {
      <<record>>
      -recommendedBagType : String
      -recommendedFeatures : List~String~
      -tips : List~String~
      +AdvisoryView(recommendedBagType: String, recommendedFeatures: List~String~, tips: List~String~)
      +recommendedBagType() String
      +recommendedFeatures() List~String~
      +tips() List~String~
      +from(luggageAdvice: LuggageAdviceProvider, tipProvider: TipProvider)$ AdvisoryView
    }
    class CatalogResponse {
      <<record>>
      -destinations : List~Destination~
      -airlineTiers : List~AirlinePolicy~
      -seasons : List~Season~
      -purposes : List~TripPurpose~
      -tags : List~ItemTag~
      +CatalogResponse(destinations: List~Destination~, airlineTiers: List~AirlinePolicy~, seasons: List~Season~, purposes: List~TripPurpose~, tags: List~ItemTag~)
      +destinations() List~Destination~
      +airlineTiers() List~AirlinePolicy~
      +seasons() List~Season~
      +purposes() List~TripPurpose~
      +tags() List~ItemTag~
    }
    class ErrorResponse {
      <<record>>
      -error : String
      +ErrorResponse(error: String)
      +error() String
    }
  }
  class ApiController
  class Trip
  class Luggage
  class PackableItem
  class ComplianceFinding
  class Destination
  class AirlinePolicy
  class LuggageAdviceProvider
  class TipProvider
  ApiController ..> CreateTripRequest : uses
  ApiController ..> AddItemRequest : uses
  ApiController ..> UpdateItemRequest : uses
  ApiController ..> MoveItemRequest : uses
  ApiController ..> AddLuggageRequest : uses
  CreateTripRequest ..> EnumParser : uses
  AddItemRequest ..> EnumParser : uses
  StateResponse "1" *-- "1" TripView : trip
  StateResponse "1" *-- "1" AdvisoryView : advisory
  StateResponse --> "0..*" ComplianceFinding : findings
  TripView "1" *-- "0..5" LuggageView : luggageContainers
  TripView --> "0..*" PackableItem : unpackedItems
  TripView --> "1" Destination : destination
  TripView --> "1" AirlinePolicy : airlinePolicy
  TripView ..> Trip : from(trip)
  LuggageView --> "0..*" PackableItem : items
  LuggageView ..> Luggage : from(bag)
  AdvisoryView ..> LuggageAdviceProvider : from()
  AdvisoryView ..> TipProvider : from()
  CatalogResponse --> "0..*" Destination : destinations
  CatalogResponse --> "0..*" AirlinePolicy : airlineTiers
  classDef external fill:#f2f2f2,stroke:#999,color:#555,stroke-dasharray:4 3
  cssClass "ApiController,Trip,Luggage,PackableItem,ComplianceFinding,Destination,AirlinePolicy,LuggageAdviceProvider,TipProvider" external
```

## CD-11 GUI: page object, server access and helpers

```mermaid
classDiagram
  direction TB
  namespace Page {
    class PackWiseGUI {
      +UNPACKED_ID : string$
      -api : ApiClient
      -itemMenu : ItemMenu
      -toast : Toast
      -tripForm : TripForm
      -addItemForm : AddItemForm
      -summary : TripSummaryView
      -unpackedList : UnpackedListView
      -bagsGrid : HTMLElement
      -bagColumns : BagColumnView
      -dragDrop : DragDropController
      -compliance : CompliancePanel
      -advice : AdvicePanel
      -readiness : ReadinessPanel
      -addBagButtons : NodeList
      -undoButton : HTMLButtonElement
      -readinessButton : HTMLButtonElement
      -state : StateResponse
      +PackWiseGUI(api: ApiClient)
      +start() Promise~void~
      +configureTrip(destCode: string, season: string, purpose: string, days: number, tier: string) Promise~boolean~
      +addItem(itemType: string, name: string, weightKg: number, volumeL: number, liquidMl: number, batteryMah: number, tags: string[]) Promise~boolean~
      +editItemSize(itemId: string, weightKg: number, volumeL: number, liquidMl: number, batteryMah: number) Promise~boolean~
      +removeItem(itemId: string) Promise~boolean~
      +moveItem(itemId: string, targetContainerId: string) Promise~boolean~
      +viewComplianceAndTips() Promise~boolean~
      +addExtraLuggage(category: string) Promise~boolean~
      +removeLuggage(bagId: string) Promise~boolean~
      +checkReadiness() Promise~boolean~
      +undo() Promise~boolean~
      -wireButtons()
      -applyServerState(request: Promise~StateResponse~) Promise~boolean~
      -openItemMenu(anchor: HTMLElement, item: PackableItem, currentContainerId: string)
      -promptItemSize(item: PackableItem)
      -render()
    }
  }
  namespace Helpers {
    class ApiClient {
      +getCatalog() Promise~CatalogResponse~
      +getState() Promise~StateResponse~
      +undo() Promise~StateResponse~
      +checkReadiness() Promise~ReadinessReport~
      +createTrip(req: CreateTripRequest) Promise~StateResponse~
      +addItem(req: AddItemRequest) Promise~StateResponse~
      +updateItem(itemId: string, req: UpdateItemRequest) Promise~StateResponse~
      +deleteItem(itemId: string) Promise~StateResponse~
      +moveItem(itemId: string, req: MoveItemRequest) Promise~StateResponse~
      +addLuggage(req: AddLuggageRequest) Promise~StateResponse~
      +deleteLuggage(bagId: string) Promise~StateResponse~
      -request(path: string, method: string = 'GET', body: Object = null) Promise~Object~
    }
    class ItemMenu {
      -menuEl : HTMLElement
      -anchor : HTMLElement
      +ItemMenu()
      +toggle(anchor: HTMLElement, entries: Object[])
      +close()
      -createEntry(entry: Object) HTMLElement
      -position(menu: HTMLElement, anchor: HTMLElement)
    }
    class Toast {
      +DISPLAY_MS : number$
      -element : HTMLElement
      -timer : number
      +Toast(element: HTMLElement)
      +show(message: string)
    }
    class UiFormat {
      +TAG_LABELS : Object$
      +SEVERITY_LABELS : Object$
      +SEVERITY_RANK : Object$
      +ICONS : Object$
      +allowanceSummary(policy: AirlinePolicy)$ string
      +shortBagName(bag: LuggageView)$ string
      +titleCase(str: string)$ string
      +escapeHtml(str: string)$ string
      +tagLabel(tag: string)$ string
      +severityLabel(severity: string)$ string
      +worstSeverity(findings: ComplianceFinding[])$ string
      +capacityStatus(pct: number)$ string
      +itemIcon(item: PackableItem)$ string
      +bagSvg(bag: LuggageView)$ string
    }
  }
  class ApiController
  class ViewObjects
  PackWiseGUI "1" --> "1" ApiClient : api
  PackWiseGUI "1" *-- "1" ItemMenu : itemMenu
  PackWiseGUI "1" *-- "1" Toast : toast
  PackWiseGUI "1" *-- "10" ViewObjects : see CD-12
  PackWiseGUI ..> UiFormat : uses
  ApiClient ..> ApiController : HTTP / JSON
  note for PackWiseGUI "The webpage as one object. main.js runs new PackWiseGUI(new ApiClient()).start()"
  note for ApiClient "StateResponse, TripView etc. are the JSON forms of the server classes (CD-10)"
  classDef external fill:#f2f2f2,stroke:#999,color:#555,stroke-dasharray:4 3
  cssClass "ApiController,ViewObjects" external
```

## CD-12 GUI: view objects

```mermaid
classDiagram
  direction TB
  namespace Forms {
    class TripForm {
      -form : HTMLFormElement
      -destinationSelect : HTMLSelectElement
      -seasonSelect : HTMLSelectElement
      -purposeSelect : HTMLSelectElement
      -durationInput : HTMLInputElement
      -airlineSelect : HTMLSelectElement
      +TripForm(onSubmit: Function)
      +fillOptions(catalog: CatalogResponse)
      +showTrip(trip: TripView)
      -populate(select: HTMLSelectElement, options: Object[])$
    }
    class AddItemForm {
      +PLACEHOLDERS : Object$
      -form : HTMLFormElement
      -typeSelect : HTMLSelectElement
      -nameInput : HTMLInputElement
      -weightInput : HTMLInputElement
      -volumeInput : HTMLInputElement
      -liquidMlInput : HTMLInputElement
      -liquidField : HTMLElement
      -batteryMahInput : HTMLInputElement
      -batteryField : HTMLElement
      -fragileInput : HTMLInputElement
      +AddItemForm(onSubmit: Function)
      +reset()
      -syncTypeFields()
    }
  }
  namespace PackingArea {
    class TripSummaryView {
      -factsBox : HTMLElement
      -totalsBadge : HTMLElement
      -overAllowanceBanner : HTMLElement
      +TripSummaryView()
      +render(trip: TripView)
    }
    class UnpackedListView {
      +CONTAINER_ID : string$
      -countLabel : HTMLElement
      -searchInput : HTMLInputElement
      -dropZone : HTMLElement
      -itemCards : ItemCardView
      -lastTrip : TripView
      -lastFindingsByItem : Object
      +UnpackedListView(dragDrop: DragDropController, itemCards: ItemCardView)
      +render(trip: TripView, findingsByItem: Object)
      -matches(item: PackableItem, query: string)$ boolean
    }
    class BagColumnView {
      -dragDrop : DragDropController
      -itemCards : ItemCardView
      -onRemove : Function
      +BagColumnView(dragDrop: DragDropController, itemCards: ItemCardView, onRemove: Function)
      +create(bag: LuggageView, bagFindings: ComplianceFinding[], findingsByItem: Object) HTMLElement
      -meterHtml(kind: string, label: string, valueHtml: string, pct: number, status: string, extraClass: string = '')$ string
    }
    class ItemCardView {
      -dragDrop : DragDropController
      -onMenu : Function
      -onDragStart : Function
      +ItemCardView(dragDrop: DragDropController, onMenu: Function, onDragStart: Function)
      +create(item: PackableItem, containerId: string, itemFindings: ComplianceFinding[]) HTMLElement
    }
    class DragDropController {
      -onDrop : Function
      -bagsById : Map~string, LuggageView~
      -dragState : Object
      +DragDropController(onDrop: Function)
      +setBags(bags: LuggageView[])
      +makeDraggable(card: HTMLElement, item: PackableItem, sourceId: string, onStart: Function)
      +makeDropZone(zone: HTMLElement)
      +endDrag()
      -showPreview(zone: HTMLElement)
      -clearPreview(zone: HTMLElement)$
    }
  }
  namespace Panels {
    class CompliancePanel {
      -summaryPills : HTMLElement
      -findingsList : HTMLElement
      +CompliancePanel(onRefresh: Function)
      +render(findings: ComplianceFinding[])
      -renderPills(findings: ComplianceFinding[])
      -renderList(findings: ComplianceFinding[])
    }
    class AdvicePanel {
      -advisoryBox : HTMLElement
      -tipsList : HTMLElement
      +AdvicePanel()
      +render(advisory: AdvisoryView)
    }
    class ReadinessPanel {
      -panel : HTMLElement
      +ReadinessPanel()
      +show(report: ReadinessReport)
      +hide()
    }
  }
  class PackWiseGUI
  class UiFormat
  PackWiseGUI "1" *-- "1" TripForm : tripForm
  PackWiseGUI "1" *-- "1" AddItemForm : addItemForm
  PackWiseGUI "1" *-- "1" TripSummaryView : summary
  PackWiseGUI "1" *-- "1" UnpackedListView : unpackedList
  PackWiseGUI "1" *-- "1" BagColumnView : bagColumns
  PackWiseGUI "1" *-- "1" DragDropController : dragDrop
  PackWiseGUI "1" *-- "1" CompliancePanel : compliance
  PackWiseGUI "1" *-- "1" AdvicePanel : advice
  PackWiseGUI "1" *-- "1" ReadinessPanel : readiness
  PackWiseGUI ..> ItemCardView : «create»
  UnpackedListView "1" --> "1" ItemCardView : itemCards
  BagColumnView "1" --> "1" ItemCardView : itemCards
  BagColumnView "1" --> "1" DragDropController : dragDrop
  ItemCardView "1" --> "1" DragDropController : dragDrop
  UnpackedListView ..> DragDropController : uses
  note for UiFormat "Every view class uses the UiFormat helpers (CD-11)"
  classDef external fill:#f2f2f2,stroke:#999,color:#555,stroke-dasharray:4 3
  cssClass "PackWiseGUI,UiFormat" external
```
