# PackWise, step 04: Add compliance rules and the Observer pattern

Every change to the trip now notifies observers that re-run the checks: overflow alerts, airline limits, aviation security and customs bans.

## What this step adds
- policy/: ComplianceRule, ComplianceFinding, ComplianceSeverity
- AirlineLimitRule (size, weight, extra-bag warning), SecurityRule (100 ml liquids, lithium batteries, 27,000 mAh), CustomsProhibitionRule
- service/: TripObserver, FindingProvider, CapacityObserver, ComplianceObserver
- TripSession registers and notifies observers
- TestFixture wiring the observers

**Tests:** 20 tests

## Run it
Requires Java 21+.

```bash
./mvnw test
./mvnw clean compile exec:java   # then open http://localhost:8080
```
