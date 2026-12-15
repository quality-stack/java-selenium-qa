package io.qualitystack.selenium.apps.leapwork.retail.workflows;

import org.openqa.selenium.WebDriver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import io.qualitystack.selenium.apps.leapwork.retail.pages.ProductDetailsDialog;
import io.qualitystack.selenium.apps.leapwork.retail.pages.RetailStorefrontPage;
import io.qualitystack.selenium.apps.leapwork.retail.pages.ShoppingCartPanel;

/**
 * Coordinates adding products and verifying cart quantities and totals.
 */
public class RetailCartFeature
{
    /** Emits cart progress without logging product or account secrets. */
    private static final Logger LOGGER = LoggerFactory.getLogger(RetailCartFeature.class);

    /** Page object for the storefront and cart badge. */
    private final RetailStorefrontPage storefrontPage;
    /** Page object for the product details dialog. */
    private final ProductDetailsDialog productDetailsDialog;
    /** Page object for cart lines and quantity controls. */
    private final ShoppingCartPanel cartPanel;

    /** Creates the cart workflow for an active browser session. */
    public RetailCartFeature(WebDriver driver)
    {
        this.storefrontPage = new RetailStorefrontPage(driver);
        this.productDetailsDialog = new ProductDetailsDialog(driver);
        this.cartPanel = new ShoppingCartPanel(driver);
    }

    /** Adds the selected catalog product and leaves the automatically opened cart panel visible. */
    public void addProduct(String productName)
    {
        storefrontPage.openProductDetails(productName);
        productDetailsDialog.addToCart();
        LOGGER.info("Added a catalog product to the cart");
    }

    /** Returns the item count displayed on the storefront cart button. */
    public int getCartCount()
    {
        return storefrontPage.getCartCount();
    }

    /** Returns the cart subtotal. */
    public String getSubtotal()
    {
        return cartPanel.getSubtotal();
    }

    /** Returns whether the cart contains the requested product. */
    public boolean containsProduct(String productName)
    {
        return cartPanel.containsProduct(productName);
    }

    /** Returns the quantity for the requested cart product. */
    public int getQuantity(String productName)
    {
        return cartPanel.getQuantity(productName);
    }

    /** Increases the cart quantity for the requested product. */
    public void increaseQuantity(String productName)
    {
        cartPanel.increaseQuantity(productName);
    }

    /** Decreases the cart quantity for the requested product. */
    public void decreaseQuantity(String productName)
    {
        cartPanel.decreaseQuantity(productName);
    }
}
