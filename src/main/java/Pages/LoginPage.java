package Pages;

import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

public class LoginPage {

	private final WebDriver driver;
	private final WebDriverWait wait;

	private final By emailOrMobileField = By.id("ap_email");
	private final By continueButton = By.id("continue");
	private final By passwordField = By.id("ap_password");
	private final By signInButton = By.id("signInSubmit");
	private final By loginErrorMessage = By.xpath("//div[contains(@class,'a-alert-content')]");
	private final By challengeContainer = By.id("captchacharacters");

	public LoginPage(WebDriver driver) {
		this.driver = driver;
		this.wait = new WebDriverWait(driver, Duration.ofSeconds(12));
	}

	public boolean isLoginPageOpened() {
		String currentUrl = driver.getCurrentUrl().toLowerCase();
		if (currentUrl.contains("/ap/signin")) {
			return true;
		}
		return !driver.findElements(emailOrMobileField).isEmpty();
	}

	public boolean isEmailInputAvailable() {
		return !driver.findElements(emailOrMobileField).isEmpty();
	}

	public boolean isChallengePageVisible() {
		String pageSource = driver.getPageSource().toLowerCase();
		return !driver.findElements(challengeContainer).isEmpty()
				|| pageSource.contains("enter the characters you see")
				|| pageSource.contains("sorry, we just need to make sure")
				|| pageSource.contains("captcha");
	}

	public void enterEmailOrMobile(String emailOrMobile) {
		WebElement emailField = wait.until(ExpectedConditions.visibilityOfElementLocated(emailOrMobileField));
		emailField.clear();
		emailField.sendKeys(emailOrMobile);
	}

	public void clickContinue() {
		wait.until(ExpectedConditions.elementToBeClickable(continueButton)).click();
	}

	public void enterPassword(String password) {
		WebElement passField = wait.until(ExpectedConditions.visibilityOfElementLocated(passwordField));
		passField.clear();
		passField.sendKeys(password);
	}

	public void clickSignIn() {
		wait.until(ExpectedConditions.elementToBeClickable(signInButton)).click();
	}

	public void login(String emailOrMobile, String password) {
		enterEmailOrMobile(emailOrMobile);
		clickContinue();
		enterPassword(password);
		clickSignIn();
	}

	public String getErrorMessage() {
		return wait.until(ExpectedConditions.visibilityOfElementLocated(loginErrorMessage)).getText().trim();
	}

}
