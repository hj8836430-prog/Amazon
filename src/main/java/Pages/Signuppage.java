package Pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class Signuppage {

	private final WebDriver driver;

	private final By createYourAmazonAccountButton = By.id("createAccountSubmit");
	private final By customerName = By.id("ap_customer_name");
	private final By mobileNumber = By.id("ap_phone_number");
	private final By emailAddress = By.id("ap_email");
	private final By password = By.id("ap_password");
	private final By continueButton = By.id("continue");

	public Signuppage(WebDriver driver) {
		this.driver = driver;
	}

	public void clickCreateYourAmazonAccount() {
		driver.findElement(createYourAmazonAccountButton).click();
	}

	public boolean isSignupPageOpened() {
		return driver.getTitle().toLowerCase().contains("create account");
	}

	public void fillSignupForm(String name, String mobile, String email, String passwordValue) {
		driver.findElement(customerName).sendKeys(name);
		driver.findElement(mobileNumber).sendKeys(mobile);
		driver.findElement(emailAddress).sendKeys(email);
		driver.findElement(password).sendKeys(passwordValue);
	}

	public void clickContinue() {
		driver.findElement(continueButton).click();
	}

}
