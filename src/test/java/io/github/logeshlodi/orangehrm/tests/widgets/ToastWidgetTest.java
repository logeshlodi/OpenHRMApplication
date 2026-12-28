package io.github.logeshlodi.orangehrm.tests.widgets;

import static org.assertj.core.api.Assertions.assertThat;

import org.testng.annotations.Test;

import io.github.logeshlodi.orangehrm.pages.SystemUsersPage;
import io.github.logeshlodi.orangehrm.tests.BaseTest;

/** A toast: the short message OrangeHRM shows, then hides by itself, after a search with no results. */
public class ToastWidgetTest extends BaseTest {

    @Test(groups = {"ui", "widgets"}, description = "A search with no results shows an info toast")
    public void noRecordsToast() {
        SystemUsersPage users = loginAsAdmin().sideMenu().openAdmin()
                .filterByUsername("no-such-user-" + System.nanoTime())
                .searchExpectingNoResults();

        assertThat(users.toast().message()).isEqualTo("No Records Found");
        assertThat(users.toast().title()).isEqualTo("Info");
    }
}
