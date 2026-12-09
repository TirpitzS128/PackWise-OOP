# PackWise, step 01: Implement the core domain model

Fills in the model: items and their subtypes, the luggage hierarchy with capacity tracking, and Trip as the aggregate root that owns where every item lives.

## What this step adds
- PackableItem (validation, random ids, tags) + LiquidItem, BatteryItem
- PackableItemFactory: picks the right item subclass from the item type
- Luggage: fill percentage, CapacityStatus (SAFE / TIGHT / OVERFLOW), weights; createDefault(n) presets on each bag
- LuggageFactory: n-th bag of a category (personal-1, carryon-2, ...)
- Trip: add / find / move / remove items and bags, duration limits
- TripTest

**Tests:** 8 tests

## Run it
Requires Java 21+.

```bash
./mvnw test
./mvnw clean compile exec:java   # then open http://localhost:8080
```
