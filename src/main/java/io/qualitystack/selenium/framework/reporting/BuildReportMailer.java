package io.qualitystack.selenium.framework.reporting;

import java.io.File;
import java.io.FilterOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import io.qualitystack.selenium.framework.config.FrameworkConfig;

/**
 * Builds the attachment list for a completed test run and delegates delivery to the email service.
 */
public class BuildReportMailer
{
    /** Conservative default maximum size for one email attachment. */
    static final long DEFAULT_MAX_ATTACHMENT_BYTES = 10L * 1024L * 1024L;
    /** Conservative default maximum combined size for email attachments. */
    static final long DEFAULT_MAX_TOTAL_ATTACHMENT_BYTES = 18L * 1024L * 1024L;

    /** Emits report packaging progress for debugging. */
    private static final Logger LOGGER = LoggerFactory.getLogger(BuildReportMailer.class);

    /**
     * Sends the post-build email when SMTP has been enabled and a test summary exists.
     */
    public static void main(String[] args)
    {
        FrameworkConfig config = FrameworkConfig.getInstance();
        if (!config.getBoolean("smtp.enabled", false)) {
            LOGGER.info("Skipping report mailer because SMTP notifications are disabled");
            return;
        }

        File summaryFile = new File("./target/email-summary.properties");
        if (!summaryFile.exists()) {
            LOGGER.warn("Skipping report mailer because the execution summary file is missing");
            return;
        }

        BuildExecutionSummary summary = readSummary(summaryFile);
        LOGGER.info("Preparing report attachments for suite '{}' test '{}'", summary.getSuiteName(), summary.getTestName());
        List<File> attachments = new ArrayList<File>();
        long maxFileBytes = positiveLimit("smtp.attachment.max.file.bytes", DEFAULT_MAX_ATTACHMENT_BYTES);

        File testNgReport = new File("./target/surefire-reports/emailable-report.html");
        if (isCurrentTestNgReport(testNgReport, summary)) {
            attachments.add(testNgReport);
            LOGGER.debug("Including TestNG emailable report");
        } else if (testNgReport.exists()) {
            LOGGER.warn("Skipping TestNG report because it is not from the current execution");
        } else {
            LOGGER.debug("Skipping TestNG report because it was not generated");
        }

        File allureReportDirectory = new File(config.resolve("allure.report.directory", "", "./target/allure-report"));
        File zippedAllureReport = zipIfPresent(
                allureReportDirectory, new File("./target/allure-report.zip"), maxFileBytes);
        if (zippedAllureReport != null) {
            attachments.add(zippedAllureReport);
            LOGGER.debug("Including generated Allure report archive");
        }

        if (config.getBoolean("smtp.attach.raw.allure.results", false)) {
            File allureResultsDirectory = new File(config.resolve("allure.results.directory", "", "./target/allure-results"));
            File zippedAllureResults = zipIfPresent(
                    allureResultsDirectory, new File("./target/allure-results.zip"), maxFileBytes);
            if (zippedAllureResults != null) {
                attachments.add(zippedAllureResults);
                LOGGER.debug("Including raw Allure results archive");
            }
        }

        LOGGER.info("Collected {} report attachments for email delivery", Integer.valueOf(attachments.size()));
        new EmailService().sendSummary(summary, attachments);
    }

    /** Reads a positive byte limit from configuration, falling back to a conservative default. */
    private static long positiveLimit(String key, long defaultValue)
    {
        long limit = FrameworkConfig.getInstance().getLong(key, defaultValue);
        if (limit <= 0L) {
            throw new IllegalArgumentException("Configuration '" + key + "' must be greater than zero");
        }
        return limit;
    }

    /** Accepts only a regular TestNG report generated after the current execution started. */
    static boolean isCurrentTestNgReport(File report, BuildExecutionSummary summary)
    {
        return report != null
                && report.isFile()
                && summary != null
                && report.lastModified() >= summary.getStartTime();
    }

