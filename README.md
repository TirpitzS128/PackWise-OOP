# PackWise, step 02: Add airline tier policies and baggage allowances

Adds the airline tiers. Each bag picks its own allowance from the policy (polymorphism), and the tier objects are shared through a Factory + Flyweight pool.

## What this step adds
- policy/: abstract AirlinePolicy + Budget, Standard (Normal), Premium, Transpacific
- BaggageAllowance value object (count, weight, dimensions per bag type)
- AirlinePolicyFactory (Factory + Flyweight)
- Luggage.getAllowance(policy); Trip now has an airline policy, countBagsPerAllowance(), exceedsBaggageAllowance()

**Tests:** 9 tests

## Run it
Requires Java 21+.

```bash
./mvnw test
./mvnw clean compile exec:java   # then open http://localhost:8080
```
