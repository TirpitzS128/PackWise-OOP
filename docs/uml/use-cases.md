# PackWise — Use Case Diagram & Descriptions

![PackWise Use Case Diagram|616](images/use-case-diagram.svg)

Each use case represents a complete, independent functional goal initiated by the **Traveler** actor and corresponds 1-to-1 to a unique UML Sequence Diagram (`SD-01` through `SD-08`). Internal system processes—such as Strategy-based starter-list generation, Observer-based capacity/compliance re-evaluation, Memento snapshotting, and atomic local JSON persistence—execute automatically inside those sequences rather than appearing as artificial actor-less ovals.

## Use Case Descriptions

### UC-01 Configure Trip

| Field | Description |
|---|---|
| **UC Reference Name/Number** | UC-01 Configure Trip |
| **Overview** | The Traveler selects a destination, season, trip purpose, duration (1–60 days), and airline tier, then clicks "Generate starter pack". The system instantiates a new `Trip` with the selected Flyweight `AirlinePolicy`, provisions the luggage containers included by that airline tier, generates a context-aware packing list via the purpose's `PackingStrategy` (badging matching items `RECOMMENDED` first), notifies all registered `TripObserver`s, and displays the initialized packing workspace. |
| **Sequence Realization** | SD-01 Configure Trip |
| **Actors** | Traveler |

### UC-02 Add Custom Item

| Field | Description |
|---|---|
| **UC Reference Name/Number** | UC-02 Add Custom Item |
| **Overview** | The Traveler adds a custom item to the "To pack" list by choosing an item type (`GENERAL`, `LIQUID`, `BATTERY`, `FOOD`, or `DOCUMENT`) and entering its name, weight (kg), and volume (L), plus milliliters for liquids or mAh capacity for batteries. `PackableItemFactory` instantiates the matching `PackableItem` subclass (`LiquidItem`, `BatteryItem`, or `PackableItem`), attaches it to the trip, and triggers observer re-evaluation of compliance findings and advisories. |
| **Sequence Realization** | SD-02 Add Custom Item |
| **Actors** | Traveler |

### UC-03 Edit Item Size

| Field | Description |
|---|---|
| **UC Reference Name/Number** | UC-03 Edit Item Size |
| **Overview** | The Traveler opens an item's action menu and edits its weight, volume, and subtype measurement (milliliters for `LiquidItem` or mAh for `BatteryItem`). The item updates polymorphically via the Template Method `PackableItem.resize(ItemSize)` (`#resizeContents`), and the system recalculates bag utilization, overflow alerts, and security compliance. |
| **Sequence Realization** | SD-03 Edit Item Size |
| **Actors** | Traveler |

### UC-04 Remove Item

| Field | Description |
|---|---|
| **UC Reference Name/Number** | UC-04 Remove Item |
| **Overview** | The Traveler removes an item from either the "To pack" list or a luggage container. If the item ID is invalid, the system displays a toast error without mutating state; otherwise it removes the item and updates bag meters, compliance checks, and luggage advisories. |
| **Sequence Realization** | SD-04 Remove Item |
| **Actors** | Traveler |

### UC-05 Move / Pack Item

| Field | Description |
|---|---|
| **UC Reference Name/Number** | UC-05 Move / Pack Item |
| **Overview** | The Traveler packs an item into a luggage container, moves it between bags, or returns it to "To pack" using HTML5 drag-and-drop (with a live volume/weight fit forecast) or the item action menu. The system validates the destination container, transfers the item, and updates bag overflow status and airline/security/customs/passport compliance rules. |
| **Sequence Realization** | SD-05 Move / Pack Item |
| **Actors** | Traveler |

### UC-06 Add Extra Luggage

| Field | Description |
|---|---|
| **UC Reference Name/Number** | UC-06 Add Extra Luggage |
| **Overview** | The Traveler adds an extra Personal Item, Carry-On, or Checked Bag (up to `Trip.MAX_LUGGAGE = 5` total bags) via `LuggageFactory`. Whenever active bag counts exceed the selected airline tier's normal allowance, `AirlineLimitRule` and the summary banner keep an always-on extra-baggage warning active. |
| **Sequence Realization** | SD-06 Add Extra Luggage |
| **Actors** | Traveler |

### UC-07 Remove Luggage

| Field | Description |
|---|---|
| **UC Reference Name/Number** | UC-07 Remove Luggage |
| **Overview** | The Traveler removes an active luggage container. All items packed inside that container are automatically returned to the "To pack" list so no items are lost, and the system re-evaluates baggage allowances, overflow alerts, and compliance findings. |
| **Sequence Realization** | SD-07 Remove Luggage |
| **Actors** | Traveler |

### UC-08 Check Departure Readiness

| Field | Description |
|---|---|
| **UC Reference Name/Number** | UC-08 Check Departure Readiness |
| **Overview** | The Traveler clicks "Check readiness" to obtain an explicit pre-departure verdict. `ReadinessChecker` inspects all active findings via `ComplianceFinding.isDepartureBlocker()` along with packed and unpacked-recommended item counts, returning a "Ready to Go!" or "Not Ready Yet" checklist that separates must-fix departure blockers from non-blocking heads-ups. |
| **Sequence Realization** | SD-08 Check Departure Readiness |
| **Actors** | Traveler |
