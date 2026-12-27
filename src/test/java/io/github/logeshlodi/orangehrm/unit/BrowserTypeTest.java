package io.github.logeshlodi.orangehrm.unit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import io.github.logeshlodi.orangehrm.driver.BrowserType;

public class BrowserTypeTest {

    @DataProvider
    public Object[][] names() {
        return new Object[][] {{"chrome", BrowserType.CHROME}, {" Firefox ", BrowserType.FIREFOX},
                {"EDGE", BrowserType.EDGE}};
    }

    @Test(groups = "unit", dataProvider = "names")
    public void namesAreCaseInsensitive(String name, BrowserType expected) {
        assertThat(BrowserType.from(name)).isEqualTo(expected);
    }

    @Test(groups = "unit")
    public void unknownBrowserListsTheKnownOnes() {
        assertThatThrownBy(() -> BrowserType.from("safari"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("chrome, firefox, edge");
    }
}
