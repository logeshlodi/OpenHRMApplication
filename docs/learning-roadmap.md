# Learning roadmap

Study the project in this order. Each step names the files to read, the idea to take away, and one
thing to try. Run `./mvnw test -Dsuite=suites/unit.xml` after each change to the framework, and
`./mvnw test -Dsuite=suites/smoke.xml` after each change to a page or test.

| # | Topic | Read | Take away | Try |
|---|---|---|---|---|
| 1 | Installation | README, [setup guide](setup-and-troubleshooting.md) | JDK 25 + a browser is all you need | Run the unit checks |
| 2 | Project setup | `pom.xml`, `.mvn/wrapper/` | BOMs, version properties, test scope, the wrapper | Change `selenium.version` and rebuild |
| 3 | Basics | `DriverFactory`, `BaseTest` | Selenium Manager finds the driver; one browser per test | Run headed, then with `-Dheadless=true` |
| 4 | Configuration | `Config`, `config.properties` | File < environment < `-D` flag | Run with `ORANGEHRM_BROWSER=firefox` |
| 5 | Locators | `LoginPage`, `SystemUsersPage` | `name`, CSS, XPath by label text; prefer stable attributes | Find the login button three different ways |
| 6 | Page Object Model | `pages/` | Pages expose actions, not elements; fluent returns | Add `DashboardPage.openMyInfo()` |
| 7 | PageFactory vs `By` | `LoginPage` vs `LeaveListPage` | `@FindBy` is lazy; `By` + waits is the current advice | Rewrite `LoginPage` with `By` |
| 8 | Page components | `components/SideMenuComponent`, `TopBarComponent` | Shared UI parts live in one class | Add the "Help" icon to `TopBarComponent` |
| 9 | Waits | `BasePage` | Explicit waits; why implicit waits were removed | Set `wait.seconds=1` and watch what fails |
| 10 | Single-page apps | `waitForReload`, `retryWhenStale` | Spinners and stale elements | Remove `waitForReload()` and run on Grid |
| 11 | Custom drop-downs | `SystemUsersPage.choose` | Not every drop-down is a `<select>` | Filter users by "Disabled" |
| 12 | Assertions | `tests/` | AssertJ, soft assertions | Make one soft assertion fail and read the report |
| 13 | Data-driven testing | `LoginTest.wrongCredentials` | `@DataProvider` rows become test runs | Add a row for an empty username |
| 14 | TestNG suites and groups | `suites/regression.xml`, `suites/smoke.xml`, `suites/unit.xml` | Suites choose tests; groups tag them | Make a `regression.xml` |
| 15 | Parallel execution | `DriverManager`, `parallel="methods"` | `ThreadLocal` keeps browsers apart | Raise `thread-count` to 4 |
| 16 | Listeners and retries | `listeners/` | Cross-cutting behaviour without touching tests | Set `-Dretry.count=0` |
| 17 | Logging | `log4j2.xml` | Appenders, levels, patterns | Log to JSON with `JsonTemplateLayout` |
| 18 | Reporting and evidence | `ScreenshotOnFailureListener` | Screenshot + HTML on failure | Break a locator and open the PNG |
| 19 | Cross-browser | `BrowserType`, CI matrix | Same tests, three browsers | Run on Edge locally |
| 20 | Selenium Grid and Docker | `grid` job in `ci.yml` | `RemoteWebDriver`, same options | Start a Grid in Docker and run smoke |
| 21 | CI/CD | `.github/workflows/ci.yml`, `dependabot.yml` | Jobs, matrix, artifacts, schedule | Add a job for `suites/smoke.xml` on Firefox |
| 22 | Unit testing the framework | `unit/` | Test your helpers without a browser | Add a test for `TopBarComponent` locators? (why is that hard?) |
| 23 | Enterprise framework | [Framework design](framework-design.md) | Why each pattern, and when not to use it | Pick one pattern and argue against it |
| 24 | Interview preparation | [Interview prep](interview-prep.md) | Explain each choice out loud | Answer five questions without notes |

## Topics this repository does not cover

These live in other learning repositories, so this one stays focused on a page object framework:
frames, windows, alerts, JavaScript execution, Shadow DOM, file upload and download (see
Selenium_Maven), Cucumber/BDD (Cucumber_Learnings), API testing (RestAssuredLearnings), Excel-driven
data (DataDriven_UsingApachePOI) and ExtentReports (ExtentReports_WithPOM).
