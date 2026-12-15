package io.qualitystack.selenium.apps.leapwork.retail.pages;

import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;

import io.qualitystack.selenium.framework.pages.BasePage;

/**
 * Page object for the Leap & Leash retail storefront and product catalog.
 */
public class RetailStorefrontPage extends BasePage
{
    /** Heading identifying the public storefront. */
    @FindBy(css = "main h1")
    private WebElement storeHeading;

    /** Product search field. */
    @FindBy(id = "searchInput")
    private WebElement searchInput;

    /** Product category filter. */
    @FindBy(id = "categoryFilter")
    private WebElement categoryFilter;

    /** Product sort selector. */
    @FindBy(id = "sortSelect")
    private WebElement sortSelect;

    /** Button displaying and opening the shopping cart. */
    @FindBy(id = "cartButton")
    private WebElement cartButton;

    /** Product headings displayed inside the catalog grid. */
    private static final By PRODUCT_HEADINGS = By.cssSelector("#productGrid h3");

    /**
     * Binds the storefront page to the active browser session.
     */
    public RetailStorefrontPage(WebDriver driver)
    {
        super(driver);
    }

    /** Returns the visible storefront heading. */
    public String getStoreHeading()
    {
        return textOf(getStoreHeadingElement(), "storefront heading");
    }

    /** Returns the PageFactory heading element after it becomes visible. */
    public WebElement getStoreHeadingElement()
    {
        return waitForVisible(storeHeading);
    }

    /** Replaces the heading element reference when a test explicitly injects one. */
    public void setStoreHeadingElement(WebElement storeHeading)
    {
        this.storeHeading = storeHeading;
    }

    /** Returns the search field after it becomes visible. */
    public WebElement getSearchInput()
    {
        return waitForVisible(searchInput);
    }

    /** Replaces the search field reference when a test explicitly injects one. */
    public void setSearchInput(WebElement searchInput)
    {
        this.searchInput = searchInput;
    }

    /** Returns the current search text. */
    public String getSearchTerm()
    {
        return valueOf(getSearchInput(), "product search");
    }

    /** Sets the catalog search text through the shared interaction helper. */
    public void setSearchTerm(String searchTerm)
    {
        if (searchTerm == null || searchTerm.trim().isEmpty()) {
            WebElement input = getSearchInput();
            pressKeys(input, "product search", Keys.chord(Keys.CONTROL, "a"), Keys.BACK_SPACE);
            waitForVisible(PRODUCT_HEADINGS);
            logger.debug("Cleared product search");
            return;
        }
        type(getSearchInput(), searchTerm, "product search");
    }

    /** Returns the category filter element after it becomes visible. */
    public WebElement getCategoryFilter()
    {
        return waitForVisible(categoryFilter);
    }

    /** Replaces the category filter reference when a test explicitly injects one. */
    public void setCategoryFilter(WebElement categoryFilter)
    {
        this.categoryFilter = categoryFilter;
    }

    /** Returns the currently selected category. */
    public String getSelectedCategory()
    {
        return selectedOptionText(getCategoryFilter(), "category filter");
    }

    /** Sets the catalog category by its visible label. */
    public void setSelectedCategory(String category)
    {
        selectByVisibleText(getCategoryFilter(), category, "category filter");
        logger.debug("Selected catalog category {}", category);
    }

    /** Returns the sort selector element after it becomes visible. */
    public WebElement getSortSelect()
    {
        return waitForVisible(sortSelect);
    }

    /** Replaces the sort selector reference when a test explicitly injects one. */
    public void setSortSelect(WebElement sortSelect)
    {
        this.sortSelect = sortSelect;
    }

    /** Returns the currently selected sort order. */
    public String getSelectedSortOrder()
    {
        return selectedOptionText(getSortSelect(), "sort selector");
    }

    /** Sets the catalog sort order by its visible label. */
    public void setSelectedSortOrder(String sortOrder)
    {
        selectByVisibleText(getSortSelect(), sortOrder, "sort selector");
        logger.debug("Selected catalog sort order {}", sortOrder);
    }

    /** Returns the cart button after it becomes clickable. */
    public WebElement getCartButton()
    {
        return waitForClickable(cartButton);
    }

    /** Replaces the cart button reference when a test explicitly injects one. */
    public void setCartButton(WebElement cartButton)
    {
        this.cartButton = cartButton;
    }

    /** Returns the item count displayed on the cart button. */
    public int getCartCount()
    {
        String count = textOf(getCartButton(), "cart item count").replaceAll("[^0-9]", "");
        return count.isEmpty() ? 0 : Integer.parseInt(count);
    }

    /** Opens the cart panel. */
    public void openCart()
    {
        click(getCartButton(), "open cart button");
    }

    /** Returns the names of currently visible product cards. */
    public List<String> getVisibleProductNames()
    {
        return visibleTexts(PRODUCT_HEADINGS);
    }

    /** Returns the number of currently visible product cards. */
    public int getVisibleProductCount()
    {
        return getVisibleProductNames().size();
    }

    /** Checks whether a named product card is visible in the current catalog. */
    public boolean isProductVisible(String productName)
    {
        return getVisibleProductNames().contains(productName);
    }

    /** Opens the details dialog for the named catalog product. */
    public void openProductDetails(String productName)
    {
        By productCardLocator = productCard(productName);
        scrollIntoView(waitForVisible(productCardLocator), "product " + productName);
        click(waitForClickable(productCardLocator), "product details for " + productName);
    }

    /** Returns the first product heading in the visible catalog. */
    public String getFirstVisibleProductName()
    {
        List<String> names = getVisibleProductNames();
        if (names.isEmpty()) {
            throw new TimeoutException("No products are visible in the catalog");
        }
        return names.get(0);
    }

    /** Builds a locator for the accessible product card containing the named heading. */
    private By productCard(String productName)
    {
        return By.xpath(
                "//*[@id='productGrid']/article[@role='button'][.//h3[normalize-space()="
                        + toXPathLiteral(productName)
                        + "]]");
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
