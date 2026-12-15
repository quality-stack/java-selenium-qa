# java-selenium-qa

Reusable Java Selenium/TestNG framework with centralized configuration, Maven-managed dependencies, and browser setup that is no longer tied to one machine.

## Current framework highlights

- Uses Maven-managed dependencies only for the active build; the legacy `jarfiles/` bundle is no longer part of the runtime classpath.
- Packages reusable framework classes in the `java-selenium-qa` JAR; RoundTrip pages and workflows are test examples and are not part of that artifact.
- Centralizes framework settings in `src/test/resources/framework.properties`.
- Supports configuration overrides through TestNG parameters, Java system properties, environment variables, or the properties file.
- The RoundTrip test example uses data-driven TestNG flows instead of brittle magic-number or signature-heavy test methods.
- Keeps its authenticated test base with the RoundTrip example rather than packaging it as framework code.
- Uses explicit-wait based page interactions in the active page-object layer for more stable browser automation.
- Adds Allure reporting with TestNG integration and screenshot attachments on failure.
- Adds automatic browser-driver management, so local ChromeDriver binaries are not required by default.
- Uses SLF4J for framework logging; a Log4j2 backend is optional so consuming projects can choose their logging setup.
- Requires JDK 17 to build; compiled classes continue targeting Java 8.

## Source layout

- `src/main/java/io/qualitystack/selenium/framework` contains reusable browser, configuration, data, listener, page, and reporting support included in the JAR.
- `src/test/java/io/qualitystack/selenium/apps/rideroundtrip` contains the RoundTrip example pages, workflows, and scenario tests; these are excluded from the JAR.
- `src/test/java/io/qualitystack/selenium/apps/leapwork/retail` contains the opt-in Leap & Leash retail demo pages, workflows, and scenario tests; these are excluded from the JAR.
- App-specific examples stay under test sources; separately distributed app examples can use their own Maven modules.
- Framework tests mirror their corresponding framework packages under `src/test/java`.
- `framework.properties` and `log4j2.xml` under test resources configure this repository's tests and are not bundled. Consuming projects provide their own configuration and logging backend.

## Reuse from another Maven project

The framework artifact coordinates are `io.qualitystack:java-selenium-qa:<release-version>`. Add the GitHub Packages repository and dependency to a consuming project's POM:

```xml
<repositories>
  <repository>
    <id>github</id>
    <url>https://maven.pkg.github.com/quality-stack/java-selenium-qa</url>
  </repository>
</repositories>

<dependencies>
  <dependency>
    <groupId>io.qualitystack</groupId>
    <artifactId>java-selenium-qa</artifactId>
    <version>RELEASE_VERSION</version>
  </dependency>
</dependencies>
```

For local GitHub Packages access, create a classic GitHub token with `read:packages` and set it in `GITHUB_PACKAGES_TOKEN`. Add this server entry to your user-level Maven `settings.xml` (never commit the token):

```xml
<settings>
  <servers>
    <server>
      <id>github</id>
      <username>YOUR_GITHUB_USERNAME</username>
      <password>${env.GITHUB_PACKAGES_TOKEN}</password>
    </server>
  </servers>
</settings>
```

Repository consumers can also be granted package access and use their workflow token.

To publish a release, set the POM version to a non-SNAPSHOT release such as `0.1.0`, commit and push that version, then push the matching tag `v0.1.0`. The `Publish Framework` workflow runs the framework-only suite and deploys the JAR to GitHub Packages only when the tag matches the POM version. GitHub Actions uses its repository-scoped `GITHUB_TOKEN` with `packages: write`; no personal publishing token is needed.

## Default execution

The default suite runs the public RedBus search flow and framework utility tests:

```bash
mvn test
```

Run the full suite explicitly:

```bash
mvn -B "-Dsurefire.suiteXmlFile=src/test/resources/suites/testng-suite.xml" test
```

On Windows, the same regression suite can be launched with `scripts/run-regression-tests.bat`.

Allure result files are written to `target/allure-results`.

Local `mvn test` runs do not automatically trigger the CI reporting/email pipeline.

Run only framework utility and reliability tests, without launching the live RedBus flow:

```bash
mvn -B "-Dsurefire.suiteXmlFile=src/test/resources/suites/testng-framework-suite.xml" test
```

The Leap & Leash retail demo suite is opt-in and runs against a public external site. It is not part of the default suite or framework-health CI job. Run it explicitly when the demo is available:

```bash
mvn -B "-Dsurefire.suiteXmlFile=src/test/resources/suites/testng-leapwork-retail-suite.xml" test
```

