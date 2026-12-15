package io.qualitystack.selenium.framework.pages;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.testng.Assert;
import org.testng.annotations.Test;

/** Unit tests for shared Selenium actions exposed by BasePage. */
public class BasePageInteractionTest
{
    /** Verifies text entry clears the old value before typing through the shared helper. */
    @Test
    public void typeClearsThenEntersText()
    {
        RecordingElement element = new RecordingElement();
        TestPage page = new TestPage(driverProxy());

        page.typeInto(element.proxy(), "sample", "search field");

        Assert.assertEquals(element.actions, java.util.Arrays.asList("clear", "sendKeys:[sample]"));
    }

    /** Verifies checkbox state is changed only when the requested state differs. */
    @Test
    public void setSelectedDoesNotToggleAnAlreadySelectedElement()
    {
        RecordingElement element = new RecordingElement();
        TestPage page = new TestPage(driverProxy());

        page.setSelectedValue(element.proxy(), true, "option");
        page.setSelectedValue(element.proxy(), true, "option");

        Assert.assertTrue(element.selected);
        Assert.assertEquals(element.actions, java.util.Arrays.asList("click"));
    }

    /** Verifies frame switching and returning to the top-level document use BasePage helpers. */
    @Test
    public void frameSwitchReturnsToDefaultContent()
    {
        RecordingDriver recordingDriver = new RecordingDriver();
        TestPage page = new TestPage(recordingDriver.proxy());

        page.switchFrame(elementProxy());
        page.switchToMainDocument();

        Assert.assertTrue(recordingDriver.frameSelected);
        Assert.assertTrue(recordingDriver.defaultContentSelected);
    }

    /** Exposes protected BasePage operations to the tests without making them public API. */
    private static final class TestPage extends BasePage
    {
        private TestPage(WebDriver driver)
        {
            super(driver);
        }

        private void typeInto(WebElement element, String value, String name)
        {
            type(element, value, name);
        }

        private void setSelectedValue(WebElement element, boolean selected, String name)
        {
            super.setSelected(element, selected, name);
        }

        private void switchFrame(WebElement frame)
        {
            switchToFrame(frame);
        }

        private void switchToMainDocument()
        {
            switchToDefaultContent();
        }
    }

    /** Records simple WebElement operations for deterministic interaction tests. */
    private static final class RecordingElement implements InvocationHandler
    {
        private final List<String> actions = new ArrayList<String>();
        private boolean selected;

        private WebElement proxy()
        {
            return (WebElement) Proxy.newProxyInstance(
                    WebElement.class.getClassLoader(), new Class<?>[] {WebElement.class}, this);
        }

        @Override
        public Object invoke(Object proxy, Method method, Object[] arguments)
        {
            String methodName = method.getName();
            if ("isDisplayed".equals(methodName) || "isEnabled".equals(methodName)) {
                return true;
            }
            if ("isSelected".equals(methodName)) {
                return selected;
            }
            if ("clear".equals(methodName)) {
                actions.add("clear");
                return null;
            }
            if ("sendKeys".equals(methodName)) {
                actions.add("sendKeys:" + java.util.Arrays.toString((CharSequence[]) arguments[0]));
                return null;
            }
            if ("click".equals(methodName)) {
                actions.add("click");
                selected = !selected;
                return null;
            }
            return null;
        }
    }

    /** Supplies the driver and target locator behavior needed by the iframe helper test. */
    private static final class RecordingDriver implements InvocationHandler
    {
        private boolean frameSelected;
        private boolean defaultContentSelected;

        private WebDriver proxy()
        {
            return (WebDriver) Proxy.newProxyInstance(
                    WebDriver.class.getClassLoader(), new Class<?>[] {WebDriver.class}, this);
        }

        @Override
        public Object invoke(Object proxy, Method method, Object[] arguments)
        {
            if ("switchTo".equals(method.getName())) {
                return Proxy.newProxyInstance(
                        WebDriver.TargetLocator.class.getClassLoader(),
                        new Class<?>[] {WebDriver.TargetLocator.class},
                        (target, targetMethod, targetArguments) -> {
                            if ("frame".equals(targetMethod.getName())) {
                                frameSelected = true;
                                return proxy;
                            }
                            if ("defaultContent".equals(targetMethod.getName())) {
                                defaultContentSelected = true;
                                return proxy;
                            }
                            return null;
                        });
            }
            return null;
        }
    }

    private static WebDriver driverProxy()
    {
        return new RecordingDriver().proxy();
    }

    private static WebElement elementProxy()
    {
        return new RecordingElement().proxy();
    }
}
