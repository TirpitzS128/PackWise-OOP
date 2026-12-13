# PackWise — Sequence Diagrams

| Diagram | Use case |
|---|---|
| SD-01 | Configure Trip (UC-01) |
| SD-02 | Add Item (UC-02) |
| SD-03 | Edit Item Size (UC-03) |
| SD-04 | Remove Item (UC-04) |
| SD-05 | Move Item (UC-05) |
| SD-06 | View Compliance & Tips (UC-06) |
| SD-07 | Add Extra Luggage (UC-07) |
| SD-08 | Remove Luggage (UC-08) |
| SD-09 | Check Departure Readiness (UC-09) |
| SD-10 | Undo Last Change (UC-10) |
| SD-11 | Resume Saved Trip (UC-11) |
| SD-12 | Re-evaluate Trip (UC-12, Observer) |
| SD-13 | Generate Starter List (UC-13, Strategy) |
| SD-14 | Search To-Pack List (UC-14) |

Calls from `api:ApiClient` (in the browser) to `controller:ApiController` (on the server) travel as HTTP requests; the route is shown in [brackets]. Notes beginning with **ref** point to the diagram that shows that part in full: SD-06 (redrawing the page), SD-12 (re-evaluating the trip) or SD-13 (generating the starter list).

## SD-01 Configure Trip (UC-01)

```mermaid
---
config:
  theme: neutral
  look: classic
---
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
  participant hist as history:TripHistory
  participant pres as presenter:ResponsePresenter

  Traveler->>form: choose destination, season, purpose, days, tier and submit
  activate form
  form->>+gui: configureTrip(destCode, season, purpose, days, tier)
  gui->>+api: createTrip(req)
  api->>+ctl: createTrip(req) [POST /api/trip]
  ctl->>+req: toSeason()
  req-->>-ctl: season: Season
  ctl->>+req: toPurpose()
  req-->>-ctl: purpose: TripPurpose
  ctl->>+ses: createTrip(destinationCode, season, purpose, durationDays, airlineTier)
  ses->>+cat: findDestinationByCode(destinationCode)
  cat-->>-ses: destination
  ses->>+pol: fromCode(airlineTierCode)
  pol-->>-ses: policy (shared Flyweight)
  create participant trip as trip:Trip
  ses->>trip: new Trip(destination, season, purpose, durationDays, policy)
  loop for each bag the tier includes (policy allowance maxCount)
    ses->>+trip: addNewLuggage(category)
    trip-->>-ses: bag: Luggage
  end
  Note over ses,trip: ref SD-13 Generate Starter List
  loop for each starter item
    ses->>+trip: addUnpackedItem(item)
    deactivate trip
  end
  ses->>ses: openTrip(trip)
  activate ses
  ses->>+hist: clear()
  deactivate hist
  ses->>ses: notifyObservers()
  Note right of ses: ref SD-12 Re-evaluate Trip
  deactivate ses
  ses-->>-ctl: trip
  ctl->>+pres: presentState()
  pres-->>-ctl: state: StateResponse
  ctl-->>-api: StateResponse (JSON)
  api-->>-gui: state
  gui->>gui: applyServerState(request)
  activate gui
  gui->>gui: render()
  Note right of gui: ref SD-06 render()
  deactivate gui
  gui-->>-form: true
  deactivate form
```

## SD-02 Add Item (UC-02)

