package io.qualitystack.selenium.framework.browser;

import java.net.URI;
import java.util.concurrent.TimeUnit;

import io.qualitystack.selenium.framework.config.FrameworkConfig;

import org.openqa.selenium.WebDriver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.Reporter;
import org.testng.SkipException;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Optional;
import org.testng.annotations.Parameters;

/**
 * Creates and tears down a browser session around each TestNG test method.
 */
public class BaseLibrary
{
    /** Writes framework lifecycle events to the configured logger. */
    private static final Logger LOGGER = LoggerFactory.getLogger(BaseLibrary.class);
    /** Keeps the active driver isolated per test thread. */
    private static final ThreadLocal<WebDriver> DRIVER = new ThreadLocal<WebDriver>();

    /** Stores the driver instance used by the current test method. */
    protected WebDriver driver;

    /**
     * Opens the configured browser and navigates to the requested application URL.
     */
    @BeforeMethod(alwaysRun = true)
    @Parameters({"browsername", "type", "url"})
    public void preconditon(
            @Optional("") String browsername,
            @Optional("") String type,
            @Optional("") String url)
    {
        FrameworkConfig config = FrameworkConfig.getInstance();
        String browser = config.resolve("browser", browsername, "chrome");
        String session = config.resolve("session.type", type, "normal");
        String appUrl = config.resolve("app.url", url, "");

        config.validateRuntimeConfiguration(browser, session, appUrl);
        LOGGER.info("Opening browser={} session={}", browser, session);
        try {
            driver = BrowserFactory.openBrowser(browser, session);
            DRIVER.set(driver);
            driver.manage().timeouts().implicitlyWait(0, TimeUnit.SECONDS);

            if (!appUrl.isEmpty()) {
                String host = new URI(appUrl).getHost();
                LOGGER.info("Navigating to configured application host {}", host);
                driver.get(appUrl);
            }
        } catch (RuntimeException | Error exception) {
            closeDriverAfterSetupFailure(exception);
            throw exception;
        } catch (java.net.URISyntaxException exception) {
            closeDriverAfterSetupFailure(exception);
            throw new IllegalArgumentException("Configuration 'app.url' must be a valid absolute HTTP(S) URL");
        }
    }

    /**
     * Closes the browser after each test method and clears thread-local state.
     */
    @AfterMethod(alwaysRun = true)
    public void postcondition(org.testng.ITestResult testResult)
    {
        WebDriver currentDriver = DRIVER.get();
        try {
            if (currentDriver != null) {
                LOGGER.info("Closing browser for thread");
                try {
                    currentDriver.quit();
                    Reporter.log("Browser closed", true);
                } catch (RuntimeException exception) {
                    LOGGER.warn("Unable to close browser cleanly", exception);
                    if (testResult == null || testResult.isSuccess()) {
                        throw exception;
                    }
                }
            }
        } finally {
            DRIVER.remove();
            driver = null;
        }
    }

    /**
     * Returns the driver associated with the current thread.
     */
    public static WebDriver getDriver()
    {
        return DRIVER.get();
    }

    /** Closes a partially initialized session without replacing the startup failure. */
    private void closeDriverAfterSetupFailure(Throwable originalFailure)
    {
        WebDriver failedDriver = DRIVER.get();
        try {
            if (failedDriver != null) {
                failedDriver.quit();
            }
        } catch (RuntimeException cleanupFailure) {
            originalFailure.addSuppressed(cleanupFailure);
            LOGGER.warn("Unable to close browser after setup failed", cleanupFailure);
        } finally {
            DRIVER.remove();
            driver = null;
        }
    }

    /**
     * Skips the test when a required configuration key has not been supplied.
     */
    protected void requireConfig(String... keys)
    {
        FrameworkConfig config = FrameworkConfig.getInstance();
        for (String key : keys) {
            if (config.get(key).trim().isEmpty()) {
                throw new SkipException("Missing required configuration: " + key);
            }
        }
    }
}
