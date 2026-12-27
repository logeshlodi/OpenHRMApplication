package io.github.logeshlodi.orangehrm.tests;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.testng.ITestResult;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;

import io.github.logeshlodi.orangehrm.config.Config;
import io.github.logeshlodi.orangehrm.driver.BrowserType;
import io.github.logeshlodi.orangehrm.driver.DriverFactory;
import io.github.logeshlodi.orangehrm.driver.DriverManager;
import io.github.logeshlodi.orangehrm.pages.DashboardPage;
import io.github.logeshlodi.orangehrm.pages.LoginPage;

/**
 * Starts a fresh browser before each test and closes it after.
 *
 * <p>The old {@code CommonFunctions} opened one browser in {@code @BeforeSuite} for the whole run,
 * so the second test depended on where the first one left the browser (the old user-role test
 * only worked because the leave test had logged in first). One browser per test method costs a
 * few seconds and buys test isolation: any test can run alone, in any order, or in parallel.
 */
public abstract class BaseTest {

    protected final Logger log = LogManager.getLogger(getClass());
    protected final Config config = Config.get();

    @BeforeMethod(alwaysRun = true)
    public void startBrowser(ITestResult result) {
        log.info("Starting {} for {}", config.browser(), result.getMethod().getMethodName());
        WebDriver driver = DriverFactory.create(BrowserType.from(config.browser()), config.headless(),
                config.browserArgs(), config.gridUrl());
        driver.manage().timeouts().pageLoadTimeout(config.pageLoadTimeout());
        DriverManager.start(driver);
        open(driver, config.baseUrl());
    }

    /**
     * Opens the first page, trying once more if it times out. A setup method that fails skips the
     * whole test with no retry, and a freshly started browser on a busy CI machine sometimes stalls
     * on its first page (seen with Edge: "Timed out receiving message from renderer").
     */
    private void open(WebDriver driver, String url) {
        try {
            driver.get(url);
        } catch (TimeoutException e) {
            log.warn("First page load timed out, trying once more: {}", e.getMessage().lines().findFirst().orElse(""));
            driver.get(url);
        }
    }

    @AfterMethod(alwaysRun = true)
    public void closeBrowser(ITestResult result) {
        log.info("Finished {}: {}", result.getMethod().getMethodName(), status(result));
        DriverManager.quit();
    }

    protected WebDriver driver() {
        return DriverManager.driver();
    }

    protected LoginPage loginPage() {
        return new LoginPage(driver()).waitUntilLoaded();
    }

    protected DashboardPage loginAsAdmin() {
        return loginPage().loginAs(config.username(), config.password());
    }

    private static String status(ITestResult result) {
        return switch (result.getStatus()) {
            case ITestResult.SUCCESS -> "passed";
            case ITestResult.FAILURE -> "failed";
            case ITestResult.SKIP -> "skipped";
            default -> "status " + result.getStatus();
        };
    }
}