```mermaid
---
config:
  theme: neutral
  look: classic
---
sequenceDiagram
  actor Traveler
  participant form as addItemForm:AddItemForm
  participant gui as gui:PackWiseGUI
  participant api as api:ApiClient
  participant ctl as controller:ApiController
  participant req as req:AddItemRequest
  participant ses as session:TripSession
  participant fac as itemFactory:PackableItemFactory
  participant trip as trip:Trip
  participant hist as history:TripHistory
  participant pres as presenter:ResponsePresenter

  Traveler->>form: choose item type, enter name, weight, volume (ml / mAh) and submit
  activate form
  form->>+gui: addItem(itemType, name, weightKg, volumeL, liquidMl, batteryMah, tags)
  gui->>+api: addItem(req)
  api->>+ctl: addItem(req) [POST /api/items]
  ctl->>+req: toItemTags()
  req-->>-ctl: tags: Set of ItemTag
  ctl->>+ses: addCustomItem(itemType, name, category, weightKg, volumeL, liquidMl, batteryMah, tags, targetBagId)
  ses->>+fac: create(itemType, name, category, weightKg, volumeL, liquidMl, batteryMah, tags)
  alt itemType = LIQUID
    create participant item as item:PackableItem
    fac->>item: new LiquidItem(id, name, category, weightKg, volumeL, liquidMl, tags)
  else itemType = BATTERY
    fac->>item: new BatteryItem(id, name, category, weightKg, volumeL, batteryMah, tags)
  else GENERAL, FOOD or DOCUMENT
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
  Note right of ses: ref SD-12 Re-evaluate Trip
  deactivate ses
  ses-->>-ctl: item
  ctl->>+pres: presentState()
  pres-->>-ctl: state: StateResponse
  ctl-->>-api: StateResponse (JSON)
  api-->>-gui: state
  gui->>gui: applyServerState(request)
  Note right of gui: ref SD-06 render()
  gui-->>-form: true
  opt added = true
    form->>form: reset()
  end
  deactivate form
```

## SD-03 Edit Item Size (UC-03)

```mermaid
---
config:
  theme: neutral
  look: classic
---
sequenceDiagram
  actor Traveler
  participant card as itemCards:ItemCardView
  participant gui as gui:PackWiseGUI
  participant menu as itemMenu:ItemMenu
  participant api as api:ApiClient
  participant ctl as controller:ApiController
  participant ses as session:TripSession
  participant trip as trip:Trip
  participant item as item:PackableItem
  participant hist as history:TripHistory
  participant pres as presenter:ResponsePresenter

  Traveler->>card: click the item's menu button
  card->>+gui: openItemMenu(anchor, item, currentContainerId)
  gui->>+menu: toggle(anchor, entries)
  deactivate menu
  deactivate gui
  Traveler->>menu: choose "Edit weight & size"
  menu->>+gui: promptItemSize(item)
  gui->>Traveler: prompt weight (kg) and volume (L)
  Traveler-->>gui: weightKg, volumeL
  opt item is a LiquidItem
    gui->>Traveler: prompt liquid volume (ml)
    Traveler-->>gui: liquidMl
  end
  opt item is a BatteryItem
    gui->>Traveler: prompt battery capacity (mAh)
    Traveler-->>gui: batteryMah
  end
  gui->>gui: editItemSize(itemId, weightKg, volumeL, liquidMl, batteryMah)
  activate gui
  gui->>+api: updateItem(itemId, req)
  api->>+ctl: updateItem(itemId, req) [PUT /api/items/{id}]
  ctl->>+ses: updateItemSizing(itemId, weightKg, volumeL, liquidMl, batteryMah)
  create participant size as size:ItemSize
  ses->>size: new ItemSize(weightKg, volumeL, liquidMl, batteryMah)
  ses->>ses: change(action)
  activate ses
  ses->>+trip: createMemento()
  trip-->>-ses: memento
  ses->>+trip: findItem(itemId)
  trip-->>-ses: item
  ses->>+item: resize(size)
  item->>item: resizeContents(size)
  Note right of item: LiquidItem sets liquidMl, BatteryItem sets<br/>batteryMah, a plain item changes nothing more
  deactivate item
  ses->>+hist: save(memento)
  deactivate hist
  ses->>ses: notifyObservers()
  Note right of ses: ref SD-12 Re-evaluate Trip
  deactivate ses
  deactivate ses
  ctl->>+pres: presentState()
  pres-->>-ctl: state: StateResponse
  ctl-->>-api: StateResponse (JSON)
  api-->>-gui: state
  gui->>gui: applyServerState(request)
  Note right of gui: ref SD-06 render()
  deactivate gui
  deactivate gui
```

## SD-04 Remove Item (UC-04)

