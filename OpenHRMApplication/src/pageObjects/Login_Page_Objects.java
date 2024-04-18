package pageObjects;

import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;

public class Login_Page_Objects {
	
	@FindBy(xpath="//input[contains(@placeholder,'Username')]")
	public static WebElement userName;
	
	@FindBy(name="password")
	public static WebElement password;
	
	@FindBy(xpath="//button[@type='submit'][contains(.,'Login')]")
	public static WebElement submitButton;

}
