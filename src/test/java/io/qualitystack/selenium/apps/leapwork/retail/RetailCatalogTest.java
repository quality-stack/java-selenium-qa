package io.qualitystack.selenium.apps.leapwork.retail;

import org.testng.Assert;
import org.testng.annotations.Test;

import io.qualitystack.selenium.apps.leapwork.retail.data.RetailTestData;
import io.qualitystack.selenium.apps.leapwork.retail.workflows.RetailCatalogFeature;
import io.qualitystack.selenium.framework.browser.BaseLibrary;

/**
 * Exercises the credential-free Leap & Leash storefront catalog scenarios.
 */
public class RetailCatalogTest extends BaseLibrary
{
    /** Verifies that the storefront and a product catalog render. */
    @Test
    public void storefrontDisplaysCatalog()
    {
        RetailCatalogFeature catalog = new RetailCatalogFeature(driver);

        Assert.assertEquals(catalog.getStoreHeading(), "Everything pets need, ready for the week ahead.");
        Assert.assertTrue(catalog.getVisibleProductCount() > 0, "Expected products to be visible");
    }

    /** Verifies the Dog category filter and restores the all-pets view. */
    @Test
    public void categoryFilterShowsDogProducts()
    {
        RetailCatalogFeature catalog = new RetailCatalogFeature(driver);
        catalog.setCategory(RetailTestData.DOG_CATEGORY);

        Assert.assertTrue(catalog.getVisibleProductCount() > 0, "Expected dog products to be visible");
        Assert.assertTrue(
                catalog.isProductVisible(RetailTestData.CHICKEN_KIBBLE),
                "Expected chicken kibble in the Dog category");
        Assert.assertEquals(catalog.getVisibleProductCount(), 3, "Unexpected number of Dog products");

        catalog.setCategory(RetailTestData.ALL_PETS_CATEGORY);
        Assert.assertTrue(catalog.getVisibleProductCount() > 3, "Expected all-pets view to restore the catalog");
    }

    /** Verifies matching and unmatched searches in the product catalog. */
    @Test
    public void searchFiltersMatchingProductsAndHandlesNoMatches()
    {
        RetailCatalogFeature catalog = new RetailCatalogFeature(driver);
        catalog.setSearchTerm("Chicken Kibble");

        Assert.assertEquals(catalog.getVisibleProductCount(), 1, "Expected one matching product");
        Assert.assertTrue(catalog.isProductVisible(RetailTestData.CHICKEN_KIBBLE));

        catalog.setSearchTerm(RetailTestData.NO_MATCH_SEARCH);
        Assert.assertEquals(catalog.getVisibleProductCount(), 0, "Expected no products for an unmatched search");

        catalog.setSearchTerm("");
        Assert.assertTrue(catalog.getVisibleProductCount() > 0, "Expected clearing search to restore products");
    }

    /** Verifies product details agree with the selected catalog product. */
    @Test
    public void productDetailsShowSelectedProduct()
    {
        RetailCatalogFeature catalog = new RetailCatalogFeature(driver);
        catalog.openProduct(RetailTestData.CHICKEN_KIBBLE);

        Assert.assertEquals(catalog.getProductName(), RetailTestData.CHICKEN_KIBBLE);
        Assert.assertEquals(catalog.getProductPrice(), RetailTestData.CHICKEN_KIBBLE_PRICE);
        Assert.assertTrue(
                catalog.getProductDescription().toLowerCase().contains("everyday kibble"),
                "Expected a description for the selected product");

        catalog.closeProductDetails();
    }
}
