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
 * Placeholder feature layer for the final booking-review step.
 */
public class ReviewFeature
{
    /** Driver shared by the review flow. */
    WebDriver driver;
    LoginPage loginpage;
    ScheduledTripsPage sctp;
    SelectPatientPage spp;
    SetupTripPage stp;
    PatientNeedsPage pnp;
    TripPaymentPage tpp;
    ReviewPage rp;

    /**
     * Creates the feature layer for review-step interactions.
     */
    public ReviewFeature (WebDriver driver)
    {
        this.driver = driver;

        tpp = new TripPaymentPage(driver);
        rp = new ReviewPage(driver);
    }
}
