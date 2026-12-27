package io.github.logeshlodi.orangehrm.tests;

import org.assertj.core.api.SoftAssertions;
import org.testng.annotations.Test;

import io.github.logeshlodi.orangehrm.pages.SystemUsersPage;

/**
 * Modern version of {@code Test_User_Role}: filter system users by role and status, and check
 * the results.
 */
public class UserRoleTest extends BaseTest {

    @Test(groups = {"ui", "smoke"}, description = "Filtering by Admin + Enabled returns only enabled admins")
    public void filterUsersByRoleAndStatus() {
        SystemUsersPage users = loginAsAdmin().sideMenu().openAdmin()
                .filterByRole("Admin")
                .filterByStatus("Enabled")
                .search();

        // Soft assertions report every wrong row at once instead of stopping at the first.
        SoftAssertions softly = new SoftAssertions();
        softly.assertThat(users.roles()).as("roles").isNotEmpty().containsOnly("Admin");
        softly.assertThat(users.statuses()).as("statuses").isNotEmpty().containsOnly("Enabled");
        softly.assertAll();
    }

    @Test(groups = "ui", description = "The Users page is also reachable from the top bar drop-down")
    public void usersPageFromTopBar() {
        SystemUsersPage users = loginAsAdmin().sideMenu().openAdmin()
                .openFromTopBar()
                .filterByUsername(config.username())
                .search();

        SoftAssertions softly = new SoftAssertions();
        softly.assertThat(users.usernames()).as("usernames").contains(config.username());
        softly.assertThat(users.roles()).as("roles").contains("Admin");
        softly.assertAll();
    }
}
