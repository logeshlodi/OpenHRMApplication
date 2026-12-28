package io.github.logeshlodi.orangehrm.pages.components;

import org.openqa.selenium.By;

/**
 * Finds an OrangeHRM form control by the text of its label. Every widget component uses it, so a
 * page says "the Employee Name field" instead of repeating a long XPath.
 *
 * <p>OrangeHRM 5 wraps each field in {@code div.oxd-input-group} with a {@code label} inside; the
 * label text survives layout changes better than positions or generated ids.
 */
final class FormField {

    private FormField() {
    }

    /** The control (an XPath step such as "input" or "div[...]") in the group whose label is this text. */
    static By byLabel(String label, String control) {
        return By.xpath("//label[normalize-space()='" + label + "']"
                + "/ancestor::div[contains(@class,'oxd-input-group')]//" + control);
    }
}
