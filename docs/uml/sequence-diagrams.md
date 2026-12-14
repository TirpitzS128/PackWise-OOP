# PackWise — Sequence Diagrams (`SD-01` through `SD-08`)

Each Sequence Diagram realizes its corresponding Use Case (`UC-01` through `UC-08`) 1-to-1, tracing the exact method calls from the **Traveler** actor across **Boundary** objects (`PackWiseGUI` and its view classes, `ApiClient`), **Control** objects (`ApiController`, `TripSession`, `ReadinessChecker`, `ResponsePresenter`), and **Entity / Policy** objects (`Trip`, `Luggage`, `PackableItem`, `AirlinePolicy`, `PackingStrategy`, `TripObserver`s).

| Diagram | Use Case Realized | Primary Collaborators |
|---|---|---|
| **SD-01** | UC-01 Configure Trip | `TripForm`, `PackWiseGUI`, `ApiController`, `TripSession`, `DataRepository`, `AirlinePolicyFactory`, `PackingStrategy`, `Trip`, `TripObserver` |
| **SD-02** | UC-02 Add Custom Item | `AddItemForm`, `PackWiseGUI`, `ApiController`, `TripSession`, `PackableItemFactory`, `PackableItem` (`LiquidItem` / `BatteryItem`), `Trip`, `TripMemento`, `TripObserver` |
| **SD-03** | UC-03 Edit Item Size | `ItemCardView`, `ItemMenu`, `PackWiseGUI`, `ApiController`, `TripSession`, `ItemSize`, `PackableItem.resize()`, `TripObserver` |
| **SD-04** | UC-04 Remove Item | `ItemMenu`, `PackWiseGUI`, `Toast`, `ApiController`, `TripSession`, `Trip`, `Luggage`, `TripObserver` |
| **SD-05** | UC-05 Move / Pack Item | `DragDropController`, `PackWiseGUI`, `ApiController`, `TripSession`, `Trip`, `Luggage`, `TripObserver` |
| **SD-06** | UC-06 Add Extra Luggage | `PackWiseGUI`, `Toast`, `ApiController`, `TripSession`, `Trip`, `LuggageFactory`, `TripObserver` |
| **SD-07** | UC-07 Remove Luggage | `BagColumnView`, `PackWiseGUI`, `ApiController`, `TripSession`, `Trip`, `Luggage`, `TripObserver` |
| **SD-08** | UC-08 Check Departure Readiness | `PackWiseGUI`, `ApiController`, `TripSession`, `ReadinessChecker`, `FindingProvider`, `ComplianceFinding`, `Trip`, `ReadinessPanel` |

---

## SD-01 Configure Trip (UC-01)

```mermaid
sequenceDiagram
  actor Traveler
  participant form as tripForm:TripForm
  participant gui as gui:PackWiseGUI
  participant api as api:ApiClient
  participant ctl as controller:ApiController
  participant req as req:CreateTripRequest
  participant ses as session:TripSession
  participant cat as catalog:DataRepository
  participant pol as policies:AirlinePolicyFactory
  participant strat as strategy:PackingStrategy
  participant obs as observers:TripObserver
  participant pres as presenter:ResponsePresenter

  Traveler->>+form: select destination, season, purpose, days, tier & submit
  form->>+gui: configureTrip(destCode, season, purpose, days, tier)
  gui->>+api: createTrip(req)
  api->>+ctl: createTrip(req) [POST /api/trip]
  ctl->>+req: toSeason() / toPurpose()
  req-->>-ctl: season, purpose
  ctl->>+ses: createTrip(destCode, season, purpose, durationDays, airlineTier)
  ses->>+cat: findDestinationByCode(destCode)
  cat-->>-ses: destination: Destination
  ses->>+pol: fromCode(airlineTier)
  pol-->>-ses: policy: AirlinePolicy (Flyweight)
  create participant trip as trip:Trip
  ses->>trip: new Trip(destination, season, purpose, durationDays, policy)
  loop for each bag included by airline policy allowance
    ses->>+trip: addNewLuggage(category)
    trip-->>-ses: bag: Luggage
  end
  ses->>+strat: generateStarterList(destination, season, durationDays, catalog, itemFactory)
  Note right of strat: Template Method badges matching items<br/>RECOMMENDED first, adds purpose extras,<br/>and appends remaining catalog templates
  strat-->>-ses: starterItems: List<PackableItem>
  loop for each item in starterItems
    ses->>+trip: addUnpackedItem(item)
    deactivate trip
  end
  ses->>ses: openTrip(trip)
  activate ses
  loop for each registered TripObserver (Capacity, Compliance, Recommender, Tips, AutoSaver)
    ses->>+obs: onTripUpdated(trip)
    deactivate obs
  end
  deactivate ses
  ses-->>-ctl: trip
  ctl->>+pres: presentState()
  pres-->>-ctl: state: StateResponse
  ctl-->>-api: StateResponse (JSON)
  api-->>-gui: state
  gui->>gui: applyServerState() & render()
  Note right of gui: updates summary bar, To-Pack list,<br/>bag columns, compliance & advice panels
  gui-->>-form: true
  deactivate form
```

