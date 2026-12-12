# agenticAutomation

A Java browser automation starter framework built with Playwright and JUnit 5.

## Requirements

- Java 17 or newer
- Maven 3.8 or newer

## Setup

This repository includes a small Node.js Playwright Test project solely to support
VS Code's Playwright **Record new** feature. Install its dependencies and browsers:

```powershell
npm install
npx playwright install
```

In the VS Code Testing view, refresh the Playwright tests and choose **Record new**.
The starter recording is `recordings/recording.spec.ts`; save additional recordings
under `recordings/`. The recording project is separate from the Java/Maven test suite.

Install the Java Playwright browser binaries once for running Java tests:

```powershell
mvn exec:java "-Dexec.mainClass=com.microsoft.playwright.CLI" "-Dexec.args=install" "-Dexec.classpathScope=test"
```

## Run the smoke test

Set the application URL and run the test:

```powershell
$env:BASE_URL = "https://example.com"
mvn test
```

Configuration can also be supplied as Maven system properties:

```powershell
mvn test "-DbaseUrl=https://example.com" "-Dbrowser=chromium" "-Dheadless=false"
```

## Turn a Playwright recording into a Java scenario

In VS Code, select **Recorded Test Generator** from the agent dropdown to have the
workspace agent inspect a recording and generate a Java scenario. The agent profile
is in `.github/agents/recorded-test-generator.agent.md`.

1. In VS Code, open the Testing view, select the Playwright tab, and choose **Record new**.
2. Save the generated Playwright `.spec.ts` file in the project (for example, under `recordings/`).
3. Generate a Java/JUnit test from the recording:

```powershell
mvn compile exec:java "-Dexec.mainClass=com.agenticautomation.agent.RecordedTestGenerator" "-Dexec.args=recordings/login.spec.ts src/test/java/com/agenticautomation/tests/RecordedLoginTest.java com.agenticautomation.tests"
```

4. Review the generated test, add scenario-specific assertions if needed, and run it:

```powershell
mvn test "-Dtest=RecordedLoginTest"
```

The generator translates recorded `goto` steps, common Playwright locators (`getByRole`,
`getByText`, `getByLabel`, `getByPlaceholder`, `getByTestId`, and `locator`), and
`click`, `fill`, `check`, `uncheck`, `hover`, `press`, and `selectOption` actions.
It reports unsupported syntax instead of silently omitting recorded steps. The
generated test uses the browser configuration described above and can be edited
like any other Java test. This is a deterministic translator; it does not infer
additional steps that were not present in the recording.

## CRUD dashboard scenarios

The Gherkin scenarios for the QA Practice CRUD dashboard are in
`src/test/resources/features/crud-dashboard.feature`. They cover the initial
inventory, create and validation, edit and summary calculations, delete confirmation,
save progress and failure, unsaved changes, search/filter, and reload reset. These
are executable Cucumber scenarios with Java step definitions and Playwright browser
hooks. Scenario-specific bindings are grouped into separate Java step-definition
classes; shared navigation, summary, and common product actions live in
`SharedDashboardSteps`. The Cucumber JUnit 4 runner exposes feature and scenario
nodes to VS Code's Java Test Runner, nested beneath the runner class. Refresh the
Java test tree after changing the runner or dependencies. Run them with:

```powershell
mvn test "-Dtest=CrudDashboardCucumberTest"
```

By default, the scenarios target `https://www.qapractice.com/practice-crud-dashboard`.
Set `BASE_URL` or `-DbaseUrl` to run against another compatible instance. Each
scenario gets a fresh browser page, which restores the dashboard's in-memory seed data.
Install Playwright browser binaries as described in Setup before the first run.

Supported browsers are `chromium`, `firefox`, and `webkit`. The browser defaults to
headed Chromium, so Java and Cucumber tests open a visible browser window. Override
the browser with `-Dbrowser=firefox` or `-Dbrowser=webkit` (or `BROWSER`), and use
`-Dheadless=true` (or `HEADLESS=true`) for headless execution. The `browser`,
`headless`, and `baseUrl` system properties take precedence over their corresponding
environment variables.

## Project structure

```text
src/test/java/com/agenticautomation/
├── config/FrameworkConfig.java
├── core/BaseTest.java
└── tests/SmokeTest.java
src/main/java/com/agenticautomation/agent/
└── RecordedTestGenerator.java
```

Add test classes under `tests`, extend `BaseTest` to use its `page` field, and add
application-specific page objects as the project grows.
