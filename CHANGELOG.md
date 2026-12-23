# Changelog

## Project folder flattened (December 2026)

- The project files moved from the `OpenHRMApplication/` subfolder to the repository root, so a clone
  opens straight into the project. CI, Dependabot, ignore rules and docs now use root paths, and the
  two `.gitignore` files are now one.

## 2.0.0 (December 2026)

Modernization for OrangeHRM 5 and current tooling. Details and validation results are in
[docs/MODERNIZATION-REPORT.md](docs/MODERNIZATION-REPORT.md).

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
