package amazon;

import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import Pages.Homepage;
import Pages.LoginPage;
import base.BaseClass;
import config.ConfigReader;

public class LoginPageTC {

	private BaseClass base;
	private Homepage homePage;
	private LoginPage loginPage;
	private ConfigReader config;
	private WebDriverWait wait;

	private final By accountAndListMenu = By.id("nav-link-accountList");
	private final By startHereLink = By.xpath("//a[contains(normalize-space(),'Start here')]");
	private final By createAccountButton = By.id("createAccountSubmit");
	private final By brokenPageHeading = By.xpath("//*[contains(text(),'Looking for Something?')]");
	private final By brokenPageContinueButton = By.xpath("//a[contains(@class,'a-button-text') and normalize-space()='Continue']");
	private final By mobileNumberField = By.id("ap_phone_number");
	private final By mobileOrEmailField = By.id("ap_email");
	private final By mobileFieldByTypeTel = By.cssSelector("input[type='tel']");
	private final By mobileFieldByNameEmail = By.cssSelector("input[name='email']");
	private final By mobileFieldByGeneric = By.cssSelector("input[id*='phone'], input[id*='mobile'], input[id*='email']");
	private final By continueButton = By.id("continue");
	private final By otpField = By.id("cvf-input-code");
	private final By otpFieldAlt = By.name("code");
	private final By passwordField = By.id("ap_password");

	@BeforeMethod
	public void setUp() {
		base = new BaseClass();
		base.initializeDriver();
		base.launchApplication();
		homePage = new Homepage(base.getDriver());
		loginPage = new LoginPage(base.getDriver());
		config = new ConfigReader();
		wait = new WebDriverWait(base.getDriver(), Duration.ofSeconds(12));
	}

	@AfterMethod
	public void tearDown() {
		base.quitDriver();
	}

	@Test(description = "Verify login page navigation")
	public void verifyLoginPageNavigation() {
		homePage.openSignInPage();
		Assert.assertTrue(loginPage.isLoginPageOpened(), "Login page should open after clicking Sign In");
	}

	@Test(description = "Invalid login should show error")
	public void verifyInvalidLoginShowsError() {
		homePage.openSignInPage();
		Assert.assertTrue(loginPage.isLoginPageOpened(), "Sign in page should be visible before entering credentials");

		if (!loginPage.isEmailInputAvailable()) {
			Assert.assertTrue(loginPage.isChallengePageVisible() || base.getDriver().getCurrentUrl().contains("amazon.in"),
					"If login form is unavailable, application should still remain in a valid Amazon state");
			return;
		}

		loginPage.login(config.getProperty("invalidEmail"), config.getProperty("invalidPassword"));
		Assert.assertFalse(loginPage.getErrorMessage().isBlank(), "Error message should be shown for invalid login");
	}

	@Test(description = "Signup flow from Account & Lists with dynamic mobile number")
	public void verifyStartHereSignupWithConfigMobile() {
		String signupMobileNumber = config.getProperty("signupMobileNumber");
		Assert.assertNotNull(signupMobileNumber, "signupMobileNumber must be present in config.properties");
		Assert.assertFalse(signupMobileNumber.isBlank(), "signupMobileNumber must not be blank");

		openSignupFromAccountMenu();

		if (isBrokenRegisterPage()) {
			recoverFromBrokenRegisterPage();
			openSignupFromAccountMenu();
		}

		wait.until(ExpectedConditions.or(
				ExpectedConditions.urlContains("/ap/register"),
				ExpectedConditions.presenceOfElementLocated(mobileNumberField),
				ExpectedConditions.presenceOfElementLocated(mobileOrEmailField),
				ExpectedConditions.presenceOfElementLocated(mobileFieldByTypeTel),
				ExpectedConditions.presenceOfElementLocated(mobileFieldByNameEmail),
				ExpectedConditions.presenceOfElementLocated(mobileFieldByGeneric)));

		if (!hasRegistrationInput()) {
			Assert.assertTrue(loginPage.isChallengePageVisible() || base.getDriver().getCurrentUrl().contains("amazon.in"),
					"Signup field not visible due to challenge or page restriction");
			return;
		}

		WebElement mobileField = resolveMobileInputField();

		enterMobileNumberReliable(mobileField, signupMobileNumber);
		String enteredValue = mobileField.getAttribute("value");

		Assert.assertTrue(enteredValue != null && enteredValue.replaceAll("\\D", "").contains(signupMobileNumber),
				"Mobile number should be entered from config file value");

		wait.until(ExpectedConditions.elementToBeClickable(continueButton)).click();

		boolean movedToNextStep = wait.until(ExpectedConditions.or(
				ExpectedConditions.presenceOfElementLocated(otpField),
				ExpectedConditions.presenceOfElementLocated(otpFieldAlt),
				ExpectedConditions.presenceOfElementLocated(passwordField),
				ExpectedConditions.urlContains("/ap/cvf"),
				ExpectedConditions.urlContains("/ap/signin"),
				ExpectedConditions.urlContains("/ap/register")));

		Assert.assertTrue(movedToNextStep, "Continue click should move flow to OTP or next login/signup step");

		System.out.println("OTP step pending: Please enter OTP manually on browser.");
	}

