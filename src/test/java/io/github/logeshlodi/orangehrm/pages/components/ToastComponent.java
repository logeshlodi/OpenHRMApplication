package io.github.logeshlodi.orangehrm.pages.components;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

import io.github.logeshlodi.orangehrm.pages.BasePage;

/**
 * OrangeHRM's toast: a short message at the bottom left ("Info: No Records Found", "Success:
 * Successfully Saved") that disappears by itself after a few seconds. Read it straight after the
 * action, with an explicit wait, or it is gone.
 */
public class ToastComponent extends BasePage {

    public ToastComponent(WebDriver driver) {
        super(driver);
    }

    /** "Info", "Success" or "Error". */
    public String title() {
        return text(By.cssSelector(".oxd-toast .oxd-text--toast-title"));
    }

    public String message() {
        return text(By.cssSelector(".oxd-toast .oxd-text--toast-message"));
    }
}
