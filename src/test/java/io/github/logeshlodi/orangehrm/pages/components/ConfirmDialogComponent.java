package io.github.logeshlodi.orangehrm.pages.components;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;

import io.github.logeshlodi.orangehrm.pages.BasePage;

/**
 * OrangeHRM's modal confirmation ("Are you Sure?"). A modal is part of the page, not a JavaScript
 * alert, so it is found with normal locators; while it is open, an overlay blocks the page.
 * The tests only ever press "No, Cancel": the demo is shared, and nothing is deleted.
 */
public class ConfirmDialogComponent extends BasePage {

    private static final By DIALOG = By.cssSelector(".oxd-dialog-sheet");

    public ConfirmDialogComponent(WebDriver driver) {
        super(driver);
    }

    public ConfirmDialogComponent waitUntilOpen() {
        visible(DIALOG);
        return this;
    }

    public String title() {
        return text(By.cssSelector(".oxd-dialog-sheet .orangehrm-modal-header"));
    }

    public String message() {
        return text(By.cssSelector(".oxd-dialog-sheet .orangehrm-text-center-align"));
    }

    /** Presses "No, Cancel" and waits until the dialog has gone. */
    public void cancel() {
        click(By.xpath("//div[contains(@class,'oxd-dialog-sheet')]//button[normalize-space()='No, Cancel']"));
        wait.until(ExpectedConditions.invisibilityOfElementLocated(DIALOG));
    }

    public boolean isOpen() {
        return !all(DIALOG).isEmpty();
    }
}
