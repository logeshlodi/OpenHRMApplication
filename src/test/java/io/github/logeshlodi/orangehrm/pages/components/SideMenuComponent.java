package io.github.logeshlodi.orangehrm.pages.components;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

import io.github.logeshlodi.orangehrm.pages.BasePage;
import io.github.logeshlodi.orangehrm.pages.EmployeeListPage;
import io.github.logeshlodi.orangehrm.pages.LeaveListPage;
import io.github.logeshlodi.orangehrm.pages.SystemUsersPage;

/**
 * Page Component Model: the left menu is on every page after login, so it is its own class that
 * pages hold, instead of the same locators copied into each page.
 */
public class SideMenuComponent extends BasePage {

    public SideMenuComponent(WebDriver driver) {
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

    public EmployeeListPage openPim() {
        open("PIM");
        return new EmployeeListPage(driver).waitUntilLoaded();
    }

    private void open(String item) {
        log.info("Opening '{}' from the side menu", item);
        click(By.xpath("//a[contains(@class,'oxd-main-menu-item')][normalize-space()='" + item + "']"));
    }
}
