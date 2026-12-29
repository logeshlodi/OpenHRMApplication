# Interview preparation

Questions grouped by topic, from beginner to advanced, with a short answer for each and where to
see it in this project. Practise by answering out loud before reading the answer.

## How to explain this repo in an interview

Use this when the interviewer says "walk me through your framework". Open the files as you talk.

**Two-minute answer**

"This is a Selenium, TestNG and Page Object Model framework in Java, written against the public OrangeHRM demo. It started in 2021 as a two-test OrangeHRM 4 framework, and I modernized it in December 2026 for OrangeHRM 5. It is a learning and portfolio repo, not a company project. The stack is Java 25, Maven 3.10.3 through the wrapper, Selenium 4.55.0, TestNG 7.13.0, AssertJ 3.27.7 and Log4j 2.26.1. Config is `config/Config` with `config.properties`, overridden by environment variables and `-D` flags. The driver layer is `DriverFactory` for Chrome, Firefox, Edge or a Grid, and `DriverManager` keeps one browser per thread. Pages extend `BasePage`, which holds the explicit waits, and shared parts such as the side menu are components in `pages/components/`. Tests extend `BaseTest`, which opens a fresh browser per test. The listeners add retry and save a screenshot and the page HTML on failure. Reports are TestNG's own plus the Log4j log. Suites in `suites/` split unit checks, smoke and regression. CI runs the unit checks on Ubuntu and Windows, the full suite headless on Chrome, Firefox and Edge against the live demo, and the smoke suite on a Selenium Grid container. It shows I can bring a broken framework back to green and keep it simple."

**Design choices and why**

- **A test talks only to pages, a page only to the driver.** Nothing below `tests/` knows TestNG except the listeners, so a locator change touches one class.
- **`LoginPage` uses `@FindBy` with `PageFactory`, the other pages use plain `By` locators.** Both styles are shown, so the trade-off can be discussed.
- **`DriverManager` keeps the driver in a `ThreadLocal`,** so the suite can run in parallel. `BaseTest` quits it after every test.
- **Surefire is pinned to 3.5.6.** Surefire 3.6 runs TestNG through the JUnit Platform and stops reading suite XML files, and suite files are a core lesson here. The trade-off is an older plugin and a Dependabot ignore rule.
- **Tests check facts that stay true on a shared demo,** for example that the leave list count matches its rows, not that it is 0. Nothing is saved or deleted.

**One problem I solved**

