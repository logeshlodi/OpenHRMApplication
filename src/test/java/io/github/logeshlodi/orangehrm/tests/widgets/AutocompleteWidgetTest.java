package io.github.logeshlodi.orangehrm.tests.widgets;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import org.testng.annotations.Test;

import io.github.logeshlodi.orangehrm.pages.components.AutocompleteComponent;
import io.github.logeshlodi.orangehrm.tests.BaseTest;

/** The Employee Name autocomplete (Admin > Users): type, wait for the server's hints, pick one. */
public class AutocompleteWidgetTest extends BaseTest {

    @Test(groups = {"ui", "widgets"}, description = "Type a letter, wait for hints, pick the first")
    public void pickASuggestion() {
        AutocompleteComponent employee = loginAsAdmin().sideMenu().openAdmin().employeeName();

        List<String> hints = employee.typeAndReadSuggestions("a");
        assertThat(hints).isNotEmpty().doesNotContain("No Records Found");

        String first = hints.get(0);
        // The input keeps the empty middle name as a second space ("sahi  123"); the hint text
        // collapses it, so compare the two with their spaces collapsed.
        assertThat(employee.pick(first).value().trim().replaceAll("\\s+", " ")).isEqualTo(first);
    }
}
