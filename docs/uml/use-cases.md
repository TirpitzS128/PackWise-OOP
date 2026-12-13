# PackWise — Use Case Diagram

```mermaid
---
config:
  theme: neutral
  look: classic
  layout: elk
---
flowchart LR
  Traveler["«actor»<br/>👤 Traveler"]

  subgraph PackWise["PackWise System"]
    direction TB
    UC01(["UC-01 Configure Trip"])
    UC02(["UC-02 Add Item"])
    UC03(["UC-03 Edit Item Size"])
    UC04(["UC-04 Remove Item"])
    UC05(["UC-05 Move Item"])
    UC06(["UC-06 View Compliance & Tips"])
    UC07(["UC-07 Add Extra Luggage"])
    UC08(["UC-08 Remove Luggage"])
    UC09(["UC-09 Check Departure Readiness"])
    UC10(["UC-10 Undo Last Change"])
    UC11(["UC-11 Resume Saved Trip"])
    UC12(["UC-12 Re-evaluate Trip"])
    UC13(["UC-13 Generate Starter List"])
    UC14(["UC-14 Search To-Pack List"])
  end

  Traveler --- UC01
  Traveler --- UC02
  Traveler --- UC03
  Traveler --- UC04
  Traveler --- UC05
  Traveler --- UC06
  Traveler --- UC07
  Traveler --- UC08
  Traveler --- UC09
  Traveler --- UC10
  Traveler --- UC11
  Traveler --- UC14

  UC01 -.->|"«include»"| UC13
  UC01 -.->|"«include»"| UC12
  UC02 -.->|"«include»"| UC12
  UC03 -.->|"«include»"| UC12
  UC04 -.->|"«include»"| UC12
  UC05 -.->|"«include»"| UC12
  UC07 -.->|"«include»"| UC12
  UC08 -.->|"«include»"| UC12
  UC10 -.->|"«include»"| UC12
  UC11 -.->|"«include»"| UC12
  UC14 -.->|"«extend»"| UC05
```

## Use Case Descriptions

### UC-01 Configure Trip

| Field | Description |
|---|---|
| **UC Reference Name/Number** | UC-01 Configure Trip |
| **Overview** | The Traveler chooses a destination, season, trip purpose, number of days and airline tier, and asks for a starter pack. The system creates a new trip, adds exactly the bags the airline tier includes, builds the starter packing list and re-checks the trip. |
| **Related use cases** | Includes UC-13 Generate Starter List and UC-12 Re-evaluate Trip. |
| **Actors** | Traveler |

### UC-02 Add Item

| Field | Description |
|---|---|
| **UC Reference Name/Number** | UC-02 Add Item |
| **Overview** | The Traveler adds their own item to the "To pack" list, choosing its type (general, liquid, battery, food or passport / travel document), name, weight and volume, plus millilitres for a liquid or mAh for a battery. The system creates an item of the matching kind and re-checks the trip. |
| **Related use cases** | Includes UC-12 Re-evaluate Trip. |
| **Actors** | Traveler |

### UC-03 Edit Item Size

| Field | Description |
|---|---|
| **UC Reference Name/Number** | UC-03 Edit Item Size |
| **Overview** | The Traveler changes an item's weight and volume, and its millilitres (liquids) or mAh (batteries). The system resizes the item and re-checks the trip, so overflow, weight and security findings update. |
| **Related use cases** | Includes UC-12 Re-evaluate Trip. |
| **Actors** | Traveler |

### UC-04 Remove Item

| Field | Description |
|---|---|
| **UC Reference Name/Number** | UC-04 Remove Item |
| **Overview** | The Traveler removes an item from the "To pack" list or from a bag. If the item no longer exists, the system shows an error and changes nothing. |
| **Related use cases** | Includes UC-12 Re-evaluate Trip. |
| **Actors** | Traveler |

### UC-05 Move Item

| Field | Description |
|---|---|
| **UC Reference Name/Number** | UC-05 Move Item |
| **Overview** | The Traveler packs an item into a bag, moves it between bags, or returns it to "To pack", by drag and drop (with a fit preview) or from the item menu. The system checks the target bag exists before moving the item, then re-checks the trip. |
| **Related use cases** | Includes UC-12 Re-evaluate Trip. Extended by UC-14 Search To-Pack List. |
| **Actors** | Traveler |

