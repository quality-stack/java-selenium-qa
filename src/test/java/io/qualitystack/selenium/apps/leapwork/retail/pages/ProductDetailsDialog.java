package io.qualitystack.selenium.apps.leapwork.retail.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.ui.ExpectedConditions;

import io.qualitystack.selenium.framework.pages.BasePage;

/**
 * Page object for the product details dialog in the Leap & Leash storefront.
 */
public class ProductDetailsDialog extends BasePage
{
    /** Close control for the product details dialog. */
    @FindBy(css = "[aria-label='Close product details']")
    private WebElement closeButton;

    /** Product details dialog containing the Add to cart action. */
    private static final By PRODUCT_DIALOG = By.xpath(
            "//*[@role='dialog'][.//button[normalize-space()='Add to cart']]");

    /**
     * Binds the product dialog to the active browser session.
     */
    public ProductDetailsDialog(WebDriver driver)
    {
        super(driver);
    }

    /** Returns the close button after it becomes clickable. */
    public WebElement getCloseButton()
    {
        return waitForClickable(closeButton);
    }

    /** Replaces the close button reference when a test explicitly injects one. */
    public void setCloseButton(WebElement closeButton)
    {
        this.closeButton = closeButton;
    }

    /** Returns the product name displayed in the dialog. */
    public String getProductName()
    {
        return textOf(getDialog().findElement(By.cssSelector("h2")), "product name");
    }

    /** Returns the product description displayed in the dialog. */
    public String getProductDescription()
    {
        return textOf(getDialog().findElement(By.cssSelector("p")), "product description");
    }

    /** Returns the product price displayed in the dialog. */
    public String getProductPrice()
    {
        return textOf(getDialog().findElement(By.cssSelector("strong")), "product price");
    }

    /** Adds the displayed product to the shopping cart. */
    public void addToCart()
    {
        WebElement button = getDialog().findElement(By.xpath(".//button[normalize-space()='Add to cart']"));
        click(button, "add product to cart");
    }

    /** Closes the product details dialog. */
    public void close()
    {
        click(getCloseButton(), "close product details");
    }

    /** Waits for the visible product dialog. */
    private WebElement getDialog()
    {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(PRODUCT_DIALOG));
    }
}
