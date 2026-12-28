package io.github.logeshlodi.orangehrm.tests.widgets;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import org.testng.annotations.Test;

import io.github.logeshlodi.orangehrm.pages.SystemUsersPage;
import io.github.logeshlodi.orangehrm.pages.components.ConfirmDialogComponent;
import io.github.logeshlodi.orangehrm.pages.components.TableComponent;
import io.github.logeshlodi.orangehrm.tests.BaseTest;

/** The Admin > Users table: sort menu, select-all check box and the delete confirmation (cancelled). */
public class TableWidgetsTest extends BaseTest {

    @Test(groups = {"ui", "widgets"}, description = "Sort a column ascending, then descending")
    public void sortAColumn() {
        TableComponent table = loginAsAdmin().sideMenu().openAdmin().table();

        List<String> ascending = table.sortBy("Username", "Ascending").column(0);
        List<String> descending = table.sortBy("Username", "Descending").column(0);

        assertThat(ascending).isNotEmpty();
        assertThat(descending).isNotEmpty();
        assertThat(ascending.get(0).compareToIgnoreCase(descending.get(0))).as("first ascending <= first descending")
                .isLessThanOrEqualTo(0);
    }

    @Test(groups = {"ui", "widgets"}, description = "The header check box ticks the rows")
    public void selectAllRows() {
        TableComponent table = loginAsAdmin().sideMenu().openAdmin().table();
        assertThat(table.deleteSelectedIsShown()).isFalse();

        table.selectAll();

        assertThat(table.selectedRows()).isPositive();
        assertThat(table.deleteSelectedIsShown()).isTrue();
    }

    @Test(groups = {"ui", "widgets"}, description = "A modal confirmation, cancelled")
    public void cancelTheDeleteConfirmation() {
        SystemUsersPage users = loginAsAdmin().sideMenu().openAdmin();
        int rows = users.table().rowCount();

        ConfirmDialogComponent dialog = users.table().askToDeleteFirstDeletableRow();
        assertThat(dialog.title()).isEqualTo("Are you Sure?");
        assertThat(dialog.message()).contains("permanently deleted");
        dialog.cancel();

        assertThat(dialog.isOpen()).isFalse();
        assertThat(users.table().rowCount()).as("nothing was deleted").isEqualTo(rows);
    }
}
