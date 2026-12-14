package io.qualitystack.selenium.apps.rideroundtrip;

import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import io.qualitystack.selenium.apps.rideroundtrip.workflows.LoginFeature;
import io.qualitystack.selenium.apps.rideroundtrip.data.TestDataFactory;
import io.qualitystack.selenium.apps.rideroundtrip.data.ValidationOutcome;
import io.qualitystack.selenium.framework.browser.BaseLibrary;

/**
 * Exercises valid and invalid login scenarios through the shared login feature.
 */
public class LoginTest extends BaseLibrary
{
    /**
     * Supplies the login test inputs from the shared test-data factory.
     */
    @DataProvider(name = "loginData")
    public Object[][] loginData()
    {
        return TestDataFactory.loginData();
    }

    /**
     * Verifies that login behaves correctly for the provided credentials and expected outcome.
     */
    @Test(dataProvider = "loginData")
    public void loginScenarios(String username, String password, ValidationOutcome outcome)
    {
        if (ValidationOutcome.VALID == outcome) {
            requireConfig("app.url", "app.username", "app.password", "app.expectedTitle");
        } else {
            requireConfig("app.url", "invalid.username", "invalid.password");
        }

        LoginFeature loginFeature = new LoginFeature(driver);
        loginFeature.login(username, password);
        loginFeature.verifyLogin(outcome);
    }
}
