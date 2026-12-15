package io.qualitystack.selenium.apps.leapwork.retail.pages;

import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;

import io.qualitystack.selenium.framework.pages.BasePage;

/**
 * Page object for the shopping cart panel and its quantity controls.
 */
public class ShoppingCartPanel extends BasePage
{
    /** Cart panel containing the Your Cart heading. */
    private static final By CART_PANEL = By.xpath(
            "//*[self::aside or @role='complementary'][.//h2[normalize-space()='Your Cart']]");

    /**
     * Binds the cart panel to the active browser session.
     */
    public ShoppingCartPanel(WebDriver driver)
    {
        super(driver);
    }

    /** Returns the close control after the cart panel is visible. */
    public WebElement getCloseButton()
    {
        return findElement(getCartPanel(), By.xpath(".//button[normalize-space()='Close cart']"), "close cart button");
    }

    /** Returns the subtotal displayed by the cart. */
    public String getSubtotal()
    {
        List<String> values = visibleTexts(getCartPanel(), By.tagName("strong"));
        if (values.isEmpty()) {
            throw new IllegalStateException("The cart panel does not display a subtotal");
        }
        return values.get(values.size() - 1);
    }

    /** Checks whether the cart panel contains the named product. */
    public boolean containsProduct(String productName)
    {
        return textOf(getCartPanel(), "shopping cart").contains(productName);
    }

    /** Returns the selected quantity for a product in the cart. */
    public int getQuantity(String productName)
    {
        String quantity = textOf(
                findElement(getQuantityControl(productName), By.tagName("strong"), "cart quantity"),
                "cart quantity");
        return Integer.parseInt(quantity);
    }

    /** Increases the selected product quantity by one. */
    public void increaseQuantity(String productName)
    {
        click(getQuantityButton(productName, "+"), "increase cart quantity");
    }

    /** Decreases the selected product quantity by one. */
    public void decreaseQuantity(String productName)
    {
        click(getQuantityButton(productName, "-"), "decrease cart quantity");
    }

    /** Closes the shopping cart panel. */
    public void close()
    {
        click(getCloseButton(), "close shopping cart");
    }

    /** Waits for the cart panel to become visible. */
    private WebElement getCartPanel()
    {
        return waitForVisible(CART_PANEL);
    }

    /** Locates the quantity control associated with the requested product. */
    private WebElement getQuantityControl(String productName)
    {
        By quantityControl = By.xpath(".//*[@aria-label=" + toXPathLiteral(productName + " quantity") + "]");
        return findElement(getCartPanel(), quantityControl, "product quantity control");
    }

    /** Locates a plus or minus button within one product's quantity control. */
    private WebElement getQuantityButton(String productName, String label)
    {
        return findElement(
                getQuantityControl(productName),
                By.xpath(".//button[normalize-space()=" + toXPathLiteral(label) + "]"),
                "cart quantity button");
    }

    /** Escapes a value for use as an XPath string literal. */
    private String toXPathLiteral(String value)
    {
        if (!value.contains("'")) {
            return "'" + value + "'";
        }
        if (!value.contains("\"")) {
            return "\"" + value + "\"";
        }
        String[] parts = value.split("'", -1);
        StringBuilder expression = new StringBuilder("concat(");
        for (int index = 0; index < parts.length; index++) {
            if (index > 0) {
                expression.append(", \"'\", ");
            }
            expression.append("'").append(parts[index]).append("'");
        }
        return expression.append(")").toString();
    }
}
