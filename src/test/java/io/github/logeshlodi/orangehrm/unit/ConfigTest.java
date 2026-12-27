package io.github.logeshlodi.orangehrm.unit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.Map;
import java.util.Properties;

import org.testng.annotations.Test;

import io.github.logeshlodi.orangehrm.config.ConfigTestUtils;

/** Fast checks of the settings lookup. No browser, no network. */
public class ConfigTest {

    private static Properties props(String... keyValues) {
        Properties properties = new Properties();
        for (int i = 0; i < keyValues.length; i += 2) {
            properties.setProperty(keyValues[i], keyValues[i + 1]);
        }
        return properties;
    }

    @Test(groups = "unit")
    public void fileValueIsTheDefault() {
        var config = ConfigTestUtils.of(props("browser", "chrome"), Map.of(), new Properties());
        assertThat(config.browser()).isEqualTo("chrome");
    }

    @Test(groups = "unit")
    public void environmentBeatsFile() {
        var config = ConfigTestUtils.of(props("browser", "chrome"), Map.of("ORANGEHRM_BROWSER", "firefox"),
                new Properties());
        assertThat(config.browser()).isEqualTo("firefox");
    }

    @Test(groups = "unit")
    public void systemPropertyBeatsEnvironment() {
        var config = ConfigTestUtils.of(props("browser", "chrome"), Map.of("ORANGEHRM_BROWSER", "firefox"),
                props("browser", "edge"));
        assertThat(config.browser()).isEqualTo("edge");
    }

    @Test(groups = "unit")
    public void blankValuesAreIgnored() {
        var config = ConfigTestUtils.of(props("browser", "chrome"), Map.of("ORANGEHRM_BROWSER", " "),
                props("browser", ""));
        assertThat(config.browser()).isEqualTo("chrome");
    }

    @Test(groups = "unit")
    public void dottedKeysMapToUpperSnakeEnvNames() {
        assertThat(ConfigTestUtils.envName("grid.url")).isEqualTo("ORANGEHRM_GRID_URL");
        var config = ConfigTestUtils.of(new Properties(), Map.of("ORANGEHRM_GRID_URL", "http://localhost:4444"),
                new Properties());
        assertThat(config.gridUrl()).contains("http://localhost:4444");
    }

    @Test(groups = "unit")
    public void browserArgsAreSplitOnCommas() {
        var config = ConfigTestUtils.of(props("browser.args", " --no-sandbox, ,--lang=en "), Map.of(), new Properties());
        assertThat(config.browserArgs()).containsExactly("--no-sandbox", "--lang=en");
        assertThat(ConfigTestUtils.of(new Properties(), Map.of(), new Properties()).browserArgs()).isEmpty();
    }

    @Test(groups = "unit")
    public void missingSettingNamesAllThreeWaysToSetIt() {
        var config = ConfigTestUtils.of(new Properties(), Map.of(), new Properties());
        assertThatThrownBy(config::baseUrl)
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("-Durl=")
                .hasMessageContaining("ORANGEHRM_URL=")
                .hasMessageContaining("config.properties");
    }

    @Test(groups = "unit")
    public void shippedDefaultsPointAtTheDemo() {
        var config = io.github.logeshlodi.orangehrm.config.Config.get();
        assertThat(config.find("url")).hasValueSatisfying(url -> assertThat(url).startsWith("https://"));
        assertThat(config.explicitWait()).isPositive();
        assertThat(config.retryCount()).isBetween(0, 3);
    }
}
