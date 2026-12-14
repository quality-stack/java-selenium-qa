package io.qualitystack.selenium.apps.rideroundtrip;

import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import io.qualitystack.selenium.apps.rideroundtrip.workflows.PatientNeedsFeature;
import io.qualitystack.selenium.apps.rideroundtrip.workflows.SelectPatientsFeature;
import io.qualitystack.selenium.apps.rideroundtrip.workflows.SetupTripFeature;
import io.qualitystack.selenium.apps.rideroundtrip.workflows.AuthenticatedTest;
import io.qualitystack.selenium.apps.rideroundtrip.data.TestDataFactory;
import io.qualitystack.selenium.apps.rideroundtrip.data.ValidationOutcome;

/**
 * Walks through the booking flow up to patient-needs selection using configured test data.
 */
public class BookTripTest extends AuthenticatedTest
{
    /**
     * Supplies the booking test payload from the shared test-data factory.
     */
    @DataProvider(name = "tripData")
    public Object[][] tripData()
    {
        return TestDataFactory.tripBookingData();
    }

    /**
     * Books a trip through the configured setup path for the supplied patient and transport details.
     */
    @Test(dataProvider = "tripData")
    public void bookTrip(String patientName, String tripType, String repeats, String transportType, String payerType)
    {
        requireConfig("trip.patient.name");
        loginWithConfiguredUser();

        SelectPatientsFeature patientFeature = new SelectPatientsFeature(driver);
        SetupTripFeature setupTripFeature = new SetupTripFeature(driver);
        PatientNeedsFeature patientNeedsFeature = new PatientNeedsFeature(driver);

        patientFeature.search(patientName);
        patientFeature.verifySearch(ValidationOutcome.VALID);
        setupTripFeature.selectTripType(tripType);
        setupTripFeature.selectRepeats(repeats);
        patientNeedsFeature.selectVehicleType(transportType);
    }
}
