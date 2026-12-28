package io.github.logeshlodi.orangehrm.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/** PIM > Employee List, the page PIM opens on. Only its Add button is used here. */
public class EmployeeListPage extends BasePage {

    public EmployeeListPage(WebDriver driver) {
        super(driver);
    }

    public EmployeeListPage waitUntilLoaded() {
        waitForUrlToContain("/pim/viewEmployeeList");
        waitForSpinnerToGo();
        return this;
    }

    public AddEmployeePage add() {
        click(By.xpath("//button[normalize-space()='Add']"));
        return new AddEmployeePage(driver).waitUntilLoaded();
    }
}