## Build quality gates

The Maven build now enforces a small quality baseline during `validate`:

- `maven-enforcer-plugin` checks the Maven and Java runtime versions
- `spotless-maven-plugin` checks basic formatting for Java, Maven, workflow, and resource files

Useful commands:

```bash
mvn validate
mvn spotless:check
mvn spotless:apply
```

## Viewing Allure reports

Generate the HTML report:

```bash
mvn allure:report
```

Open the generated report locally:

```bash
mvn allure:serve
```

## CI reporting and email notifications

The repository includes a CI-only reporting path that can send an SMTP summary email after test execution. In CI, the listener writes the execution summary, Maven generates the Allure report, the mailer sends the email with configured artifacts attached, and then a build guard fails the Maven run if there were test failures.

To run that path explicitly outside CI, use:

```bash
mvn test -Pci-reporting
```

Set these values in `src/test/resources/framework.properties` or pass them as system properties:

- `smtp.enabled=true`
- `smtp.host`
- `smtp.port`
- `smtp.username`
- `smtp.password`
- `smtp.from`
- `smtp.to`

Optional values:

- `smtp.cc`
- `smtp.auth`
- `smtp.starttls`
- `smtp.ssl`
- `smtp.subject.prefix`
- `smtp.attachment.max.file.bytes` (default: 10485760, 10 MiB)
- `smtp.attachment.max.total.bytes` (default: 18874368, 18 MiB)

Example:

```bash
mvn test -Pci-reporting -Dsmtp.enabled=true -Dsmtp.host=smtp.gmail.com -Dsmtp.port=587 -Dsmtp.username=your-user@gmail.com -Dsmtp.password=your-app-password -Dsmtp.from=your-user@gmail.com -Dsmtp.to=qa-team@example.com,dev-team@example.com
```

By default the email includes:

- suite and test names
- start and finish times
- passed, failed, skipped, and total counts
- the TestNG `emailable-report.html` as an attachment when available
- a zipped generated Allure report artifact

Optional artifact behavior:

- `smtp.attach.raw.allure.results=true` adds the raw `allure-results.zip` attachment
- if this flag is omitted or set to `false`, raw Allure results are not emailed
- report archives whose source or ZIP size exceeds the per-file limit are skipped; the email service also skips attachments that exceed the per-file or combined limits

If tests fail, the email step still runs first and the Maven build fails afterward so CI still gets the correct failed status.

## CI and package workflows

The repository includes these GitHub Actions workflows:

- `Framework Health`
  - runs the framework-only suite and Maven verification without relying on app-specific credentials
  - checks that the generated JAR contains framework classes and excludes app-specific classes
- `Dependency Scan`
  - runs OWASP Dependency-Check against Maven dependencies
  - publishes HTML, JSON, and SARIF reports as workflow artifacts
  - uploads SARIF results to GitHub code scanning
- `Publish Framework`
  - runs only for `v*` tags on commits contained in `main`
  - verifies the framework-only suite and publishes a matching non-SNAPSHOT JAR version to GitHub Packages

## Running with custom configuration

You can override any value with Java system properties:

```bash
mvn test -Dapp.url=https://example.com -Dbrowser=firefox -Dbus.source=Pune -Dbus.destination=Mumbai
```

For app-specific flows like login, patient search, and trip booking, set the relevant values in `src/test/resources/framework.properties` or pass them with `-D...`.

## Key configuration values

- `browser`
- `session.type`
- `app.url`
- `app.username`
- `app.password`
- `app.expectedTitle`
- `invalid.username`
- `invalid.password`
- `patients.valid.name`
- `patients.invalid.name`
- `trip.patient.name`
- `trip.type`
- `trip.repeats`
- `trip.transport.type`
- `bus.source`
- `bus.destination`

## Notes

- Browser drivers are auto-managed by default using WebDriverManager, which resolves a compatible driver version at runtime.
- SLF4J now routes to Log4j2 through the Maven dependency graph, so new logging code can use the SLF4J API directly.
- Framework logs are intentionally written to help debugging without logging passwords, SMTP secrets, or raw report contents.
- If you want to force a specific local binary instead, set `driver.chrome.path`, `driver.edge.path`, `driver.firefox.path`, or `driver.ie.path`.
- You can disable auto-management with `driver.auto.manage=false`.
- The active Eclipse classpath no longer depends on the deleted `jarfiles/` folder.
- If required app-specific values are missing, those tests are skipped instead of failing for configuration reasons.