## SD-02 Add Custom Item (UC-02)

```mermaid
sequenceDiagram
  actor Traveler
  participant form as addItemForm:AddItemForm
  participant gui as gui:PackWiseGUI
  participant api as api:ApiClient
  participant ctl as controller:ApiController
  participant req as req:AddItemRequest
  participant ses as session:TripSession
  participant fac as itemFactory:PackableItemFactory
  participant item as item:PackableItem
  participant trip as trip:Trip
  participant hist as history:TripHistory
  participant obs as observers:TripObserver
  participant pres as presenter:ResponsePresenter

  Traveler->>+form: select type, enter name, weight, volume (ml / mAh) & submit
  form->>+gui: addItem(itemType, name, weightKg, volumeL, liquidMl, batteryMah, tags)
  gui->>+api: addItem(req)
  api->>+ctl: addItem(req) [POST /api/items]
  ctl->>+req: toItemTags()
  req-->>-ctl: tags: Set<ItemTag>
  ctl->>+ses: addCustomItem(itemType, name, category, weightKg, volumeL, liquidMl, batteryMah, tags, targetBagId)
  ses->>+fac: create(itemType, name, category, weightKg, volumeL, liquidMl, batteryMah, tags)
  alt itemType == "LIQUID"
    fac->>item: new LiquidItem(id, name, category, weightKg, volumeL, liquidMl, tags)
  else itemType == "BATTERY"
    fac->>item: new BatteryItem(id, name, category, weightKg, volumeL, batteryMah, tags)
  else GENERAL, FOOD, or DOCUMENT
    fac->>item: new PackableItem(id, name, category, weightKg, volumeL, tags)
  end
  fac-->>-ses: item
  ses->>+item: markAddedByTraveler()
  deactivate item
  ses->>+trip: createMemento()
  trip-->>-ses: memento: TripMemento
  ses->>+trip: addItem(item, targetContainerId)
  deactivate trip
  ses->>+hist: save(memento)
  deactivate hist
  loop for each registered TripObserver (Capacity, Compliance, Recommender, Tips, AutoSaver)
    ses->>+obs: onTripUpdated(trip)
    deactivate obs
  end
  ses-->>-ctl: item
  ctl->>+pres: presentState()
  pres-->>-ctl: state: StateResponse
  ctl-->>-api: StateResponse (JSON)
  api-->>-gui: state
  gui->>gui: applyServerState() & render()
  gui-->>-form: true
  opt added == true
    form->>form: reset()
  end
  deactivate form
```

## SD-03 Edit Item Size (UC-03)

