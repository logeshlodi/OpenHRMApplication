package io.github.logeshlodi.orangehrm.pages;

import java.time.Duration;
import java.util.List;
import java.util.function.Supplier;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.By;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import io.github.logeshlodi.orangehrm.config.Config;

/**
 * What every page shares: the driver, one explicit wait, and small helpers built on it.
 *
 * <p>The old project set {@code implicitlyWait(30, TimeUnit.SECONDS)}. That method signature was
 * removed in Selenium 4, and implicit waits hide slow pages and slow every "is it absent?" check by
 * the full timeout. Explicit waits say what we are waiting for, and fail with a clear message.
 */
public abstract class BasePage {

    /** OrangeHRM shows this spinner while a table or form reloads. */
    private static final By LOADING_SPINNER = By.cssSelector(".oxd-loading-spinner");

    /** The "(3) Records Found" text above OrangeHRM tables; the toast that says the same is excluded. */
    protected static final By RECORDS_LABEL = By.xpath("//span[contains(normalize-space(),'Record')]"
            + "[contains(normalize-space(),'Found')][not(ancestor::*[contains(@class,'oxd-toast')])]");

    protected final Logger log = LogManager.getLogger(getClass());
    protected final WebDriver driver;
    protected final WebDriverWait wait;

    protected BasePage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Config.get().explicitWait());
    }

    protected WebElement visible(By locator) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    protected void click(By locator) {
        wait.until(ExpectedConditions.elementToBeClickable(locator)).click();
    }

    protected void type(By locator, String text) {
        WebElement field = visible(locator);
        field.clear();
        field.sendKeys(text);
    }

    protected String text(By locator) {
        return visible(locator).getText().trim();
    }

    protected List<WebElement> all(By locator) {
        return driver.findElements(locator);
    }

    protected void waitForSpinnerToGo() {
        wait.until(ExpectedConditions.invisibilityOfElementLocated(LOADING_SPINNER));
    }

    /**
     * After a click that reloads data, the spinner can appear a moment later. Checking only
     * "spinner gone" right after the click passes too early and reads the old data, so first
     * give the spinner a short chance to show up, then wait for it to go.
     */
    protected void waitForReload() {
        try {
            new WebDriverWait(driver, Duration.ofSeconds(3))
                    .until(ExpectedConditions.presenceOfElementLocated(LOADING_SPINNER));
        } catch (TimeoutException e) {
            log.debug("No spinner seen; the reload was quick or did not happen");
        }
        waitForSpinnerToGo();
    }

    /**
     * Waits for a table page's first load: the "(n) Records Found" label is shown and the spinner
     * has gone. Dec 2026: CI caught the Users page being read (and filtered) while its first load
     * was still running, so a later wait saw that first load finish and took it for the search.
     */
    protected void waitForRecordsLabel() {
        visible(RECORDS_LABEL);
        waitForSpinnerToGo();
    }

    /** Waits (up to 10 seconds) for a full page load to replace the element; carries on if none happens. */
    protected void waitForPageToBeReplaced(WebElement old) {
        try {
            new WebDriverWait(driver, Duration.ofSeconds(10)).until(ExpectedConditions.stalenessOf(old));
        } catch (TimeoutException e) {
            log.debug("The page was not reloaded; carrying on");
        }
    }

    /** The records label's text now, or "" if the page has none. */
    protected String recordsLabelText() {
        return all(RECORDS_LABEL).stream().findFirst().map(e -> e.getText().trim()).orElse("");
    }

    /**
     * Clicks a button that reloads a table, then waits until the "(n) Records Found" label shows
     * a new value. A spinner alone is not enough: the first CI runs of this project caught Chrome
     * and Firefox reading the old rows. If the new result has the same label, carry on after a
     * short wait.
     */
    protected void clickAndWaitForNewResults(By button) {
        String before = recordsLabelText();
        click(button);
        try {
            new WebDriverWait(driver, Duration.ofSeconds(5))
                    .ignoring(StaleElementReferenceException.class)
                    .until(d -> !recordsLabelText().equals(before));
        } catch (TimeoutException e) {
            log.debug("Records label stayed '{}'; the result may be the same as before", before);
        }
        waitForReload();
    }

    /**
     * A "stale element" means the page redrew the element after we found it. Single-page apps
     * such as OrangeHRM 5 do this often, so reading a table retries until it holds still.
     */
    protected <T> T retryWhenStale(Supplier<T> read) {
        return wait.ignoring(StaleElementReferenceException.class).until(d -> read.get());
    }

    protected void waitForUrlToContain(String fragment) {
        wait.until(ExpectedConditions.urlContains(fragment));
    }
}
