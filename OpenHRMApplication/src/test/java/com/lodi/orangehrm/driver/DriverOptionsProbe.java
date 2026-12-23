package com.lodi.orangehrm.driver;

import org.openqa.selenium.Capabilities;

/** Test helper that exposes {@link DriverFactory}'s options to unit tests in another package. */
public final class DriverOptionsProbe {

    private DriverOptionsProbe() {
    }

    public static Capabilities options(BrowserType browser, boolean headless) {
        return DriverFactory.options(browser, headless);
    }
}
