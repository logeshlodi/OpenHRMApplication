package com.lodi.orangehrm.unit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.Map;
import java.util.Properties;

import org.testng.annotations.Test;

import com.lodi.orangehrm.config.ConfigProbe;

/** Fast checks of the settings lookup. No browser, no network. */
public class ConfigTest {

    private static Properties props(String... keyValues) {
        Properties p = new Properties();
        for (int i = 0; i < keyValues.length; i += 2) {
            p.setProperty(keyValues[i], keyValues[i + 1]);
        }
        return p;
    }

    @Test(groups = "unit")
    public void fileValueIsTheDefault() {
        var config = ConfigProbe.of(props("browser", "chrome"), Map.of(), new Properties());
        assertThat(config.browser()).isEqualTo("chrome");
    }

    @Test(groups = "unit")
    public void environmentBeatsFile() {
        var config = ConfigProbe.of(props("browser", "chrome"), Map.of("ORANGEHRM_BROWSER", "firefox"),
                new Properties());
        assertThat(config.browser()).isEqualTo("firefox");
    }

    @Test(groups = "unit")
    public void systemPropertyBeatsEnvironment() {
        var config = ConfigProbe.of(props("browser", "chrome"), Map.of("ORANGEHRM_BROWSER", "firefox"),
                props("browser", "edge"));
        assertThat(config.browser()).isEqualTo("edge");
    }

    @Test(groups = "unit")
    public void blankValuesAreIgnored() {
        var config = ConfigProbe.of(props("browser", "chrome"), Map.of("ORANGEHRM_BROWSER", " "),
                props("browser", ""));
        assertThat(config.browser()).isEqualTo("chrome");
    }

    @Test(groups = "unit")
    public void dottedKeysMapToUpperSnakeEnvNames() {
        assertThat(ConfigProbe.envName("grid.url")).isEqualTo("ORANGEHRM_GRID_URL");
        var config = ConfigProbe.of(new Properties(), Map.of("ORANGEHRM_GRID_URL", "http://localhost:4444"),
                new Properties());
        assertThat(config.gridUrl()).contains("http://localhost:4444");
    }

    @Test(groups = "unit")
    public void browserArgsAreSplitOnCommas() {
        var config = ConfigProbe.of(props("browser.args", " --no-sandbox, ,--lang=en "), Map.of(), new Properties());
        assertThat(config.browserArgs()).containsExactly("--no-sandbox", "--lang=en");
        assertThat(ConfigProbe.of(new Properties(), Map.of(), new Properties()).browserArgs()).isEmpty();
    }

    @Test(groups = "unit")
    public void missingSettingNamesAllThreeWaysToSetIt() {
        var config = ConfigProbe.of(new Properties(), Map.of(), new Properties());
        assertThatThrownBy(config::baseUrl)
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("-Durl=")
                .hasMessageContaining("ORANGEHRM_URL=")
                .hasMessageContaining("config.properties");
    }

    @Test(groups = "unit")
    public void shippedDefaultsPointAtTheDemo() {
        var config = com.lodi.orangehrm.config.Config.get();
        assertThat(config.find("url")).hasValueSatisfying(url -> assertThat(url).startsWith("https://"));
        assertThat(config.explicitWait()).isPositive();
        assertThat(config.retryCount()).isBetween(0, 3);
    }
}
