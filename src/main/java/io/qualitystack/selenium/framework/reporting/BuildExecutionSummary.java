package io.qualitystack.selenium.framework.reporting;

/**
 * Immutable aggregate of one or more TestNG suites used for email and build enforcement.
 */
public class BuildExecutionSummary
{
    /** Names of the TestNG suites included in this summary. */
    private final String suiteName;
    /** Names of the TestNG test blocks included in this summary. */
    private final String testName;
    /** Suite start timestamp in epoch milliseconds. */
    private final long startTime;
    /** Suite end timestamp in epoch milliseconds. */
    private final long endTime;
    /** Total executed test count. */
    private final int totalCount;
    /** Number of tests that passed. */
    private final int passedCount;
    /** Number of tests that failed. */
    private final int failedCount;
    /** Number of tests that were skipped. */
    private final int skippedCount;

    /**
     * Creates a summary object from the collected suite counters.
     */
    public BuildExecutionSummary(
            String suiteName,
            String testName,
            long startTime,
            long endTime,
            int totalCount,
            int passedCount,
            int failedCount,
            int skippedCount)
    {
        if (passedCount < 0 || failedCount < 0 || skippedCount < 0) {
            throw new IllegalArgumentException("Execution summary counts cannot be negative");
        }
        int calculatedTotal;
        try {
            calculatedTotal = Math.addExact(Math.addExact(passedCount, failedCount), skippedCount);
        } catch (ArithmeticException exception) {
            throw new IllegalArgumentException("Execution summary counts exceed the supported range");
        }
        if (totalCount != calculatedTotal) {
            throw new IllegalArgumentException("Execution summary total must equal passed, failed, and skipped counts");
        }

        this.suiteName = suiteName;
        this.testName = testName;
        this.startTime = startTime;
        this.endTime = endTime;
        this.totalCount = totalCount;
        this.passedCount = passedCount;
        this.failedCount = failedCount;
        this.skippedCount = skippedCount;
    }

    /** Combines results from independent TestNG suites without losing any suite's failures. */
    public static BuildExecutionSummary combine(BuildExecutionSummary first, BuildExecutionSummary second)
    {
        if (first == null) {
            return second;
        }
        if (second == null) {
            return first;
        }

        int passed = addCounts(first.passedCount, second.passedCount);
        int failed = addCounts(first.failedCount, second.failedCount);
        int skipped = addCounts(first.skippedCount, second.skippedCount);
        int total = addCounts(first.totalCount, second.totalCount);
        return new BuildExecutionSummary(
                combineNames(first.suiteName, second.suiteName),
                combineNames(first.testName, second.testName),
                Math.min(first.startTime, second.startTime),
                Math.max(first.endTime, second.endTime),
                total,
                passed,
                failed,
                skipped);
    }

    /** Adds nonnegative result counts while failing clearly instead of wrapping on overflow. */
    private static int addCounts(int first, int second)
    {
        try {
            return Math.addExact(first, second);
        } catch (ArithmeticException exception) {
            throw new IllegalArgumentException("Combined execution summary counts exceed the supported range");
        }
    }

    /** Joins labels from separate suites without introducing empty values. */
    private static String combineNames(String first, String second)
    {
        if (first == null || first.isEmpty()) {
            return second == null ? "" : second;
        }
        if (second == null || second.isEmpty()) {
            return first;
        }
        return first + ", " + second;
    }

    /**
     * Returns the executed suite name.
     */
    public String getSuiteName()
    {
        return suiteName;
    }

    /**
     * Returns the executed TestNG test block name.
     */
    public String getTestName()
    {
        return testName;
    }

    /**
     * Returns the suite start time in epoch milliseconds.
     */
    public long getStartTime()
    {
        return startTime;
    }

    /**
     * Returns the suite end time in epoch milliseconds.
     */
    public long getEndTime()
    {
        return endTime;
    }

    /**
     * Returns the total number of executed tests.
     */
    public int getTotalCount()
    {
        return totalCount;
    }

    /**
     * Returns the number of passed tests.
     */
    public int getPassedCount()
    {
        return passedCount;
    }

    /**
     * Returns the number of failed tests.
     */
    public int getFailedCount()
    {
        return failedCount;
    }

    /**
     * Returns the number of skipped tests.
     */
    public int getSkippedCount()
    {
        return skippedCount;
    }
}
