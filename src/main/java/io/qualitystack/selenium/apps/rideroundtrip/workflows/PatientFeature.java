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
 * Placeholder feature layer for patient-related booking actions.
 */
public class PatientFeature
{
    /** Driver shared by patient-related booking flows. */
    WebDriver driver;
    LoginPage loginpage;
    ScheduledTripsPage sctp;
    SelectPatientPage spp;
    SetupTripPage stp;
    PatientNeedsPage pnp;
    TripPaymentPage tpp;
    ReviewPage rp;

    /**
     * Creates the feature layer for patient interactions.
     */
    public PatientFeature (WebDriver driver)
    {
        this.driver = driver;
        sctp = new ScheduledTripsPage(driver);
        spp = new SelectPatientPage(driver) ;
        stp = new SetupTripPage(driver);
    }
}
