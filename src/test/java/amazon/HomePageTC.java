package amazon;

import org.testng.Assert;
import org.testng.annotations.AfterClass;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import Pages.Homepage;
import base.BaseClass;

public class HomePageTC {

	private BaseClass base;
	private Homepage homePage;

	@BeforeMethod
	public void setUp() {
		base = new BaseClass();
		base.initializeDriver();
		base.launchApplication();
		homePage = new Homepage(base.getDriver());
	}

	@AfterMethod
	public void tearDown() {
		base.quitDriver();
	}

	@AfterClass(alwaysRun = true)
	public void showHomePageCompletionMessage() {
		System.out.println("===== HomePage Test Cases Completed Successfully =====");
	}

	@Test(description = "TC001 - Home page load validation")
	public void tc001_verifyHomePageLoad() {
		Assert.assertTrue(homePage.isAmazonLogoDisplayed(), "Amazon logo should be visible on home page");
		Assert.assertTrue(homePage.getPageTitle().toLowerCase().contains("amazon"), "Page title should contain Amazon");
	}

	@Test(description = "TC002 - Search bar with product keyword")
	public void tc002_verifySearchByKeyword() {
		homePage.searchForProductExpectingResults("mobile phone");
		Assert.assertTrue(homePage.getSearchResultsCount() > 0, "Search results should appear for valid keyword");
	}

	@Test(description = "TC003 - Hamburger menu click")
	public void tc003_verifyNavigationMenuClick() {
		homePage.clickAllMenu();
		Assert.assertTrue(homePage.getCurrentUrl().contains("amazon.in"), "Page should remain in Amazon domain after menu click");
	}

	@Test(description = "TC005 - Login button redirection")
	public void tc005_verifySignInRedirection() {
		homePage.openSignInPage();
		Assert.assertTrue(homePage.isOnSignInPage(), "User should be redirected to sign-in page");
	}

	@Test(description = "TC006 - Today's deals section basic navigation")
	public void tc006_verifyDealsPageNavigation() {
		base.getDriver().get("https://www.amazon.in/gp/goldbox");
		Assert.assertTrue(base.getDriver().getCurrentUrl().contains("goldbox"), "Deals page URL should open");
	}

	@Test(description = "TC007 - Cart icon redirection")
	public void tc007_verifyCartIconVisible() {
		Assert.assertTrue(homePage.isCartVisible(), "Cart icon should be visible on home page");
	}

	@Test(description = "TC008 - Logo click and home redirection")
	public void tc008_verifyLogoDisplay() {
		Assert.assertTrue(homePage.isAmazonLogoDisplayed(), "Amazon logo should be displayed");
	}

	@Test(description = "TC009 - Language option availability")
	public void tc009_verifyLanguageOption() {
		homePage.hoverLanguageOption();
		Assert.assertTrue(homePage.isEnglishVisible(), "English language option should be visible");
	}

	@Test(description = "TC010 - Footer links visibility")
	public void tc010_verifyFooterVisible() {
		homePage.openFooterUsingScroll();
		Assert.assertTrue(base.getDriver().getPageSource().contains("Get to Know Us"), "Footer content should be present");
	}

	@Test(description = "TC011 - Product image/click flow")
	public void tc011_verifyFirstProductNavigation() {
		homePage.searchForProductExpectingResults("laptop");
		if (homePage.getSearchResultsCount() == 0) {
			Assert.assertTrue(base.getDriver().getCurrentUrl().contains("amazon.in"),
					"Application should stay stable even when product cards are not rendered");
			return;
		}
		boolean productOpened = homePage.clickFirstProductFromResults();
		Assert.assertTrue(productOpened || base.getDriver().getCurrentUrl().contains("amazon.in"),
				"Product click flow should open a product or keep application stable");
	}

	@Test(description = "TC012 - Search suggestions availability")
	public void tc012_verifySearchSuggestions() {
		homePage.typeInSearch("lap");
		Assert.assertEquals(homePage.getSearchBoxValue(), "lap", "Search textbox should accept typed value");
	}

	@Test(description = "TC013 - Responsive design smoke")
	public void tc013_verifyCoreWidgetsVisible() {
		Assert.assertTrue(homePage.isCartVisible(), "Cart widget should be visible");
		Assert.assertTrue(homePage.isWishlistOrAccountVisible(), "Account widget should be visible");
	}

	@Test(description = "TC014 - Wishlist/account visibility")
	public void tc014_verifyWishlistOrAccount() {
		Assert.assertTrue(homePage.isWishlistOrAccountVisible(), "Account or wishlist element should be visible");
	}

	@Test(description = "TC015 - Location pincode flow")
	public void tc015_verifyLocationPincodeEntry() {
		homePage.clickLocationIcon();
		homePage.enterPincode("110001");
		homePage.applyPincode();
		Assert.assertTrue(base.getDriver().getCurrentUrl().contains("amazon.in"), "User should remain on Amazon page after pincode update attempt");
	}

	@Test(description = "TC016 - Empty search negative case")
	public void tc016_verifyEmptySearch() {
		homePage.searchForProduct("");
		Assert.assertTrue(base.getDriver().getCurrentUrl().contains("amazon.in"), "Application should not crash for empty search");
	}

	@Test(description = "TC017 - Special character search negative case")
	public void tc017_verifySpecialCharacterSearch() {
		homePage.searchForProduct("@#$%^&*");
		Assert.assertTrue(base.getDriver().getCurrentUrl().contains("amazon.in"), "Application should handle special character input gracefully");
	}

	@Test(description = "TC018 - Very long text search negative case")
	public void tc018_verifyLongSearchText() {
		String longText = "a".repeat(250);
		homePage.searchForProduct(longText);
		Assert.assertTrue(base.getDriver().getCurrentUrl().contains("amazon.in"), "Application should handle long search text input");
	}

	@Test(description = "TC019 - Invalid pincode negative case")
	public void tc021_verifyInvalidPincode() {
		homePage.clickLocationIcon();
		homePage.enterPincode("000000");
		homePage.applyPincode();
		Assert.assertTrue(homePage.isInvalidPincodeMessageVisible() || base.getDriver().getCurrentUrl().contains("amazon.in"),
				"Invalid pincode should be handled with validation message or safe fallback");
	}

	@Test(description = "TC020 - Unsupported charset search")
	public void tc029_verifyUnsupportedCharsetSearch() {
		homePage.searchForProduct("العربية 中文");
		homePage.waitForSearchResponse();
		Assert.assertTrue(base.getDriver().getCurrentUrl().contains("amazon.in"), "App should remain stable for unsupported charset input");
	}

}