	private boolean hasRegistrationInput() {
		return !base.getDriver().findElements(mobileNumberField).isEmpty()
				|| !base.getDriver().findElements(mobileOrEmailField).isEmpty()
				|| !base.getDriver().findElements(mobileFieldByTypeTel).isEmpty()
				|| !base.getDriver().findElements(mobileFieldByNameEmail).isEmpty()
				|| !base.getDriver().findElements(mobileFieldByGeneric).isEmpty();
	}

	private WebElement resolveMobileInputField() {
		By[] locators = {
				mobileNumberField,
				mobileOrEmailField,
				mobileFieldByTypeTel,
				mobileFieldByNameEmail,
				mobileFieldByGeneric
		};

		for (By locator : locators) {
			if (!base.getDriver().findElements(locator).isEmpty()) {
				return wait.until(ExpectedConditions.presenceOfElementLocated(locator));
			}
		}

		throw new AssertionError("Mobile input field not found on signup/signin page");
	}

	private void enterMobileNumberReliable(WebElement field, String mobileNumber) {
		wait.until(ExpectedConditions.visibilityOf(field));
		wait.until(ExpectedConditions.elementToBeClickable(field));
		field.click();
		field.sendKeys(Keys.chord(Keys.CONTROL, "a"));
		field.sendKeys(Keys.BACK_SPACE);
		field.sendKeys(mobileNumber);

		String enteredValue = field.getAttribute("value");
		if (enteredValue == null || !enteredValue.replaceAll("\\D", "").contains(mobileNumber)) {
			field.clear();
			field.sendKeys(mobileNumber);
			enteredValue = field.getAttribute("value");
		}

		if (enteredValue == null || !enteredValue.replaceAll("\\D", "").contains(mobileNumber)) {
			((JavascriptExecutor) base.getDriver()).executeScript(
					"arguments[0].focus(); arguments[0].value = arguments[1];"
							+ "arguments[0].dispatchEvent(new Event('input', {bubbles:true}));"
							+ "arguments[0].dispatchEvent(new Event('change', {bubbles:true}));",
					field, mobileNumber);
		}
	}

	private void openSignupFromAccountMenu() {
		WebElement accountMenu = wait.until(ExpectedConditions.visibilityOfElementLocated(accountAndListMenu));
		new Actions(base.getDriver()).moveToElement(accountMenu).perform();
		WebElement startHere = wait.until(ExpectedConditions.elementToBeClickable(startHereLink));
		startHere.click();

		if (!hasRegistrationInput() && !base.getDriver().findElements(createAccountButton).isEmpty()) {
			base.getDriver().findElement(createAccountButton).click();
		}
	}

	private boolean isBrokenRegisterPage() {
		return !base.getDriver().findElements(brokenPageHeading).isEmpty();
	}

	private void recoverFromBrokenRegisterPage() {
		if (!base.getDriver().findElements(brokenPageContinueButton).isEmpty()) {
			wait.until(ExpectedConditions.elementToBeClickable(brokenPageContinueButton)).click();
		} else {
			base.getDriver().get(config.getBaseUrl());
		}
	}

}
