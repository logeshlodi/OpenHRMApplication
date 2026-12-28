package io.github.logeshlodi.orangehrm.pages.components;

import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

import io.github.logeshlodi.orangehrm.pages.BasePage;

/**
 * An OrangeHRM drop-down (single choice or several). OrangeHRM draws it with {@code div}s, not a
 * {@code <select>}, so Selenium's {@code Select} class does not apply: click it open, read or click
 * the {@code role="option"} entries, and read the chosen value from the box (single) or from the
 * chips under it (multi-select, such as Leave List > Show Leave with Status).
 */
public class DropdownComponent extends BasePage {

    private static final By OPTIONS = By.xpath("//div[@role='listbox']//div[@role='option']");

    private final String label;

    public DropdownComponent(WebDriver driver, String label) {
        super(driver);
        this.label = label;
    }

    private By box() {
        return FormField.byLabel(label, "div[contains(@class,'oxd-select-text')]");
    }

    /** Opens the list and returns every option's text, then closes it again with a second click. */
    public List<String> options() {
        click(box());
        List<String> texts = wait.until(ExpectedConditions.visibilityOfAllElementsLocatedBy(OPTIONS))
                .stream().map(WebElement::getText).map(String::trim).toList();
        click(box());
        wait.until(ExpectedConditions.invisibilityOfElementLocated(OPTIONS));
        return texts;
    }

    public DropdownComponent choose(String option) {
        log.info("Choosing '{}' in '{}'", option, label);
        click(box());
        click(By.xpath("//div[@role='listbox']//div[@role='option'][normalize-space()='" + option + "']"));
        return this;
    }

    /** The value a single-choice drop-down shows, such as "Admin" or "-- Select --". */
    public String selected() {
        return text(FormField.byLabel(label, "div[contains(@class,'oxd-select-text-input')]"));
    }

    /** The chips of a multi-select, one per chosen value. */
    public List<String> chips() {
        return all(FormField.byLabel(label, "*[contains(concat(' ', normalize-space(@class), ' '), ' oxd-chip ')]")).stream()
                .map(WebElement::getText).map(String::trim).filter(text -> !text.isEmpty()).toList();
    }
}
