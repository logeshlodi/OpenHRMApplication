package io.github.logeshlodi.orangehrm.unit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import io.github.logeshlodi.orangehrm.pages.LeaveListPage;

public class RecordsLabelTest {

    @DataProvider
    public Object[][] labels() {
        return new Object[][] {{"No Records Found", 0}, {"(1) Record Found", 1}, {"(12) Records Found", 12},
                {"  (3) Records Found  ", 3}};
    }

    @Test(groups = "unit", dataProvider = "labels")
    public void labelBecomesACount(String label, int expected) {
        assertThat(LeaveListPage.parseRecordCount(label)).isEqualTo(expected);
    }

    @Test(groups = "unit")
    public void unexpectedLabelFailsLoudly() {
        assertThatThrownBy(() -> LeaveListPage.parseRecordCount("Loading..."))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Loading...");
    }
}
