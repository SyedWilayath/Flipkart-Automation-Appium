package pages;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.PointerInput;
import org.openqa.selenium.interactions.Sequence;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

public class AccountPage {

    private static final Logger logger = LogManager.getLogger(AccountPage.class);
    private final AndroidDriver driver;

    public AccountPage(AndroidDriver driver) {
        this.driver = driver;
    }

    public void clickAccountTab() {
        logger.info("Clicking Account tab...");
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        WebElement accountBtn = wait.until(ExpectedConditions.elementToBeClickable(
                AppiumBy.accessibilityId("Account")));
        accountBtn.click();
    }

    public void scrollDownAccountScreen() {
        int x = 540; // center of [0,136][1080,2400]
        int startY = 1900;
        int endY = 700;

        PointerInput finger = new PointerInput(PointerInput.Kind.TOUCH, "finger");
        Sequence swipe = new Sequence(finger, 1);
        swipe.addAction(finger.createPointerMove(Duration.ZERO, PointerInput.Origin.viewport(), x, startY));
        swipe.addAction(finger.createPointerDown(PointerInput.MouseButton.LEFT.asArg()));
        swipe.addAction(finger.createPointerMove(Duration.ofMillis(800), PointerInput.Origin.viewport(), x, endY));
        swipe.addAction(finger.createPointerUp(PointerInput.MouseButton.LEFT.asArg()));

        driver.perform(List.of(swipe));
    }

    public void clickSavedAddresses() {
        logger.info("Scrolling to and clicking Saved addresses...");
        for (int i = 0; i < 8; i++) {
            List<WebElement> elements = driver.findElements(
                    AppiumBy.xpath("//android.widget.TextView[@text='Saved addresses']"));
            if (!elements.isEmpty()) {
                elements.get(0).click();
                return;
            }
            scrollDownAccountScreen();
        }
        throw new NoSuchElementException("Saved addresses not found");
    }

    public void clickAddNew() {
        logger.info("Clicking Add New...");
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        wait.until(ExpectedConditions.elementToBeClickable(AppiumBy.accessibilityId("Add New"))).click();
    }

    public void clickOnlyThisTimeIfPresent() {
        try {
            WebDriverWait shortWait = new WebDriverWait(driver, Duration.ofSeconds(5));
            WebElement allowOnceBtn = shortWait.until(ExpectedConditions.elementToBeClickable(
                    AppiumBy.xpath(
                            "//*[@resource-id='com.android.permissioncontroller:id/permission_allow_one_time_button' or @text='Only this time']")));
            allowOnceBtn.click();
            logger.info("Clicked 'Only this time' permission popup");
        } catch (Exception e) {
            logger.info("Permission popup not displayed, continuing...");
        }
    }

    public void clickAwayFromMyLocation() {
        logger.info("Clicking 'Away from my location'...");
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        wait.until(ExpectedConditions.elementToBeClickable(
                AppiumBy.accessibilityId("Away from my location"))).click();
    }

    public void searchAndSelectLocation(String location) {
        logger.info("Searching for location: " + location);
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        WebElement searchBox = wait.until(ExpectedConditions.visibilityOfElementLocated(
                AppiumBy.xpath("//android.view.ViewGroup[@bounds='[42,294][1036,410]']")));
        searchBox.click();

        WebElement editText = wait.until(ExpectedConditions.visibilityOfElementLocated(
                AppiumBy.className("android.widget.EditText")));
        editText.sendKeys(location);

        WebElement option = wait.until(ExpectedConditions.visibilityOfElementLocated(
                AppiumBy.xpath("//android.widget.TextView[contains(@text, '" + location + "')]")));
        option.click();
    }

    public void clickAddAddressDetails() {
        logger.info("Clicking 'Add address Details'...");
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        wait.until(ExpectedConditions.elementToBeClickable(
                AppiumBy.accessibilityId("Add address Details"))).click();
    }

    public void fillAddressDetailsAndSave(String flatNo, String name, String phone) {
        logger.info("Filling address details and saving...");
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));

        WebElement flatLabel = wait.until(ExpectedConditions.visibilityOfElementLocated(
                AppiumBy.xpath("//android.widget.TextView[@text='Flat/House/building name *']")));
        flatLabel.click();
        driver.switchTo().activeElement().sendKeys(flatNo);

        WebElement nameField = wait.until(ExpectedConditions.elementToBeClickable(
                AppiumBy.xpath("//android.widget.EditText[@bounds='[44,876][1036,992]']")));
        nameField.clear();
        nameField.sendKeys(name);

        WebElement phoneField = wait.until(ExpectedConditions.elementToBeClickable(
                AppiumBy.xpath("//android.widget.EditText[@bounds='[44,1039][1036,1156]']")));
        phoneField.clear();
        phoneField.sendKeys(phone);

        wait.until(ExpectedConditions.elementToBeClickable(AppiumBy.accessibilityId("Home"))).click();
        wait.until(ExpectedConditions.elementToBeClickable(AppiumBy.accessibilityId("Save address"))).click();
        logger.info("Saved address successfully");
    }

    public boolean isSavedAddressDisplayed(String expectedName, String expectedAddressPart, String expectedPhone) {
        logger.info("Validating saved address details...");
        try {
            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
            boolean nameVisible = wait.until(ExpectedConditions.visibilityOfElementLocated(
                    AppiumBy.xpath("//android.widget.TextView[@text='" + expectedName + "']"))).isDisplayed();
            boolean addressVisible = wait.until(ExpectedConditions.visibilityOfElementLocated(
                    AppiumBy.xpath("//android.widget.TextView[contains(@text, '" + expectedAddressPart + "')]")))
                    .isDisplayed();
            boolean phoneVisible = wait.until(ExpectedConditions.visibilityOfElementLocated(
                    AppiumBy.xpath("//android.widget.TextView[@text='" + expectedPhone + "']"))).isDisplayed();
            return nameVisible && addressVisible && phoneVisible;
        } catch (Exception e) {
            logger.warn("Saved address validation failed: " + e.getMessage());
            return false;
        }
    }
}
