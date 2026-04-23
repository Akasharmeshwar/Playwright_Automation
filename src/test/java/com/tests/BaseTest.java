package com.tests;
import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.MediaEntityBuilder;
import com.aventstack.extentreports.Status;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.aventstack.extentreports.reporter.configuration.Theme;
import com.demo.framework.DriverFactory;
import com.demo.framework.ReportManager;
import com.microsoft.playwright.*;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.api.extension.TestWatcher;

import java.util.Base64;
import java.util.Optional;

@ExtendWith(BaseTest.ResultWatcher.class)
public class BaseTest {
    protected static DriverFactory driverFactory;
    protected static Page page;
    protected static ExtentReports extent;

    @BeforeAll
    static void setUpReport() {
        String reportPath = System.getProperty("user.dir") + "/target/AdvancedSparkReport.html";
        ExtentSparkReporter spark = new ExtentSparkReporter(reportPath);
        spark.config().setTheme(Theme.DARK);
        spark.config().setReportName("Playwright Automation");
        spark.config().setDocumentTitle("Execution Report");
        extent = new ExtentReports();
        extent.attachReporter(spark);
    }

    @BeforeEach
    void setup(TestInfo testInfo) {
        ExtentTest test = extent.createTest(testInfo.getDisplayName());
        ReportManager.setTest(test);
        
        driverFactory = DriverFactory.getInstance();
        driverFactory.initializeBrowser("chromium");
        BrowserContext context = driverFactory.getBrowser().newContext();
        page = context.newPage();
        driverFactory.initializePage(page);
    }

    @AfterAll
    static void tearDownReport() {
        extent.flush();
    }

    public static String getBase64Screenshot() {
        if (page == null || page.isClosed()) return null;
        try {
            byte[] buffer = page.screenshot(new Page.ScreenshotOptions().setFullPage(false));
            return Base64.getEncoder().encodeToString(buffer);
        } catch (Exception e) {
            return null;
        }
    }

    public static class ResultWatcher implements TestWatcher {
        @Override
        public void testSuccessful(ExtensionContext context) {
            ReportManager.pass("Test Passed Successfully");
            cleanup();
        }

        @Override
        public void testFailed(ExtensionContext context, Throwable cause) {
            ReportManager.getTest().log(Status.FAIL, "Test Failed: " + cause.getMessage());
            String screenshot = getBase64Screenshot();
            if (screenshot != null) {
                ReportManager.getTest().fail("Failure Screenshot",
                    MediaEntityBuilder.createScreenCaptureFromBase64String(screenshot).build());
            }
            cleanup();
        }

        private void cleanup() {
            if (driverFactory != null) {
                driverFactory.quit();
            }
        }
    }
}
