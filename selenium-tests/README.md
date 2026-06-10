# PG Management — Selenium UI Automation

Selenium 4 + TestNG suite that drives the **Nest Hub** PG Management web app.

## Tests

| Test | Flow |
|---|---|
| `OwnerAddPgTest` | Click **Owner Demo** login → land on the dashboard → scroll top→bottom→top → open **My PGs** → click **Add New PG** → fill dummy data → save → skip the auto room-setup → verify the new PG appears in the list. |

Every step is screenshotted to `target/screenshots/`.

## Prerequisites

1. **JDK 21** and **Maven 3.9+**.
2. **Google Chrome** (Selenium Manager auto-downloads the matching driver).
3. **The app must already be running** — the tests drive a real browser against it:
   - Backend (Spring Boot, port **8082**): from `../backend`, run `mvn spring-boot:run` (or the green ▶ in IntelliJ).
   - Frontend (Angular, port **4200**): from `../frontend`, run `npm start`.

## Run

From this `selenium-tests/` folder:

```powershell
mvn test                       # visible browser
mvn test -Dheadless=true       # no visible window
mvn test -DwaitSeconds=40      # longer waits on a slow machine
```

`mvn test` auto-runs every `*Test` class. Run one explicitly with `-Dtest=OwnerAddPgTest`.

## Results

- **Console** — step-by-step log (`[step1] clicked 'Owner Demo'`, …).
- **Screenshots** — `target/screenshots/*.png` (one per step + a final `-PASS`/`-FAIL`).
- **HTML report** — `target/surefire-reports/index.html`.

## Notes

- The test creates a **real PG** in the H2 database with a unique, timestamped name
  (e.g. `QA Auto PG 1780976598305`), so repeat runs never collide.
- `Total Rooms` is set to `3`, which makes the app auto-open a "Set up rooms" modal
  after saving; the test clicks **Skip for now** to finish the add cleanly.

## Layout

```
selenium-tests/
├── pom.xml
└── src/test/java/com/pgmanagement/selenium/
    ├── BaseTest.java            Browser lifecycle, click/type/scroll helpers, screenshots
    ├── config/
    │   ├── TestConfig.java      Base URL, headless, waits (override with -D)
    │   └── DriverFactory.java   ChromeDriver setup
    └── tests/
        └── OwnerAddPgTest.java  The flow above
```
