package utils;

import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.LogManager;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.text.SimpleDateFormat;
import java.util.Date;

public class ScreenshotUtils {
    private static final Logger logger = LogManager.getLogger(ScreenshotUtils.class);
    private static final String SCREENSHOT_DIR = "reports/screenshots";
    static {
        // Ensure directory exists
        new File(SCREENSHOT_DIR).mkdirs();
    }

    public static String takeScreenshot(AndroidDriver driver, String testName) {
        if (driver == null) {
            return null;
        }
        try {
            File src = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
            String timestamp = new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date());
            String destPath = SCREENSHOT_DIR + File.separator + testName + "_" + timestamp + ".png";
            Path dest = Path.of(destPath);
            Files.copy(src.toPath(), dest, StandardCopyOption.REPLACE_EXISTING);
            logger.info("Screenshot saved: {}", destPath);
            return destPath;
        } catch (IOException e) {
            logger.error("Failed to capture screenshot for {}", testName, e);
            return null;
        }
    }
}
