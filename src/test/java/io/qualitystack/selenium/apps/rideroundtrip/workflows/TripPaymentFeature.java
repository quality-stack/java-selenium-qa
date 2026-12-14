package io.qualitystack.selenium.apps.rideroundtrip.workflows;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.Select;

import io.qualitystack.selenium.apps.rideroundtrip.pages.LoginPage;
import io.qualitystack.selenium.apps.rideroundtrip.pages.PatientNeedsPage;
import io.qualitystack.selenium.apps.rideroundtrip.pages.ReviewPage;
import io.qualitystack.selenium.apps.rideroundtrip.pages.ScheduledTripsPage;
import io.qualitystack.selenium.apps.rideroundtrip.pages.SelectPatientPage;
import io.qualitystack.selenium.apps.rideroundtrip.pages.SetupTripPage;
import io.qualitystack.selenium.apps.rideroundtrip.pages.TripPaymentPage;

/**
 * Handles the payer-selection step and payment details during booking.
 */
public class TripPaymentFeature
{
    /** Driver shared by the trip-payment flow. */
    WebDriver driver;
    LoginPage loginpage;
    ScheduledTripsPage sctp;
    SelectPatientPage spp;
    SetupTripPage stp;
    PatientNeedsPage pnp;
    TripPaymentPage tpp;
    ReviewPage rp;

    /**
     * Creates the feature layer for payment interactions.
     */
    public TripPaymentFeature (WebDriver driver)
    {
        this.driver = driver;
        pnp = new PatientNeedsPage(driver) ;
        tpp = new TripPaymentPage(driver);
        rp = new ReviewPage(driver);
    }

    /**
     * Selects the requested payer type and fills the associated payment fields.
     */
    void selectPayerType(String payerType)
    {
        Select payerdropdown = new Select(tpp.getPayerType());
        Select facilityprogram = new Select(tpp.getFacilityProgram());
        if ("Facility".equals(payerType))
        {
            payerdropdown.selectByIndex(1);
            facilityprogram.selectByIndex(1);
        }

        else if ("Medicaid".equals(payerType))
        {
            payerdropdown.selectByVisibleText("Medicaid");
            facilityprogram.selectByIndex(1);
            tpp.getPlanName().sendKeys("Test Plan");
            tpp.getMedicaidID().sendKeys("1");
            tpp.getZipcode().sendKeys("76500");
        }

        else if ("Patient".equals(payerType))
        {
            payerdropdown.selectByVisibleText("Patient");
            facilityprogram.selectByIndex(1);
            tpp.getPatientEmail().sendKeys("patient@rideroundtrip.com");
            tpp.getCardName().sendKeys("Test Patient");
            tpp.getCardNumber().sendKeys("4242424242424242");
            tpp.getCardExpiry().sendKeys("0122");
            tpp.getCardCVC().sendKeys("123");
        }

        else if ("Private Insurance".equals(payerType))
        {
            payerdropdown.selectByVisibleText("Private Insurance");
            facilityprogram.selectByIndex(1);
            tpp.getCarrier().sendKeys("Test Carrier");
            tpp.getPlanType().sendKeys("Test Plan");
            tpp.getInsuranceID().sendKeys("1");
        }

        tpp.getContinuebtn().click();
    }

    /**
     * Placeholder for payer verification checks after the payment step is completed.
     */
    public void verifyPayerType()
    {

    }
}
