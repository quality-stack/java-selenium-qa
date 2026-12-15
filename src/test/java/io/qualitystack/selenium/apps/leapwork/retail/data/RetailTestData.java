package io.qualitystack.selenium.apps.leapwork.retail.data;

/**
 * Holds stable product values used by the Leap & Leash retail demo tests.
 */
public final class RetailTestData
{
    /** Product used by search, detail, and cart scenarios. */
    public static final String CHICKEN_KIBBLE = "Leap & Leash Chicken Kibble";
    /** Price shown for the selected demo product. */
    public static final String CHICKEN_KIBBLE_PRICE = "$28.00";
    /** Category used to validate catalog filtering. */
    public static final String DOG_CATEGORY = "Dog";
    /** Default catalog category. */
    public static final String ALL_PETS_CATEGORY = "All pets";
    /** Search value used to verify the empty-results state. */
    public static final String NO_MATCH_SEARCH = "no-such-retail-item";

    /** Prevents construction of this constants holder. */
    private RetailTestData()
    {
    }
}