```mermaid
---
config:
  theme: neutral
  look: classic
---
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
  participant pres as presenter:ResponsePresenter

  Note over Traveler,menu: the item menu was opened as in SD-03
  Traveler->>menu: choose "Remove"
  menu->>+gui: removeItem(itemId)
  gui->>+api: deleteItem(itemId)
  api->>+ctl: deleteItem(itemId) [DELETE /api/items/{id}]
  ctl->>+ses: removeItem(itemId)
  ses->>ses: change(action)
  activate ses
  ses->>+trip: createMemento()
  trip-->>-ses: memento
  ses->>+trip: removeItem(itemId)
  trip->>trip: removeUnpackedItemById(itemId)
  opt not on the "To pack" list
    loop for each bag until the item is found
      trip->>+bag: removeItemById(itemId)
      bag-->>-trip: Optional of item
    end
  end
  trip-->>-ses: Optional of item
  alt item was found
    ses->>+hist: save(memento)
    deactivate hist
    ses->>ses: notifyObservers()
    Note right of ses: ref SD-12 Re-evaluate Trip
    deactivate ses
    deactivate ses
    ctl->>+pres: presentState()
    pres-->>-ctl: state: StateResponse
    ctl-->>api: StateResponse (JSON)
    api-->>gui: state
    gui->>gui: applyServerState(request)
    Note right of gui: ref SD-06 render()
  else item not found
    ses-->>ctl: IllegalArgumentException("Item not found")
    ctl-->>api: 400 ErrorResponse(error)
    api-->>gui: Error(message)
    gui->>+toast: show(message)
    deactivate toast
  end
  deactivate ctl
  deactivate api
  deactivate gui
```

## SD-05 Move Item (UC-05)

```mermaid
---
config:
  theme: neutral
  look: classic
---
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
  participant pres as presenter:ResponsePresenter

  Traveler->>dd: drag an item card over a bag
  activate dd
  dd->>dd: showPreview(zone)
  Note right of dd: shows "Fits / Tight fit / Won't fit" with<br/>volume and weight after the drop
  Traveler->>dd: drop the card
  alt dropped on the container it came from
    Note over dd: nothing changes
  else dropped on another container
    dd->>+gui: moveItem(itemId, targetContainerId)
    Note right of Traveler: the item menu's "Move to" entry calls the same<br/>method
    gui->>+api: moveItem(itemId, req)
    api->>+ctl: moveItem(itemId, req) [POST /api/items/{id}/move]
    ctl->>+req: targetContainerId()
    req-->>-ctl: targetContainerId
    ctl->>+ses: moveItem(itemId, targetContainerId)
    ses->>ses: change(action)
    activate ses
    ses->>+trip: createMemento()
    trip-->>-ses: memento
    ses->>+trip: moveItem(itemId, targetContainerId)
    opt target is a bag
      trip->>trip: getLuggageOrThrow(targetContainerId)
    end
    trip->>trip: removeItem(itemId)
    trip->>trip: addItem(item, targetContainerId)
    alt target is a bag
      trip->>+target: addItem(item)
      deactivate target
    else target is UNPACKED
      trip->>trip: addUnpackedItem(item)
    end
    deactivate trip
    ses->>+hist: save(memento)
    deactivate hist
    ses->>ses: notifyObservers()
    Note right of ses: ref SD-12 Re-evaluate Trip
    deactivate ses
    deactivate ses
    ctl->>+pres: presentState()
    pres-->>-ctl: state: StateResponse
    ctl-->>-api: StateResponse (JSON)
    api-->>-gui: state
    gui->>gui: applyServerState(request)
    Note right of gui: ref SD-06 render()
    deactivate gui
  end
  dd->>dd: endDrag()
  deactivate dd
```

## SD-06 View Compliance & Tips (UC-06)

