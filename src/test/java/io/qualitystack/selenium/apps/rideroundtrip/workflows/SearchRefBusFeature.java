package io.qualitystack.selenium.apps.rideroundtrip.workflows;

import org.openqa.selenium.WebDriver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import io.qualitystack.selenium.apps.rideroundtrip.pages.RedbusPage;

/**
 * Encapsulates the public RedBus search flow used by the sample suite.
 */
public class SearchRefBusFeature {
    /** Emits RedBus search-flow progress for debugging. */
    private static final Logger LOGGER = LoggerFactory.getLogger(SearchRefBusFeature.class);
    /** Page object for the RedBus search form. */
    RedbusPage redbusPage;

    /**
     * Creates the feature layer for RedBus search actions.
     */
    public SearchRefBusFeature(WebDriver driver)
    {
        redbusPage = new RedbusPage(driver);
    }

    /**
     * Enters the requested origin city into the search form.
     */
    public void enterSource(String source) {
        LOGGER.info("Entering source city for RedBus search");
        redbusPage.enterSource(source);
        LOGGER.debug("Source field populated");
    }

    /**
     * Selects the first suggested origin result.
     */
    public void selectSource() {
        LOGGER.info("Selecting source suggestion for RedBus search");
        redbusPage.selectFirstSuggestion();
        LOGGER.debug("Source suggestion selected");
    }

    /**
     * Enters the requested destination city into the search form.
     */
    public void enterDestination(String destination) {
        LOGGER.info("Entering destination city for RedBus search");
        redbusPage.enterDestination(destination);
        LOGGER.debug("Destination field populated");
    }

    /**
     * Selects the first suggested destination result.
     */
    public void selectDestination() {
        LOGGER.info("Selecting destination suggestion for RedBus search");
        redbusPage.selectFirstSuggestion();
        LOGGER.debug("Destination suggestion selected");
    }

    /**
     * Submits the RedBus search form.
     */
    public void clickSearch() {
        LOGGER.info("Submitting RedBus search");
        redbusPage.submitSearch();
        LOGGER.debug("RedBus search button clicked");
    }

}
