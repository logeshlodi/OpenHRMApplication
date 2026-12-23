package com.lodi.orangehrm.pages;

import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import com.lodi.orangehrm.pages.components.TopBar;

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

    private final TopBar topBar;

    public SystemUsersPage(WebDriver driver) {
        super(driver);
        this.topBar = new TopBar(driver);
    }

    public SystemUsersPage waitUntilLoaded() {
        waitForUrlToContain("/admin/viewSystemUsers");
        waitForSpinnerToGo();
        return this;
    }

    /** Same page, reached through the top bar's drop-down, the way the old test hovered to it. */
    public SystemUsersPage openFromTopBar() {
        topBar.openTabMenu("User Management", "Users");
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
        List<WebElement> before = all(ROWS);
        click(SEARCH);
        // The table is redrawn after a search. Wait for the old rows to go, so we never read them.
        if (!before.isEmpty()) {
            waitUntilStale(before.get(0));
        }
        waitForSpinnerToGo();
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
