package io.qualitystack.selenium.apps.leapwork.retail.workflows;

import java.util.List;

import org.openqa.selenium.WebDriver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import io.qualitystack.selenium.apps.leapwork.retail.pages.ProductDetailsDialog;
import io.qualitystack.selenium.apps.leapwork.retail.pages.RetailStorefrontPage;

/**
 * Coordinates catalog search, filtering, and product detail interactions.
 */
public class RetailCatalogFeature
{
    /** Emits high-level progress for catalog scenarios without logging customer data. */
    private static final Logger LOGGER = LoggerFactory.getLogger(RetailCatalogFeature.class);

    /** Page object for catalog and storefront interactions. */
    private final RetailStorefrontPage storefrontPage;
    /** Page object for product details. */
    private final ProductDetailsDialog productDetailsDialog;

    /** Creates the catalog workflow for an active browser session. */
    public RetailCatalogFeature(WebDriver driver)
    {
        this.storefrontPage = new RetailStorefrontPage(driver);
        this.productDetailsDialog = new ProductDetailsDialog(driver);
    }

    /** Returns the storefront heading. */
    public String getStoreHeading()
    {
        return storefrontPage.getStoreHeading();
    }

    /** Returns the number of products currently shown. */
    public int getVisibleProductCount()
    {
        return storefrontPage.getVisibleProductCount();
    }

    /** Returns whether the named product is visible in the current catalog. */
    public boolean isProductVisible(String productName)
    {
        return storefrontPage.isProductVisible(productName);
    }

    /** Returns names of products in their current displayed order. */
    public List<String> getVisibleProductNames()
    {
        return storefrontPage.getVisibleProductNames();
    }

    /** Sets the category filter. */
    public void setCategory(String category)
    {
        storefrontPage.setSelectedCategory(category);
        LOGGER.info("Catalog category updated");
    }

    /** Sets the product search term. */
    public void setSearchTerm(String searchTerm)
    {
        storefrontPage.setSearchTerm(searchTerm);
        LOGGER.info("Product search updated");
    }

    /** Opens details for a catalog product. */
    public void openProduct(String productName)
    {
        storefrontPage.openProductDetails(productName);
        LOGGER.info("Opened product details");
    }

    /** Returns the product name in the active details dialog. */
    public String getProductName()
    {
        return productDetailsDialog.getProductName();
    }

    /** Returns the product description in the active details dialog. */
    public String getProductDescription()
    {
        return productDetailsDialog.getProductDescription();
    }

    /** Returns the product price in the active details dialog. */
    public String getProductPrice()
    {
        return productDetailsDialog.getProductPrice();
    }

    /** Closes the active product details dialog. */
    public void closeProductDetails()
    {
        productDetailsDialog.close();
    }
}
