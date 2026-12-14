package io.qualitystack.selenium.apps.rideroundtrip;

import org.testng.annotations.Test;

import io.qualitystack.selenium.apps.rideroundtrip.workflows.SearchRefBusFeature;
import io.qualitystack.selenium.framework.config.FrameworkConfig;
import io.qualitystack.selenium.framework.browser.BaseLibrary;

/**
 * Exercises the public RedBus search flow using configurable route inputs.
 */
public class SearchBusTest extends BaseLibrary
{
    /**
     * Performs a bus search with the configured origin and destination values.
     */
  @Test
  public void searchBuses()
  {
      FrameworkConfig config = FrameworkConfig.getInstance();
      SearchRefBusFeature searchFeature = new SearchRefBusFeature(driver);
      searchFeature.enterSource(config.resolve("bus.source", "", "Delhi"));
      searchFeature.selectSource();
      searchFeature.enterDestination(config.resolve("bus.destination", "", "Manali"));
      searchFeature.selectDestination();
      searchFeature.clickSearch();
  }
}
