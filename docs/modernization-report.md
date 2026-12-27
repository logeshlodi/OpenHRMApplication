# Modernization report (December 2026)

## Executive summary

The repository was a 2021 OrangeHRM 4 framework with two TestNG tests. The public demo has since moved
to OrangeHRM 5, so **both tests failed** on locators that no longer exist, and the build depended on a
`D:\` chromedriver path. It is now a Java 25 / Selenium 4.55 / TestNG 7.13 page object framework with
seven UI tests (eight runs, one with two data rows), 22 unit checks, cross-browser and Grid CI, and full documentation.

| Measure | Before | After |
|---|---|---|
| Overall score | 28 / 100 | 86 / 100 |
| Learning quality | 4 / 10: two examples, no explanations | 9 / 10: roadmap, comments on every "why", exercises |
| Enterprise readiness | 2 / 10 | 8 / 10: config layers, parallel, Grid, CI, evidence on failure |
| Interview readiness | 2 / 10 | 9 / 10: question bank per topic |
| Code quality | 3 / 10: static state, typos, implicit waits | 9 / 10 |
| Maintainability | 3 / 10 | 9 / 10: one place per locator, version and setting |
| Documentation | 0 / 10: no README | 9 / 10 |

Points held back: tests share the public demo instead of owning their data, and the suite still
depends on Surefire 3.5.x (see Future improvements).

## Validation results

| Check | Where | Result |
|---|---|---|
| Compile with `-Xlint:all` | local JDK 21, CI JDK 25 | no compiler warnings from project code |
| Unit checks (`unit.xml`) | local (JDK 21), CI Ubuntu, CI Windows (JDK 25) | 22 / 22 pass on all three |
| Full suite on Chrome (headless) | CI Ubuntu, live demo | 8 UI runs + 22 unit pass, no retries |
| Full suite on Firefox (headless) | CI Ubuntu, live demo | 8 UI runs + 22 unit pass, no retries |
| Full suite on Edge (headless) | CI Ubuntu, live demo | 8 UI runs + 22 unit pass, no retries |
| Smoke suite on Selenium Grid | CI, `selenium/standalone-chrome` container | 4 / 4 smoke tests pass, no retries |

What could not be validated here, and why:
- **Headed (visible) browser runs:** CI has no display; headed mode only changes one browser flag.
- **Browser tests from my own environment:** its network does not reach the demo, so every browser
  result above comes from GitHub Actions.
- **IDE run configurations:** described in the setup guide, not exercised.

Problems the first CI runs found, and the fixes:
1. The leave list label was not inside the container the locator assumed: it is now found by its text.
2. Edge never started on Ubuntu 24.04 ("Chrome instance exited"): CI passes `--no-sandbox` through the new `browser.args` setting.
3. The users table was read before Search had reloaded it (Firefox and Chrome once each): Search
   now waits for the "(n) Records Found" label to change and for the spinner.

## External sites

| Site | Used for | Status (Dec 23, 2026) | Action |
|---|---|---|---|
| https://opensource-demo.orangehrmlive.com/ | every UI test | Alive, OrangeHRM OS 5.9.1 | Kept; locators rewritten for OrangeHRM 5 |

No other external site is used. The demo is a shared public server, which is why tests check facts
that hold whatever other visitors do, and UI tests retry once.

## File-by-file review

| File | Purpose | Problems found | Change | Why | Breaking? |
|---|---|---|---|---|---|
| `pom.xml` | Build | Java 1.8; `sourceDirectory=src`; 5 unused libraries, one twice; reload4j; no Surefire | Rewritten: Java 25, BOMs, version properties, enforcer, compiler lint, Surefire 3.5.6 | Current tools; tests in the test source set; fewer libraries to patch | Needs JDK 25 |
| `config.properties` (root) | Settings | Driver path on `D:\` | Moved to `src/test/resources`, new keys, override by env/`-D` | Runs on any machine and in CI | Keys renamed (`DriverLocation` gone) |
| `log4j.properties` | Logging | Log4j 1 (end of life), file on `D:\` | Replaced by `log4j2.xml`, console + `target/logs` | Maintained library, portable path | Yes, Log4j 2 API |
| `HRMTestNG.xml` | Suite | Classes renamed | Same name and test names; new classes, unit block, listeners, parallel | Keep the familiar entry point | Class names changed |
| `CommonFunctions.java` | Browser setup | static driver, suite-level browser, `implicitlyWait(long, TimeUnit)` (removed in Selenium 4), `System.setProperty` driver path | Split into `Config`, `DriverFactory`, `DriverManager`, `BaseTest` | Isolation, parallel safety, Selenium Manager | Yes |
| `Login_Page_Objects.java` | Login page | static `@FindBy` fields | `LoginPage` with instance `@FindBy`, actions, error readers | Parallel safety; readable tests | Yes |
| `Dashboard_Page_Objects.java` | Dashboard | OrangeHRM 4 locator | `DashboardPage` + `SideMenu`, `TopBar` | OrangeHRM 5; shared components | Yes |
| `User_Role_Page_Objects.java` | Users page | OrangeHRM 4 ids; `<select>` no longer exists | `SystemUsersPage` with custom drop-down handling and table reading | OrangeHRM 5 | Yes |
| `Test_Pending_Leave_Request.java` | Test | Expected fixed text on shared data; typo `getPendingLeaveRquests` | `PendingLeaveRequestTest`: opens Leave List, checks filter and count | Data-independent check | Renamed |
| `Test_User_Role.java` | Test | Depended on the previous test's login; `Actions` hover chain without `perform()` per step | `UserRoleTest`: own login, filter, soft assertions; top bar path kept as its own test | Isolation; OrangeHRM 5 navigation | Renamed |
| new `LoginTest.java` | Tests | | Login, logout, data-driven wrong logins, empty password | Cover the login page fully | |
| new `listeners/*` | Retry, evidence | | Retry `ui` tests once; screenshot + HTML + page text on failure | Shared demo noise; faster diagnosis | |
| new `unit/*` | Framework checks | | 22 checks for config, browser names, options, label parsing | Fast feedback without a browser | |
| `smoke.xml`, `unit.xml` | Suites | | New | Quick and browser-free runs | |
| `.gitignore` | Ignore list | Only `/bin/`, `/target/` | Adds reports, logs, IDE files | Keep generated files out of Git | |
| `test-output/` (40 files) | Old TestNG report | Generated output in Git | Removed | Regenerated on every run | |
| `log/` (two copies) | Old logs from 2021 | Generated output in Git | Removed | Same | |
| `.project`, `.classpath`, `.settings/` | Eclipse files | IDE-specific, Java 1.8 | Removed | IDEs rebuild them from `pom.xml` | |
| new `mvnw`, `.mvn/` | Maven wrapper | | Maven 3.10.3 | Same Maven for everyone | |
| new `.github/workflows/ci.yml` | CI | | Unit (Ubuntu, Windows), Chrome, Firefox, Edge, Grid, weekly | Proof that every example runs | |
| new `.github/dependabot.yml` | Updates | | Maven + Actions, grouped, Surefire 3.6+ skipped | Stay current | |
| new `LICENSE` | Licence | No licence: others could not legally reuse the code | MIT | Matches the owner's other learning repositories | |
| new docs and community files | Docs | No README | README, 5 guides, CONTRIBUTING, SECURITY, CHANGELOG, templates, CODEOWNERS | Learning and portfolio use | |

## Dependency report

| Library | Before | After | Note |
|---|---|---|---|
| Java | 1.8 | 25 | Current LTS |
| Maven | system | wrapper, 3.10.3 | |
| selenium-java | 4.19.1 | 4.55.0 (via BOM) | |
| testng | 7.9.0 | 7.13.0 | |
| assertj-core | none | 3.27.7 | Replaces `org.testng.Assert` |
| Logging | reload4j 1.2.27 (Log4j 1 API) | Log4j 2.26.1 + SLF4J bridge | Log4j 1 is end of life |
| maven-surefire-plugin | none | 3.5.6 | 3.6+ ignores TestNG suite XML |
| maven-compiler-plugin | 3.13.0 | 3.16.0 | |
| maven-enforcer-plugin | none | 3.7.0 | JDK, Maven, dependency convergence |
| webdrivermanager | 6.1.0 | removed | Selenium Manager does this |
| mysql-connector-j | 9.7.0 | removed | Never used |
| poi, poi-ooxml | 5.4.0 | removed | Never used |
| commons-io | 2.18.0 (twice) | removed | Never used |
| extentreports | 3.1.5 | removed | Never used; see ExtentReports_WithPOM |

## Code quality report

- **Duplicate code:** locators and setup were copied into tests; now one place each. The table label
  locator is shared by both table pages.
- **Complexity:** every method is short; the largest class is `Config` at about 140 lines, most of it comments.
- **Naming:** Java conventions (`LoginPage`, not `Login_Page_Objects`); typos fixed.
- **Test quality:** each test logs in itself, asserts on stable facts, and runs alone or in parallel.
- **Coverage observations:** login, logout, leave list and users search are covered; creating and
  editing records is not, because the demo's data is shared (see below).

## Compatibility report

| Item | Supported |
|---|---|
| Java | 25 and later (enforced) |
| Maven | 3.9 and later; wrapper uses 3.10.3 |
| Browsers | Chrome, Firefox, Edge: current stable versions, local or Grid |
| Operating systems | Linux and Windows checked in CI; macOS expected to work (same code paths) |
| Gradle, Node | not used |

## Risk report

- **High:** none.
- **Medium:** the demo is public and can change or be reset at any time; the weekly CI run will show it.
- **Medium:** Surefire is pinned to 3.5.x; a future Surefire 3.5 end of life would force a move to
  groups plus `ServiceLoader` listeners.
- **Low:** the demo password lives in the file; it is public, and the docs show how to keep real
  passwords out.

## Future improvements

- **High:** run OrangeHRM in Docker in CI and own the test data; then add create/edit/delete user tests.
- **Medium:** log in through the API and set the session cookie to cut test time; move test selection
  to Surefire groups and drop the Surefire pin.
- **Nice to have:** Allure reports; accessibility checks with axe; a `regression.xml` suite.

## Migration notes

- Run from the repository root with `./mvnw`, not your system Maven.
- `config.properties` moved to `src/test/resources`; `DriverLocation` is gone.
- Package `com.lodi.orangehrm` replaces `testCases`, `pageObjects`, `commonFunctions`.
- `HRMTestNG.xml` keeps its name; point any old run configuration at it again.
- Later in December 2026 the shared naming convention renamed things again: package
  `io.github.logeshlodi.orangehrm`, `HRMTestNG.xml` is now `suites/regression.xml`, `smoke.xml` and
  `unit.xml` are in `suites/`, and these docs are lowercase kebab-case. Paths elsewhere in this
  report are as they were when it was written; see the CHANGELOG.
