package io.qualitystack.selenium.apps.rideroundtrip.pages;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;

import lombok.Getter;
import io.qualitystack.selenium.framework.pages.BasePage;

/**
 * Page object for the booking-review and confirmation screen.
 */
public class ReviewPage extends BasePage
{
    @FindBy(xpath = "/html[1]/body[1]/div[1]/form[1]/div[7]/div[1]/div[2]/div[1]/div[1]/div[2]/h2[1]")
    private @Getter WebElement verifyIcon;
    @FindBy(xpath = "/html[1]/body[1]/div[1]/form[1]/div[1]/div[2]/button[1]")
    private @Getter WebElement bookTripbtn;
    @FindBy(xpath = "//div[@id='passenger-notifications']//div[@class='checkbox']")
    private @Getter  WebElement passengerNotificationcheckbox;
    @FindBy(xpath = "//h2[contains(text(),'Lyft rides require a phone number')]")
    private @Getter WebElement lyftpopup;
    @FindBy(xpath = "/html[1]/body[1]/div[1]/form[1]/div[2]/div[6]/div[1]/div[1]/div[1]/a[1]")
    private @Getter WebElement okaybtn;
    @FindBy(xpath = "/html[1]/body[1]/div[1]/form[1]/div[8]/div[2]/a[1]")
    private @Getter WebElement backbtn;

    /**
     * Binds the page object to the active browser session.
     */
    public ReviewPage(WebDriver driver)
    {
        super(driver);
    }

}
