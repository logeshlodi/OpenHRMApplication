package com.lodi.orangehrm.pages.components;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

import com.lodi.orangehrm.pages.BasePage;
import com.lodi.orangehrm.pages.LoginPage;

/** The bar across the top: page title, module tabs and the user menu. */
public class TopBar extends BasePage {

    private static final By PAGE_TITLE = By.cssSelector(".oxd-topbar-header-breadcrumb h6");
    private static final By USER_MENU = By.cssSelector(".oxd-userdropdown-tab");
    private static final By LOGOUT = By.xpath("//ul[contains(@class,'oxd-dropdown-menu')]//a[normalize-space()='Logout']");

    public TopBar(WebDriver driver) {
        super(driver);
    }

    public String pageTitle() {
        return text(PAGE_TITLE);
    }

    /** Opens a tab with a drop-down, such as "User Management", and picks an entry, such as "Users". */
    public void openTabMenu(String tab, String entry) {
        log.info("Opening '{} > {}' from the top bar", tab, entry);
        click(By.xpath("//nav[contains(@class,'oxd-topbar-body-nav')]//span[normalize-space()='" + tab + "']"));
        click(By.xpath("//ul[contains(@class,'oxd-dropdown-menu')]//a[normalize-space()='" + entry + "']"));
    }

    public LoginPage logout() {
        log.info("Logging out");
        click(USER_MENU);
        click(LOGOUT);
        return new LoginPage(driver).waitUntilLoaded();
    }
}
