package com.rideroundtrip.generic;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.Date;
import java.util.Map;
import java.util.Properties;
import java.util.concurrent.ConcurrentHashMap;

import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.IResultMap;
import org.testng.ISuite;
import org.testng.ISuiteListener;
import org.testng.ISuiteResult;
import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;
import org.testng.Reporter;

import io.qameta.allure.Allure;

/** TestNG listener for execution logging, failure screenshots, and suite-level summaries. */
public class TestNGListener implements ITestListener, ISuiteListener
{
    /** Emits suite and screenshot events for debugging. */
    private static final Logger LOGGER = LoggerFactory.getLogger(TestNGListener.class);
    /** Records start times independently for concurrently running suites. */
    private final Map<ISuite, Long> suiteStartTimes = new ConcurrentHashMap<ISuite, Long>();

    /** Records the start time of a TestNG suite. */
    @Override
    public void onStart(ISuite suite)
    {
        suiteStartTimes.put(suite, Long.valueOf(System.currentTimeMillis()));
        LOGGER.info("Suite started: {}", suite.getName());
        Reporter.log("Suite execution started at " + new Date(), true);
    }

    /** Records the completion of a suite and persists its aggregated result counts. */
    @Override
    public void onFinish(ISuite suite)
    {
        int passed = 0;
        int failed = 0;
        int skipped = 0;
        int failedWithinSuccessPercentage = 0;
        StringBuilder testNames = new StringBuilder();

        for (ISuiteResult suiteResult : suite.getResults().values()) {
            ITestContext context = suiteResult.getTestContext();
            passed += resultCount(context.getPassedTests());
            failed += resultCount(context.getFailedTests());
            skipped += resultCount(context.getSkippedTests());
            failedWithinSuccessPercentage += resultCount(context.getFailedButWithinSuccessPercentageTests());
            if (testNames.length() > 0) {
                testNames.append(", ");
            }
            testNames.append(context.getName());
            logContextResults(context);
        }

        failed += failedWithinSuccessPercentage;
        long startTime = suiteStartTimes.containsKey(suite)
                ? suiteStartTimes.remove(suite).longValue()
                : System.currentTimeMillis();
        long endTime = System.currentTimeMillis();
        int total = passed + failed + skipped;

        LOGGER.info(
                "Suite finished: {} passed={} failed={} skipped={} total={}",
                suite.getName(),
                Integer.valueOf(passed),
                Integer.valueOf(failed),
                Integer.valueOf(skipped),
                Integer.valueOf(total));
        Reporter.log("Suite execution ended at " + new Date(endTime), true);
        writeExecutionSummary(suite.getName(), testNames.toString(), startTime, endTime, total, passed, failed, skipped);
    }

    /** Logs the final result counts for a TestNG test context. */
    @Override
    public void onFinish(ITestContext context)
    {
        LOGGER.info(
                "Test context finished: {} passed={} failed={} skipped={}",
                context.getName(),
                Integer.valueOf(resultCount(context.getPassedTests())),
                Integer.valueOf(resultCount(context.getFailedTests())),
                Integer.valueOf(resultCount(context.getSkippedTests())));
    }

    /** Logs the start of a TestNG test context. */
    @Override
    public void onStart(ITestContext context)
    {
        LOGGER.debug("Test context started: {}", context.getName());
    }

    /** Records the start of an individual test method. */
    @Override
    public void onTestStart(ITestResult result)
    {
        LOGGER.info("Test started: {}", result.getName());
        Reporter.log(result.getName() + " script execution starts at " + new Date(), true);
    }

    /** Records a successful test result. */
    @Override
    public void onTestSuccess(ITestResult result)
    {
        LOGGER.info("Test passed: {}", result.getName());
        Reporter.log(result.getName() + " script passed", true);
    }

    /** Records a failed test result and attempts screenshot capture without masking the failure. */
    @Override
    public void onTestFailure(ITestResult result)
    {
        LOGGER.error("Test failed: {}", result.getName(), result.getThrowable());
        Reporter.log(result.getName() + " script failed", true);
        attachFailureScreenshot(result);
    }

    /** Records a skipped test result. */
    @Override
    public void onTestSkipped(ITestResult result)
    {
        LOGGER.info("Test skipped: {}", result.getName());
        Reporter.log(result.getName() + " script skipped", true);
    }

