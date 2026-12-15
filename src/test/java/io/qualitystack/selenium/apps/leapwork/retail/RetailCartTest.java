package io.qualitystack.selenium.apps.leapwork.retail;

import org.testng.Assert;
import org.testng.annotations.Test;

import io.qualitystack.selenium.apps.leapwork.retail.data.RetailTestData;
import io.qualitystack.selenium.apps.leapwork.retail.workflows.RetailCartFeature;
import io.qualitystack.selenium.framework.browser.BaseLibrary;

/**
 * Exercises adding, changing, and removing Leap & Leash cart items.
 */
public class RetailCartTest extends BaseLibrary
{
    /** Verifies adding a product updates the cart badge, line item, and subtotal. */
    @Test
    public void addingProductUpdatesCartSummary()
    {
        RetailCartFeature cart = new RetailCartFeature(driver);
        cart.addProduct(RetailTestData.CHICKEN_KIBBLE);

        Assert.assertEquals(cart.getCartCount(), 1);
        Assert.assertTrue(cart.containsProduct(RetailTestData.CHICKEN_KIBBLE));
        Assert.assertEquals(cart.getSubtotal(), RetailTestData.CHICKEN_KIBBLE_PRICE);
    }

    /** Verifies quantity changes recalculate the subtotal and removing the last unit empties the cart. */
    @Test
    public void quantityChangesUpdateSubtotalAndRemovingLastUnitEmptiesCart()
    {
        RetailCartFeature cart = new RetailCartFeature(driver);
        cart.addProduct(RetailTestData.CHICKEN_KIBBLE);

        cart.increaseQuantity(RetailTestData.CHICKEN_KIBBLE);
        Assert.assertEquals(cart.getQuantity(RetailTestData.CHICKEN_KIBBLE), 2);
        Assert.assertEquals(cart.getSubtotal(), "$56.00");

        cart.decreaseQuantity(RetailTestData.CHICKEN_KIBBLE);
        Assert.assertEquals(cart.getQuantity(RetailTestData.CHICKEN_KIBBLE), 1);
        Assert.assertEquals(cart.getSubtotal(), RetailTestData.CHICKEN_KIBBLE_PRICE);

        cart.decreaseQuantity(RetailTestData.CHICKEN_KIBBLE);
        Assert.assertEquals(cart.getCartCount(), 0);
        Assert.assertEquals(cart.getSubtotal(), "$0.00");
    }
}
