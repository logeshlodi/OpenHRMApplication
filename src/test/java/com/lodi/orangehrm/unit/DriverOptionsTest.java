package com.lodi.orangehrm.unit;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Map;

import org.openqa.selenium.Capabilities;
import org.testng.annotations.Test;

import com.lodi.orangehrm.driver.BrowserType;
import com.lodi.orangehrm.driver.DriverOptionsProbe;

/** Checks the browser options without starting a browser. */
public class DriverOptionsTest {

    @Test(groups = "unit")
    public void headlessChromeGetsTheNewHeadlessMode() {
        assertThat(args(DriverOptionsProbe.options(BrowserType.CHROME, true), "goog:chromeOptions"))
                .contains("--headless=new", "--window-size=1920,1080");
    }

    @Test(groups = "unit")
    public void headedChromeHasNoHeadlessFlag() {
        assertThat(args(DriverOptionsProbe.options(BrowserType.CHROME, false), "goog:chromeOptions"))
                .noneMatch(arg -> arg.startsWith("--headless"));
    }

    @Test(groups = "unit")
    public void headlessFirefoxAndEdge() {
        assertThat(args(DriverOptionsProbe.options(BrowserType.FIREFOX, true), "moz:firefoxOptions"))
                .contains("-headless");
        assertThat(args(DriverOptionsProbe.options(BrowserType.EDGE, true), "ms:edgeOptions"))
                .contains("--headless=new");
    }

    @Test(groups = "unit")
    public void extraArgsAreAdded() {
        assertThat(args(DriverOptionsProbe.options(BrowserType.EDGE, true, List.of("--no-sandbox")),
                "ms:edgeOptions")).contains("--headless=new", "--no-sandbox");
    }

    @Test(groups = "unit")
    public void browserNamesMatchTheGrid() {
        assertThat(DriverOptionsProbe.options(BrowserType.CHROME, true).getBrowserName()).isEqualTo("chrome");
        assertThat(DriverOptionsProbe.options(BrowserType.FIREFOX, true).getBrowserName()).isEqualTo("firefox");
        assertThat(DriverOptionsProbe.options(BrowserType.EDGE, true).getBrowserName()).isEqualTo("MicrosoftEdge");
    }

    @SuppressWarnings("unchecked")
    private static List<String> args(Capabilities caps, String vendorKey) {
        Map<String, Object> vendor = (Map<String, Object>) caps.getCapability(vendorKey);
        return (List<String>) vendor.get("args");
    }
}
