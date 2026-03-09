package config;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public class ConfigReader {

	private final Properties properties;

	public ConfigReader() {
		properties = new Properties();
		loadProperties();
	}

	private void loadProperties() {
		try (InputStream inputStream = getClass().getClassLoader().getResourceAsStream("config.properties")) {
			if (inputStream == null) {
				throw new RuntimeException("config.properties file not found in src/main/resources");
			}
			properties.load(inputStream);
		} catch (IOException e) {
			throw new RuntimeException("Unable to load config.properties", e);
		}
	}

	public String getProperty(String key) {
		return properties.getProperty(key);
	}

	public String getBrowser() {
		return getProperty("browser");
	}

	public String getBaseUrl() {
		return getProperty("baseUrl");
	}

	public int getImplicitWaitSeconds() {
		return Integer.parseInt(getProperty("implicitWaitSeconds"));
	}

	public int getPageLoadTimeoutSeconds() {
		return Integer.parseInt(getProperty("pageLoadTimeoutSeconds"));
	}

}
