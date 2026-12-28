package io.github.logeshlodi.orangehrm.pages;

import java.nio.file.Path;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/**
 * PIM > Add Employee: text boxes, a photo upload, a switch that shows more fields, and radio
 * buttons. The tests fill it in but never press Save: the demo is shared, so nothing is created.
 *
 * <p>File upload: never click the picture (that opens the operating system's file dialog, which
 * Selenium cannot reach); type the file's path into the hidden {@code <input type="file">}. The page
 * then shows the picture as a {@code data:} address before anything is saved.
 */
public class AddEmployeePage extends BasePage {

    private static final By FILE_INPUT = By.cssSelector("input[type='file']");
    private static final By PHOTO = By.cssSelector("img.employee-image");
    private static final By LOGIN_SWITCH = By.cssSelector(".oxd-switch-input");

    public AddEmployeePage(WebDriver driver) {
        super(driver);
    }

    /** OrangeHRM covers a form with this while it loads or saves; a click on the form then lands on it. */
    private static final By FORM_LOADER = By.cssSelector(".oxd-form-loader");

    public AddEmployeePage waitUntilLoaded() {
        waitForUrlToContain("/pim/addEmployee");
        waitForSpinnerToGo();
        visible(By.name("firstName"));
        waitForFormLoaderToGo();
        return this;
    }

    private void waitForFormLoaderToGo() {
        wait.until(org.openqa.selenium.support.ui.ExpectedConditions.invisibilityOfElementLocated(FORM_LOADER));
    }

    public AddEmployeePage typeName(String first, String middle, String last) {
        type(By.name("firstName"), first);
        type(By.name("middleName"), middle);
        type(By.name("lastName"), last);
        return this;
    }

    public String firstName() {
        return visible(By.name("firstName")).getDomProperty("value");
    }

    /** Chooses the picture file; returns once the page shows it. */
    public AddEmployeePage choosePhoto(Path image) {
        log.info("Choosing the photo {}", image.getFileName());
        driver.findElement(FILE_INPUT).sendKeys(image.toAbsolutePath().toString());
        wait.until(d -> photoAddress().startsWith("data:image"));
        return this;
    }

    /** The picture's address: the default avatar's file before, a data: address after a choice. */
    public String photoAddress() {
        return driver.findElement(PHOTO).getDomAttribute("src");
    }

    /** "Create Login Details": a switch (a styled check box) that shows the login fields. */
    public AddEmployeePage switchOnLoginDetails() {
        waitForFormLoaderToGo();
        click(LOGIN_SWITCH);
        visible(By.xpath("//label[normalize-space()='Username']"));
        return this;
    }

    public boolean loginFieldsShown() {
        return !all(By.xpath("//label[normalize-space()='Username']")).isEmpty();
    }

    /** Status of the new login: the radio button "Enabled" or "Disabled". */
    public AddEmployeePage chooseStatus(String status) {
        waitForFormLoaderToGo();
        click(By.xpath("//div[contains(@class,'oxd-radio-wrapper')]/label[normalize-space()='" + status + "']"));
        return this;
    }

    public boolean isStatusChosen(String status) {
        return driver.findElement(By.xpath("//div[contains(@class,'oxd-radio-wrapper')]/label[normalize-space()='"
                + status + "']//input[@type='radio']")).isSelected();
    }

    /** OrangeHRM fills in the next free Employee Id by itself. */
    public String employeeId() {
        return visible(By.xpath("//label[normalize-space()='Employee Id']/ancestor::div[contains(@class,'oxd-input-group')]//input"))
                .getDomProperty("value");
    }
}
