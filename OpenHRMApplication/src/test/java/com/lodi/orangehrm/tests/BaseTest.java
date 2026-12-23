package com.lodi.orangehrm.tests;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.WebDriver;
import org.testng.ITestResult;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;

import com.lodi.orangehrm.config.Config;
import com.lodi.orangehrm.driver.BrowserType;
import com.lodi.orangehrm.driver.DriverFactory;
import com.lodi.orangehrm.driver.DriverManager;
import com.lodi.orangehrm.pages.DashboardPage;
import com.lodi.orangehrm.pages.LoginPage;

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
        driver.get(config.baseUrl());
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
