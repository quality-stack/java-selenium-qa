package io.qualitystack.selenium.framework.listener;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.concurrent.ConcurrentHashMap;

import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.IExecutionListener;
import org.testng.IResultMap;
import org.testng.ISuite;
import org.testng.ISuiteListener;
import org.testng.ISuiteResult;
import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;
import org.testng.Reporter;

import io.qameta.allure.Allure;
import io.qualitystack.selenium.framework.browser.BaseLibrary;
import io.qualitystack.selenium.framework.reporting.BuildExecutionSummary;
import io.qualitystack.selenium.framework.reporting.BuildReportMailer;

/** TestNG listener for execution logging, failure screenshots, and suite-level summaries. */
public class TestNGListener implements ITestListener, ISuiteListener, IExecutionListener
{
    /** Emits suite and screenshot events for debugging. */
    private static final Logger LOGGER = LoggerFactory.getLogger(TestNGListener.class);
    /** Serializes read/merge/write operations for suites finishing in parallel. */
    private static final Object SUMMARY_LOCK = new Object();
    /** Records start times independently for concurrently running suites. */
    private final Map<ISuite, Long> suiteStartTimes = new ConcurrentHashMap<ISuite, Long>();

    /** Clears a previous run's summary before any suite can begin writing results. */
    @Override
    public void onExecutionStart()
    {
        synchronized (SUMMARY_LOCK) {
            File summaryFile = summaryFile();
            File temporaryFile = temporarySummaryFile();
            try {
                Files.deleteIfExists(temporaryFile.toPath());
                Files.deleteIfExists(summaryFile.toPath());
            } catch (IOException exception) {
                throw new IllegalStateException("Unable to initialize the execution summary", exception);
            }
        }
    }

    /** No post-processing is needed after all suite callbacks have persisted their summaries. */
    @Override
    public void onExecutionFinish()
    {
        LOGGER.debug("TestNG execution finished");
    }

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
        Long recordedStartTime = suiteStartTimes.remove(suite);
        long startTime = recordedStartTime == null ? System.currentTimeMillis() : recordedStartTime.longValue();
        long endTime = System.currentTimeMillis();
        BuildExecutionSummary summary = summarizeSuite(suite, startTime, endTime);

