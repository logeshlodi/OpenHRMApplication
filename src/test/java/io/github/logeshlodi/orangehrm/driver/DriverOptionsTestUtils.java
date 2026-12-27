package io.github.logeshlodi.orangehrm.driver;

import java.util.List;

import org.openqa.selenium.Capabilities;

/** Test helper that exposes {@link DriverFactory}'s options to unit tests in another package. */
public final class DriverOptionsTestUtils {

    private DriverOptionsTestUtils() {
    }

    public static Capabilities options(BrowserType browser, boolean headless) {
        return DriverFactory.options(browser, headless, List.of());
    }

    public static Capabilities options(BrowserType browser, boolean headless, List<String> extraArgs) {
        return DriverFactory.options(browser, headless, extraArgs);
    }
}