### UC-06 View Compliance & Tips

| Field | Description |
|---|---|
| **UC Reference Name/Number** | UC-06 View Compliance & Tips |
| **Overview** | The Traveler views the current state of the trip: each bag's volume and weight meters, compliance findings (airline, security, customs, passport), the recommended luggage and travel tips. This also runs when the page opens. |
| **Related use cases** | None. |
| **Actors** | Traveler |

### UC-07 Add Extra Luggage

| Field | Description |
|---|---|
| **UC Reference Name/Number** | UC-07 Add Extra Luggage |
| **Overview** | The Traveler adds another personal item, carry-on or checked bag (up to 5 bags in total). If the trip now has more bags than the airline tier includes, the system shows an extra-luggage warning. |
| **Related use cases** | Includes UC-12 Re-evaluate Trip. |
| **Actors** | Traveler |

### UC-08 Remove Luggage

| Field | Description |
|---|---|
| **UC Reference Name/Number** | UC-08 Remove Luggage |
| **Overview** | The Traveler removes a bag. Every item packed in it goes back to the "To pack" list. |
| **Related use cases** | Includes UC-12 Re-evaluate Trip. |
| **Actors** | Traveler |

### UC-09 Check Departure Readiness

| Field | Description |
|---|---|
| **UC Reference Name/Number** | UC-09 Check Departure Readiness |
| **Overview** | The Traveler asks whether the trip is ready. The system reports "Ready to Go!" or "Not Ready Yet", listing what must be fixed (prohibited items, errors, a passport not packed in a cabin bag, nothing packed) and heads-ups (warnings, recommended items still to pack). |
| **Related use cases** | None. |
| **Actors** | Traveler |

### UC-10 Undo Last Change

| Field | Description |
|---|---|
| **UC Reference Name/Number** | UC-10 Undo Last Change |
| **Overview** | The Traveler undoes the most recent change to items or bags (button or Ctrl+Z). The system restores the trip's contents from the last saved snapshot and re-checks the trip. If there is nothing to undo, it says so. |
| **Related use cases** | Includes UC-12 Re-evaluate Trip. |
| **Actors** | Traveler |

### UC-11 Resume Saved Trip

| Field | Description |
|---|---|
| **UC Reference Name/Number** | UC-11 Resume Saved Trip |
| **Overview** | When the Traveler starts PackWise and opens the page, the system reopens the trip saved on this computer, with the same items in the same bags. If no saved trip exists or the file cannot be read, it opens an example trip instead. |
| **Related use cases** | Includes UC-12 Re-evaluate Trip. |
| **Actors** | Traveler |

### UC-12 Re-evaluate Trip

| Field | Description |
|---|---|
| **UC Reference Name/Number** | UC-12 Re-evaluate Trip |
| **Overview** | After any change, the system recalculates bag capacity alerts, runs the airline, security, customs and passport rules, updates the luggage recommendation and travel tips, and saves the trip to the local file. |
| **Related use cases** | Included by UC-01, UC-02, UC-03, UC-04, UC-05, UC-07, UC-08, UC-10 and UC-11. |
| **Actors** | None (started by the system) |

### UC-13 Generate Starter List

| Field | Description |
|---|---|
| **UC Reference Name/Number** | UC-13 Generate Starter List |
| **Overview** | The system builds the starter packing list for the trip's purpose: catalog items that match the season and purpose are marked recommended and listed first, purpose-specific extras are added, and the other catalog items follow as optional suggestions. |
| **Related use cases** | Included by UC-01 Configure Trip. |
| **Actors** | None (started by the system) |

### UC-14 Search To-Pack List

| Field | Description |
|---|---|
| **UC Reference Name/Number** | UC-14 Search To-Pack List |
| **Overview** | The Traveler types in the search box to filter the "To pack" list by item name, category or tag (for example "charger" or "recommended"), to find an item to pack. |
| **Related use cases** | Extends UC-05 Move Item. |
| **Actors** | Traveler |
