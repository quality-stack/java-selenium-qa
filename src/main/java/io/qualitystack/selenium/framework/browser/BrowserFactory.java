package io.qualitystack.selenium.framework.browser;

import java.util.Locale;
import java.util.concurrent.TimeUnit;

import io.github.bonigarcia.wdm.WebDriverManager;
import io.qualitystack.selenium.framework.config.FrameworkConfig;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.openqa.selenium.ie.InternetExplorerDriver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.Reporter;

/**
 * Centralizes browser startup so driver provisioning and browser options stay in one place.
 */
public class BrowserFactory
{
    /** Emits browser startup and driver-resolution details. */
    private static final Logger LOGGER = LoggerFactory.getLogger(BrowserFactory.class);

    /** Prevents utility-style construction. */
    private BrowserFactory()
    {
    }

    /**
     * Builds the requested browser instance and applies common driver timeouts.
     */
    public static WebDriver openBrowser(String browser, String session)
    {
        FrameworkConfig config = FrameworkConfig.getInstance();
        String normalizedBrowser = browser == null ? "chrome" : browser.trim().toLowerCase(Locale.ROOT);
        String normalizedSession = session == null ? "normal" : session.trim().toLowerCase(Locale.ROOT);
        boolean headless = "headless".equals(normalizedSession) || config.getBoolean("browser.headless", false);
        boolean incognito = "incognito".equals(normalizedSession);
        config.validateRuntimeConfiguration(normalizedBrowser, normalizedSession, "");

        if ((headless || incognito) && "ie".equals(normalizedBrowser)) {
            throw new IllegalArgumentException("Headless and incognito sessions are not supported for Internet Explorer");
        }
        if ((headless || incognito) && "edge".equals(normalizedBrowser)) {
            throw new IllegalArgumentException("Headless and incognito sessions are not supported for Edge");
        }

        WebDriver driver = null;

        try {
            switch (normalizedBrowser) {
                case "edge":
                    configureDriverBinary("webdriver.edge.driver", "driver.edge.path", "edge");
                    driver = new EdgeDriver();
                    break;
                case "firefox":
                    configureDriverBinary("webdriver.gecko.driver", "driver.firefox.path", "firefox");
                    FirefoxOptions firefoxOptions = new FirefoxOptions();
                    if (incognito) {
                        firefoxOptions.addArguments("-private");
                    }
                    if (headless) {
                        firefoxOptions.addArguments("-headless");
                    }
                    driver = new FirefoxDriver(firefoxOptions);
                    break;
                case "ie":
                    configureDriverBinary("webdriver.ie.driver", "driver.ie.path", "ie");
                    if (!System.getProperty("os.name", "").toLowerCase(Locale.ROOT).contains("windows")) {
                        throw new IllegalArgumentException("Internet Explorer is only supported on Windows");
                    }
                    driver = new InternetExplorerDriver();
                    break;
                case "chrome":
                    configureDriverBinary("webdriver.chrome.driver", "driver.chrome.path", "chrome");
                    ChromeOptions chromeOptions = new ChromeOptions();
                    if (incognito) {
                        chromeOptions.addArguments("--incognito");
                    }
                    if (headless) {
                        chromeOptions.addArguments("--headless");
                        chromeOptions.addArguments("--disable-gpu");
                        chromeOptions.addArguments("--disable-dev-shm-usage");
                    }
                    chromeOptions.addArguments("--start-maximized");
                    driver = new ChromeDriver(chromeOptions);
                    break;
                default:
                    throw new IllegalArgumentException("Unsupported browser configured: " + normalizedBrowser);
            }

            driver.manage().deleteAllCookies();
            driver.manage().timeouts().pageLoadTimeout(config.getLong("timeouts.pageLoad.seconds", 20), TimeUnit.SECONDS);
            driver.manage().timeouts().setScriptTimeout(config.getLong("timeouts.script.seconds", 60), TimeUnit.SECONDS);
            LOGGER.info("{} launched with session={}", normalizedBrowser, normalizedSession);
            Reporter.log(normalizedBrowser + " launched", true);
            return driver;
        } catch (RuntimeException | Error exception) {
            if (driver != null) {
                try {
                    driver.quit();
                } catch (RuntimeException cleanupException) {
                    exception.addSuppressed(cleanupException);
                }
            }
            throw exception;
        }
    }

    /**
     * Uses an explicit driver binary when configured, otherwise falls back to managed resolution.
     */
    private static void configureDriverBinary(String systemPropertyName, String configKey, String browser)
    {
        String configuredDriverPath = FrameworkConfig.getInstance().get(configKey);
        if (!configuredDriverPath.isEmpty()) {
            java.io.File driverFile = new java.io.File(configuredDriverPath);
            if (!driverFile.isFile()) {
                throw new IllegalArgumentException("Configured driver path does not point to a file: " + configKey);
            }
            System.setProperty(systemPropertyName, configuredDriverPath);
            LOGGER.info("Using configured driver path for {}", browser);
            Reporter.log("Using configured driver path for " + browser, true);
            return;
        }

        if (FrameworkConfig.getInstance().getBoolean("driver.auto.manage", true)) {
            setupManagedDriver(browser);
            return;
        }
        throw new IllegalArgumentException(
                "No driver path configured for " + browser + " and automatic driver management is disabled");
    }

    /**
     * Resolves a compatible driver executable for the requested browser at runtime.
     */
    private static void setupManagedDriver(String browser)
    {
        switch (browser) {
            case "edge":
                WebDriverManager.edgedriver().setup();
                LOGGER.info("Resolved EdgeDriver automatically");
                Reporter.log("Resolved EdgeDriver automatically", true);
                break;
            case "firefox":
                WebDriverManager.firefoxdriver().setup();
                LOGGER.info("Resolved GeckoDriver automatically");
                Reporter.log("Resolved GeckoDriver automatically", true);
                break;
            case "ie":
                WebDriverManager.iedriver().setup();
                LOGGER.info("Resolved IEDriver automatically");
                Reporter.log("Resolved IEDriver automatically", true);
                break;
            case "chrome":
            default:
                // Refresh resolution so automatic Chrome updates do not leave a stale driver/browser pair.
                WebDriverManager.chromedriver().clearResolutionCache().setup();
                LOGGER.info("Resolved ChromeDriver automatically");
                Reporter.log("Resolved ChromeDriver automatically", true);
                break;
        }
    }
}
