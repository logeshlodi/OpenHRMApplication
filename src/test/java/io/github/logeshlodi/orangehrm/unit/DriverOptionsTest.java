package io.github.logeshlodi.orangehrm.unit;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Map;

import org.openqa.selenium.Capabilities;
import org.testng.annotations.Test;

import io.github.logeshlodi.orangehrm.driver.BrowserType;
import io.github.logeshlodi.orangehrm.driver.DriverOptionsTestUtils;

/** Checks the browser options without starting a browser. */
public class DriverOptionsTest {

    @Test(groups = "unit")
    public void headlessChromeGetsTheNewHeadlessMode() {
        assertThat(args(DriverOptionsTestUtils.options(BrowserType.CHROME, true), "goog:chromeOptions"))
                .contains("--headless=new", "--window-size=1920,1080");
    }

    @Test(groups = "unit")
    public void headedChromeHasNoHeadlessFlag() {
        assertThat(args(DriverOptionsTestUtils.options(BrowserType.CHROME, false), "goog:chromeOptions"))
                .noneMatch(arg -> arg.startsWith("--headless"));
    }

    @Test(groups = "unit")
    public void headlessFirefoxAndEdge() {
        assertThat(args(DriverOptionsTestUtils.options(BrowserType.FIREFOX, true), "moz:firefoxOptions"))
                .contains("-headless");
        assertThat(args(DriverOptionsTestUtils.options(BrowserType.EDGE, true), "ms:edgeOptions"))
                .contains("--headless=new");
    }

    @Test(groups = "unit")
    public void extraArgsAreAdded() {
        assertThat(args(DriverOptionsTestUtils.options(BrowserType.EDGE, true, List.of("--no-sandbox")),
                "ms:edgeOptions")).contains("--headless=new", "--no-sandbox");
    }

    @Test(groups = "unit")
    public void chromeAndEdgeLoadPagesEagerly() {
        assertThat(DriverOptionsTestUtils.options(BrowserType.CHROME, true).getCapability("pageLoadStrategy"))
                .hasToString("eager");
        assertThat(DriverOptionsTestUtils.options(BrowserType.EDGE, true).getCapability("pageLoadStrategy"))
                .hasToString("eager");
    }

    @Test(groups = "unit")
    public void browserNamesMatchTheGrid() {
        assertThat(DriverOptionsTestUtils.options(BrowserType.CHROME, true).getBrowserName()).isEqualTo("chrome");
        assertThat(DriverOptionsTestUtils.options(BrowserType.FIREFOX, true).getBrowserName()).isEqualTo("firefox");
        assertThat(DriverOptionsTestUtils.options(BrowserType.EDGE, true).getBrowserName()).isEqualTo("MicrosoftEdge");
    }

    @SuppressWarnings("unchecked")
    private static List<String> args(Capabilities caps, String vendorKey) {
        Map<String, Object> vendor = (Map<String, Object>) caps.getCapability(vendorKey);
        return (List<String>) vendor.get("args");
    }
}
