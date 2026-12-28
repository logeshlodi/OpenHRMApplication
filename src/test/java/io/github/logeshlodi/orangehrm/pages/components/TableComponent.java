package io.github.logeshlodi.orangehrm.pages.components;

import java.util.List;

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

    public TableComponent(WebDriver driver) {
        super(driver);
    }

    public int rowCount() {
        return all(ROWS).size();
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