    /**
     * Reconstructs the build summary from the properties file written by the listener.
     */
    public static BuildExecutionSummary readSummary(File summaryFile)
    {
        Properties properties = new Properties();
        try (InputStream inputStream = Files.newInputStream(summaryFile.toPath())) {
            properties.load(inputStream);
        } catch (IOException exception) {
            LOGGER.error("Unable to read build execution summary", exception);
            throw new IllegalStateException("Unable to read build execution summary", exception);
        }

        return new BuildExecutionSummary(
                properties.getProperty("suite.name", ""),
                properties.getProperty("test.name", ""),
                Long.parseLong(properties.getProperty("start.time", "0")),
                Long.parseLong(properties.getProperty("end.time", "0")),
                Integer.parseInt(properties.getProperty("total.count", "0")),
                Integer.parseInt(properties.getProperty("passed.count", "0")),
                Integer.parseInt(properties.getProperty("failed.count", "0")),
                Integer.parseInt(properties.getProperty("skipped.count", "0")));
    }

    /**
     * Creates a zip archive for the provided report directory when it exists.
     */
    static File zipIfPresent(File source, File zipFile, long maxBytes)
    {
        if (source == null || !source.exists()) {
            LOGGER.debug("Skipping zip creation because source is unavailable");
            return null;
        }

        try {
            if (sourceSize(source) > maxBytes) {
                LOGGER.warn("Skipping report archive because its contents exceed the configured attachment limit");
                return null;
            }
        } catch (IOException exception) {
            LOGGER.warn("Skipping report archive because its contents could not be safely inspected");
            return null;
        }

        try (OutputStream fileOutputStream = Files.newOutputStream(
                zipFile.toPath(),
                StandardOpenOption.CREATE,
                StandardOpenOption.TRUNCATE_EXISTING);
             OutputStream boundedOutputStream = new BoundedOutputStream(fileOutputStream, maxBytes);
             ZipOutputStream zipOutputStream = new ZipOutputStream(boundedOutputStream)) {
            zip(source, source.getName(), zipOutputStream);
            LOGGER.info("Created archive {}", zipFile.getName());
            return zipFile;
        } catch (IOException exception) {
            deleteQuietly(zipFile);
            LOGGER.warn("Skipping report archive because it could not be created within the configured limit");
            return null;
        }
    }

    /** Measures regular files without following symbolic links, stopping once the limit is exceeded. */
    private static long sourceSize(File source) throws IOException
    {
        if (Files.isSymbolicLink(source.toPath())) {
            throw new IOException("Symbolic links are not included in report archives");
        }
        if (source.isFile()) {
            return Files.size(source.toPath());
        }

        File[] children = source.listFiles();
        if (children == null) {
            throw new IOException("Unable to inspect report directory");
        }
        long size = 0L;
        for (File child : children) {
            long childSize = sourceSize(child);
            if (Long.MAX_VALUE - size < childSize) {
                return Long.MAX_VALUE;
            }
            size += childSize;
        }
        return size;
    }

    /** Removes incomplete archives without exposing local paths in diagnostics. */
    private static void deleteQuietly(File file)
    {
        try {
            Files.deleteIfExists(file.toPath());
        } catch (IOException exception) {
            LOGGER.debug("Unable to remove incomplete report archive");
        }
    }

    /** Stops ZIP generation once the archive itself exceeds its configured byte limit. */
    private static final class BoundedOutputStream extends FilterOutputStream
    {
        private final long maxBytes;
        private long bytesWritten;

        private BoundedOutputStream(OutputStream outputStream, long maxBytes)
        {
            super(outputStream);
            this.maxBytes = maxBytes;
        }

        @Override
        public void write(int value) throws IOException
        {
            ensureCapacity(1);
            out.write(value);
            bytesWritten++;
        }

        @Override
        public void write(byte[] bytes, int offset, int length) throws IOException
        {
            ensureCapacity(length);
            out.write(bytes, offset, length);
            bytesWritten += length;
        }

        private void ensureCapacity(int length) throws IOException
        {
            if (length < 0 || bytesWritten > maxBytes - length) {
                throw new IOException("Report archive exceeds the configured attachment limit");
            }
        }
    }

    /**
     * Recursively writes a file or directory into the supplied zip output stream.
     */
    private static void zip(File source, String entryName, ZipOutputStream zipOutputStream) throws IOException
    {
        if (source.isDirectory()) {
            File[] children = source.listFiles();
            if (children == null || children.length == 0) {
                zipOutputStream.putNextEntry(new ZipEntry(entryName + "/"));
                zipOutputStream.closeEntry();
                return;
            }

            for (File child : children) {
                zip(child, entryName + "/" + child.getName(), zipOutputStream);
            }
            return;
        }

        zipOutputStream.putNextEntry(new ZipEntry(entryName));
        Files.copy(source.toPath(), zipOutputStream);
        zipOutputStream.closeEntry();
    }
}
