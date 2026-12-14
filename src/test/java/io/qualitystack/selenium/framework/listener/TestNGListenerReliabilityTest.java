package io.qualitystack.selenium.framework.listener;

import java.lang.reflect.Proxy;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import io.qualitystack.selenium.framework.browser.BaseLibrary;
import io.qualitystack.selenium.framework.reporting.BuildExecutionSummary;
import io.qualitystack.selenium.framework.reporting.BuildFailureGuard;
import io.qualitystack.selenium.framework.reporting.BuildReportMailer;

import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.testng.Assert;
import org.testng.ITestClass;
import org.testng.ITestNGMethod;
import org.testng.ITestResult;
import org.testng.annotations.Test;

/** Exercises result aggregation and screenshot isolation without starting a browser. */
public class TestNGListenerReliabilityTest
{
    /** Aggregates every test context and includes failures in setup/teardown methods. */
    @Test
    public void summarizesAllTestContexts()
    {
        List<TestNGListener.TestContextSummary> contexts = Arrays.asList(
                new TestNGListener.TestContextSummary("first", 2, 1, 1, 1, 0),
                new TestNGListener.TestContextSummary("second", 1, 0, 0, 0, 2));

        BuildExecutionSummary summary = TestNGListener.summarizeContexts("suite", contexts, 10L, 20L);

        Assert.assertEquals(summary.getSuiteName(), "suite");
        Assert.assertEquals(summary.getTestName(), "first, second");
        Assert.assertEquals(summary.getPassedCount(), 3);
        Assert.assertEquals(summary.getFailedCount(), 3);
        Assert.assertEquals(summary.getSkippedCount(), 2);
        Assert.assertEquals(summary.getTotalCount(), 8);
    }

    /** Merges concurrent suite summaries atomically and keeps failures visible to the build guard. */
    @Test
    public void mergesParallelSuiteSummaries() throws Exception
    {
        Path directory = Files.createTempDirectory("suite-summary-test");
        Path summaryPath = directory.resolve("email-summary.properties");
        ExecutorService executor = Executors.newFixedThreadPool(2);
        try {
            BuildExecutionSummary passing = new BuildExecutionSummary("passing", "fast", 10L, 20L, 1, 1, 0, 0);
            BuildExecutionSummary failing = new BuildExecutionSummary("failing", "slow", 11L, 21L, 1, 0, 1, 0);
            Future<?> first = executor.submit(() -> writeSummary(summaryPath, passing));
            Future<?> second = executor.submit(() -> writeSummary(summaryPath, failing));
            first.get();
            second.get();

            BuildExecutionSummary combined = BuildReportMailer.readSummary(summaryPath.toFile());
            Assert.assertEquals(combined.getTotalCount(), 2);
            Assert.assertEquals(combined.getPassedCount(), 1);
            Assert.assertEquals(combined.getFailedCount(), 1);
            Assert.assertEquals(combined.getStartTime(), 10L);
            Assert.assertEquals(combined.getEndTime(), 21L);
            try {
                BuildFailureGuard.enforceBuildResult(summaryPath.toFile());
                Assert.fail("Expected the guard to reject a failure from a parallel suite");
            } catch (IllegalStateException expected) {
                Assert.assertTrue(expected.getMessage().contains("failures"));
            }
        } finally {
            executor.shutdownNow();
            Files.deleteIfExists(summaryPath);
            Files.deleteIfExists(directory);
        }
    }

    /** Persists a suite summary from a worker thread while propagating checked write failures. */
    private void writeSummary(Path summaryPath, BuildExecutionSummary summary)
    {
        try {
            TestNGListener.writeExecutionSummary(summaryPath.toFile(), summary);
        } catch (java.io.IOException exception) {
            throw new IllegalStateException("Unable to write test summary", exception);
        }
    }

    /** Preserves the original TestNG failure if a screenshot driver throws an error. */
    @Test
    public void screenshotFailureDoesNotReplaceOriginalTestFailure()
    {
        Throwable originalFailure = new AssertionError("original test failure");
        ITestResult result = testResult(originalFailure);
        WebDriver driver = screenshotDriver(new AssertionError("screenshot failure"));

        new TestNGListener().attachFailureScreenshot(result, driver);

        Assert.assertSame(result.getThrowable(), originalFailure);
    }

    /** Rethrows process-fatal screenshot errors instead of swallowing them as capture failures. */
    @Test
    public void rethrowsFatalScreenshotErrors()
    {
        assertFatalScreenshotError(new ThreadDeath());
        assertFatalScreenshotError(new OutOfMemoryError("simulated fatal error"));
    }

    /** Asserts a fatal screenshot error is propagated unchanged. */
    private void assertFatalScreenshotError(Error expectedFailure)
    {
        try {
            new TestNGListener().attachFailureScreenshot(
                    testResult(new AssertionError("original test failure")), screenshotDriver(expectedFailure));
        } catch (Error actualFailure) {
            Assert.assertSame(actualFailure, expectedFailure);
            return;
        }
        Assert.fail("Expected fatal screenshot errors to be rethrown");
    }

    /** Creates an ITestResult proxy with only the metadata required for screenshot naming. */
    private ITestResult testResult(Throwable originalFailure)
    {
        ITestClass testClass = proxy(ITestClass.class, (method, args) -> {
            if ("getRealClass".equals(method.getName())) {
                return TestNGListenerReliabilityTest.class;
            }
            return null;
        });
        ITestNGMethod testMethod = proxy(ITestNGMethod.class, (method, args) -> {
            if ("getMethodName".equals(method.getName())) {
                return "screenshotFailureDoesNotReplaceOriginalTestFailure";
            }
            return null;
        });
        return proxy(ITestResult.class, (method, args) -> {
            if ("getTestClass".equals(method.getName())) {
                return testClass;
            }
            if ("getMethod".equals(method.getName())) {
                return testMethod;
            }
            if ("getStartMillis".equals(method.getName())) {
                return Long.valueOf(1L);
            }
            if ("getThrowable".equals(method.getName())) {
                return originalFailure;
            }
            return null;
        });
    }

    /** Creates a WebDriver proxy whose screenshot call fails as requested. */
    private WebDriver screenshotDriver(Throwable screenshotFailure)
    {
        return (WebDriver) proxy(new Class<?>[] {WebDriver.class, TakesScreenshot.class}, (method, args) -> {
            if ("getScreenshotAs".equals(method.getName()) && args[0] == OutputType.FILE) {
                throw screenshotFailure;
            }
            return null;
        });
    }

    /** Builds a dynamic proxy for the small subset of a TestNG or Selenium interface under test. */
    private <T> T proxy(Class<T> interfaceType, Invocation invocation)
    {
        return interfaceType.cast(proxy(new Class<?>[] {interfaceType}, invocation));
    }

    /** Builds a dynamic proxy for interfaces that must share one test double. */
    private Object proxy(Class<?>[] interfaces, Invocation invocation)
    {
        return Proxy.newProxyInstance(
                getClass().getClassLoader(),
                interfaces,
                (proxy, method, args) -> invocation.invoke(method, args));
    }

    /** Handles calls made to small dynamic test doubles. */
    private interface Invocation
    {
        Object invoke(java.lang.reflect.Method method, Object[] args) throws Throwable;
    }
}
