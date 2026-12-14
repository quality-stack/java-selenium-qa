package io.qualitystack.selenium.framework.reporting;

import java.io.File;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Properties;
import java.util.zip.ZipFile;

import javax.mail.internet.MimeMultipart;

import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

/** Covers attachment bounds and failure enforcement in the CI reporting path. */
public class ReportingHardeningTest
{
    private Path firstAttachment;
    private Path secondAttachment;
    private Path reportDirectory;
    private Path zipPath;
    private String previousMaxFileBytes;
    private String previousMaxTotalBytes;
    private String previousSmtpEnabled;
    private String previousSmtpTo;

    /** Creates isolated report fixtures and sets small limits for deterministic checks. */
    @BeforeMethod
    public void createFixtures() throws Exception
    {
        previousMaxFileBytes = System.getProperty("smtp.attachment.max.file.bytes");
        previousMaxTotalBytes = System.getProperty("smtp.attachment.max.total.bytes");
        previousSmtpEnabled = System.getProperty("smtp.enabled");
        previousSmtpTo = System.getProperty("smtp.to");
        firstAttachment = Files.createTempFile("report-first", ".bin");
        secondAttachment = Files.createTempFile("report-second", ".bin");
        Files.write(firstAttachment, new byte[] {1, 2, 3});
        Files.write(secondAttachment, new byte[] {4, 5, 6});
        reportDirectory = Files.createTempDirectory("report-archive");
        Files.write(reportDirectory.resolve("report.bin"), new byte[32]);
        zipPath = Files.createTempFile("report-archive", ".zip");
        System.setProperty("smtp.attachment.max.file.bytes", "4");
        System.setProperty("smtp.attachment.max.total.bytes", "5");
    }

    /** Removes temporary files and restores external SMTP settings after each test. */
    @AfterMethod(alwaysRun = true)
    public void removeFixtures() throws Exception
    {
        restoreProperty("smtp.attachment.max.file.bytes", previousMaxFileBytes);
        restoreProperty("smtp.attachment.max.total.bytes", previousMaxTotalBytes);
        restoreProperty("smtp.enabled", previousSmtpEnabled);
        restoreProperty("smtp.to", previousSmtpTo);
        Files.deleteIfExists(firstAttachment);
        Files.deleteIfExists(secondAttachment);
        Files.deleteIfExists(reportDirectory.resolve("report.bin"));
        Files.deleteIfExists(reportDirectory);
        Files.deleteIfExists(zipPath);
    }

    /** Restores a system property to its pre-test value. */
    private void restoreProperty(String key, String value)
    {
        if (value == null) {
            System.clearProperty(key);
        } else {
            System.setProperty(key, value);
        }
    }

    /** Enforces both per-file and combined limits before MIME attachments are added. */
    @Test
    public void skipsAttachmentsOverConfiguredLimits() throws Exception
    {
        MimeMultipart multipart = new MimeMultipart();
        int attachedCount = new EmailService().addAttachments(
                multipart, Arrays.asList(firstAttachment.toFile(), secondAttachment.toFile()));

        Assert.assertEquals(attachedCount, 1);
        Assert.assertEquals(multipart.getCount(), 1);
    }

    /** Renders suite and test names as text rather than interpreting embedded HTML markup. */
    @Test
    public void escapesSuiteAndTestNamesInHtmlSummary() throws Exception
    {
        BuildExecutionSummary summary = new BuildExecutionSummary(
                "<b>suite</b> & details", "case \"one\" and 'two' <script>alert(1)</script>", 1L, 2L, 0, 0, 0, 0);

        String html = (String) new EmailService().buildHtmlSummary(summary).getContent();

        Assert.assertTrue(html.contains("&lt;b&gt;suite&lt;/b&gt; &amp; details"));
        Assert.assertTrue(html.contains("case &quot;one&quot; and &#39;two&#39; &lt;script&gt;alert(1)&lt;/script&gt;"));
        Assert.assertFalse(html.contains("<b>suite</b>"));
        Assert.assertFalse(html.contains("<script>"));
    }

