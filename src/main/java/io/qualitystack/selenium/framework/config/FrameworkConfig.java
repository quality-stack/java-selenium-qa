package io.qualitystack.selenium.framework.config;

import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.Properties;

/**
 * Resolves framework configuration from system properties, environment variables, and defaults.
 */
public final class FrameworkConfig
{
    /** Classpath resource containing default framework settings. */
    private static final String FRAMEWORK_PROPERTIES = "framework.properties";
    /** Singleton instance reused across the framework. */
    private static final FrameworkConfig INSTANCE = new FrameworkConfig();

    /** Holds the properties loaded from the framework resource file. */
    private final Properties properties = new Properties();

    /** Loads the configuration file once when the singleton is created. */
    private FrameworkConfig()
    {
        loadProperties();
    }

    /**
     * Returns the shared configuration accessor.
     */
    public static FrameworkConfig getInstance()
    {
        return INSTANCE;
    }

    /**
     * Reads a configuration value with system properties and environment variables taking precedence.
     */
    public String get(String key)
    {
        String systemValue = System.getProperty(key);
        if (isPresent(systemValue)) {
            return systemValue.trim();
        }

        String envKey = key.toUpperCase().replace('.', '_');
        String environmentValue = System.getenv(envKey);
        if (isPresent(environmentValue)) {
            return environmentValue.trim();
        }

        return properties.getProperty(key, "").trim();
    }

    /**
     * Resolves a value from a TestNG parameter first, then from configuration, then from a fallback.
     */
    public String resolve(String key, String parameterValue, String defaultValue)
    {
        if (isPresent(parameterValue)) {
            return parameterValue.trim();
        }

        String configValue = get(key);
        if (isPresent(configValue)) {
            return configValue;
        }

        return defaultValue == null ? "" : defaultValue.trim();
    }

    /** Parses a long setting, using the fallback only when the setting is absent. */
    public long getLong(String key, long defaultValue)
    {
        String value = get(key);
        if (!isPresent(value)) {
            return defaultValue;
        }

        try {
            return Long.parseLong(value);
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException("Configuration '" + key + "' must be a whole number");
        }
    }

    /** Parses a boolean setting, using the fallback only when the setting is absent. */
    public boolean getBoolean(String key, boolean defaultValue)
    {
        String value = get(key);
        if (!isPresent(value)) {
            return defaultValue;
        }

        if ("true".equalsIgnoreCase(value)) {
            return true;
        }
        if ("false".equalsIgnoreCase(value)) {
            return false;
        }
        throw new IllegalArgumentException("Configuration '" + key + "' must be true or false");
    }

    /** Validates browser settings and an optional application URL before starting a browser. */
    public void validateRuntimeConfiguration(String browser, String session, String appUrl)
    {
        String normalizedBrowser = browser == null ? "" : browser.trim().toLowerCase(java.util.Locale.ROOT);
        String normalizedSession = session == null ? "" : session.trim().toLowerCase(java.util.Locale.ROOT);

        if (!"chrome".equals(normalizedBrowser)
                && !"edge".equals(normalizedBrowser)
                && !"firefox".equals(normalizedBrowser)
                && !"ie".equals(normalizedBrowser)) {
            throw new IllegalArgumentException(
                    "Unsupported browser configured; supported values are chrome, edge, firefox, and ie");
        }
        if (!"normal".equals(normalizedSession)
                && !"incognito".equals(normalizedSession)
                && !"headless".equals(normalizedSession)) {
            throw new IllegalArgumentException(
                    "Unsupported browser session configured; supported values are normal, incognito, and headless");
        }

        validatePositiveTimeout("timeouts.pageLoad.seconds", 20L);
        validatePositiveTimeout("timeouts.script.seconds", 60L);
        validatePositiveTimeout("timeouts.explicit.seconds", 15L);
        getBoolean("browser.headless", false);
        getBoolean("driver.auto.manage", true);

        if (appUrl != null && !appUrl.trim().isEmpty()) {
            validateApplicationUrl(appUrl.trim());
        }
    }

    /** Validates that a timeout is a positive number of seconds. */
    private void validatePositiveTimeout(String key, long defaultValue)
    {
        if (getLong(key, defaultValue) <= 0L) {
            throw new IllegalArgumentException("Configuration '" + key + "' must be greater than zero");
        }
    }

    /** Rejects malformed URLs and embedded credentials before they reach the browser or logs. */
    private void validateApplicationUrl(String appUrl)
    {
        try {
            URI uri = new URI(appUrl);
            String scheme = uri.getScheme();
            if (!uri.isAbsolute()
                    || uri.getHost() == null
                    || !("http".equalsIgnoreCase(scheme) || "https".equalsIgnoreCase(scheme))
                    || uri.getUserInfo() != null) {
                throw new IllegalArgumentException(
                        "Configuration 'app.url' must be an absolute HTTP(S) URL without embedded credentials");
            }
        } catch (URISyntaxException exception) {
            throw new IllegalArgumentException("Configuration 'app.url' must be a valid absolute HTTP(S) URL");
        }
    }

    /**
     * Loads the framework property file from the test runtime classpath.
     */
    private void loadProperties()
    {
        ClassLoader classLoader = Thread.currentThread().getContextClassLoader();
        if (classLoader == null) {
            return;
        }

        try (InputStream inputStream = classLoader.getResourceAsStream(FRAMEWORK_PROPERTIES)) {
            if (inputStream != null) {
                properties.load(inputStream);
            }
        } catch (IOException exception) {
            throw new IllegalStateException("Unable to load " + FRAMEWORK_PROPERTIES, exception);
        }
    }

    /**
     * Checks whether a candidate string contains a usable non-blank value.
     */
    private boolean isPresent(String value)
    {
        return value != null && !value.trim().isEmpty();
    }
}
