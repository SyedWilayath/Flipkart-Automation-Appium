package base;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import driver.DriverFactory;
import org.apache.logging.log4j.Logger;
import org.testng.ITestResult;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import utils.LoggerUtils;
import utils.ReportManager;
import utils.ScreenshotUtils;

import java.lang.reflect.Method;

public class BaseTest {
    protected ExtentReports extent;
    protected ExtentTest test;
    protected Logger logger = LoggerUtils.getLogger(BaseTest.class);

    @BeforeMethod(alwaysRun = true)
    public void setUp(Method method) {
        // Initialize ExtentReports and create test node first
        extent = ReportManager.getInstance();
        test = extent.createTest(method.getName());
        logger.info("Starting test: {}", method.getName());

        // Initialize driver
        DriverFactory.getDriver();
        logger.info("Driver setup completed");
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown(ITestResult result) {
        if (test != null) {
            if (result.getStatus() == ITestResult.FAILURE) {
                if (DriverFactory.hasDriver()) {
                    String screenshotPath = ScreenshotUtils.takeScreenshot(DriverFactory.getDriver(), result.getName());
                    if (screenshotPath != null) {
                        test.fail(result.getThrowable()).addScreenCaptureFromPath(screenshotPath);
                    } else {
                        test.fail(result.getThrowable());
                    }
                } else {
                    test.fail(result.getThrowable());
                }
                logger.error("Test failed: {}", result.getName(), result.getThrowable());
            } else if (result.getStatus() == ITestResult.SUCCESS) {
                test.pass("Test passed");
            } else {
                test.skip("Test skipped");
            }
        }

        // Quit driver
        DriverFactory.quitDriver();
        if (extent != null) {
            extent.flush();
        }
        logger.info("Test teardown completed for {}", result.getName());
    }
}
