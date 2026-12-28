package io.github.logeshlodi.orangehrm.pages;

import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import io.github.logeshlodi.orangehrm.pages.components.AutocompleteComponent;
import io.github.logeshlodi.orangehrm.pages.components.DropdownComponent;
import io.github.logeshlodi.orangehrm.pages.components.TableComponent;
import io.github.logeshlodi.orangehrm.pages.components.ToastComponent;
import io.github.logeshlodi.orangehrm.pages.components.TopBarComponent;

/**
 * Admin > User Management > Users.
 *
 * <p>OrangeHRM 5 draws its drop-downs with {@code div}s, not a {@code <select>}, so Selenium's
 * {@code Select} class (used by the old test) no longer applies. {@link #choose} shows the usual
 * way to drive a custom drop-down: click it open, then click the option by its text.
 */
public class SystemUsersPage extends BasePage {

    private static final By SEARCH = By.cssSelector("button[type='submit']");
    private static final By ROWS = By.cssSelector(".oxd-table-body .oxd-table-card");
    private static final By CELLS = By.cssSelector("div[role='cell']");

    // Column positions in the results table (0-based, after the checkbox column).
    private static final int USERNAME_COLUMN = 1;
    private static final int ROLE_COLUMN = 2;
    private static final int STATUS_COLUMN = 4;

    private final TopBarComponent topBar;

    public SystemUsersPage(WebDriver driver) {
        super(driver);
        this.topBar = new TopBarComponent(driver);
    }

    public SystemUsersPage waitUntilLoaded() {
        waitForUrlToContain("/admin/viewSystemUsers");
        waitForRecordsLabel();
        return this;
    }

    /** Same page, reached through the top bar's drop-down, the way the old test hovered to it. */
    public SystemUsersPage openFromTopBar() {
        // Dec 2026: the link reloads this same page, so its URL and records label are already there.
        // Wait for the old page to go first, or the filter is typed into a page that is about to reload.
        WebElement oldPage = driver.findElement(By.tagName("html"));
        topBar.openTabMenu("User Management", "Users");
        waitForPageToBeReplaced(oldPage);
        return waitUntilLoaded();
    }

    public SystemUsersPage filterByUsername(String username) {
        type(fieldNextTo("Username", "input"), username);
        return this;
    }

    public SystemUsersPage filterByRole(String role) {
        return choose("User Role", role);
    }

    public SystemUsersPage filterByStatus(String status) {
        return choose("Status", status);
    }

    public SystemUsersPage search() {
        log.info("Searching system users");
        clickAndWaitForNewResults(SEARCH);
        return this;
    }

    public List<String> usernames() {
        return column(USERNAME_COLUMN);
    }

    public List<String> roles() {
        return column(ROLE_COLUMN);
    }

    public List<String> statuses() {
        return column(STATUS_COLUMN);
    }

    /** Dec 2026, widget examples: the User Role drop-down as a component. */
    public DropdownComponent userRole() {
        return new DropdownComponent(driver, "User Role");
    }

    /** The Employee Name autocomplete. */
    public AutocompleteComponent employeeName() {
        return new AutocompleteComponent(driver, "Employee Name");
    }

    /** The results table: sorting, check boxes and the delete confirmation. */
    public TableComponent table() {
        return new TableComponent(driver);
    }

    /** The toast OrangeHRM shows after a search, for example "No Records Found". */
    public ToastComponent toast() {
        return new ToastComponent(driver);
    }

    /** Presses Search when no row is expected: there is no new records label to wait for, only a toast. */
    public SystemUsersPage searchExpectingNoResults() {
        log.info("Searching system users, expecting no results");
        click(SEARCH);
        return this;
    }

    private SystemUsersPage choose(String label, String option) {
        log.info("Choosing '{}' in '{}'", option, label);
        click(fieldNextTo(label, "div[contains(@class,'oxd-select-text')]"));
        click(By.xpath("//div[@role='listbox']//div[@role='option'][normalize-space()='" + option + "']"));
        return this;
    }

    /** Finds a form control by the text of its label, which survives layout changes better. */
    private static By fieldNextTo(String label, String control) {
        return By.xpath("//label[normalize-space()='" + label + "']"
                + "/ancestor::div[contains(@class,'oxd-input-group')]//" + control);
    }

    /** Reads one column; if the table is redrawn while we read, reads it again. */
    private List<String> column(int index) {
        return retryWhenStale(() -> all(ROWS).stream()
                .map(row -> row.findElements(CELLS))
                .map(cells -> cells.get(index))
                .map(WebElement::getText)
                .map(String::trim)
                .toList());
    }
}
