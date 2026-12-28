package io.github.logeshlodi.orangehrm.pages.components;

import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import io.github.logeshlodi.orangehrm.pages.BasePage;

/**
 * An OrangeHRM autocomplete ("Type for hints..."), such as Employee Name. Type a few letters, wait
 * for the server's suggestions (first "Searching...."), then click one. The demo's employees change
 * as other people use it, so tests pick a suggestion they read instead of a fixed name.
 */
public class AutocompleteComponent extends BasePage {

    private static final By SUGGESTIONS = By.cssSelector(".oxd-autocomplete-dropdown div[role='option']");

    private final String label;

    public AutocompleteComponent(WebDriver driver, String label) {
        super(driver);
        this.label = label;
    }

    private By input() {
        return FormField.byLabel(label, "input");
    }

    /** Types the letters and returns the suggestions once the search has finished. */
    public List<String> typeAndReadSuggestions(String letters) {
        type(input(), letters);
        return wait.until(d -> {
            List<String> texts = all(SUGGESTIONS).stream().map(WebElement::getText).map(String::trim).toList();
            boolean done = !texts.isEmpty() && texts.stream().noneMatch(text -> text.startsWith("Searching"));
            return done ? texts : null;
        });
    }

    /** Clicks the suggestion with this text. */
    public AutocompleteComponent pick(String suggestion) {
        click(By.xpath("//div[contains(@class,'oxd-autocomplete-dropdown')]//div[@role='option'][normalize-space()='"
                + suggestion + "']"));
        return this;
    }

    public String value() {
        return visible(input()).getDomProperty("value");
    }
}
