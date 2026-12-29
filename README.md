# project-pom-orangehrm

[![CI](https://github.com/logeshlodi/project-pom-orangehrm/actions/workflows/ci.yml/badge.svg)](https://github.com/logeshlodi/project-pom-orangehrm/actions/workflows/ci.yml)
![Java 25](https://img.shields.io/badge/Java-25-blue)
![Selenium 4.55](https://img.shields.io/badge/Selenium-4.55-green)
![TestNG 7.13](https://img.shields.io/badge/TestNG-7.13-orange)
[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](LICENSE)

A learning project for **Selenium WebDriver + TestNG + the Page Object Model**, written against the
public [OrangeHRM demo](https://opensource-demo.orangehrmlive.com/). It started in 2021 as a small
two-test framework and was modernized in December 2026 for OrangeHRM 5, Java 25 and Selenium 4.

## What you learn here

1. Setting up a Maven + TestNG project with the Maven wrapper
2. Starting browsers with Selenium Manager (no driver downloads, no driver paths)
3. Reading settings from a file, environment variables and `-D` flags
4. Page objects: `@FindBy` with `PageFactory` and plain `By` locators, side by side
5. Page components (side menu, top bar) shared by many pages
6. Explicit waits, stale elements and single-page-app timing
7. Custom drop-downs that are not `<select>` elements
8. Data-driven tests with `@DataProvider`
9. AssertJ assertions and soft assertions
10. TestNG suites, groups, parallel runs, listeners and retries
11. Logging with Log4j 2
12. Screenshots and page HTML on failure
13. Headless, cross-browser and Selenium Grid runs
14. CI on GitHub Actions
15. Every OrangeHRM widget as a component (Dec 2026): drop-downs and multi-selects, autocomplete,
    date picker, file upload, switch and radio buttons, tables (sort, select all), modal dialog and
    toast. See [docs/widgets.md](docs/widgets.md).

The full path, with what to read and try at each step, is in [docs/learning-roadmap.md](docs/learning-roadmap.md).

## Technology stack

| Tool | Version | Role |
|---|---|---|
| Java | 25 | Language |
| Maven (wrapper) | 3.10.3 | Build |
| Selenium | 4.55.0 | Browser automation, Selenium Manager, Grid client |
| TestNG | 7.13.0 | Test runner: suites, groups, data providers, listeners |
| AssertJ | 3.27.7 | Fluent and soft assertions |
| Log4j 2 | 2.26.1 | Logging |
| Maven Surefire | 3.5.6 | Runs the TestNG suite files (see [why 3.5.x](docs/framework-design.md#why-surefire-35)) |
| GitHub Actions | | Unit checks, Chrome, Firefox, Edge and Grid runs |

## Folder structure

```
project-pom-orangehrm/                 repository root
├── .github/                        CI workflow, Dependabot, issue and PR templates
├── docs/                           learning roadmap, design notes, interview prep, setup, report
├── pom.xml
├── mvnw, mvnw.cmd, .mvn/           Maven wrapper
├── suites/                         TestNG suite files
│   ├── regression.xml              full suite: unit checks + all browser tests
│   ├── smoke.xml                   tests tagged "smoke"
│   └── unit.xml                    unit checks only (no browser)
└── src/test/
    ├── java/io/github/logeshlodi/orangehrm/
    │   ├── config/             Config: file < environment < -D flags
    │   ├── driver/             BrowserType, DriverFactory, DriverManager (one browser per thread)
    │   ├── pages/              BasePage, LoginPage, DashboardPage, LeaveListPage, SystemUsersPage,
    │   │                       EmployeeListPage, AddEmployeePage
    │   │   └── components/     SideMenuComponent, TopBarComponent, and the widget components
    │   │                       (Dropdown, Autocomplete, DatePicker, Table, ConfirmDialog, Toast)
    │   ├── listeners/          RetryAnalyzer, RetryTransformer, ScreenshotOnFailureListener
    │   ├── tests/              BaseTest and the browser tests
    │   │   └── widgets/        one test class per OrangeHRM widget
    │   └── unit/               fast checks of the framework itself
    └── resources/
        ├── config.properties   default settings
        └── log4j2.xml          logging setup
```

## Prerequisites

- JDK 25 ([Eclipse Temurin](https://adoptium.net/) or any other build)
- Chrome, Firefox or Edge
- Nothing else: the Maven wrapper downloads Maven, and Selenium Manager downloads the driver

## Running the tests

All commands run from the repository root. On Windows use `mvnw.cmd` instead of `./mvnw`.

| What | Command |
|---|---|
| Unit checks only (no browser, a few seconds) | `./mvnw test -Dsuite=suites/unit.xml` |
| Full suite on Chrome | `./mvnw test` |
| Full suite headless on Firefox | `./mvnw test -Dbrowser=firefox -Dheadless=true` |
| Smoke tests only | `./mvnw test -Dsuite=suites/smoke.xml` |
| The widget tests only | `./mvnw test -Dtest='*Widget*Test'` (the full suite runs them too) |
| One test class (skips the suite file and its listeners) | `./mvnw test -Dtest=LoginTest` |
| On a Selenium Grid | `./mvnw test -Dsuite=suites/smoke.xml -Dgrid.url=http://localhost:4444` |

To start a local Grid with Docker: `docker run -d -p 4444:4444 --shm-size=2g selenium/standalone-chrome`.

## Reports, logs and screenshots

Everything lands under `target/`, which `./mvnw clean` removes and Git ignores:

- `target/surefire-reports/index.html` and `emailable-report.html`: the TestNG reports
- `target/logs/orangehrm.log`: the Log4j 2 log of the run
- `target/screenshots/`: a PNG and the page HTML for every failed or retried UI test

In CI, each job uploads these as an artifact named `results-<browser>`.

## Configuration

Defaults live in `src/test/resources/config.properties`. Any key can be overridden without editing the file:

| Key | Default | Override with |
|---|---|---|
| `url` | OrangeHRM demo | `-Durl=...` or `ORANGEHRM_URL` |
| `username`, `password` | the demo's public login | `ORANGEHRM_USERNAME`, `ORANGEHRM_PASSWORD` |
| `browser` | `chrome` | `-Dbrowser=firefox` / `edge` |
| `headless` | `false` | `-Dheadless=true` |
| `browser.args` | empty | `-Dbrowser.args=--no-sandbox,--lang=en` |
| `grid.url` | empty (local browser) | `-Dgrid.url=http://localhost:4444` |
| `wait.seconds`, `pageLoad.seconds` | 20, 60 | `-Dwait.seconds=30` |
| `retry.count` | 1 | `-Dretry.count=0` to see every first failure |

Lookup order: `-D` flag, then environment variable, then the file. The demo password `admin123` is
printed on the demo's login page for everyone; for a real application, keep passwords out of Git
and pass them from a secret store as `ORANGEHRM_PASSWORD`.

## Documentation

- [Learning roadmap](docs/learning-roadmap.md): the order to study this project in
- [Framework design](docs/framework-design.md): every pattern used, why, and when not to use it
- [Interview preparation](docs/interview-prep.md): beginner to advanced questions per topic
- [How to explain this repo in an interview](docs/interview-prep.md#how-to-explain-this-repo-in-an-interview): a two-minute walkthrough of the framework's layers, design choices, one problem solved and follow-up questions
- [Setup and troubleshooting](docs/setup-and-troubleshooting.md): IDE setup and common errors
- [Widgets](docs/widgets.md): every OrangeHRM widget, its component and its test
- [Modernization report](docs/modernization-report.md): what changed in 2026, file by file, and the validation results

## Future enhancements

- Run OrangeHRM in Docker in CI, so tests own their data instead of sharing the public demo
- Create and delete a user end to end (needs owned data, see above)
- API tests for the OrangeHRM REST endpoints next to the UI tests
- Allure or ExtentReports 5 reports (see the ExtentReports_WithPOM repository for the latter)

## Contributing and security

See [CONTRIBUTING.md](CONTRIBUTING.md) and [SECURITY.md](SECURITY.md). Changes are listed in [CHANGELOG.md](CHANGELOG.md).

## License

[MIT](LICENSE). OrangeHRM is a trademark of OrangeHRM Inc.; this project only tests its public demo.
