package Pages;

import java.time.Duration;
import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

public class Homepage {

	private final WebDriver driver;
	private final WebDriverWait wait;

	private final By amazonLogo = By.id("nav-logo-sprites");
	private final By searchTextBox = By.id("twotabsearchtextbox");
	private final By searchButton = By.id("nav-search-submit-button");
	private final By signInLink = By.id("nav-link-accountList");
	private final By allMenu = By.id("nav-hamburger-menu");
	private final By locationPopOver = By.id("nav-global-location-popover-link");
	private final By pincodeInput = By.id("GLUXZipUpdateInput");
	private final By applyPincodeButton = By.xpath("//input[@aria-labelledby='GLUXZipUpdate-announce']");
	private final By languageSwitcher = By.id("icp-nav-flyout");
	private final By englishLanguageOption = By.xpath("//span[text()='EN']");
	private final By suggestions = By.cssSelector("div.s-suggestion-container");
	private final By searchResults = By.cssSelector("div[data-component-type='s-search-result']");
	private final By searchResultsAlt = By.cssSelector("div.s-main-slot div[data-asin]");
	private final By noResultIndicator = By.cssSelector("div.s-no-outline, span.a-color-state");
	private final By productsPrices = By.cssSelector("span.a-price-whole");
	private final By footer = By.id("navFooter");
	private final By cartCount = By.id("nav-cart-count");
	private final By wishlistOrAccount = By.id("nav-link-accountList");
	private final By signInEmailField = By.id("ap_email");

	private final By invalidZipMsg = By.id("GLUXZipError");

	public Homepage(WebDriver driver) {
		this.driver = driver;
		this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
	}

	public boolean isAmazonLogoDisplayed() {
		wait.until(ExpectedConditions.visibilityOfElementLocated(amazonLogo));
		return driver.findElement(amazonLogo).isDisplayed();
	}

	public String getPageTitle() {
		return driver.getTitle();
	}

	public void clickSignIn() {
		driver.findElement(signInLink).click();
	}

	public void openSignInPage() {
		clickSignIn();
		if (!isOnSignInPage()) {
			driver.get("https://www.amazon.in/ap/signin");
		}
		wait.until(ExpectedConditions.or(
				ExpectedConditions.urlContains("ap/signin"),
				ExpectedConditions.visibilityOfElementLocated(signInEmailField)));
	}

	public boolean isOnSignInPage() {
		String url = driver.getCurrentUrl().toLowerCase();
		return url.contains("/ap/signin") || !driver.findElements(signInEmailField).isEmpty();
	}

	public void clickAllMenu() {
		wait.until(ExpectedConditions.elementToBeClickable(allMenu)).click();
	}

	public void clickLocationIcon() {
		wait.until(ExpectedConditions.elementToBeClickable(locationPopOver)).click();
	}

	public void enterPincode(String pincode) {
		wait.until(ExpectedConditions.visibilityOfElementLocated(pincodeInput));
		WebElement input = driver.findElement(pincodeInput);
		input.clear();
		input.sendKeys(pincode);
	}

	public void applyPincode() {
		wait.until(ExpectedConditions.elementToBeClickable(applyPincodeButton)).click();
	}

	public boolean isInvalidPincodeMessageVisible() {
		return !driver.findElements(invalidZipMsg).isEmpty();
	}

	public void hoverLanguageOption() {
		wait.until(ExpectedConditions.visibilityOfElementLocated(languageSwitcher));
		driver.findElement(languageSwitcher).click();
	}

	public boolean isEnglishVisible() {
		return !driver.findElements(englishLanguageOption).isEmpty();
	}

	public void searchForProduct(String productName) {
		WebElement searchBox = driver.findElement(searchTextBox);
		searchBox.clear();
		searchBox.sendKeys(productName);
		driver.findElement(searchButton).click();
	}

	public void waitForSearchResponse() {
		wait.until(ExpectedConditions.or(
				ExpectedConditions.urlContains("/s"),
				ExpectedConditions.visibilityOfElementLocated(searchResults),
				ExpectedConditions.visibilityOfElementLocated(searchResultsAlt),
				ExpectedConditions.visibilityOfElementLocated(noResultIndicator)));
	}

	public void searchForProductExpectingResults(String productName) {
		searchForProduct(productName);
		waitForSearchResponse();
	}

	public void searchForProductUsingEnter(String productName) {
		WebElement searchBox = driver.findElement(searchTextBox);
		searchBox.clear();
		searchBox.sendKeys(productName + Keys.ENTER);
		waitForSearchResponse();
	}

	public void typeInSearch(String value) {
		wait.until(ExpectedConditions.visibilityOfElementLocated(searchTextBox));
		WebElement searchBox = driver.findElement(searchTextBox);
		searchBox.clear();
		searchBox.sendKeys(value);
	}

	public int getSuggestionCount() {
		wait.until(ExpectedConditions.visibilityOfElementLocated(searchTextBox));
		List<WebElement> suggestionList = driver.findElements(suggestions);
		return suggestionList.size();
	}

	public int getSearchResultsCount() {
		List<WebElement> resultList = driver.findElements(searchResults);
		if (!resultList.isEmpty()) {
			return resultList.size();
		}
		return driver.findElements(searchResultsAlt).size();
	}

	public int getVisiblePriceCount() {
		return driver.findElements(productsPrices).size();
	}

	public void openFooterUsingScroll() {
		driver.findElement(footer).isDisplayed();
	}

	public boolean clickFirstProductFromResults() {
		String[] candidateSelectors = {
				"div.s-main-slot h2 a",
				"a.a-link-normal.s-no-outline",
				"a.a-link-normal[data-underline='true']"
		};

		for (String selector : candidateSelectors) {
			List<WebElement> links = driver.findElements(By.cssSelector(selector));
			if (links.isEmpty()) {
				continue;
			}

			WebElement productLink = links.get(0);
			try {
				wait.until(ExpectedConditions.elementToBeClickable(productLink)).click();
			} catch (TimeoutException e) {
				((JavascriptExecutor) driver).executeScript("arguments[0].click();", productLink);
			}
			return true;
		}

		return false;
	}

	public String getCurrentUrl() {
		return driver.getCurrentUrl();
	}

	public String getSearchBoxValue() {
		return driver.findElement(searchTextBox).getAttribute("value");
	}

	public boolean isSearchButtonEnabled() {
		return driver.findElement(searchButton).isEnabled();
	}

	public boolean isCartVisible() {
		return driver.findElement(cartCount).isDisplayed();
	}

	public boolean isWishlistOrAccountVisible() {
		return driver.findElement(wishlistOrAccount).isDisplayed();
	}

}
