# PackWise, step 07: Build the PackWise web GUI

The full interactive page: trip form, packing board with a column per bag, drag and drop with fit preview, item menus, compliance checks and advice panels.

## What this step adds
- public/index.html, style.css
- js/: PackWiseGUI (the page as an object), ApiClient, ItemMenu, UiFormat, main.js

**Tests:** 29 tests (GUI is checked by hand in the browser)

## Run it
Requires Java 21+.

```bash
./mvnw test
./mvnw clean compile exec:java   # then open http://localhost:8080
```
