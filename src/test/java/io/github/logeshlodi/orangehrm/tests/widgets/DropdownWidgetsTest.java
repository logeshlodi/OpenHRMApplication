package io.github.logeshlodi.orangehrm.tests.widgets;

import static org.assertj.core.api.Assertions.assertThat;

import org.testng.annotations.Test;

import io.github.logeshlodi.orangehrm.pages.LeaveListPage;
import io.github.logeshlodi.orangehrm.pages.components.DropdownComponent;
import io.github.logeshlodi.orangehrm.tests.BaseTest;

/** Single-choice and multi-select drop-downs built from divs (Admin > Users, Leave List). */
public class DropdownWidgetsTest extends BaseTest {

    @Test(groups = {"ui", "widgets"}, description = "A custom drop-down: read its options, choose one")
    public void singleChoiceDropdown() {
        DropdownComponent role = loginAsAdmin().sideMenu().openAdmin().userRole();
        assertThat(role.selected()).isEqualTo("-- Select --");
        assertThat(role.options()).contains("Admin", "ESS");

        assertThat(role.choose("ESS").selected()).isEqualTo("ESS");
    }

    @Test(groups = {"ui", "widgets"}, description = "A multi-select: every choice becomes a chip")
    public void multiSelectDropdown() {
        LeaveListPage leave = loginAsAdmin().sideMenu().openLeave();
        DropdownComponent status = leave.statusField();
        assertThat(status.chips()).contains("Pending Approval");

        status.choose("Scheduled");

        assertThat(status.chips()).contains("Pending Approval", "Scheduled");
    }
}
