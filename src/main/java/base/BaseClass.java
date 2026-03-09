package base;

import java.time.Duration;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;

import config.ConfigReader;
import io.github.bonigarcia.wdm.WebDriverManager;

public class BaseClass {

	protected WebDriver driver;
	protected ConfigReader configReader;

	public void initializeDriver() {
		configReader = new ConfigReader();
		String browser = configReader.getBrowser();

		if (browser == null) {
			throw new RuntimeException("Browser is not configured in config.properties");
		}

		switch (browser.trim().toLowerCase()) {
			case "chrome":
				WebDriverManager.chromedriver().setup();
				ChromeOptions chromeOptions = new ChromeOptions();
				chromeOptions.addArguments("--disable-notifications");
				driver = new ChromeDriver(chromeOptions);
				break;
			case "edge":
				WebDriverManager.edgedriver().setup();
				EdgeOptions edgeOptions = new EdgeOptions();
				edgeOptions.addArguments("--disable-notifications");
				driver = new EdgeDriver(edgeOptions);
				break;
			default:
				throw new RuntimeException("Unsupported browser: " + browser);
		}

		driver.manage().window().maximize();
		driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(configReader.getImplicitWaitSeconds()));
		driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(configReader.getPageLoadTimeoutSeconds()));
	}

	public void launchApplication() {
		driver.get(configReader.getBaseUrl());
	}

	public void quitDriver() {
		if (driver != null) {
			driver.quit();
		}
	}

	public WebDriver getDriver() {
		return driver;
	}

}
