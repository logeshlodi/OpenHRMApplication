# Setup and troubleshooting

## Step-by-step setup

1. Install JDK 25 and check it: `java -version`.
2. Install Chrome (or Firefox or Edge).
3. Clone the repository and open a terminal in the `project-pom-orangehrm/` folder.
4. Run `./mvnw test -Dsuite=suites/unit.xml` (Windows: `mvnw.cmd test -Dsuite=suites/unit.xml`). The first run downloads Maven and the libraries.
5. Run `./mvnw test` to run the browser tests against the OrangeHRM demo.

## IntelliJ IDEA

1. File > Open, pick the `pom.xml` file, open as project.
2. Project Structure > SDK: 25.
3. Right-click `suites/regression.xml` > Run, or run a single test class from its gutter icon.
4. To pass settings, add them to the run configuration's VM options, for example `-Dbrowser=firefox`.

## Eclipse

1. Install the TestNG plugin from the Eclipse Marketplace.
2. File > Import > Existing Maven Projects, pick the `project-pom-orangehrm/` folder.
3. Right-click `suites/regression.xml` > Run As > TestNG Suite.

(The old Eclipse files were removed from Git: Eclipse recreates them from `pom.xml`.)

## VS Code

Install the "Extension Pack for Java" and "TestNG" extensions, open the `project-pom-orangehrm/` folder,
and use the Testing view.

## Troubleshooting

| Problem | Cause and fix |
|---|---|
| `Detected JDK version ... is not in the allowed range [25,)` | The build needs JDK 25. Install it, or for a quick local try run with `-Djava.version=21`. |
| `SessionNotCreatedException ... Chrome instance exited` on Linux | Sandbox blocked; add `-Dbrowser.args=--no-sandbox`. |
| `Unable to obtain driver` behind a company proxy | Selenium Manager could not download the driver; set `HTTPS_PROXY`, or install the driver and put it on `PATH`. |
| `TimeoutException` waiting for an element | The demo was slow or changed. Open `target/screenshots/*.png` and the `.html` next to it. |
| Tests fail at login | Someone changed the demo admin password; the demo is reset regularly. Try again later. |
| `Parameter "suiteXmlFiles" is not supported since 3.6.0` | Surefire was upgraded past 3.5.x; keep 3.5.6 (see the design notes). |
| No tests run with `-Dtest=...` | Use the simple class name, for example `-Dtest=LoginTest`. |

## CI

`.github/workflows/ci.yml` runs on every push and pull request, on a manual trigger, and every Monday.
Each job uploads its reports, logs and screenshots as an artifact.
