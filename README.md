# PackWise, step 00: Skeleton: Maven project, package layout and class outlines

Barebones starting point. The build (pom.xml, Maven wrapper), the package layout (model / policy / service / web), and outlines of the core model classes with fields and method signatures but TODO bodies. Main starts Javalin and serves a placeholder page.

## What this step adds
- pom.xml, mvnw, mvnw.cmd, .mvn/, .gitignore
- model/: Season, TripPurpose, ItemTag enums; outlines of Dimensions, PackableItem, abstract Luggage (PersonalItem, CarryOn, CheckedBag), Destination, Trip
- policy/ and service/: package-info.java describing what will go there
- web/Main.java + public/index.html placeholder

**Tests:** No tests yet.

## Run it
Requires Java 21+.

```bash
./mvnw test
./mvnw clean compile exec:java   # then open http://localhost:8080
```