- **Situation:** the public demo had moved to OrangeHRM 5, so both original tests failed on locators that no longer existed, and the build needed a `D:\` chromedriver path.
- **Task:** make the framework run again on any machine and in CI.
- **Action:** I rewrote the page objects for OrangeHRM 5, let Selenium Manager find the drivers, and fixed what the first CI runs found, for example waiting for the "(n) Records Found" label to change after Search.
- **Result:** the modernization report records 8 UI runs and 22 unit checks passing on Chrome, Firefox and Edge, and the smoke suite passing on Grid, with no retries ([modernization-report.md](modernization-report.md)).

**Follow-up questions to expect**

- *How do you handle a custom drop-down that is not a `<select>`?* `DropdownComponent` opens the list and chooses an option by its text ([widgets.md](widgets.md)).
- *Where does the password come from?* The default is the demo's public login. For a real app it comes from a secret store as `ORANGEHRM_PASSWORD` (`Config`).
- *Does retry hide real failures?* It is one retry by default (`retry.count`), only for UI tests, and every retried test still saves a screenshot. Set `-Dretry.count=0` to see each first failure.

**If they ask what you would improve**

- Run OrangeHRM in Docker in CI so the tests own their data, then add create and delete user tests.
- Log in through the API to cut test time, and API tests for the REST endpoints.
- Move test selection to Surefire groups and drop the Surefire pin (modernization report, Future improvements).

## 1. Selenium WebDriver basics

**Beginner**
- *What is WebDriver?* A W3C standard API that drives a real browser through its driver
  (chromedriver, geckodriver, msedgedriver). See `DriverFactory`.
- *Do you still need WebDriverManager or `System.setProperty("webdriver.chrome.driver", ...)`?*
  No. Since Selenium 4.6, Selenium Manager finds or downloads the right driver. The old project used a `D:\` path.
- *`driver.close()` vs `driver.quit()`?* `close()` closes one window; `quit()` ends the session and
  the driver process. `DriverManager.quit()` uses `quit()`.

**Intermediate**
- *How do you run headless?* Browser options: `--headless=new` for Chrome and Edge, `-headless` for Firefox.
- *What does Selenium 4 add?* W3C protocol only, relative locators, new window/tab API, BiDi, Selenium Manager.

**Advanced**
- *Why might a browser fail to start in CI but not locally?* Sandboxing, missing display, shared
  profile folders, version mismatch. Here Edge on Ubuntu 24.04 needed `--no-sandbox` (`browser.args`).

## 2. Locators

**Beginner**
- *Which locators exist?* id, name, className, tagName, linkText, partialLinkText, cssSelector, xpath.
- *Which is best?* A unique, stable attribute: id, name or a test attribute such as `data-testid`.

**Intermediate**
- *CSS or XPath?* CSS is shorter and fast; XPath can go to parents and match text. `SystemUsersPage`
  uses XPath to find a field by its label text.
- *Why did the old locators break?* OrangeHRM 5 replaced its pages; ids like `searchSystemUser_userName` disappeared.

**Advanced**
- *How do you make locators survive redesigns?* Anchor on what users see (labels), ask developers for
  test ids, keep locators in one place.

## 3. Waits and synchronisation

**Beginner**
- *Implicit vs explicit wait?* Implicit applies to every find; explicit waits for one condition.
  This project uses explicit waits only.

**Intermediate**
- *Why not mix them?* The timeouts add up in surprising ways and absence checks become slow.
- *What is `StaleElementReferenceException`?* The page redrew the element after you found it.
  See `BasePage.retryWhenStale`.

**Advanced**
- *A test reads results before a search finishes. How do you fix it?* Wait for evidence the reload
  happened: old rows going stale, a spinner appearing then going (`waitForReload`). A first CI run of
  this project read the old rows on Firefox for exactly this reason.

## 4. Page Object Model

**Beginner**
- *What is POM?* One class per page holding its locators and actions; tests call actions.

**Intermediate**
- *PageFactory?* Initialises `@FindBy` fields as lazy proxies. Works, but hides timing; `By` + waits is the current advice.
- *Why not static page elements?* They are shared by all threads and break parallel runs.

**Advanced**
- *Page Component Model?* Shared parts (menus, headers) as their own classes. See `components/`.
- *Fluent page objects?* Actions return the next page, so the flow reads in one chain.

## 5. TestNG

**Beginner**
- *Common annotations?* `@Test`, `@BeforeMethod`, `@AfterMethod`, `@BeforeSuite`, `@DataProvider`.
- *What is a suite file?* XML that selects tests, groups, parallel mode and listeners (`suites/regression.xml`).

**Intermediate**
- *`@BeforeSuite` vs `@BeforeMethod` for the browser?* Suite-level shares one browser and couples
  tests; method-level isolates them. The old project used suite-level; this one uses method-level.
- *Groups?* Tags such as `ui`, `smoke`, `unit`, selected in suite files.

**Advanced**
- *How do you retry flaky tests?* `IRetryAnalyzer`, applied by an `IAnnotationTransformer`
  (`RetryTransformer`). Say why the tests are flaky first; a retry should not hide a real bug.
- *Why is Surefire pinned to 3.5.6?* 3.6+ runs TestNG on the JUnit Platform and ignores suite XML.

## 6. Parallel execution

**Intermediate**
- *How do you run tests in parallel safely?* One driver per thread (`ThreadLocal`), no shared state, independent test data.

**Advanced**
- *What limits parallelism?* Machine CPU and memory, Grid slots, and the system under test. Two
  threads here, to be gentle with a shared public demo.

## 7. Assertions

- *Hard vs soft?* Hard stops at the first failure; soft collects all (`SoftAssertions` in `UserRoleTest`).
- *Why AssertJ?* Readable chains, rich collection checks (`containsOnly`), good messages.

## 8. Configuration and secrets

- *Where do credentials go?* Not in Git. Environment variables or a secret manager; here `ORANGEHRM_PASSWORD`.
- *How do you switch environments?* `-Durl=...` or `ORANGEHRM_URL`, without editing files.

## 9. Logging and reporting

- *Log4j 1 vs Log4j 2?* Log4j 1 is end of life since 2015; Log4j 2 is maintained and faster. Use 2.17+ (Log4Shell fixes).
- *What evidence do you keep on failure?* Screenshot, page HTML, URL and log, as `ScreenshotOnFailureListener` does.

## 10. Grid, Docker and CI

- *How does a test run on a Grid?* `RemoteWebDriver` with the Grid URL and the same browser options.
- *What runs in this project's CI?* Unit checks on Ubuntu and Windows, the full suite on Chrome,
  Firefox and Edge, the smoke suite on a Grid container, and a weekly scheduled run.

## Real enterprise scenarios

1. *The suite passes locally and fails in CI only on Firefox.* Compare timing first: CI is slower.
   Look for reads that do not wait for a reload.
2. *A demo site you depend on changes overnight.* A scheduled CI run catches it; locators in pages
   limit the fix to one class.
3. *Tests interfere with each other.* Check for shared static state and shared test data.
4. *Login takes half of every test's time.* Log in through the API and set the session cookie.

## Common mistakes

- `Thread.sleep` instead of waits
- static `WebDriver` or static page elements
- asserting on data that other people can change
- hard-coded paths and passwords
- retrying without reading why the test failed

## Official documentation

- Selenium: https://www.selenium.dev/documentation/
- TestNG: https://testng.org/
- AssertJ: https://assertj.github.io/doc/
- Log4j 2: https://logging.apache.org/log4j/2.x/
- Maven Surefire with TestNG: https://maven.apache.org/surefire/maven-surefire-plugin/examples/testng.html