    /** Does not leave an archive behind when report contents exceed the configured file limit. */
    @Test
    public void skipsOversizedReportArchive()
    {
        try {
            Files.deleteIfExists(zipPath);
        } catch (Exception exception) {
            Assert.fail("Unable to prepare the archive test", exception);
        }
        Assert.assertNull(BuildReportMailer.zipIfPresent(reportDirectory.toFile(), zipPath.toFile(), 32L));
        Assert.assertFalse(Files.exists(zipPath));
    }

    /** Creates a valid archive without writing empty directory entries. */
    @Test
    public void skipsEmptyDirectoriesInReportArchive() throws Exception
    {
        Path emptyReport = Files.createTempDirectory("empty-report-archive");
        Path emptySubdirectory = Files.createDirectory(emptyReport.resolve("empty"));
        Path emptyArchive = Files.createTempFile("empty-report-archive", ".zip");
        try {
            File archive = BuildReportMailer.zipIfPresent(emptyReport.toFile(), emptyArchive.toFile(), 1024L);

            Assert.assertNotNull(archive);
            try (ZipFile zipFile = new ZipFile(archive)) {
                Assert.assertFalse(zipFile.entries().hasMoreElements());
            }
        } finally {
            Files.deleteIfExists(emptyArchive);
            Files.deleteIfExists(emptySubdirectory);
            Files.deleteIfExists(emptyReport);
        }
    }

    /** Rejects a leftover emailable report whose timestamp predates the current test run. */
    @Test
    public void skipsStaleTestNgReport() throws Exception
    {
        Path staleReport = Files.createTempFile("stale-testng-report", ".html");
        try {
            long staleTimestamp = System.currentTimeMillis() - 60_000L;
            Files.setLastModifiedTime(staleReport, java.nio.file.attribute.FileTime.fromMillis(staleTimestamp));
            BuildExecutionSummary currentSummary = new BuildExecutionSummary(
                    "suite", "test", staleTimestamp + 30_000L, System.currentTimeMillis(), 0, 0, 0, 0);

            Assert.assertFalse(BuildReportMailer.isCurrentTestNgReport(staleReport.toFile(), currentSummary));
        } finally {
            Files.deleteIfExists(staleReport);
        }
    }

    /** Does not expose a malformed recipient in the configuration error. */
    @Test
    public void invalidRecipientIsNotIncludedInError()
    {
        String sensitiveRecipient = "recipient-value-that-must-not-leak";
        System.setProperty("smtp.enabled", "true");
        System.setProperty("smtp.to", sensitiveRecipient);
        try {
            new EmailService().sendSummary(
                    new BuildExecutionSummary("suite", "test", 1L, 2L, 0, 0, 0, 0),
                    Arrays.<File>asList());
            Assert.fail("Expected invalid recipient configuration to be rejected");
        } catch (IllegalArgumentException exception) {
            Assert.assertFalse(exception.getMessage().contains(sensitiveRecipient));
        }
    }

    /** Keeps the build failure guard active when email notifications are disabled. */
    @Test
    public void failedBuildIsRejectedWhenSmtpIsDisabled() throws Exception
    {
        System.setProperty("smtp.enabled", "false");
        Path summaryPath = Files.createTempFile("failed-build-summary", ".properties");
        try {
            Properties summary = new Properties();
            summary.setProperty("suite.name", "suite");
            summary.setProperty("test.name", "test");
            summary.setProperty("start.time", "1");
            summary.setProperty("end.time", "2");
            summary.setProperty("total.count", "1");
            summary.setProperty("passed.count", "0");
            summary.setProperty("failed.count", "1");
            summary.setProperty("skipped.count", "0");
            try (OutputStream outputStream = Files.newOutputStream(summaryPath)) {
                summary.store(outputStream, "test summary");
            }

            try {
                BuildFailureGuard.enforceBuildResult(summaryPath.toFile());
                Assert.fail("Expected the build failure guard to reject a failed test run");
            } catch (IllegalStateException exception) {
                Assert.assertTrue(exception.getMessage().contains("failures"));
            }
        } finally {
            Files.deleteIfExists(summaryPath);
        }
    }
}
