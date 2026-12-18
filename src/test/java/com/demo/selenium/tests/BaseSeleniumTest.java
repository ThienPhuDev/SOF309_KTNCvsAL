package com.demo.selenium.tests;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.MediaEntityBuilder;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.demo.AppServer;
import org.apache.catalina.LifecycleException;
import org.apache.catalina.startup.Tomcat;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.TestInfo;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.junit.jupiter.api.extension.TestWatcher;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;

import java.io.File;
import java.io.IOException;
import java.net.Socket;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.Duration;

public abstract class BaseSeleniumTest {
    protected static final int PORT = Integer.parseInt(System.getProperty("port", "8080"));
    protected static final String BASE_URL = "http://localhost:" + PORT;

    private static Tomcat embeddedTomcat;
    private static boolean startedByTest = false;
    private static ExtentReports extent;

    protected WebDriver driver;
    protected ExtentTest currentTest;

    @RegisterExtension
    TestWatcher watcher = new TestWatcher() {
        @Override
        public void testSuccessful(ExtensionContext context) {
            try {
                if (currentTest != null) {
                    String path = captureScreenshot(context.getDisplayName().replaceAll("[^a-zA-Z0-9_-]", "_"));
                    if (path != null) {
                        currentTest.pass("Test Passed", MediaEntityBuilder.createScreenCaptureFromPath(path).build());
                    } else {
                        currentTest.pass("Test Passed");
                    }
                }
            } finally {
                quitDriver();
            }
        }

        @Override
        public void testFailed(ExtensionContext context, Throwable cause) {
            try {
                if (currentTest != null) {
                    String path = captureScreenshot("FAIL_" + context.getDisplayName().replaceAll("[^a-zA-Z0-9_-]", "_"));
                    if (path != null) {
                        currentTest.fail(cause, MediaEntityBuilder.createScreenCaptureFromPath(path).build());
                    } else {
                        currentTest.fail(cause);
                    }
                }
            } finally {
                quitDriver();
            }
        }
    };

    @BeforeAll
    static void initSuite() throws LifecycleException {
        if (extent == null) {
            new File("target/extent-reports").mkdirs();
            new File("target/screenshots").mkdirs();
            ExtentSparkReporter spark = new ExtentSparkReporter("target/extent-reports/selenium-report.html");
            spark.config().setDocumentTitle("Pet Spa Mini - Selenium E2E Report");
            spark.config().setReportName("Selenium POM Test Results");
            extent = new ExtentReports();
            extent.attachReporter(spark);
        }

        if (!isPortOpen("localhost", PORT) && embeddedTomcat == null) {
            embeddedTomcat = AppServer.createAndStart(PORT);
            startedByTest = true;
        }
    }

    @AfterAll
    static void tearDownSuite() throws LifecycleException {
        if (extent != null) {
            extent.flush();
        }
        if (startedByTest && embeddedTomcat != null) {
            embeddedTomcat.stop();
            embeddedTomcat.destroy();
            embeddedTomcat = null;
            startedByTest = false;
        }
    }

    @BeforeEach
    void setUpDriver(TestInfo testInfo) {
        currentTest = extent.createTest(testInfo.getDisplayName());
        ChromeOptions options = new ChromeOptions();
        boolean headless = Boolean.parseBoolean(System.getProperty("headless", "true"));
        if (headless) {
            options.addArguments("--headless=new");
        }
        options.addArguments("--no-sandbox", "--disable-dev-shm-usage", "--window-size=1366,768");
        driver = new ChromeDriver(options);
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(3));
    }

    @AfterEach
    void tearDownDriver() {
        // Driver is closed inside TestWatcher after screenshot capture; fallback here if still open.
    }

    private void quitDriver() {
        if (driver != null) {
            driver.quit();
            driver = null;
        }
    }

    protected String captureScreenshot(String prefix) {
        if (driver == null) {
            return null;
        }
        try {
            File src = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
            String fileName = prefix + "_" + System.currentTimeMillis() + ".png";
            Path dest = Paths.get("target/screenshots", fileName);
            Files.createDirectories(dest.getParent());
            Files.copy(src.toPath(), dest, StandardCopyOption.REPLACE_EXISTING);
            return "../screenshots/" + fileName;
        } catch (IOException e) {
            return null;
        }
    }

    private static boolean isPortOpen(String host, int port) {
        try (Socket socket = new Socket(host, port)) {
            return true;
        } catch (IOException e) {
            return false;
        }
    }
}
