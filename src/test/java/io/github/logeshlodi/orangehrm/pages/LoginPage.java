package io.github.logeshlodi.orangehrm.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;

/**
 * The login screen.
 *
 * <p>This page keeps the {@code @FindBy} + {@link PageFactory} style of the original project, so
 * you can compare it with the {@code By}-locator style of the other pages. Two changes from the
 * old {@code Login_Page_Objects}:
 * <ul>
 *   <li>The fields are instance fields, not {@code static}. Static elements belong to the class,
 *       so two browsers in parallel would overwrite each other's elements.</li>
 *   <li>The page exposes actions ({@link #loginAs}) instead of raw elements, so a test reads like
 *       a user story and a locator change touches one file.</li>
 * </ul>
 */
public final class LoginPage extends BasePage {

    private static final By ERROR_ALERT = By.cssSelector(".oxd-alert-content-text");
    private static final By REQUIRED_MESSAGE = By.cssSelector(".oxd-input-field-error-message");

    @FindBy(name = "username")
    private WebElement username;

    @FindBy(name = "password")
    private WebElement password;

    @FindBy(css = "button[type='submit']")
    private WebElement loginButton;

    public LoginPage(WebDriver driver) {
        super(driver);
        PageFactory.initElements(driver, this);
    }

    public LoginPage waitUntilLoaded() {
        waitForUrlToContain("/auth/login");
        wait.until(d -> username.isDisplayed());
        return this;
    }

    /** Happy path: fluent return of the page you land on. */
    public DashboardPage loginAs(String user, String pass) {
        submit(user, pass);
        return new DashboardPage(driver).waitUntilLoaded();
    }

    /** Unhappy path: stay on this page so the test can read the error. */
    public LoginPage loginExpectingError(String user, String pass) {
        submit(user, pass);
        return this;
    }

    public String errorMessage() {
        return text(ERROR_ALERT);
    }

    public String requiredFieldMessage() {
        return text(REQUIRED_MESSAGE);
    }

    private void submit(String user, String pass) {
        log.info("Logging in as '{}'", user);
        waitUntilLoaded();
        username.clear();
        username.sendKeys(user);
        password.clear();
        password.sendKeys(pass);
        loginButton.click();
    }
}
