package io.qualitystack.selenium.apps.rideroundtrip.pages;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;

import lombok.Getter;
import io.qualitystack.selenium.framework.pages.BasePage;

/**
 * Page object for the trip-setup form and location selectors.
 */
public class SetupTripPage extends BasePage
{
    @FindBy(xpath ="//label[@id='one-way-label']//div[1]")
    private @Getter  WebElement onewaybtn;
    @FindBy(xpath="//label[@id='roundtrip-label']//div[1]")
    private @Getter  WebElement roundtripbtn;
    @FindBy(xpath ="/html[1]/body[1]/div[1]/div[3]/form[1]/div[3]/label[1]/div[1]")
    private @Getter WebElement repeatcheckbox;
    @FindBy(xpath="/html[1]/body[1]/div[1]/div[3]/form[1]/div[5]/div[1]/div[1]/div[1]")
    private @Getter  WebElement pickupbtn;
    @FindBy(xpath = "/html[1]/body[1]/div[1]/div[3]/form[1]/div[6]/div[1]/div[1]/div[1]")
    private @Getter WebElement dropbtn;
    @FindBy(xpath = "/html[1]/body[1]/div[1]/div[4]/div[1]/div[1]/div[1]/div[1]")
    private @Getter WebElement residencetab;
    @FindBy(xpath = "/html[1]/body[1]/div[1]/div[4]/div[1]/div[2]/div[1]/div[1]/p[1]")
    private @Getter WebElement noresidencemsg;
    @FindBy (xpath = "/html[1]/body[1]/div[1]/div[4]/div[1]/div[2]/div[1]/div[1]")
    private @Getter WebElement selectlocation;
    @FindBy(xpath = "/html[1]/body[1]/div[1]/div[4]/div[1]/div[3]/button[1]")
    private @Getter WebElement addlocationbtn;
    @FindBy (xpath = "//input[@id='full_address']")
    private @Getter WebElement enteraddress;
    @FindBy(xpath = "/html[1]/body[1]/div[1]/div[4]/div[1]/div[1]/div[1]/div[2]")
    private @Getter WebElement facilitytab;
    @FindBy(xpath = "//input[@id='outbound-date-calendar']")
    private @Getter WebElement outboundcaldate;
    @FindBy(xpath = "//input[@id='outbound_trip_time']")
    private @Getter WebElement outboundtime;
    @FindBy(xpath = "/html[1]/body[1]/div[1]/div[3]/form[1]/div[8]/div[1]/div[3]/label[1]/div[1]")
    private @Getter WebElement outboundwillcall;
    @FindBy(xpath = "//input[@id='return-date-calendar']")
    private @Getter WebElement returncaldate;
    @FindBy(xpath = "//input[@id='return_trip_time']")
    private @Getter WebElement returntime;
    @FindBy(xpath = "/html[1]/body[1]/div[1]/div[3]/form[1]/div[9]/div[3]/label[1]/div[1]")
    private @Getter WebElement returnwillcall;
    @FindBy(xpath = "/html[1]/body[1]/div[1]/div[3]/form[1]/div[11]/button[1]")
    private @Getter WebElement continuebtn;
    @FindBy(xpath = "//a[@class='link -back']")
    private @Getter WebElement backbtn;

    /**
     * Binds the page object to the active browser session.
     */
    public SetupTripPage(WebDriver driver)
    {
        super(driver);
    }

    /** Selects the one-way trip option. */
    public void selectOneWay()
    {
        click(onewaybtn, "one-way trip option");
    }

    /** Selects the round-trip option. */
    public void selectRoundTrip()
    {
        click(roundtripbtn, "round-trip option");
    }

    /** Enables repeat scheduling. */
    public void enableRepeats()
    {
        click(repeatcheckbox, "repeat trips checkbox");
    }

    /** Opens the pickup location selector. */
    public void openPickupLocations()
    {
        click(pickupbtn, "pickup location selector");
    }

    /** Opens the drop-off location selector. */
    public void openDropLocations()
    {
        click(dropbtn, "drop-off location selector");
    }

    /** Opens the facility location tab. */
    public void openFacilityTab()
    {
        click(facilitytab, "facility location tab");
    }

    /** Returns whether the active location panel has no available locations. */
    public boolean hasNoLocationsMessage()
    {
        return isDisplayedIfPresent(noresidencemsg, "no locations message");
    }

    /** Selects the currently displayed location. */
    public void selectLocation()
    {
        click(selectlocation, "location result");
    }

    public WebElement getOnewaybtn() {
        return onewaybtn;
    }

    public WebElement getRoundtripbtn() {
        return roundtripbtn;
    }

    public WebElement getRepeatcheckbox() {
        return repeatcheckbox;
    }

    public WebElement getPickupbtn() {
        return pickupbtn;
    }

    public WebElement getNoresidencemsg() {
        return noresidencemsg;
    }

    public WebElement getAddlocationbtn() {
        return addlocationbtn;
    }

    public WebElement getselectlocation() {
        return selectlocation;
    }

    public WebElement getDropbtn() {
        return dropbtn;
    }

    public WebElement getFacilitytab() {
        return facilitytab;
    }
}
