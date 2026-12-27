package io.github.logeshlodi.orangehrm.pages;

import org.openqa.selenium.WebDriver;

import io.github.logeshlodi.orangehrm.pages.components.SideMenuComponent;
import io.github.logeshlodi.orangehrm.pages.components.TopBarComponent;

/** The page after login. It is mostly a hub: menus to the other pages. */
public class DashboardPage extends BasePage {

    private final SideMenuComponent sideMenu;
    private final TopBarComponent topBar;

    public DashboardPage(WebDriver driver) {
        super(driver);
        this.sideMenu = new SideMenuComponent(driver);
        this.topBar = new TopBarComponent(driver);
    }

    public DashboardPage waitUntilLoaded() {
        waitForUrlToContain("/dashboard");
        waitForSpinnerToGo();
        return this;
    }

    public String title() {
        return topBar.pageTitle();
    }

    public SideMenuComponent sideMenu() {
        return sideMenu;
    }

    public TopBarComponent topBar() {
        return topBar;
    }
}
