# Interview preparation

Questions grouped by topic, from beginner to advanced, with a short answer for each and where to
see it in this project. Practise by answering out loud before reading the answer.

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
