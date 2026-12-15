package io.qualitystack.selenium.apps.rideroundtrip.workflows;

import org.openqa.selenium.WebDriver;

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
        if ("Facility".equals(payerType))
        {
            tpp.selectPayerType(1);
            tpp.selectFacilityProgram(1);
        }

        else if ("Medicaid".equals(payerType))
        {
            tpp.selectPayerType("Medicaid");
            tpp.selectFacilityProgram(1);
            tpp.enterPlanName("Test Plan");
            tpp.enterMedicaidId("1");
            tpp.enterZipcode("76500");
        }

        else if ("Patient".equals(payerType))
        {
            tpp.selectPayerType("Patient");
            tpp.selectFacilityProgram(1);
            tpp.enterPatientEmail("patient@rideroundtrip.com");
            tpp.enterCardName("Test Patient");
            tpp.enterCardNumber("4242424242424242");
            tpp.enterCardExpiry("0122");
            tpp.enterCardCvc("123");
        }

        else if ("Private Insurance".equals(payerType))
        {
            tpp.selectPayerType("Private Insurance");
            tpp.selectFacilityProgram(1);
            tpp.enterCarrier("Test Carrier");
            tpp.enterPlanType("Test Plan");
            tpp.enterInsuranceId("1");
        }

        tpp.continueToNextStep();
    }

    /**
     * Placeholder for payer verification checks after the payment step is completed.
     */
    public void verifyPayerType()
    {

    }
}