```mermaid
---
config:
  theme: neutral
  look: classic
---
sequenceDiagram
  actor Traveler
  participant comp as compliance:CompliancePanel
  participant gui as gui:PackWiseGUI
  participant api as api:ApiClient
  participant ctl as controller:ApiController
  participant pres as presenter:ResponsePresenter
  participant ses as session:TripSession
  participant fp as provider:FindingProvider
  participant adv as luggageAdvice:LuggageRecommender
  participant tips as tipProvider:TravelTipsGenerator
  participant ready as readiness:ReadinessPanel
  participant summary as summary:TripSummaryView
  participant list as unpackedList:UnpackedListView
  participant cols as bagColumns:BagColumnView
  participant advp as advice:AdvicePanel

  Traveler->>comp: click the status pills (also runs when the page opens)
  comp->>+gui: viewComplianceAndTips()
  gui->>+api: getState()
  api->>+ctl: getState() [GET /api/state]
  ctl->>+pres: presentState()
  pres->>+ses: getCurrentTrip()
  ses-->>-pres: trip
  pres->>+ses: canUndo()
  ses-->>-pres: canUndo
  Note right of pres: TripView.from(trip, canUndo) and<br/>LuggageView.from(bag, policy) for each bag
  pres->>pres: collectFindings()
  loop for each FindingProvider (capacityObserver, complianceObserver)
    pres->>+fp: getLatestFindings()
    fp-->>-pres: findings
  end
  Note right of pres: AdvisoryView.from(luggageAdvice, tipProvider)
  pres->>+adv: getRecommendedBagType()
  adv-->>-pres: bag type
  pres->>+adv: getRecommendedFeatures()
  adv-->>-pres: features
  pres->>+tips: getTips()
  tips-->>-pres: tips
  pres-->>-ctl: new StateResponse(tripView, findings, advisoryView)
  ctl-->>-api: StateResponse (JSON)
  api-->>-gui: state
  gui->>gui: applyServerState(request)
  activate gui
  gui->>+ready: hide()
  deactivate ready
  gui->>gui: render()
  activate gui
  gui->>+summary: render(trip)
  deactivate summary
  gui->>+list: render(trip, findingsByItem)
  Note right of list: itemCards.create(item, "UNPACKED", findings)<br/>for each matching item
  deactivate list
  loop for each bag in trip.luggageContainers
    gui->>+cols: create(bag, bagFindings, findingsByItem)
    cols-->>-gui: column element
  end
  gui->>+advp: render(advisory)
  deactivate advp
  gui->>+comp: render(findings)
  deactivate comp
  deactivate gui
  deactivate gui
  deactivate gui
```

## SD-07 Add Extra Luggage (UC-07)

```mermaid
---
config:
  theme: neutral
  look: classic
---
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
  participant pres as presenter:ResponsePresenter

  Traveler->>+gui: click "+ Carry-on" (or "+ Personal item", "+ Checked bag")
  gui->>gui: addExtraLuggage(category)
  gui->>+api: addLuggage(req)
  api->>+ctl: addLuggage(req) [POST /api/luggage]
  ctl->>+req: category()
  req-->>-ctl: category
  ctl->>+ses: addExtraLuggage(category)
  ses->>ses: change(action)
  activate ses
  ses->>+trip: createMemento()
  trip-->>-ses: memento
  ses->>+trip: addNewLuggage(category)
  loop while the bag id is already used
    trip->>+lf: idFor(category, number)
    lf-->>-trip: id, e.g. "carryon-2"
    trip->>trip: findLuggageById(id)
  end
  trip->>+lf: create(category, number)
  create participant bag as bag:CarryOn
  lf->>bag: createDefault(number)
  lf-->>-trip: bag
  trip->>trip: addLuggage(bag)
  alt trip already has MAX_LUGGAGE (5) bags
    trip-->>ses: IllegalArgumentException("at most 5 bags")
    ses-->>ctl: IllegalArgumentException
    ctl-->>api: 400 ErrorResponse(error)
    api-->>gui: Error(message)
    gui->>+toast: show(message)
    deactivate toast
  else room for another bag
    trip-->>-ses: bag
    ses->>+hist: save(memento)
    deactivate hist
    ses->>ses: notifyObservers()
    Note right of ses: ref SD-12 (AirlineLimitRule adds the "Extra<br/>Luggage Warning" when bags exceed the tier<br/>allowance)
    deactivate ses
    ses-->>-ctl: bag
    ctl->>+pres: presentState()
    pres-->>-ctl: state: StateResponse
    ctl-->>api: StateResponse (JSON)
    api-->>gui: state
    gui->>gui: applyServerState(request)
    Note right of gui: ref SD-06 render(): the over-allowance banner<br/>shows, the add buttons are disabled at 5 bags
  end
  deactivate ctl
  deactivate api
  deactivate gui
```

