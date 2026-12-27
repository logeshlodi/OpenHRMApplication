package io.github.logeshlodi.orangehrm.tests;

import static org.assertj.core.api.Assertions.assertThat;

import org.testng.annotations.Test;

import io.github.logeshlodi.orangehrm.pages.LeaveListPage;

/**
 * Modern version of {@code Test_Pending_Leave_Request}.
 *
 * <p>The old test expected the text "No Records are Available". On a shared demo anyone can add a
 * leave request, so a fixed count was bound to fail. This test checks what is always true instead:
 * the list opens filtered to pending requests, and the count above the table matches the rows.
 */
public class PendingLeaveRequestTest extends BaseTest {

    @Test(groups = {"ui", "smoke"}, description = "Leave List opens on requests pending approval")
    public void leaveListShowsPendingRequests() {
        LeaveListPage leaveList = loginAsAdmin().sideMenu().openLeave();

        assertThat(leaveList.statusFilter()).contains("Pending Approval");

        int count = leaveList.recordCount();
        log.info("Leave List says: {}", leaveList.recordsLabel());
        assertThat(count).isNotNegative();
        // The table shows up to 50 rows per page.
        assertThat(leaveList.rowsShown()).isEqualTo(Math.min(count, 50));
    }
}
