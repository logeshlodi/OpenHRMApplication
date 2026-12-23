package com.lodi.orangehrm.pages;

import org.openqa.selenium.WebDriver;

import com.lodi.orangehrm.pages.components.SideMenu;
import com.lodi.orangehrm.pages.components.TopBar;

/** The page after login. It is mostly a hub: menus to the other pages. */
public class DashboardPage extends BasePage {

    private final SideMenu sideMenu;
    private final TopBar topBar;

    public DashboardPage(WebDriver driver) {
        super(driver);
        this.sideMenu = new SideMenu(driver);
        this.topBar = new TopBar(driver);
    }

    public DashboardPage waitUntilLoaded() {
        waitForUrlToContain("/dashboard");
        waitForSpinnerToGo();
        return this;
    }

    public String title() {
        return topBar.pageTitle();
    }

    public SideMenu sideMenu() {
        return sideMenu;
    }

    public TopBar topBar() {
        return topBar;
    }
}
