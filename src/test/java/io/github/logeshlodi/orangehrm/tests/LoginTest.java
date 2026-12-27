package io.github.logeshlodi.orangehrm.tests;

import static org.assertj.core.api.Assertions.assertThat;

import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import io.github.logeshlodi.orangehrm.pages.DashboardPage;
import io.github.logeshlodi.orangehrm.pages.LoginPage;

/** Login and logout, including data-driven unhappy paths. */
public class LoginTest extends BaseTest {

    @Test(groups = {"ui", "smoke"}, description = "Admin can log in and lands on the dashboard")
    public void adminCanLogIn() {
        DashboardPage dashboard = loginAsAdmin();

        assertThat(dashboard.title()).isEqualTo("Dashboard");
    }

    @Test(groups = {"ui", "smoke"}, description = "Logging out returns to the login page")
    public void adminCanLogOut() {
        LoginPage login = loginAsAdmin().topBar().logout();

        assertThat(driver().getCurrentUrl()).contains("/auth/login");
        assertThat(login).isNotNull();
    }

    /** Each row is one test run: username, password, expected message. */
    @DataProvider(name = "wrongCredentials")
    public Object[][] wrongCredentials() {
        return new Object[][] {
                {"Admin", "wrong-password", "Invalid credentials"},
                {"no-such-user", "admin123", "Invalid credentials"},
        };
    }

    @Test(groups = "ui", dataProvider = "wrongCredentials",
            description = "Wrong credentials show an error and keep you on the login page")
    public void wrongCredentialsAreRejected(String username, String password, String expectedMessage) {
        LoginPage login = loginPage().loginExpectingError(username, password);

        assertThat(login.errorMessage()).isEqualTo(expectedMessage);
        assertThat(driver().getCurrentUrl()).contains("/auth/login");
    }

    @Test(groups = "ui", description = "An empty password is caught before the form is sent")
    public void emptyPasswordIsRequired() {
        LoginPage login = loginPage().loginExpectingError("Admin", "");

        assertThat(login.requiredFieldMessage()).isEqualTo("Required");
    }
}
