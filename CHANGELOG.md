# Changelog

## Unreleased

### Interview notes (December 29, 2026)

- `docs/interview-prep.md`: new section "How to explain this repo in an interview" (two-minute answer walking through the config, driver, page, test, listener, suite and CI layers; design choices; one problem solved; follow-up questions; improvements), linked from the README.

- Added a component and a test for every OrangeHRM widget: `DropdownComponent` (single choice and
  multi-select chips), `AutocompleteComponent`, `DatePickerComponent` (calendar and typing in the
  field's own format), `TableComponent` (sort menu, select all, row delete button),
  `ConfirmDialogComponent`, `ToastComponent`, and the pages `EmployeeListPage` and `AddEmployeePage`
  (photo upload, "Create Login Details" switch, radio buttons). Tests in `tests/widgets`, run by
  `suites/regression.xml` in every browser job. They read, fill in and cancel; nothing is saved or
  deleted on the shared demo. See [docs/widgets.md](docs/widgets.md).

- Renamed to the naming convention shared by all the learning repos: package
  `io.github.logeshlodi.orangehrm` (was `com.lodi.orangehrm`), suite files in `suites/`
  (`HRMTestNG.xml` is now `suites/regression.xml`; `smoke.xml` and `unit.xml` moved there too),
  `ConfigProbe` and `DriverOptionsProbe` are now `ConfigTestUtils` and `DriverOptionsTestUtils`,
  `SideMenu` and `TopBar` are now `SideMenuComponent` and `TopBarComponent`, docs are lowercase
  kebab-case, and the Maven coordinates are `io.github.logeshlodi:project-pom-orangehrm`.
  Run a suite with `./mvnw test -Dsuite=suites/unit.xml`. Behaviour and the tests CI runs are unchanged.

## Project folder flattened (December 2026)

- The project files moved from the `OpenHRMApplication/` subfolder to the repository root, so a clone
  opens straight into the project. CI, Dependabot, ignore rules and docs now use root paths, and the
  two `.gitignore` files are now one.

## 2.0.0 (December 2026)

Modernization for OrangeHRM 5 and current tooling. Details and validation results are in
[docs/modernization-report.md](docs/modernization-report.md).

- Java 25, Maven wrapper 3.10.3, Selenium 4.55.0, TestNG 7.13.0, AssertJ 3.27.7, Log4j 2.26.1
- Tests moved to `src/test/java`, package `com.lodi.orangehrm`
- OrangeHRM 5 locators; both original tests work again in a new form
- New tests: login, logout, wrong logins (data-driven), empty password, users page from the top bar
- Per-test browsers, parallel runs, Chrome, Firefox, Edge, headless and Selenium Grid
- Layered configuration, retry for UI tests, screenshot and page HTML on failure
- Removed unused libraries (MySQL connector, Apache POI, commons-io, ExtentReports 3, WebDriverManager)
- Removed committed reports, logs and IDE files
- GitHub Actions CI, Dependabot, documentation, community files
- MIT licence

## 1.0.0 (2021)

- Two TestNG tests (pending leave requests, user role search) with PageFactory page objects for OrangeHRM 4
