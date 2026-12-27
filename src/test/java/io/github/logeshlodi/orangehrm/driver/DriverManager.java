package io.github.logeshlodi.orangehrm.driver;

import org.openqa.selenium.WebDriver;

/**
 * Holds one WebDriver per test thread.
 *
 * <p>The old framework kept {@code public static WebDriver driver}: one browser shared by every
 * test. That breaks the moment TestNG runs tests in parallel, because two threads drive the same
 * window. A {@link ThreadLocal} gives every thread its own browser, which is what makes
 * {@code parallel="methods"} in the suite file safe.
 */
public final class DriverManager {

    private static final ThreadLocal<WebDriver> DRIVER = new ThreadLocal<>();

    private DriverManager() {
    }

    public static WebDriver driver() {
        WebDriver driver = DRIVER.get();
        if (driver == null) {
            throw new IllegalStateException("No browser on this thread. Does the test extend BaseTest?");
        }
        return driver;
    }

    public static boolean hasDriver() {
        return DRIVER.get() != null;
    }

    public static void start(WebDriver driver) {
        DRIVER.set(driver);
    }

    public static void quit() {
        WebDriver driver = DRIVER.get();
        if (driver != null) {
            try {
                driver.quit();
            } finally {
                DRIVER.remove();
            }
        }
    }
}
