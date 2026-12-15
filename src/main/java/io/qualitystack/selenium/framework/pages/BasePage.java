package io.qualitystack.selenium.framework.pages;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.concurrent.TimeUnit;

import org.openqa.selenium.Alert;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.SearchContext;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import io.qualitystack.selenium.framework.config.FrameworkConfig;

/**
 * Base page object that standardizes waits and low-level UI interactions.
 */
public abstract class BasePage
{
    /** Active driver used by the page object. */
    private final WebDriver driver;
    /** Shared explicit-wait helper for stable element synchronization. */
    private final WebDriverWait wait;
    /** Page-specific logger used by interaction helpers. */
    protected final Logger logger;

    /**
     * Wires the driver, wait helper, and PageFactory bindings for a page object.
     */
    protected BasePage(WebDriver driver)
    {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, FrameworkConfig.getInstance().getLong("timeouts.explicit.seconds", 15));
        this.logger = LoggerFactory.getLogger(getClass());
        PageFactory.initElements(driver, this);
    }

    /**
     * Clicks an element using the default interaction label.
     */
    protected void click(WebElement element)
    {
        click(element, "element");
    }

    /**
     * Clicks an element after it becomes clickable.
     */
    protected void click(WebElement element, String elementName)
    {
        waitForClickable(element).click();
        logger.debug("Clicked {}", elementName);
    }

    /** Clears a visible field without entering replacement text. */
    protected void clear(WebElement element, String elementName)
    {
        waitForVisible(element).clear();
        logger.debug("Cleared {}", elementName);
    }

    /**
     * Types text into an element using the default interaction label.
     */
    protected void type(WebElement element, String value)
    {
        type(element, value, "element");
    }

    /**
     * Clears and types into an element once it becomes visible.
     */
    protected void type(WebElement element, String value, String elementName)
    {
        WebElement visibleElement = waitForVisible(element);
        clear(visibleElement, elementName);
        visibleElement.sendKeys(value);
        logger.debug("Typed into {}", elementName);
    }

    /** Appends text to a visible field without clearing its current value. */
    protected void appendText(WebElement element, String value, String elementName)
    {
        waitForVisible(element).sendKeys(value);
        logger.debug("Appended text to {}", elementName);
    }

    /** Submits a visible form control through Selenium's form-submit operation. */
    protected void submit(WebElement element, String elementName)
    {
        waitForVisible(element).submit();
        logger.debug("Submitted {}", elementName);
    }

    /** Uploads a local file through a file input without logging the file path. */
    protected void uploadFile(WebElement fileInput, String filePath, String elementName)
    {
        File file = new File(filePath);
        if (!file.isFile()) {
            throw new IllegalArgumentException("Upload path must point to an existing file");
        }
        waitForVisible(fileInput).sendKeys(file.getAbsolutePath());
        logger.debug("Uploaded a file through {}", elementName);
    }

    /** Sends keyboard input to a visible element. */
    protected void pressKeys(WebElement element, String elementName, CharSequence... keys)
    {
        waitForVisible(element).sendKeys(keys);
        logger.debug("Sent keyboard input to {}", elementName);
    }

    /**
     * Reads text from a visible element and trims the resulting value.
     */
    protected String textOf(WebElement element, String elementName)
    {
        String text = waitForVisible(element).getText().trim();
        logger.debug("Read text from {}", elementName);
        return text;
    }

    /** Reads the current value property of a visible form control. */
    protected String valueOf(WebElement element, String elementName)
    {
        String value = waitForVisible(element).getAttribute("value");
        logger.debug("Read value from {}", elementName);
        return value == null ? "" : value;
    }

    /** Reads an attribute from a visible element. */
    protected String attributeOf(WebElement element, String attributeName, String elementName)
    {
        String value = waitForVisible(element).getAttribute(attributeName);
        logger.debug("Read {} attribute from {}", attributeName, elementName);
        return value;
    }

    /** Reads a computed CSS property from a visible element. */
    protected String cssValueOf(WebElement element, String propertyName, String elementName)
    {
        String value = waitForVisible(element).getCssValue(propertyName);
        logger.debug("Read CSS property {} from {}", propertyName, elementName);
        return value;
    }

    /** Returns matching elements from a locator without exposing driver lookup in a page object. */
    protected List<WebElement> findElements(By locator)
    {
        return driver.findElements(locator);
    }

    /** Finds a child element within a supplied search context. */
    protected WebElement findElement(SearchContext context, By locator, String elementName)
    {
        WebElement element = context.findElement(locator);
        logger.debug("Located {}", elementName);
        return element;
    }

    /** Finds child elements within a supplied search context. */
    protected List<WebElement> findElements(SearchContext context, By locator)
    {
        return context.findElements(locator);
    }

    /** Returns visible text for each currently displayed element matching the locator. */
    protected List<String> visibleTexts(By locator)
    {
        List<String> texts = new ArrayList<String>();
        for (WebElement element : findElements(locator)) {
            if (element.isDisplayed()) {
                texts.add(element.getText().trim());
            }
        }
        return texts;
    }

    /** Returns visible text for matching children of a page element. */
    protected List<String> visibleTexts(SearchContext context, By locator)
    {
        List<String> texts = new ArrayList<String>();
        for (WebElement element : findElements(context, locator)) {
            if (element.isDisplayed()) {
                texts.add(element.getText().trim());
            }
        }
        return texts;
    }

    /**
     * Checks whether an element is currently visible using the default label.
     */
    protected boolean isDisplayed(WebElement element)
    {
        return isDisplayed(element, "element");
    }

    /**
     * Checks whether an element is visible without failing the test immediately.
     */
    protected boolean isDisplayed(WebElement element, String elementName)
    {
        try {
            waitForVisible(element);
            logger.debug("{} is visible", elementName);
            return true;
        } catch (NoSuchElementException | StaleElementReferenceException | TimeoutException exception) {
            logger.debug("{} is not visible: {}", elementName, exception.getMessage());
            return false;
        }
    }

    /** Checks visibility immediately when the caller expects an optional element. */
    protected boolean isDisplayedIfPresent(WebElement element, String elementName)
    {
        try {
            boolean displayed = element.isDisplayed();
            logger.debug("{} visible={}", elementName, displayed);
            return displayed;
        } catch (NoSuchElementException | StaleElementReferenceException exception) {
            logger.debug("{} is not currently present", elementName);
            return false;
        }
    }

    /** Checks whether an element is enabled. */
    protected boolean isEnabled(WebElement element, String elementName)
    {
        boolean enabled = waitForVisible(element).isEnabled();
        logger.debug("{} enabled={}", elementName, enabled);
        return enabled;
    }

    /** Checks whether a checkbox, radio button, or option is selected. */
    protected boolean isSelected(WebElement element, String elementName)
    {
        boolean selected = waitForVisible(element).isSelected();
        logger.debug("{} selected={}", elementName, selected);
        return selected;
    }

    /** Sets a checkbox or radio button to the requested state without toggling blindly. */
    protected void setSelected(WebElement element, boolean selected, String elementName)
    {
        WebElement clickableElement = waitForClickable(element);
        if (clickableElement.isSelected() != selected) {
            clickableElement.click();
            logger.debug("Set {} selected={}", elementName, selected);
        }
    }

    /** Selects a native dropdown option by its visible label. */
    protected void selectByVisibleText(WebElement element, String option, String elementName)
    {
        new Select(waitForVisible(element)).selectByVisibleText(option);
        logger.debug("Selected an option in {}", elementName);
    }

    /** Selects a native dropdown option by its value attribute. */
    protected void selectByValue(WebElement element, String value, String elementName)
    {
        new Select(waitForVisible(element)).selectByValue(value);
        logger.debug("Selected an option in {}", elementName);
    }

    /** Selects a native dropdown option by its zero-based index. */
    protected void selectByIndex(WebElement element, int index, String elementName)
    {
        new Select(waitForVisible(element)).selectByIndex(index);
        logger.debug("Selected an option in {}", elementName);
    }

    /** Reads the visible label of a native dropdown's selected option. */
    protected String selectedOptionText(WebElement element, String elementName)
    {
        String value = new Select(waitForVisible(element)).getFirstSelectedOption().getText().trim();
        logger.debug("Read selected option from {}", elementName);
        return value;
    }

    /**
     * Waits until the browser title matches the supplied string.
     */
    protected void waitForTitle(String title)
    {
        wait.until(ExpectedConditions.titleIs(title));
        logger.debug("Page title matched {}", title);
    }

    /** Waits until an element located by the supplied selector exists in the DOM. */
    protected WebElement waitForPresence(By locator)
    {
        return wait.until(ExpectedConditions.presenceOfElementLocated(locator));
    }

    /** Waits until an element located by the supplied selector is no longer visible or present. */
    protected boolean waitForInvisibility(By locator)
    {
        return wait.until(ExpectedConditions.invisibilityOfElementLocated(locator));
    }

    /** Waits until a visible element contains the requested text. */
    protected boolean waitForText(WebElement element, String text)
    {
        return wait.until(ExpectedConditions.textToBePresentInElement(element, text));
    }

    /** Waits until the browser URL matches the requested URL. */
    protected boolean waitForUrl(String url)
    {
        return wait.until(ExpectedConditions.urlToBe(url));
    }

    /** Waits until an element is both visible and enabled. */
    protected WebElement waitForEnabled(WebElement element)
    {
        return wait.until(ExpectedConditions.elementToBeClickable(element));
    }

    /** Waits until an element reaches the requested selected state. */
    protected boolean waitForSelected(WebElement element, boolean selected)
    {
        return wait.until(ExpectedConditions.elementSelectionStateToBe(element, selected));
    }

    /** Waits until a locator has at least one visible matching element. */
    protected WebElement waitForVisible(By locator)
    {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    /** Scrolls an element into the center immediately to avoid click races during smooth scrolling. */
    protected void scrollIntoView(WebElement element, String elementName)
    {
        waitForVisible(element);
        ((JavascriptExecutor) driver).executeScript(
                "arguments[0].scrollIntoView({block: 'center', inline: 'nearest', behavior: 'instant'});", element);
        logger.debug("Scrolled {} into view", elementName);
    }

    /** Returns the browser's current URL without logging its potentially sensitive query string. */
    protected String currentUrl()
    {
        return driver.getCurrentUrl();
    }

    /** Returns the current browser document title. */
    protected String currentTitle()
    {
        return driver.getTitle();
    }

    /** Navigates to a URL. Callers should avoid passing secrets in query parameters. */
    protected void navigateTo(String url)
    {
        driver.navigate().to(url);
    }

    /** Refreshes the current page. */
    protected void refreshPage()
    {
        driver.navigate().refresh();
    }

    /** Navigates to the previous browser history entry. */
    protected void navigateBack()
    {
        driver.navigate().back();
    }

    /** Navigates to the next browser history entry. */
    protected void navigateForward()
    {
        driver.navigate().forward();
    }

    /** Switches into a frame after it becomes available. */
    protected void switchToFrame(WebElement frame)
    {
        wait.until(ExpectedConditions.frameToBeAvailableAndSwitchToIt(frame));
        logger.debug("Switched to frame element");
    }

    /** Switches into a frame located by the supplied selector after it becomes available. */
    protected void switchToFrame(By locator)
    {
        wait.until(ExpectedConditions.frameToBeAvailableAndSwitchToIt(locator));
        logger.debug("Switched to frame located by selector");
    }

    /** Switches into a frame by its zero-based index after it becomes available. */
    protected void switchToFrame(int index)
    {
        wait.until(ExpectedConditions.frameToBeAvailableAndSwitchToIt(index));
        logger.debug("Switched to frame by index");
    }

    /** Switches into a frame by its name or id after it becomes available. */
    protected void switchToFrame(String nameOrId)
    {
        wait.until(ExpectedConditions.frameToBeAvailableAndSwitchToIt(nameOrId));
        logger.debug("Switched to frame by name or id");
    }

    /** Switches back to the top-level document from any nested frame. */
    protected void switchToDefaultContent()
    {
        driver.switchTo().defaultContent();
        logger.debug("Switched to default document content");
    }

    /** Waits for an alert and accepts it. */
    protected void acceptAlert()
    {
        waitForAlert().accept();
        logger.debug("Accepted browser alert");
    }

    /** Waits for an alert and dismisses it. */
    protected void dismissAlert()
    {
        waitForAlert().dismiss();
        logger.debug("Dismissed browser alert");
    }

    /** Waits for an alert and enters text without logging the entered value. */
    protected void typeInAlert(String value)
    {
        waitForAlert().sendKeys(value);
        logger.debug("Entered text in browser alert");
    }

    /** Waits for and returns the active browser alert. */
    protected Alert waitForAlert()
    {
        return wait.until(ExpectedConditions.alertIsPresent());
    }

    /** Returns the text of the active browser alert. */
    protected String alertText()
    {
        return waitForAlert().getText();
    }

    /** Switches to the requested browser window or tab after it becomes available. */
    protected void switchToWindow(String windowHandle)
    {
        wait.until(currentDriver -> currentDriver.getWindowHandles().contains(windowHandle));
        driver.switchTo().window(windowHandle);
        logger.debug("Switched to browser window");
    }

    /** Waits until the browser has the requested number of open windows or tabs. */
    protected boolean waitForWindowCount(int count)
    {
        return wait.until(ExpectedConditions.numberOfWindowsToBe(count));
    }

    /** Captures the currently open window handles for later switch-back or new-window checks. */
    protected Set<String> windowHandles()
    {
        return driver.getWindowHandles();
    }

    /** Moves the pointer over a visible element. */
    protected void hover(WebElement element, String elementName)
    {
        new Actions(driver).moveToElement(waitForVisible(element)).perform();
        logger.debug("Moved pointer over {}", elementName);
    }

    /** Double-clicks a clickable element. */
    protected void doubleClick(WebElement element, String elementName)
    {
        new Actions(driver).doubleClick(waitForClickable(element)).perform();
        logger.debug("Double-clicked {}", elementName);
    }

    /** Performs a right-click on a clickable element. */
    protected void rightClick(WebElement element, String elementName)
    {
        new Actions(driver).contextClick(waitForClickable(element)).perform();
        logger.debug("Right-clicked {}", elementName);
    }

    /** Drags one element onto another after both are available. */
    protected void dragAndDrop(WebElement source, WebElement target, String actionName)
    {
        new Actions(driver).dragAndDrop(waitForVisible(source), waitForVisible(target)).perform();
        logger.debug("Completed drag-and-drop action {}", actionName);
    }

    /**
     * Pauses execution for a fixed duration when no better synchronization is available.
     */
    protected void pause(long milliseconds)
    {
        try {
            TimeUnit.MILLISECONDS.sleep(milliseconds);
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Interrupted while waiting for page update", exception);
        }
    }

    /**
     * Waits until an element becomes visible.
     */
    protected WebElement waitForVisible(WebElement element)
    {
        return wait.until(ExpectedConditions.visibilityOf(element));
    }

    /**
     * Waits until an element becomes clickable.
     */
    protected WebElement waitForClickable(WebElement element)
    {
        return wait.until(ExpectedConditions.elementToBeClickable(element));
    }

    /** Waits until a located element becomes clickable. */
    protected WebElement waitForClickable(By locator)
    {
        return wait.until(ExpectedConditions.elementToBeClickable(locator));
    }
}
