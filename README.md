# Self-Healing & AI-Augmented Playwright Framework for ICICI Pru AMC

A comprehensive QA automation framework built on Playwright and Java 17, featuring intelligent element detection, session management, and failure diagnostics.

## Architecture

### 1. **Resilient Architecture (Modern POM)**
- **DriverFactory.java**: Thread-safe singleton using `ThreadLocal<Page>` and `ThreadLocal<BrowserContext>`
- **Smart Session Management**: Validates `storageState.json` (checks expiry) to reuse sessions or perform fresh login
- **Fluent POM**: All Page Object methods return `this` or the next Page object for method chaining

### 2. **Hybrid AI Engine (Cost & Speed Optimized)**

#### Two-Tier Self-Healing:
- **Tier 1 (Local)**: If primary locator fails, try cached secondary locators (ARIA-labels, Data-Test-IDs)
- **Tier 2 (AI)**: If Tier 1 fails, send minimal DOM snippet to LLM (via LangChain4j) to find new selector

#### AI Failure Autopsy:
- **JUnit 5 TestWatcher**: Captures error message + screenshot + console logs
- **Allure Integration**: Injects human-readable root cause analysis into test report
- **Failure Categorizer**: Groups issues as "Product Bug," "Automation Flaw," or "Environment Issue"

### 3. **Observability & Visual QA**
- **Visual Regression**: Screenshot validation for critical graphs
- **Conditional Tracing**: Videos and Traces saved only on failure (reduces disk/upload overhead)
- **Allure Reports**: Enhanced with categorization and AI-driven diagnostics

### 4. **Cloud-Scale CI/CD**
- **GitHub Actions Sharding**: 20-worker parallel execution
- **Artifact Merge**: Combines Allure results from all workers into single history-aware report
- **Z-Score Performance Monitor**: Flags performance deviations based on rolling average (not flat threshold)

## Tech Stack
- **Java 17** (compiled target)
- **Playwright 1.40.0** (cross-browser automation)
- **JUnit 5.10.0** (test framework)
- **Allure 2.24.0** (reporting)
- **Lombok** (code generation - optional for main code)
- **Jackson** (JSON serialization)
- **Apache HttpClient 5** (for future LLM calls)

## Project Structure

```
playwright_Automation/
├── pom.xml                                  # Maven configuration
├── src/
│   ├── main/java/com/icicipruamc/
│   │   ├── framework/
│   │   │   ├── DriverFactory.java          # Thread-safe browser/context/page management
│   │   │   └── SmartLocator.java           # Hybrid self-healing locators
│   │   └── pages/
│   │       ├── LoginPage.java              # Example fluent POM
│   │       └── DashboardPage.java          # Example page with visual regression
│   └── test/java/com/icicipruamc/tests/
│       ├── BaseTest.java                   # Setup/teardown + failure handler
│       └── LoginTest.java                  # Example test
└── .github/workflows/
    └── github-actions.yml                  # CI/CD pipeline with sharding
```

## Quick Start

### Prerequisites
- Java 17+
- Maven 3.9+

### Installation

```bash
# Clone or download the project
cd playwright_Automation

# Install dependencies
mvn clean install

# Install Playwright browsers (required once)
mvn exec:java -Dexec.mainClass=com.microsoft.playwright.CLI -Dexec.args="install"
```

### Running Tests

```bash
# Run all tests
mvn test

# Run a specific test
mvn test -Dtest=LoginTest

# Run with Allure reporting
mvn test
mvn allure:serve
```

## Key Features

### 1. Smart Session Management
Validates and reuses existing browser sessions to save login time:
- Checks if `storageState.json` exists
- Verifies expiry (default: 30 minutes)
- Injects valid session into new context, or performs fresh login
- Saves state for next run

```java
if (isSessionValid()) {
    context = browser.newContext(new Browser.NewContextOptions()
        .setStorageStatePath(STORAGE_STATE_PATH));
} else {
    context = browser.newContext();
    // perform fresh login
    context.storageState(new BrowserContext.StorageStateOptions()
        .setPath(STORAGE_STATE_PATH));
}
```

### 2. Two-Tier Element Healing
Automatically finds elements using progressively intelligent strategies:

**Tier 1 - Local Fallbacks:**
```java
// Primary locator fails? Try these secondaries:
secondaryLocators.put("#username", 
    List.of("[aria-label='Username']", "[data-test-id='username-input']")
);
```

**Tier 2 - AI (Stub Ready):**
```java
// If Tier 1 fails, query LLM with minimal DOM snippet:
String newSelector = findSelector("Find CSS selector for username field", domSnippet);
```

### 3. Fluent Page Objects
Chainable methods for readable test code:

```java
@Test
void testLogin() {
    new LoginPage()
        .login("user", "pass")
        .verifyDashboardLoaded()
        .performVisualRegression();
}
```

### 4. Failure Diagnostics
Automatic screenshot + error categorization on test failure:

```
Screenshot saved to: screenshots/screenshot-testLogin().png
Failure categorized as: Automation Flaw
Allure Report: Root Cause Analysis (AI-generated)
```

## Configuration

### Browser Options
Edit `BaseTest.java` `setUp()` to customize:
```java
driverFactory.initializeBrowser("chromium");  // or "firefox", "webkit"
```

### Dummy Website
For testing without a real app, the framework uses **httpbin.org**:
```java
private static final String DUMMY_WEBSITE = "https://httpbin.org";
```
Update `LoginPage.navigateToLogin()` to use your actual application URL.

### Session Expiry
Adjust session timeout (default: 30 minutes):
```java
private static final long SESSION_EXPIRY_MINUTES = 30;
```

## CI/CD Pipeline

### GitHub Actions Sharding (20 workers)
```yaml
strategy:
  matrix:
    shard: [1, 2, 3, ..., 20]

run: mvn test -Dtest.shard=${{ matrix.shard }}/20
```

### Merge Allure Results
All 20 worker results are merged into a single history-aware Allure report.

## Future Enhancements

1. **Enable LangChain4j Integration**: Uncomment dependencies in `pom.xml` to activate AI healing
   - Requires: `OPENAI_API_KEY` environment variable
   - Or: Use local Ollama for cost-free LLM calls

2. **Z-Score Performance Monitoring**: Implement rolling average calculation to flag performance regressions

3. **Visual Regression Details**: Expand `performVisualRegression()` with pixel-level diff reports

## Troubleshooting

### "Element not found"
The SmartLocator will:
1. Try primary locator (`#username`)
2. Try secondary ARIA/data-test-id alternatives
3. Attempt AI healing (if LLM configured)
4. Fail with detailed error message

Update `SmartLocator.secondaryLocators` Map with your application's selectors.

### Playwright browser not found
```bash
mvn exec:java -Dexec.mainClass=com.microsoft.playwright.CLI -Dexec.args="install"
```

### Tests hang on headless mode
Edit `DriverFactory.initializeBrowser()`:
```java
// Change from:
new BrowserType.LaunchOptions().setHeadless(false)
// To:
new BrowserType.LaunchOptions().setHeadless(true)
```

## Contributing
1. Follow fluent POM pattern in new page classes
2. Use SmartLocator for all element interactions
3. Extend BaseTest for new test suites
4. Add test cases to generate Allure reports

## Support
For questions or issues, refer to:
- [Playwright Documentation](https://playwright.dev/java/)
- [JUnit 5 Guide](https://junit.org/junit5/docs/current/user-guide/)
- [Allure Reports](https://docs.qameta.io/allure/)