## SD-08 Remove Luggage (UC-08)

```mermaid
---
config:
  theme: neutral
  look: classic
---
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
  participant pres as presenter:ResponsePresenter

  Traveler->>cols: click the bag's remove button
  cols->>+gui: removeLuggage(bagId)
  gui->>+api: deleteLuggage(bagId)
  api->>+ctl: removeLuggage(luggageId) [DELETE /api/luggage/{id}]
  ctl->>+ses: removeLuggage(luggageId)
  ses->>ses: change(action)
  activate ses
  ses->>+trip: createMemento()
  trip-->>-ses: memento
  ses->>+trip: removeLuggage(luggageId)
  trip->>trip: findLuggageById(luggageId)
  trip->>+bag: getItems()
  bag-->>-trip: items
  Note right of trip: its items return to "To pack"
  destroy bag
  trip-xbag: luggageContainers.remove(bag)
  trip-->>-ses: Optional of bag
  ses->>+hist: save(memento)
  deactivate hist
  ses->>ses: notifyObservers()
  Note right of ses: ref SD-12 Re-evaluate Trip
  deactivate ses
  deactivate ses
  ctl->>+pres: presentState()
  pres-->>-ctl: state: StateResponse
  ctl-->>-api: StateResponse (JSON)
  api-->>-gui: state
  gui->>gui: applyServerState(request)
  Note right of gui: ref SD-06 render()
  deactivate gui
```

## SD-09 Check Departure Readiness (UC-09)

```mermaid
---
config:
  theme: neutral
  look: classic
---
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
  loop for each FindingProvider (capacityObserver, complianceObserver)
    chk->>+fp: getLatestFindings()
    fp-->>-chk: findings
    loop for each finding
      chk->>+f: isDepartureBlocker()
      f-->>-chk: blocker?
      alt blocks departure (PROHIBITED, ERROR, or passport not in a cabin bag)
        Note right of chk: add to blockers
      else
        chk->>+f: getSeverity()
        f-->>-chk: severity
        opt severity = WARNING
          Note right of chk: add to warnings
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
  Note right of panel: "Ready to Go!" or "Not Ready Yet" with<br/>blockers and heads-ups
  deactivate panel
  deactivate gui
```

## SD-10 Undo Last Change (UC-10)

```mermaid
---
config:
  theme: neutral
  look: classic
---
sequenceDiagram
  actor Traveler
  participant gui as gui:PackWiseGUI
  participant toast as toast:Toast
  participant api as api:ApiClient
  participant ctl as controller:ApiController
  participant ses as session:TripSession
  participant hist as history:TripHistory
  participant trip as trip:Trip
  participant mem as memento:TripMemento
  participant pres as presenter:ResponsePresenter

  Traveler->>+gui: click "Undo" (or press Ctrl+Z)
  gui->>gui: undo()
  gui->>+api: undo()
  api->>+ctl: undo() [POST /api/undo]
  ctl->>+ses: undo()
  ses->>ses: requireTrip()
  ses->>+hist: undo()
  hist-->>-ses: Optional of memento
  alt history is empty
    ses-->>ctl: IllegalStateException("Nothing to undo.")
    ctl-->>api: 409 ErrorResponse(error)
    api-->>gui: Error(message)
    gui->>+toast: show(message)
    deactivate toast
  else a memento was saved
    ses->>+trip: restore(memento)
    trip->>+mem: copyOfUnpackedItems()
    Note right of mem: item.copy() for each saved item (Prototype)
    mem-->>-trip: items
    trip->>+mem: copyOfLuggage()
    Note right of mem: bag.copy() for each saved bag, with copies of<br/>its items
    mem-->>-trip: bags
    trip-->>-ses: (lists replaced)
    ses->>ses: notifyObservers()
    Note right of ses: ref SD-12 Re-evaluate Trip
    deactivate ses
    ctl->>+pres: presentState()
    pres-->>-ctl: state: StateResponse
    ctl-->>api: StateResponse (JSON)
    api-->>gui: state
    gui->>gui: applyServerState(request)
    Note right of gui: ref SD-06 render(): Undo is disabled when<br/>trip.canUndo is false
  end
  deactivate ctl
  deactivate api
  deactivate gui
```

