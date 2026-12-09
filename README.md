# PackWise, step 03: Load the local catalog, generate starter lists, add the TripSession facade

Reads destinations and starter items from local JSON and builds a starter packing list per trip purpose (Strategy + Template Method). TripSession becomes the single entry point (Facade).

## What this step adds
- resources/data/destinations.json, items.json
- ItemTemplate (matches season / purpose, scales per-day items)
- service/: CatalogRepository + DataRepository
- PackingStrategy, AbstractPackingStrategy, Business / Tourism / Outdoor strategies, PackingStrategyFactory
- TripSession facade: createTrip (starts with the tier's bags), add / edit / move / remove items, add / remove bags
- PackWiseTest (use-case tests)

**Tests:** 16 tests

## Run it
Requires Java 21+.

```bash
./mvnw test
./mvnw clean compile exec:java   # then open http://localhost:8080
```