```mermaid
sequenceDiagram
  actor Traveler
  participant card as itemCards:ItemCardView
  participant menu as itemMenu:ItemMenu
  participant gui as gui:PackWiseGUI
  participant api as api:ApiClient
  participant ctl as controller:ApiController
  participant ses as session:TripSession
  participant trip as trip:Trip
  participant item as item:PackableItem
  participant hist as history:TripHistory
  participant obs as observers:TripObserver
  participant pres as presenter:ResponsePresenter

  Traveler->>card: click item menu button
  card->>+gui: openItemMenu(anchor, item, containerId)
  gui->>+menu: toggle(anchor, entries)
  deactivate menu
  deactivate gui
  Traveler->>menu: choose "Edit weight & size"
  menu->>+gui: promptItemSize(item)
  gui->>Traveler: prompt weight (kg), volume (L), and ml or mAh if applicable
  Traveler-->>gui: weightKg, volumeL, liquidMl, batteryMah
  gui->>gui: editItemSize(itemId, weightKg, volumeL, liquidMl, batteryMah)
  activate gui
  gui->>+api: updateItem(itemId, req)
  api->>+ctl: updateItem(itemId, req) [PUT /api/items/{id}]
  ctl->>+ses: updateItemSizing(itemId, weightKg, volumeL, liquidMl, batteryMah)
  create participant size as size:ItemSize
  ses->>size: new ItemSize(weightKg, volumeL, liquidMl, batteryMah)
  ses->>+trip: createMemento()
  trip-->>-ses: memento
  ses->>+trip: findItem(itemId)
  trip-->>-ses: item
  ses->>+item: resize(size)
  item->>item: resizeContents(size)
  Note right of item: Polymorphic hook (LSP): LiquidItem updates<br/>liquidMl, BatteryItem updates batteryMah
  deactivate item
  ses->>+hist: save(memento)
  deactivate hist
  loop for each registered TripObserver
    ses->>+obs: onTripUpdated(trip)
    deactivate obs
  end
  deactivate ses
  ctl->>+pres: presentState()
  pres-->>-ctl: state: StateResponse
  ctl-->>-api: StateResponse (JSON)
  api-->>-gui: state
  gui->>gui: applyServerState() & render()
  deactivate gui
  deactivate gui
```

## SD-04 Remove Item (UC-04)

```mermaid
sequenceDiagram
  actor Traveler
  participant menu as itemMenu:ItemMenu
  participant gui as gui:PackWiseGUI
  participant toast as toast:Toast
  participant api as api:ApiClient
  participant ctl as controller:ApiController
  participant ses as session:TripSession
  participant trip as trip:Trip
  participant bag as bag:Luggage
  participant hist as history:TripHistory
  participant obs as observers:TripObserver
  participant pres as presenter:ResponsePresenter

  Traveler->>menu: choose "Remove" from item menu
  menu->>+gui: removeItem(itemId)
  gui->>+api: deleteItem(itemId)
  api->>+ctl: deleteItem(itemId) [DELETE /api/items/{id}]
  ctl->>+ses: removeItem(itemId)
  ses->>+trip: createMemento()
  trip-->>-ses: memento
  ses->>+trip: removeItem(itemId)
  trip->>trip: removeUnpackedItemById(itemId)
  opt not found in unpackedItems
    loop for each bag in luggageContainers
      trip->>+bag: removeItemById(itemId)
      bag-->>-trip: Optional<PackableItem>
    end
  end
  trip-->>-ses: Optional<PackableItem>
  alt item was found and removed
    ses->>+hist: save(memento)
    deactivate hist
    loop for each registered TripObserver
      ses->>+obs: onTripUpdated(trip)
      deactivate obs
    end
    ctl->>+pres: presentState()
    pres-->>-ctl: state: StateResponse
    ctl-->>api: StateResponse (JSON)
    api-->>gui: state
    gui->>gui: applyServerState() & render()
  else item ID not found
    ses-->>ctl: IllegalArgumentException("Item not found")
    ctl-->>api: 400 ErrorResponse(error)
    api-->>gui: Error(message)
    gui->>+toast: show(message)
    deactivate toast
  end
  deactivate ses
  deactivate ctl
  deactivate api
  deactivate gui
```

## SD-05 Move / Pack Item (UC-05)

