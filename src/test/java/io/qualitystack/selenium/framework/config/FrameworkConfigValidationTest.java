package io.qualitystack.selenium.framework.config;

import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Map;

import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.Test;

/** Verifies configuration precedence and safe runtime validation without launching a browser. */
public class FrameworkConfigValidationTest
{
    private final Map<String, String> originalProperties = new LinkedHashMap<String, String>();

    /** Restores system properties modified by a test. */
    @AfterMethod(alwaysRun = true)
    public void restoreProperties()
    {
        for (Map.Entry<String, String> property : originalProperties.entrySet()) {
            if (property.getValue() == null) {
                System.clearProperty(property.getKey());
            } else {
                System.setProperty(property.getKey(), property.getValue());
            }
        }
        originalProperties.clear();
    }

    /** Uses TestNG values before system properties and documented defaults. */
    @Test
    public void resolvesRuntimeOverridesInExpectedOrder()
    {
        FrameworkConfig config = FrameworkConfig.getInstance();
        setProperty("test.override.precedence", "system-property");

        Assert.assertEquals(
                config.resolve("test.override.precedence", "testng-parameter", "default"), "testng-parameter");
        Assert.assertEquals(config.resolve("test.override.precedence", "", "default"), "system-property");
        clearProperty("test.override.precedence");
        Assert.assertEquals(config.resolve("test.override.precedence", "", "default"), "default");
    }

    /** Rejects invalid browser and session selections without echoing supplied values. */
    @Test
    public void rejectsInvalidBrowserAndSessionValues()
    {
        assertSafeFailure("SENTINEL_BROWSER_SECRET", "chrome", "SENTINEL_BROWSER_SECRET");
        assertSafeFailure("chrome", "SENTINEL_SESSION_SECRET", "SENTINEL_SESSION_SECRET");
    }

    /** Rejects malformed and non-positive timeouts using only the three effective timeout settings. */
    @Test
    public void rejectsInvalidEffectiveTimeoutValues()
    {
        for (String key : Arrays.asList(
                "timeouts.pageLoad.seconds", "timeouts.script.seconds", "timeouts.explicit.seconds")) {
            setProperty(key, "SENTINEL_TIMEOUT_SECRET");
            IllegalArgumentException malformed = validationFailure("chrome", "normal", "");
            Assert.assertTrue(malformed.getMessage().contains(key));
            Assert.assertFalse(malformed.getMessage().contains("SENTINEL_TIMEOUT_SECRET"));
            Assert.assertNull(malformed.getCause());

            setProperty(key, "0");
            IllegalArgumentException nonPositive = validationFailure("chrome", "normal", "");
            Assert.assertTrue(nonPositive.getMessage().contains(key));
            Assert.assertTrue(nonPositive.getMessage().contains("greater than zero"));
            clearProperty(key);
        }
    }

    /** Rejects malformed or credential-bearing URLs without exposing their secret contents. */
    @Test
    public void rejectsUnsafeUrlsWithoutLeakingSecrets()
    {
        String secretUrl = "https://user:SENTINEL_URL_SECRET@example.test/path";
        IllegalArgumentException credentials = validationFailure("chrome", "normal", secretUrl);
        assertDoesNotExpose(credentials, "SENTINEL_URL_SECRET");

        String malformedUrl = "https://example.test/path?token=SENTINEL_URL_SECRET value";
        IllegalArgumentException malformed = validationFailure("chrome", "normal", malformedUrl);
        assertDoesNotExpose(malformed, "SENTINEL_URL_SECRET");
    }

    /** Confirms a configured password is not included in unrelated configuration diagnostics. */
    @Test
    public void doesNotExposeConfiguredPasswordInValidationErrors()
    {
        setProperty("app.password", "SENTINEL_PASSWORD_SECRET");
        setProperty("timeouts.pageLoad.seconds", "not-a-number");

        IllegalArgumentException exception = validationFailure("chrome", "normal", "");

        Assert.assertFalse(exception.getMessage().contains("SENTINEL_PASSWORD_SECRET"));
        Assert.assertNull(exception.getCause());
    }

    /** Checks exception messages and causes for a supplied secret marker. */
    private void assertDoesNotExpose(Throwable exception, String secret)
    {
        Assert.assertFalse(exception.toString().contains(secret));
        Assert.assertNull(exception.getCause());
    }

    /** Runs validation and returns its expected failure without creating a browser. */
    private IllegalArgumentException validationFailure(String browser, String session, String appUrl)
    {
        try {
            FrameworkConfig.getInstance().validateRuntimeConfiguration(browser, session, appUrl);
            Assert.fail("Expected runtime configuration validation to fail");
        } catch (IllegalArgumentException exception) {
            return exception;
        }
        throw new AssertionError("Unreachable validation state");
    }

    /** Asserts rejected values are not included in browser or session validation errors. */
    private void assertSafeFailure(String browser, String session, String secret)
    {
        IllegalArgumentException exception = validationFailure(browser, session, "");
        Assert.assertFalse(exception.getMessage().contains(secret));
    }

    /** Changes a property while preserving the value that existed before this test. */
    private void setProperty(String key, String value)
    {
        if (!originalProperties.containsKey(key)) {
            originalProperties.put(key, System.getProperty(key));
        }
        System.setProperty(key, value);
    }

    /** Temporarily clears a property while preserving its original value for test cleanup. */
    private void clearProperty(String key)
    {
        if (!originalProperties.containsKey(key)) {
            originalProperties.put(key, System.getProperty(key));
        }
        System.clearProperty(key);
    }
}