## SD-11 Resume Saved Trip (UC-11)

```mermaid
---
config:
  theme: neutral
  look: classic
---
sequenceDiagram
  actor Traveler
  participant main as Main
  participant store as tripStore:JsonFileTripStore
  participant snap as snapshot:TripSnapshot
  participant ses as session:TripSession
  participant gui as gui:PackWiseGUI
  participant form as tripForm:TripForm
  participant api as api:ApiClient
  participant ctl as controller:ApiController

  Traveler->>+main: start PackWise (./mvnw exec:java)
  create participant app as application:PackWiseApplication
  main->>app: new PackWiseApplication(port, dataFile)
  main->>+app: start()
  app->>app: build()
  Note right of app: creates the catalog, factories, history,<br/>TripSession, observers, rules, presenter,<br/>readiness checker and controller, and<br/>registers the observers
  app->>app: openSavedOrDefaultTrip(session, catalog, airlinePolicies, itemFactory, tripStore)
  app->>+store: load()
  store-->>-app: Optional of snapshot
  alt a saved trip exists and can be read
    app->>+snap: toTrip(catalog, airlinePolicies, itemFactory)
    Note right of snap: LuggageSnapshot.toLuggage(itemFactory) for<br/>each bag and ItemSnapshot.toItem(itemFactory)<br/>for each item rebuild the same objects with<br/>the same ids
    snap-->>-app: trip
    app->>+ses: openTrip(trip)
    ses->>ses: notifyObservers()
    Note right of ses: ref SD-12 Re-evaluate Trip
    deactivate ses
  else no saved trip, or the file is unreadable
    app->>+ses: createTrip("JP", WINTER, BUSINESS, 5, "NORMAL")
    Note right of ses: ref SD-01 (server part)
    deactivate ses
  end
  deactivate app
  deactivate main
  Traveler->>+gui: open http://localhost:8080 (main.js runs new PackWiseGUI(new ApiClient()).start())
  gui->>gui: start()
  gui->>+api: getCatalog()
  api->>+ctl: getCatalog() [GET /api/catalog]
  Note right of ctl: presenter.presentCatalog() returns<br/>destinations, airline tiers, seasons, purposes<br/>and tags
  ctl-->>-api: CatalogResponse (JSON)
  api-->>-gui: catalog
  gui->>+form: fillOptions(catalog)
  deactivate form
  gui->>gui: viewComplianceAndTips()
  Note right of gui: ref SD-06
  gui->>+form: showTrip(state.trip)
  deactivate form
  deactivate gui
```

## SD-12 Re-evaluate Trip (UC-12, Observer)