        LOGGER.info(
                "Suite finished: {} passed={} failed={} skipped={} total={}",
                suite.getName(),
                Integer.valueOf(summary.getPassedCount()),
                Integer.valueOf(summary.getFailedCount()),
                Integer.valueOf(summary.getSkippedCount()),
                Integer.valueOf(summary.getTotalCount()));
        Reporter.log("Suite execution ended at " + new Date(endTime), true);
        try {
            writeExecutionSummary(summaryFile(), summary);
        } catch (IOException exception) {
            LOGGER.error("Unable to persist the aggregated execution summary", exception);
            throw new IllegalStateException("Unable to persist the aggregated execution summary");
        }
    }

    /** Aggregates final TestNG result maps across every test context in a suite. */
    static BuildExecutionSummary summarizeSuite(ISuite suite, long startTime, long endTime)
    {
        List<TestContextSummary> contexts = new ArrayList<TestContextSummary>();

        for (ISuiteResult suiteResult : suite.getResults().values()) {
            ITestContext context = suiteResult.getTestContext();
            contexts.add(new TestContextSummary(
                    context.getName(),
                    resultCount(context.getPassedTests()),
                    resultCount(context.getFailedTests()),
                    resultCount(context.getFailedButWithinSuccessPercentageTests()),
                    resultCount(context.getFailedConfigurations()),
                    resultCount(context.getSkippedTests())));
        }

        return summarizeContexts(suite.getName(), contexts, startTime, endTime);
    }

    /** Aggregates context snapshots, including failed setup/teardown configuration methods. */
    static BuildExecutionSummary summarizeContexts(
            String suiteName, List<TestContextSummary> contexts, long startTime, long endTime)
    {
        int passed = 0;
        int failed = 0;
        int skipped = 0;
        StringBuilder testNames = new StringBuilder();
        for (TestContextSummary context : contexts) {
            passed = addResultCounts(passed, context.passedCount);
            failed = addResultCounts(failed, context.failedTestCount);
            failed = addResultCounts(failed, context.failedWithinPercentageCount);
            failed = addResultCounts(failed, context.failedConfigurationCount);
            skipped = addResultCounts(skipped, context.skippedCount);
            if (testNames.length() > 0) {
                testNames.append(", ");
            }
            testNames.append(context.name);
        }
        int total = addResultCounts(addResultCounts(passed, failed), skipped);
        return new BuildExecutionSummary(
                suiteName, testNames.toString(), startTime, endTime, total, passed, failed, skipped);
    }

    /** Holds the count snapshot for one TestNG test context. */
    static final class TestContextSummary
    {
        private final String name;
        private final int passedCount;
        private final int failedTestCount;
        private final int failedWithinPercentageCount;
        private final int failedConfigurationCount;
        private final int skippedCount;

        TestContextSummary(
                String name,
                int passedCount,
                int failedTestCount,
                int failedWithinPercentageCount,
                int failedConfigurationCount,
                int skippedCount)
        {
            this.name = name;
            this.passedCount = passedCount;
            this.failedTestCount = failedTestCount;
            this.failedWithinPercentageCount = failedWithinPercentageCount;
            this.failedConfigurationCount = failedConfigurationCount;
            this.skippedCount = skippedCount;
        }
    }

    /** Adds TestNG map sizes while rejecting impossible count overflow. */
    private static int addResultCounts(int first, int second)
    {
        try {
            return Math.addExact(first, second);
        } catch (ArithmeticException exception) {
            throw new IllegalStateException("TestNG result count exceeds the supported range");
        }
    }

    /** Logs the final result counts for a TestNG test context. */
    @Override
    public void onFinish(ITestContext context)
    {
        int failed = addResultCounts(
                resultCount(context.getFailedTests()),
                resultCount(context.getFailedButWithinSuccessPercentageTests()));
        failed = addResultCounts(failed, resultCount(context.getFailedConfigurations()));
        LOGGER.info(
                "Test context finished: {} passed={} failed={} skipped={}",
                context.getName(),
                Integer.valueOf(resultCount(context.getPassedTests())),
                Integer.valueOf(failed),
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
        attachFailureScreenshot(result, BaseLibrary.getDriver());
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
    void attachFailureScreenshot(ITestResult result, WebDriver driver)
    {
        try {
            if (!(driver instanceof TakesScreenshot)) {
                LOGGER.debug("Skipping screenshot capture because the active driver does not support screenshots");
                return;
            }

            String screenshotName = screenshotName(result);
            File source = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
            File screenshotDirectory = new File("./screenshots");
            Files.createDirectories(screenshotDirectory.toPath());
            File destination = new File(screenshotDirectory, screenshotName + ".png");
            Files.copy(source.toPath(), destination.toPath(), StandardCopyOption.REPLACE_EXISTING);
            try (InputStream screenshotStream = Files.newInputStream(destination.toPath())) {
                Allure.addAttachment(screenshotName, "image/png", screenshotStream, ".png");
            }
            LOGGER.info("Stored failure screenshot as {}", destination.getName());
            Reporter.log("Failure screenshot captured", true);
        } catch (Throwable screenshotFailure) {
            rethrowFatalFailure(screenshotFailure);
            reportScreenshotFailure(screenshotFailure);
        }
    }

    /** Reports screenshot problems without allowing diagnostics to replace the original test failure. */
    private void reportScreenshotFailure(Throwable screenshotFailure)
    {
        try {
            LOGGER.warn("Failure screenshot capture failed ({})", screenshotFailure.getClass().getSimpleName());
        } catch (Throwable loggingFailure) {
            rethrowFatalFailure(loggingFailure);
            // Logging is best-effort here too; preserving the original test result is more important.
        }

        try {
            Reporter.log("Failure screenshot could not be captured", true);
        } catch (Throwable reportingFailure) {
            rethrowFatalFailure(reportingFailure);
            // A reporting failure must not obscure the already-recorded test failure.
        }
    }

    /** Rethrows process-fatal failures while allowing ordinary screenshot errors to be ignored. */
    private void rethrowFatalFailure(Throwable failure)
    {
        if (failure instanceof VirtualMachineError || "java.lang.ThreadDeath".equals(failure.getClass().getName())) {
            throw (Error) failure;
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
    private static int resultCount(IResultMap resultMap)
    {
        return resultMap == null ? 0 : resultMap.getAllResults().size();
    }

    /** Writes the aggregated suite summary atomically for the post-test mailer and build guard. */
    static void writeExecutionSummary(File summaryFile, BuildExecutionSummary currentSummary) throws IOException
    {
        synchronized (SUMMARY_LOCK) {
            BuildExecutionSummary existingSummary = summaryFile.exists()
                    ? BuildReportMailer.readSummary(summaryFile)
                    : null;
            BuildExecutionSummary combinedSummary = BuildExecutionSummary.combine(existingSummary, currentSummary);
            File targetDirectory = summaryFile.getAbsoluteFile().getParentFile();
            File temporaryFile = new File(targetDirectory, summaryFile.getName() + ".tmp");
            Properties summary = new Properties();
            summary.setProperty("suite.name", combinedSummary.getSuiteName());
            summary.setProperty("test.name", combinedSummary.getTestName());
            summary.setProperty("start.time", Long.toString(combinedSummary.getStartTime()));
            summary.setProperty("end.time", Long.toString(combinedSummary.getEndTime()));
            summary.setProperty("total.count", Integer.toString(combinedSummary.getTotalCount()));
            summary.setProperty("passed.count", Integer.toString(combinedSummary.getPassedCount()));
            summary.setProperty("failed.count", Integer.toString(combinedSummary.getFailedCount()));
            summary.setProperty("skipped.count", Integer.toString(combinedSummary.getSkippedCount()));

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
            LOGGER.debug("Updated aggregated execution summary for {} suite(s)", combinedSummary.getSuiteName());
        }
    }

    /** Returns the stable summary path consumed by the report mailer and build guard. */
    private static File summaryFile()
    {
        return new File("./target/email-summary.properties");
    }

    /** Returns the temporary summary path removed before a new TestNG execution. */
    private static File temporarySummaryFile()
    {
        return new File("./target/email-summary.properties.tmp");
    }
}
