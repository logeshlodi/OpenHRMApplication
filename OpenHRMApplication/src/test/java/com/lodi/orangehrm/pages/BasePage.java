package com.lodi.orangehrm.pages;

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

import com.lodi.orangehrm.config.Config;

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

    /** Waits a short while for an element to leave the page; carries on if it never does. */
    protected void waitUntilStale(WebElement element) {
        try {
            new WebDriverWait(driver, Duration.ofSeconds(5)).until(ExpectedConditions.stalenessOf(element));
        } catch (TimeoutException e) {
            log.debug("Element stayed on the page; the content may simply not have changed");
        }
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
