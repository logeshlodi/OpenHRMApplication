package com.lodi.orangehrm.pages;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/**
 * Leave List. For an admin it opens filtered to leave requests that are pending approval, which
 * is what the old "Pending Leave Requests" dashboard panel showed in OrangeHRM 4.
 */
public class LeaveListPage extends BasePage {

    private static final By RECORDS_LABEL = By.xpath(
            "//div[contains(@class,'orangehrm-horizontal-padding')]//span[contains(normalize-space(),'Record')]");
    private static final By ROWS = By.cssSelector(".oxd-table-body .oxd-table-card");
    private static final By STATUS_CHIPS = By.cssSelector(".oxd-multiselect-chips-area .oxd-chip");

    /** Matches "(1) Record Found" and "(12) Records Found". */
    private static final Pattern COUNT = Pattern.compile("\\((\\d+)\\)\\s+Records?\\s+Found");

    public LeaveListPage(WebDriver driver) {
        super(driver);
    }

    public LeaveListPage waitUntilLoaded() {
        waitForUrlToContain("/leave/viewLeaveList");
        waitForSpinnerToGo();
        visible(RECORDS_LABEL);
        return this;
    }

    public String recordsLabel() {
        return text(RECORDS_LABEL);
    }

    public int recordCount() {
        return parseRecordCount(recordsLabel());
    }

    public int rowsShown() {
        return all(ROWS).size();
    }

    public String statusFilter() {
        return all(STATUS_CHIPS).stream().map(chip -> chip.getText().trim())
                .reduce((a, b) -> a + ", " + b).orElse("");
    }

    /**
     * Turns the label above the table into a number. Static and free of Selenium on purpose, so
     * a fast unit test can cover every wording without a browser.
     */
    public static int parseRecordCount(String label) {
        if (label.trim().equalsIgnoreCase("No Records Found")) {
            return 0;
        }
        Matcher matcher = COUNT.matcher(label);
        if (!matcher.find()) {
            throw new IllegalArgumentException("Unexpected records label: '" + label + "'");
        }
        return Integer.parseInt(matcher.group(1));
    }
}
