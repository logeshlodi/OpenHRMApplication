# Framework design

How the framework is built, why, and when each choice is the wrong one. Read it next to the code.

## The layers

```
tests/        what is checked        LoginTest, PendingLeaveRequestTest, UserRoleTest
  └─ BaseTest     a fresh browser per test, opened on the base URL
pages/        how a screen is used    LoginPage, DashboardPage, LeaveListPage, SystemUsersPage
  └─ components/  parts on many screens SideMenuComponent, TopBarComponent
  └─ BasePage     waits and helpers
driver/       which browser, where    BrowserType, DriverFactory, DriverManager
config/       settings                Config + config.properties
listeners/    cross-cutting behaviour RetryAnalyzer, RetryTransformer, ScreenshotOnFailureListener
```

A test talks only to pages. A page talks only to the driver. Nothing below `tests/` knows about TestNG
except the listeners.

## Patterns, one by one

### Page Object Model (pages/)
- **Why enterprises use it:** a locator change touches one class, and tests read as user stories.
- **When not to:** a one-off script, or a page you touch once; the class costs more than it saves.
- **Trade-offs:** pages that grow to hundreds of methods; split by component when that happens.
- **Here:** pages return the next page (`loginAs` returns `DashboardPage`), the fluent style.

### PageFactory and `@FindBy` (LoginPage) vs `By` (the rest)
- `@FindBy` fields are lazy proxies looked up on each use. They read nicely but hide timing, and the
  Selenium project no longer recommends `PageFactory` for new code.
- `By` constants plus explicit waits make the wait visible at the point of use.
- **Here:** `LoginPage` keeps `@FindBy` so you can compare both styles. The old fields were `static`,
  which shares elements between parallel browsers; they are instance fields now.

### Page Component Model (pages/components/)
- The side menu and top bar appear on every page after login, so they are classes that pages hold.
- **When not to:** a part that appears on one page only.

### Factory (DriverFactory)
- One method turns "chrome, headless, on this Grid" into a `WebDriver`. Tests never call `new ChromeDriver()`.
- Options are built in a method of their own so unit tests can check them without a browser.

### ThreadLocal driver (DriverManager)
- `parallel="methods"` runs tests on several threads. A `ThreadLocal` gives each thread its own browser.
- **Trade-off:** you must `remove()` after `quit()`, or a thread pool keeps a dead driver (done in `quit()`).

### Singleton (Config)
- One read-only `Config` per run. A singleton fits because settings never change during a run.
- **When not to:** anything with state that tests change; that is how tests start to depend on each other.
- The constructor is package-private so unit tests build their own `Config` from fake sources.

### Layered configuration (Config)
- `-D` flag > `ORANGEHRM_*` environment variable > `config.properties`.
- **Security:** a real password never belongs in Git. CI passes it as a secret environment variable.

### Explicit waits (BasePage)
- `WebDriverWait` with a clear condition. Implicit waits were dropped: the old
  `implicitlyWait(30, TimeUnit.SECONDS)` method was removed in Selenium 4, and implicit waits mixed
  with explicit ones give unpredictable timeouts.
- `waitForReload()` handles the spinner that appears a moment after a click.
- `retryWhenStale()` handles tables that Vue redraws while we read them.

### Strategy via listeners (listeners/)
- Retry and screenshots are switched on by the suite file, not written into each test.
- `RetryTransformer` adds the retry to every test in the `ui` group, so unit tests never retry.
- **When not to retry:** your own environment with your own data. There a flaky test is a bug to fix.
  Retries are here only because the public demo is shared and slow at times.

### Soft assertions (UserRoleTest)
- Report every wrong value at once. Use them for "check many fields of one result"; use hard
  assertions when the next step makes no sense after a failure.

### Data-driven tests (LoginTest)
- `@DataProvider` turns rows into separate test runs with their own results.

## Why Surefire 3.5

Surefire 3.6.0 started running TestNG through the JUnit Platform, which cannot read TestNG suite XML
files, and `suiteXmlFiles` stopped working. Suite files (parallel settings, listeners, groups) are a core
lesson here, so the project pins Surefire 3.5.6 and Dependabot skips 3.6+. The modern alternative is
to select tests with Surefire `groups` and register listeners with Java's `ServiceLoader`; that is
worth doing in a large project, and is listed as a future improvement.

## Test data on a shared demo

The OrangeHRM demo is public: anyone can add leave, create users, or reset it. So the tests check
facts that stay true whatever others do:
- the leave list opens on "Pending Approval" and its count matches its rows (not "there are 0");
- filtering by Admin + Enabled returns only enabled admins (not "row 1 is Admin").

In an enterprise suite you would own your data: create it in a setup step (API or database), test,
then delete it. That needs your own OrangeHRM instance, for example in Docker.

## Scalability, maintainability, performance

- **Scale:** more threads or more Grid nodes; nothing in the code assumes one browser.
- **Maintainability:** locators live in pages; settings live in one file; versions live in `pom.xml` properties.
- **Performance:** one browser per test costs a few seconds per test and buys isolation. Logging in
  through the API and setting the session cookie would save most of the login time.

## Security

- No secrets in Git apart from the demo's public password, which the demo prints on its own login page.
- CI runs with `contents: read` permissions.
- Dependabot watches Maven libraries and the GitHub Actions used.