```mermaid
sequenceDiagram
  actor Traveler
  participant dd as dragDrop:DragDropController
  participant gui as gui:PackWiseGUI
  participant api as api:ApiClient
  participant ctl as controller:ApiController
  participant req as req:MoveItemRequest
  participant ses as session:TripSession
  participant trip as trip:Trip
  participant target as target:Luggage
  participant hist as history:TripHistory
  participant obs as observers:TripObserver
  participant pres as presenter:ResponsePresenter

  Traveler->>+dd: drag item card over destination bag
  dd->>dd: showPreview(zone)
  Note right of dd: displays live "Fits / Tight fit / Won't fit"<br/>volume & weight forecast before drop
  Traveler->>dd: drop item card
  alt dropped onto a different container
    dd->>+gui: moveItem(itemId, targetContainerId)
    gui->>+api: moveItem(itemId, req)
    api->>+ctl: moveItem(itemId, req) [POST /api/items/{id}/move]
    ctl->>+req: targetContainerId()
    req-->>-ctl: targetContainerId
    ctl->>+ses: moveItem(itemId, targetContainerId)
    ses->>+trip: createMemento()
    trip-->>-ses: memento
    ses->>+trip: moveItem(itemId, targetContainerId)
    trip->>trip: removeItem(itemId)
    alt targetContainerId is a Luggage bag
      trip->>+target: addItem(item)
      deactivate target
    else targetContainerId == "UNPACKED"
      trip->>trip: addUnpackedItem(item)
    end
    deactivate trip
    ses->>+hist: save(memento)
    deactivate hist
    loop for each registered TripObserver (Capacity, Compliance, Recommender, Tips, AutoSaver)
      ses->>+obs: onTripUpdated(trip)
      deactivate obs
    end
    deactivate ses
    ctl->>+pres: presentState()
    pres-->>-ctl: state: StateResponse
    ctl-->>-api: StateResponse (JSON)
    api-->>-gui: state
    gui->>gui: applyServerState() & render()
    deactivate gui
  end
  dd->>dd: endDrag()
  deactivate dd
```

## SD-06 Add Extra Luggage (UC-06)

```mermaid
sequenceDiagram
  actor Traveler
  participant gui as gui:PackWiseGUI
  participant toast as toast:Toast
  participant api as api:ApiClient
  participant ctl as controller:ApiController
  participant req as req:AddLuggageRequest
  participant ses as session:TripSession
  participant trip as trip:Trip
  participant lf as LuggageFactory
  participant hist as history:TripHistory
  participant obs as observers:TripObserver
  participant pres as presenter:ResponsePresenter

  Traveler->>+gui: click "+ Personal item" / "+ Carry-on" / "+ Checked bag"
  gui->>gui: addExtraLuggage(category)
  gui->>+api: addLuggage(req)
  api->>+ctl: addLuggage(req) [POST /api/luggage]
  ctl->>+req: category()
  req-->>-ctl: category
  ctl->>+ses: addExtraLuggage(category)
  ses->>+trip: createMemento()
  trip-->>-ses: memento
  ses->>+trip: addNewLuggage(category)
  alt luggageContainers.size() >= MAX_LUGGAGE (5)
    trip-->>ses: IllegalArgumentException("at most 5 bags")
    ses-->>ctl: IllegalArgumentException
    ctl-->>api: 400 ErrorResponse(error)
    api-->>gui: Error(message)
    gui->>+toast: show(message)
    deactivate toast
  else room for another bag
    trip->>+lf: create(category, nextNumber)
    create participant bag as bag:Luggage
    lf->>bag: createDefault(nextNumber)
    lf-->>-trip: bag
    trip->>trip: addLuggage(bag)
    trip-->>-ses: bag
    ses->>+hist: save(memento)
    deactivate hist
    loop for each registered TripObserver
      ses->>+obs: onTripUpdated(trip)
      Note right of obs: AirlineLimitRule flags extra-luggage<br/>warning when count exceeds tier allowance
      deactivate obs
    end
    ses-->>-ctl: bag
    ctl->>+pres: presentState()
    pres-->>-ctl: state: StateResponse
    ctl-->>api: StateResponse (JSON)
    api-->>gui: state
    gui->>gui: applyServerState() & render()
  end
  deactivate ctl
  deactivate api
  deactivate gui
```

