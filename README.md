# PackWise, step 05: Add the luggage recommender and travel tips

Two more observers turn the trip into advice: which bag size and features to look for, and short travel tips.

## What this step adds
- service/: LuggageAdviceProvider + LuggageRecommender, TipProvider + TravelTipsGenerator
- Season now carries its packing tip; TripPurpose carries its luggage feature and weather exposure
- Trip.needsWeatherProtection(), Trip.containsItemTagged()

**Tests:** 23 tests

## Run it
Requires Java 21+.

```bash
./mvnw test
./mvnw clean compile exec:java   # then open http://localhost:8080
```
