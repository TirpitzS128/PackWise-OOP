# PackWise — Sequence Diagrams (`SD-01` through `SD-08`)

Each Sequence Diagram realizes its corresponding Use Case (`UC-01` through `UC-08`) 1-to-1, tracing the exact method invocations and argument counts across **Boundary** objects (`PackWiseGUI` and its view classes, `ApiClient`), **Control** objects (`ApiController`, `TripSession`, `ReadinessChecker`, `ResponsePresenter`), and **Entity / Policy** objects (`Trip`, `Luggage`, `PackableItem`, `AirlinePolicy`, `PackingStrategy`, `TripObserver`s).

| Diagram | Use Case Realized | Primary Collaborators |
|---|---|---|
| **SD-01** | UC-01 Configure Trip | `TripForm`, `PackWiseGUI`, `ApiController`, `CreateTripRequest`, `TripSession`, `DataRepository`, `AirlinePolicyFactory`, `PackingStrategyFactory`, `PackingStrategy`, `Trip`, `TripHistory`, `TripObserver` |
| **SD-02** | UC-02 Add Custom Item | `AddItemForm`, `PackWiseGUI`, `ApiController`, `AddItemRequest`, `TripSession`, `PackableItemFactory`, `PackableItem` (`LiquidItem` / `BatteryItem`), `Trip`, `TripMemento`, `TripHistory`, `TripObserver` |
| **SD-03** | UC-03 Edit Item Size | `ItemCardView`, `ItemMenu`, `PackWiseGUI`, `ApiController`, `TripSession`, `ItemSize`, `PackableItem`, `Trip`, `TripHistory`, `TripObserver` |
| **SD-04** | UC-04 Remove Item | `ItemMenu`, `PackWiseGUI`, `Toast`, `ApiController`, `TripSession`, `Trip`, `Luggage`, `TripHistory`, `TripObserver` |
| **SD-05** | UC-05 Move / Pack Item | `DragDropController`, `PackWiseGUI`, `ApiController`, `MoveItemRequest`, `TripSession`, `Trip`, `Luggage`, `TripHistory`, `TripObserver` |
| **SD-06** | UC-06 Add Extra Luggage | `PackWiseGUI`, `Toast`, `ApiController`, `AddLuggageRequest`, `TripSession`, `Trip`, `LuggageFactory`, `CarryOn`, `TripHistory`, `TripObserver` |
| **SD-07** | UC-07 Remove Luggage | `BagColumnView`, `PackWiseGUI`, `Toast`, `ApiController`, `TripSession`, `Trip`, `Luggage`, `TripHistory`, `TripObserver` |
| **SD-08** | UC-08 Check Departure Readiness | `PackWiseGUI`, `ApiController`, `TripSession`, `ReadinessChecker`, `FindingProvider`, `ComplianceFinding`, `Trip`, `ReadinessReport`, `ReadinessPanel` |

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
  participant pol as airlinePolicies:AirlinePolicyFactory
  participant pprov as packingStrategies:PackingStrategyFactory
  participant strat as strategy:PackingStrategy
  participant hist as history:TripHistory
  participant obs as observer:TripObserver
  participant pres as presenter:ResponsePresenter

  Traveler->>+form: select destination, season, purpose, days, tier and submit
  form->>+gui: configureTrip(destCode, season, purpose, days, tier)
  gui->>+api: createTrip(req)
  api->>+ctl: createTrip(req)
  ctl->>+req: toSeason()
  req-->>-ctl: season: Season
  ctl->>+req: toPurpose()
  req-->>-ctl: purpose: TripPurpose
  ctl->>+ses: createTrip(destinationCode, season, purpose, durationDays, airlineTierCode)
  ses->>+cat: findDestinationByCode(destinationCode)
  cat-->>-ses: Optional<Destination>
  ses->>+pol: fromCode(airlineTierCode)
  pol-->>-ses: policy: AirlinePolicy
  create participant trip as trip:Trip
  ses->>trip: new Trip(destination, season, purpose, durationDays, policy)
  loop for each bag included by airline policy allowance
    ses->>+trip: addNewLuggage(category)
    trip-->>-ses: bag: Luggage
  end
  ses->>+pprov: forPurpose(purpose)
  pprov-->>-ses: strategy: PackingStrategy
  ses->>+cat: getItemTemplates()
  cat-->>-ses: templates: List<ItemTemplate>
  ses->>+strat: generateStarterList(destination, season, durationDays, templates, itemFactory)
  strat-->>-ses: starterItems: List<PackableItem>
  loop for each item in starterItems
    ses->>+trip: addUnpackedItem(item)
    deactivate trip
  end
  ses->>ses: openTrip(trip)
  activate ses
  ses->>+hist: clear()
  deactivate hist
  ses->>ses: notifyObservers()
  loop for each registered TripObserver
    ses->>+obs: onTripUpdated(trip)
    deactivate obs
  end
  deactivate ses
  ses-->>-ctl: trip
  ctl->>+pres: presentState()
  pres-->>-ctl: state: StateResponse
  ctl-->>-api: state: StateResponse
  api-->>-gui: state
  gui->>gui: applyServerState(request)
  activate gui
  gui->>gui: render()
  deactivate gui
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
  participant obs as observer:TripObserver
  participant pres as presenter:ResponsePresenter

  Traveler->>+form: select type, enter name, weight, volume (ml / mAh) and submit
  form->>+gui: addItem(itemType, name, weightKg, volumeL, liquidMl, batteryMah, tags)
  gui->>+api: addItem(req)
  api->>+ctl: addItem(req)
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
  ses->>ses: change(action)
  activate ses
  ses->>+trip: createMemento()
  create participant mem as memento:TripMemento
  trip->>mem: new TripMemento(unpackedItems, luggageContainers)
  trip-->>-ses: memento
  ses->>+trip: addItem(item, targetContainerId)
  deactivate trip
  ses->>+hist: save(memento)
  deactivate hist
  ses->>ses: notifyObservers()
  loop for each registered TripObserver
    ses->>+obs: onTripUpdated(trip)
    deactivate obs
  end
  deactivate ses
  ses-->>-ctl: item
  ctl->>+pres: presentState()
  pres-->>-ctl: state: StateResponse
  ctl-->>-api: state: StateResponse
  api-->>-gui: state
  gui->>gui: applyServerState(request)
  activate gui
  gui->>gui: render()
  deactivate gui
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
  participant obs as observer:TripObserver
  participant pres as presenter:ResponsePresenter

  Traveler->>card: click item menu button
  card->>+gui: openItemMenu(anchor, item, currentContainerId)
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
  api->>+ctl: updateItem(itemId, req)
  ctl->>+ses: updateItemSizing(itemId, weightKg, volumeL, liquidMl, batteryMah)
  create participant size as size:ItemSize
  ses->>size: new ItemSize(weightKg, volumeL, liquidMl, batteryMah)
  ses->>ses: change(action)
  activate ses
  ses->>+trip: createMemento()
  trip-->>-ses: memento
  ses->>+trip: findItem(itemId)
  trip-->>-ses: Optional<PackableItem>
  ses->>+item: resize(size)
  item->>item: resizeContents(size)
  deactivate item
  ses->>+hist: save(memento)
  deactivate hist
  ses->>ses: notifyObservers()
  loop for each registered TripObserver
    ses->>+obs: onTripUpdated(trip)
    deactivate obs
  end
  deactivate ses
  deactivate ses
  ctl->>+pres: presentState()
  pres-->>-ctl: state: StateResponse
  ctl-->>-api: state: StateResponse
  api-->>-gui: state
  gui->>gui: applyServerState(request)
  activate gui
  gui->>gui: render()
  deactivate gui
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
  participant obs as observer:TripObserver
  participant pres as presenter:ResponsePresenter

  Traveler->>menu: choose "Remove" from item menu
  menu->>+gui: removeItem(itemId)
  gui->>+api: deleteItem(itemId)
  api->>+ctl: deleteItem(itemId)
  ctl->>+ses: removeItem(itemId)
  ses->>ses: change(action)
  activate ses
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
    ses->>ses: notifyObservers()
    loop for each registered TripObserver
      ses->>+obs: onTripUpdated(trip)
      deactivate obs
    end
    deactivate ses
    ctl->>+pres: presentState()
    pres-->>-ctl: state: StateResponse
    ctl-->>api: state: StateResponse
    api-->>gui: state
    gui->>gui: applyServerState(request)
    activate gui
    gui->>gui: render()
    deactivate gui
  else item ID not found
    ses-->>ctl: IllegalArgumentException("Item not found")
    ctl-->>api: ErrorResponse(error)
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
  participant obs as observer:TripObserver
  participant pres as presenter:ResponsePresenter

  Traveler->>+dd: drag item card over destination bag
  dd->>dd: showPreview(zone)
  Traveler->>dd: drop item card
  alt dropped onto a different container
    dd->>+gui: moveItem(itemId, targetContainerId)
    gui->>+api: moveItem(itemId, req)
    api->>+ctl: moveItem(itemId, req)
    ctl->>+req: targetContainerId()
    req-->>-ctl: targetContainerId
    ctl->>+ses: moveItem(itemId, targetContainerId)
    ses->>ses: change(action)
    activate ses
    ses->>+trip: createMemento()
    trip-->>-ses: memento
    ses->>+trip: moveItem(itemId, targetContainerId)
    opt targetContainerId != "UNPACKED"
      trip->>trip: getLuggageOrThrow(targetContainerId)
    end
    trip->>trip: removeItem(itemId)
    trip->>trip: addItem(item, targetContainerId)
    alt targetContainerId != "UNPACKED"
      trip->>+target: addItem(item)
      deactivate target
    else targetContainerId == "UNPACKED"
      trip->>trip: addUnpackedItem(item)
    end
    deactivate trip
    ses->>+hist: save(memento)
    deactivate hist
    ses->>ses: notifyObservers()
    loop for each registered TripObserver
      ses->>+obs: onTripUpdated(trip)
      deactivate obs
    end
    deactivate ses
    deactivate ses
    ctl->>+pres: presentState()
    pres-->>-ctl: state: StateResponse
    ctl-->>-api: state: StateResponse
    api-->>-gui: state
    gui->>gui: applyServerState(request)
    activate gui
    gui->>gui: render()
    deactivate gui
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
  participant co as CarryOn
  participant hist as history:TripHistory
  participant obs as observer:TripObserver
  participant pres as presenter:ResponsePresenter

  Traveler->>+gui: click "+ Carry-on" (or "+ Personal item" / "+ Checked bag")
  gui->>gui: addExtraLuggage(category)
  gui->>+api: addLuggage(req)
  api->>+ctl: addLuggage(req)
  ctl->>+req: category()
  req-->>-ctl: category
  ctl->>+ses: addExtraLuggage(category)
  ses->>ses: change(action)
  activate ses
  ses->>+trip: createMemento()
  trip-->>-ses: memento
  ses->>+trip: addNewLuggage(category)
  loop while bag id already exists in trip
    trip->>+lf: idFor(category, number)
    lf-->>-trip: id
    trip->>trip: findLuggageById(id)
  end
  trip->>+lf: create(category, number)
  lf->>+co: createDefault(number)
  create participant bag as bag:CarryOn
  co->>bag: new CarryOn(id, name, dimensions, maxCapacityL, emptyWeightKg)
  co-->>-lf: bag
  lf-->>-trip: bag
  trip->>trip: addLuggage(bag)
  alt luggageContainers.size() >= MAX_LUGGAGE (5)
    trip-->>ses: IllegalArgumentException("at most 5 bags")
    ses-->>ctl: IllegalArgumentException
    ctl-->>api: ErrorResponse(error)
    api-->>gui: Error(message)
    gui->>+toast: show(message)
    deactivate toast
  else room for another bag
    trip-->>-ses: bag
    ses->>+hist: save(memento)
    deactivate hist
    ses->>ses: notifyObservers()
    loop for each registered TripObserver
      ses->>+obs: onTripUpdated(trip)
      deactivate obs
    end
    deactivate ses
    ses-->>-ctl: bag
    ctl->>+pres: presentState()
    pres-->>-ctl: state: StateResponse
    ctl-->>api: state: StateResponse
    api-->>gui: state
    gui->>gui: applyServerState(request)
    activate gui
    gui->>gui: render()
    deactivate gui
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
  participant toast as toast:Toast
  participant api as api:ApiClient
  participant ctl as controller:ApiController
  participant ses as session:TripSession
  participant trip as trip:Trip
  participant bag as bag:Luggage
  participant hist as history:TripHistory
  participant obs as observer:TripObserver
  participant pres as presenter:ResponsePresenter

  Traveler->>cols: click bag remove button
  cols->>+gui: removeLuggage(bagId)
  gui->>+api: deleteLuggage(bagId)
  api->>+ctl: removeLuggage(luggageId)
  ctl->>+ses: removeLuggage(luggageId)
  ses->>ses: change(action)
  activate ses
  ses->>+trip: createMemento()
  trip-->>-ses: memento
  ses->>+trip: removeLuggage(luggageId)
  trip->>trip: findLuggageById(luggageId)
  opt bag found in luggageContainers
    Note over trip: removes bag from luggageContainers list
    trip->>+bag: getItems()
    bag-->>-trip: packedItems: List<PackableItem>
    Note over trip: appends packedItems back into unpackedItems
  end
  trip-->>-ses: Optional<Luggage>
  alt bag was found and removed
    ses->>+hist: save(memento)
    deactivate hist
    ses->>ses: notifyObservers()
    loop for each registered TripObserver
      ses->>+obs: onTripUpdated(trip)
      deactivate obs
    end
    deactivate ses
    ctl->>+pres: presentState()
    pres-->>-ctl: state: StateResponse
    ctl-->>api: state: StateResponse
    api-->>gui: state
    gui->>gui: applyServerState(request)
    activate gui
    gui->>gui: render()
    deactivate gui
  else luggageId not found
    ses-->>ctl: IllegalArgumentException("Luggage not found")
    ctl-->>api: ErrorResponse(error)
    api-->>gui: Error(message)
    gui->>+toast: show(message)
    deactivate toast
  end
  deactivate ses
  deactivate ctl
  deactivate api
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
  api->>+ctl: checkReadiness()
  ctl->>+ses: getCurrentTrip()
  ses-->>-ctl: trip
  ctl->>+chk: evaluate(trip)
  loop for each FindingProvider
    chk->>+fp: getLatestFindings()
    fp-->>-chk: findings
    loop for each finding
      chk->>+f: isDepartureBlocker()
      f-->>-chk: departureBlocker: boolean
      alt departureBlocker == true
        Note right of chk: append to blockers list
      else departureBlocker == false
        chk->>+f: getSeverity()
        f-->>-chk: severity: ComplianceSeverity
        opt severity == WARNING
          Note right of chk: append to warnings list
        end
      end
    end
  end
  chk->>+trip: getPackedItemCount()
  trip-->>-chk: packedCount: int
  chk->>+trip: getUnpackedRecommendedCount()
  trip-->>-chk: recommendedLeft: int
  create participant rep as report:ReadinessReport
  chk->>rep: new ReadinessReport(ready, headline, packedCount, recommendedLeft, blockers, warnings)
  chk-->>-ctl: report
  ctl-->>-api: report: ReadinessReport
  api-->>-gui: report
  gui->>+panel: show(report)
  deactivate panel
  deactivate gui
```
