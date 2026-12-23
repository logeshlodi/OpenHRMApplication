package com.lodi.orangehrm.pages.components;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

import com.lodi.orangehrm.pages.BasePage;
import com.lodi.orangehrm.pages.LeaveListPage;
import com.lodi.orangehrm.pages.SystemUsersPage;

/**
 * Page Component Model: the left menu is on every page after login, so it is its own class that
 * pages hold, instead of the same locators copied into each page.
 */
public class SideMenu extends BasePage {

    public SideMenu(WebDriver driver) {
        super(driver);
    }

    public SystemUsersPage openAdmin() {
        open("Admin");
        return new SystemUsersPage(driver).waitUntilLoaded();
    }

    public LeaveListPage openLeave() {
        open("Leave");
        return new LeaveListPage(driver).waitUntilLoaded();
    }

    private void open(String item) {
        log.info("Opening '{}' from the side menu", item);
        click(By.xpath("//a[contains(@class,'oxd-main-menu-item')][normalize-space()='" + item + "']"));
    }
}