    /** Logs tests that fail but remain within the configured success percentage. */
    @Override
    public void onTestFailedButWithinSuccessPercentage(ITestResult result)
    {
        LOGGER.warn("Test failed within success percentage: {}", result.getName());
    }

    /** Captures a uniquely named screenshot and adds it to the active Allure test. */
    private void attachFailureScreenshot(ITestResult result)
    {
        WebDriver driver = BaseLibrary.getDriver();
        if (!(driver instanceof TakesScreenshot)) {
            LOGGER.debug("Skipping screenshot capture because the active driver does not support screenshots");
            return;
        }

        String screenshotName = screenshotName(result);
        try {
            File screenshotDirectory = new File("./screenshots");
            Files.createDirectories(screenshotDirectory.toPath());
            File source = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
            File destination = new File(screenshotDirectory, screenshotName + ".png");
            Files.copy(source.toPath(), destination.toPath(), StandardCopyOption.REPLACE_EXISTING);
            try (InputStream screenshotStream = Files.newInputStream(destination.toPath())) {
                Allure.addAttachment(screenshotName, "image/png", screenshotStream, ".png");
            }
            LOGGER.info("Stored failure screenshot as {}", destination.getName());
            Reporter.log("Failure screenshot captured", true);
        } catch (Exception exception) {
            LOGGER.warn("Unable to capture or attach a screenshot for test {}", result.getName(), exception);
            Reporter.log("Failure screenshot could not be captured", true);
        }
    }

    /** Builds a filesystem-safe artifact name unique across classes, methods, threads, and retries. */
    private String screenshotName(ITestResult result)
    {
        String className = result.getTestClass().getRealClass().getSimpleName();
        String methodName = result.getMethod().getMethodName();
        String rawName = className + "-" + methodName + "-" + result.getStartMillis() + "-" + Thread.currentThread().getId();
        return rawName.replaceAll("[^A-Za-z0-9._-]", "_");
    }

    /** Returns the number of final results held by a TestNG result map. */
    private int resultCount(IResultMap resultMap)
    {
        return resultMap == null ? 0 : resultMap.getAllResults().size();
    }

    /** Emits context counts to both the logger and TestNG's report output. */
    private void logContextResults(ITestContext context)
    {
        int passed = resultCount(context.getPassedTests());
        int failed = resultCount(context.getFailedTests())
                + resultCount(context.getFailedButWithinSuccessPercentageTests());
        int skipped = resultCount(context.getSkippedTests());
        Reporter.log(
                "Context " + context.getName() + ": passed=" + passed + ", failed=" + failed + ", skipped=" + skipped,
                true);
    }

    /** Writes the aggregated suite summary atomically for the post-test mailer and build guard. */
    private void writeExecutionSummary(
            String suiteName,
            String testNames,
            long startTime,
            long endTime,
            int total,
            int passed,
            int failed,
            int skipped)
    {
        File targetDirectory = new File("./target");
        File temporaryFile = new File(targetDirectory, "email-summary.properties.tmp");
        File summaryFile = new File(targetDirectory, "email-summary.properties");

        Properties summary = new Properties();
        summary.setProperty("suite.name", suiteName);
        summary.setProperty("test.name", testNames);
        summary.setProperty("start.time", Long.toString(startTime));
        summary.setProperty("end.time", Long.toString(endTime));
        summary.setProperty("total.count", Integer.toString(total));
        summary.setProperty("passed.count", Integer.toString(passed));
        summary.setProperty("failed.count", Integer.toString(failed));
        summary.setProperty("skipped.count", Integer.toString(skipped));

        try {
            Files.createDirectories(targetDirectory.toPath());
            try (java.io.OutputStream outputStream = Files.newOutputStream(temporaryFile.toPath())) {
                summary.store(outputStream, "Execution summary");
            }
            try {
                Files.move(
                        temporaryFile.toPath(),
                        summaryFile.toPath(),
                        StandardCopyOption.REPLACE_EXISTING,
                        java.nio.file.StandardCopyOption.ATOMIC_MOVE);
            } catch (java.nio.file.AtomicMoveNotSupportedException exception) {
                Files.move(temporaryFile.toPath(), summaryFile.toPath(), StandardCopyOption.REPLACE_EXISTING);
            }
            LOGGER.debug("Wrote suite execution summary to {}", summaryFile.getAbsolutePath());
        } catch (IOException exception) {
            LOGGER.error("Unable to write suite execution summary", exception);
        }
    }
}