```mermaid
---
config:
  theme: neutral
  look: classic
---
sequenceDiagram
  participant ses as session:TripSession
  participant trip as trip:Trip
  participant cap as capacityObserver:CapacityObserver
  participant comp as complianceObserver:ComplianceObserver
  participant rule as rule:ComplianceRule
  participant rec as luggageRecommender:LuggageRecommender
  participant tips as tipsGenerator:TravelTipsGenerator
  participant saver as autoSaver:TripAutoSaver
  participant store as tripStore:JsonFileTripStore

  activate ses
  ses->>ses: notifyObservers()
  loop for each registered TripObserver, in registration order
    ses->>+cap: onTripUpdated(trip)
    cap->>+trip: getLuggageContainers()
    trip-->>-cap: bags
    loop for each bag
      Note right of cap: bag.getCapacityStatus(), then a new<br/>ComplianceFinding for OVERFLOW ("Risk of<br/>Overflow!") or TIGHT
    end
    deactivate cap
    ses->>+comp: onTripUpdated(trip)
    loop for each rule (AirlineLimitRule, SecurityRule, CustomsProhibitionRule, TravelDocumentRule)
      comp->>+rule: evaluate(trip)
      rule-->>-comp: findings
    end
    deactivate comp
    ses->>+rec: onTripUpdated(trip)
    rec->>+trip: getPlannedVolumeL()
    trip-->>-rec: plannedVolumeL
    rec->>rec: chooseBagType(plannedVolumeL)
    rec->>rec: chooseFeatures(trip)
    Note right of rec: uses trip.needsWeatherProtection(),<br/>trip.hasPlannedItemTagged(FRAGILE /<br/>LITHIUM_BATTERY), purpose.getLuggageFeature()
    deactivate rec
    ses->>+tips: onTripUpdated(trip)
    tips->>+trip: getPlannedVolumeL()
    trip-->>-tips: plannedVolumeL
    Note right of tips: plus season.getPackingTip(),<br/>trip.needsWeatherProtection(),<br/>trip.hasPlannedItemTagged(...), destination<br/>tips
    deactivate tips
    ses->>+saver: onTripUpdated(trip)
    Note right of saver: TripSnapshot.from(trip)
    saver->>+store: save(snapshot)
    store->>store: moveIntoPlace(temp)
    deactivate store
    deactivate saver
  end
  deactivate ses
```

## SD-13 Generate Starter List (UC-13, Strategy)

```mermaid
---
config:
  theme: neutral
  look: classic
---
sequenceDiagram
  participant ses as session:TripSession
  participant psf as packingStrategies:PackingStrategyFactory
  participant cat as catalog:DataRepository
  participant strat as strategy:BusinessPackingStrategy
  participant tmpl as template:ItemTemplate
  participant fac as itemFactory:PackableItemFactory
  participant item as item:PackableItem

  activate ses
  ses->>+psf: forPurpose(purpose)
  Note right of psf: BUSINESS, TOURISM or OUTDOOR strategy
  psf-->>-ses: strategy
  ses->>+cat: getItemTemplates()
  cat-->>-ses: templates
  ses->>+strat: generateStarterList(destination, season, durationDays, templates, itemFactory)
  strat->>strat: targetPurpose()
  loop for each template in the catalog
    strat->>+tmpl: toPackableItem(durationDays, itemFactory)
    tmpl->>+fac: create(null, displayName, category, weightKg, volumeL, liquidMl, batteryMah, tags)
    fac-->>-tmpl: item
    tmpl-->>-strat: item
    strat->>+tmpl: matches(season, purpose)
    tmpl-->>-strat: matches?
    alt matches the season and purpose
      strat->>+item: markRecommended()
      deactivate item
      Note right of strat: added to the recommended items (top of the list)
    else does not match
      Note right of strat: added to the optional items (below)
    end
  end
  strat->>strat: addPurposeSpecificExtras(destination, season, durationDays, extras)
  Note right of strat: Template Method hook, e.g. Business adds "Work<br/>Notebook & Pen", and each extra is marked<br/>recommended
  strat-->>-ses: recommended items, then optional items
  deactivate ses
```

## SD-14 Search To-Pack List (UC-14)

```mermaid
---
config:
  theme: neutral
  look: classic
---
sequenceDiagram
  actor Traveler
  participant list as unpackedList:UnpackedListView
  participant cards as itemCards:ItemCardView

  Traveler->>+list: type in the search box (e.g. "charger", "recommended")
  list->>list: render(lastTrip, lastFindingsByItem)
  loop for each item on the "To pack" list
    list->>list: matches(item, query)
    Note right of list: compares the query with the item name,<br/>category and tag labels
    opt item matches
      list->>+cards: create(item, "UNPACKED", itemFindings)
      cards-->>-list: card element
    end
  end
  Note over Traveler,list: only matching items are shown, ready to move<br/>(extends UC-05)
  deactivate list
```
