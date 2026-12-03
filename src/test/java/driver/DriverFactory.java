package driver;

import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.android.options.UiAutomator2Options;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import utils.ConfigReader;

import java.net.URI;
import java.net.URL;
import java.time.Duration;
import java.util.Properties;

public class DriverFactory {
    private static final Logger logger = LogManager.getLogger(DriverFactory.class);
    private static AndroidDriver driver;
    private static Properties props = ConfigReader.getProperties();

    public static AndroidDriver getDriver() {
        if (driver == null) {
            initDriver();
        }
        return driver;
    }

    private static void initDriver() {
        UiAutomator2Options options = new UiAutomator2Options();
        options.setPlatformName("Android");
        options.setAutomationName("UiAutomator2");
        
        String deviceName = props.getProperty("device.name");
        if (deviceName != null && !deviceName.isEmpty()) {
            options.setDeviceName(deviceName);
        }
        
        String udid = props.getProperty("device.udid");
        if (udid != null && !udid.isEmpty()) {
            options.setUdid(udid);
        }
        
        String appPackage = props.getProperty("app.package");
        if (appPackage != null && !appPackage.isEmpty()) {
            options.setAppPackage(appPackage);
        }
        
        String appActivity = props.getProperty("app.activity");
        if (appActivity != null && !appActivity.isEmpty()) {
            options.setAppActivity(appActivity);
            options.setAppWaitActivity("*");
        }
        
        options.setNoReset(Boolean.parseBoolean(props.getProperty("app.noReset", "true")));
        options.setCapability("appium:forceAppLaunch", true);

        // Emulator specific options
        if (Boolean.parseBoolean(props.getProperty("emulator", "false"))) {
            String avd = props.getProperty("avd.name");
            if (avd != null && !avd.isEmpty()) {
                options.setAvd(avd);
            }
            long timeout = Long.parseLong(props.getProperty("avd.launchTimeout", "120000"));
            options.setAvdLaunchTimeout(Duration.ofMillis(timeout));
        }

        try {
            String serverURL = props.getProperty("appium.server", "http://127.0.0.1:4723");
            logger.info("Starting AndroidDriver with URL {}", serverURL);
            driver = new AndroidDriver(URI.create(serverURL).toURL(), options);
        } catch (Exception e) {
            logger.error("Failed to start AndroidDriver", e);
            throw new RuntimeException(e);
        }
    }

    public static boolean hasDriver() {
        return driver != null;
    }

    public static void quitDriver() {
        if (driver != null) {
            logger.info("Quitting AndroidDriver");
            try {
                driver.terminateApp(props.getProperty("app.package", "com.flipkart.android"));
                logger.info("App terminated");
            } catch (Exception e) {
                logger.warn("Could not terminate app before quit", e);
            }
            try {
                driver.quit();
            } catch (Exception e) {
                logger.warn("Could not quit driver cleanly", e);
            } finally {
                driver = null;
            }
        }
    }
}