## SD-07 Remove Luggage (UC-07)

```mermaid
sequenceDiagram
  actor Traveler
  participant cols as bagColumns:BagColumnView
  participant gui as gui:PackWiseGUI
  participant api as api:ApiClient
  participant ctl as controller:ApiController
  participant ses as session:TripSession
  participant trip as trip:Trip
  participant bag as bag:Luggage
  participant hist as history:TripHistory
  participant obs as observers:TripObserver
  participant pres as presenter:ResponsePresenter

  Traveler->>cols: click bag remove button
  cols->>+gui: removeLuggage(bagId)
  gui->>+api: deleteLuggage(bagId)
  api->>+ctl: removeLuggage(luggageId) [DELETE /api/luggage/{id}]
  ctl->>+ses: removeLuggage(luggageId)
  ses->>+trip: createMemento()
  trip-->>-ses: memento
  ses->>+trip: removeLuggage(luggageId)
  trip->>+bag: getItems()
  bag-->>-trip: packedItems: List<PackableItem>
  Note right of trip: returns all items from removed bag<br/>back into unpackedItems ("To pack")
  destroy bag
  trip-xbag: luggageContainers.remove(bag)
  trip-->>-ses: Optional<Luggage>
  ses->>+hist: save(memento)
  deactivate hist
  loop for each registered TripObserver
    ses->>+obs: onTripUpdated(trip)
    deactivate obs
  end
  deactivate ses
  ctl->>+pres: presentState()
  pres-->>-ctl: state: StateResponse
  ctl-->>-api: StateResponse (JSON)
  api-->>-gui: state
  gui->>gui: applyServerState() & render()
  deactivate gui
```

## SD-08 Check Departure Readiness (UC-08)

```mermaid
sequenceDiagram
  actor Traveler
  participant gui as gui:PackWiseGUI
  participant api as api:ApiClient
  participant ctl as controller:ApiController
  participant ses as session:TripSession
  participant chk as readinessChecker:ReadinessChecker
  participant fp as provider:FindingProvider
  participant f as finding:ComplianceFinding
  participant trip as trip:Trip
  participant panel as readiness:ReadinessPanel

  Traveler->>+gui: click "Check readiness"
  gui->>gui: checkReadiness()
  gui->>+api: checkReadiness()
  api->>+ctl: checkReadiness() [GET /api/readiness]
  ctl->>+ses: getCurrentTrip()
  ses-->>-ctl: trip
  ctl->>+chk: evaluate(trip)
  loop for each FindingProvider (CapacityObserver, ComplianceObserver)
    chk->>+fp: getLatestFindings()
    fp-->>-chk: findings
    loop for each finding
      chk->>+f: isDepartureBlocker()
      f-->>-chk: departureBlocker: boolean
      alt blocks departure (PROHIBITED, ERROR, or Passport missing from cabin bag)
        Note right of chk: append to blockers list
      else non-blocking finding
        chk->>+f: getSeverity()
        f-->>-chk: severity
        opt severity == WARNING
          Note right of chk: append to warnings ("Heads up") list
        end
      end
    end
  end
  chk->>+trip: getPackedItemCount()
  trip-->>-chk: packedCount
  chk->>+trip: getUnpackedRecommendedCount()
  trip-->>-chk: recommendedLeft
  create participant rep as report:ReadinessReport
  chk->>rep: new ReadinessReport(ready, headline, packedCount, recommendedLeft, blockers, warnings)
  chk-->>-ctl: report
  ctl-->>-api: ReadinessReport (JSON)
  api-->>-gui: report
  gui->>+panel: show(report)
  Note right of panel: renders "Ready to Go!" or "Not Ready Yet"<br/>with must-fix blockers and heads-ups
  deactivate panel
  deactivate gui
```
