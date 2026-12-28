package io.github.logeshlodi.orangehrm.pages.components;

import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import io.github.logeshlodi.orangehrm.pages.BasePage;

/**
 * An OrangeHRM results table: rows of {@code div}s with {@code role="row"} and {@code role="cell"},
 * a sort menu in each sortable header, a check box per row and one in the header to select all,
 * and a trash button per row that opens a confirmation dialog.
 */
public class TableComponent extends BasePage {

    private static final By ROWS = By.cssSelector(".oxd-table-body .oxd-table-card");
    private static final By CELLS = By.cssSelector("div[role='cell']");
    private static final Pattern COUNT = Pattern.compile("\\((\\d+)\\)");
    private static final int PAGE_SIZE = 50;

    public TableComponent(WebDriver driver) {
        super(driver);
    }

    /**
     * How many rows the table shows. Dec 2026: waits until the rows drawn match the "(n) Records
     * Found" label (at most one page of 50), because CI read 0 rows while the table was still loading.
     */
    public int rowCount() {
        waitForRecordsLabel();
        return retryWhenStale(() -> {
            int drawn = all(ROWS).size();
            int expected = recordsInLabel();
            return expected < 0 || drawn == Math.min(expected, PAGE_SIZE) ? drawn : null;
        });
    }

    /** The number in "(3) Records Found", 0 for "No Records Found", or -1 if there is no number. */
    private int recordsInLabel() {
        String label = recordsLabelText();
        if (label.startsWith("No")) {
            return 0;
        }
        Matcher m = COUNT.matcher(label);
        return m.find() ? Integer.parseInt(m.group(1)) : -1;
    }

    /** One column's values, top to bottom; index 0 is the first column after the check box. */
    public List<String> column(int index) {
        return retryWhenStale(() -> all(ROWS).stream()
                .map(row -> row.findElements(CELLS).get(index + 1))
                .map(WebElement::getText).map(String::trim).toList());
    }

    /** Opens the sort menu of a header ("Username") and picks "Ascending" or "Descending". */
    public TableComponent sortBy(String header, String order) {
        log.info("Sorting by {} {}", header, order);
        click(By.xpath("//div[@role='columnheader'][contains(normalize-space(),'" + header + "')]"
                + "//i[contains(@class,'oxd-table-header-sort-icon')]"));
        click(By.xpath("//div[@role='columnheader'][contains(normalize-space(),'" + header + "')]"
                + "//li[contains(@class,'oxd-table-header-sort-dropdown-item')][normalize-space()='" + order + "']"));
        waitForReload();
        return this;
    }

    /** Ticks the header check box, which ticks every row. */
    public TableComponent selectAll() {
        click(By.cssSelector(".oxd-table-header .oxd-checkbox-wrapper"));
        return this;
    }

    /** How many row check boxes are ticked. */
    public long selectedRows() {
        return all(By.cssSelector(".oxd-table-body input[type='checkbox']")).stream().filter(WebElement::isSelected).count();
    }

    /** True while the "Delete Selected" button is shown, which happens only with rows ticked. */
    public boolean deleteSelectedIsShown() {
        return all(By.xpath("//button[normalize-space()='Delete Selected']")).stream().anyMatch(WebElement::isDisplayed);
    }

    /**
     * Presses the trash button of the last row, which opens "Are you Sure?". Nothing is deleted
     * yet. Not the first row: on the Users page that is the logged-in Admin, who cannot be deleted,
     * so its button opens no dialog.
     */
    public ConfirmDialogComponent askToDeleteLastRow() {
        waitForSpinnerToGo();
        click(By.xpath("(//div[contains(@class,'oxd-table-body')]//button[not(@disabled)][.//i[contains(@class,'bi-trash')]])[last()]"));
        return new ConfirmDialogComponent(driver).waitUntilOpen();
    }
}
