# PackWise, step 06: Expose the app through a JSON web API

Main becomes the composition root and starts a Javalin JSON API. The page is still a simple preview that prints what the API returns.

## What this step adds
- web/: ApiController (one method per use case), ResponsePresenter
- web/dto/: request and response records, EnumParser, ErrorResponse
- Main.buildApplication() wires every object and opens an example trip
- public/index.html: API preview page
- ApiControllerTest

**Tests:** 29 tests

## Run it
Requires Java 21+.

```bash
./mvnw test
./mvnw clean compile exec:java   # then open http://localhost:8080
```
