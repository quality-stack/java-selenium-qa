package io.qualitystack.selenium.apps.rideroundtrip.workflows;

import io.qualitystack.selenium.framework.browser.BaseLibrary;
import io.qualitystack.selenium.framework.config.FrameworkConfig;
import io.qualitystack.selenium.apps.rideroundtrip.data.ValidationOutcome;

/**
 * Shared base class for tests that require a successful login before performing assertions.
 */
public abstract class AuthenticatedTest extends BaseLibrary
{
    /**
     * Signs in with the configured valid user and verifies the expected landing page.
     */
    protected void loginWithConfiguredUser()
    {
        requireConfig("app.url", "app.username", "app.password", "app.expectedTitle");
        LoginFeature loginFeature = new LoginFeature(driver);
        loginFeature.login(
                FrameworkConfig.getInstance().get("app.username"),
                FrameworkConfig.getInstance().get("app.password"));
        loginFeature.verifyLogin(ValidationOutcome.VALID);
    }
}
