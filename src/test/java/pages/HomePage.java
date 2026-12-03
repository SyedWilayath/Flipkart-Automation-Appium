package pages;

import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.AppiumBy;
import io.appium.java_client.pagefactory.AppiumFieldDecorator;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import com.google.common.collect.ImmutableMap;

import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.Rectangle;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.PointerInput;
import org.openqa.selenium.interactions.Sequence;
import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.LogManager;
import java.time.Duration;
import java.util.List;
import java.util.Map;

public class HomePage {

    private static final Logger logger = LogManager.getLogger(HomePage.class);
    private AndroidDriver driver;

    public HomePage(AndroidDriver driver) {
        this.driver = driver;
        PageFactory.initElements(new AppiumFieldDecorator(driver, Duration.ofSeconds(10)), this);
    }

    public boolean isHomeScreenLoaded() {
        logger.info("Checking if Flipkart home screen is loaded...");
        try {
            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(25));
            return Boolean.TRUE.equals(wait.until(ExpectedConditions.or(
                    ExpectedConditions.visibilityOfElementLocated(AppiumBy.accessibilityId("Categories")),
                    ExpectedConditions.visibilityOfElementLocated(
                            AppiumBy.xpath("//*[@text='Search' or contains(@text, 'Search for')]")))));
        } catch (Exception e) {
            logger.warn("Home screen did not load within timeout: " + e.getMessage());
            return false;
        }
    }

    public void clickCategoriesTab() {
        logger.info("Attempting to click Categories tab...");

        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(2));
        WebElement categoriesBtn = wait.until(
                ExpectedConditions.elementToBeClickable(
                        AppiumBy.accessibilityId("Categories")));

        categoriesBtn.click();

    }

    public void scrollLeftCategoryPanel() {

        int x = 130; // center of left panel (0-267)
        int startY = 1900;
        int endY = 700;

        PointerInput finger = new PointerInput(PointerInput.Kind.TOUCH, "finger");

        Sequence swipe = new Sequence(finger, 1);

        swipe.addAction(
                finger.createPointerMove(
                        Duration.ZERO,
                        PointerInput.Origin.viewport(),
                        x,
                        startY));

        swipe.addAction(
                finger.createPointerDown(
                        PointerInput.MouseButton.LEFT.asArg()));

        swipe.addAction(
                finger.createPointerMove(
                        Duration.ofMillis(800),
                        PointerInput.Origin.viewport(),
                        x,
                        endY));

        swipe.addAction(
                finger.createPointerUp(
                        PointerInput.MouseButton.LEFT.asArg()));

        driver.perform(List.of(swipe));
    }

    public void clickCategory(String category) {

        for (int i = 0; i < 10; i++) {

            List<WebElement> elements = driver.findElements(AppiumBy.accessibilityId(category));

            if (!elements.isEmpty()) {
                elements.get(0).click();
                return;
            }

            scrollLeftCategoryPanel();
        }

        throw new NoSuchElementException(category);
    }

    public void scrollRightCategoryPanel() {
        int x = 675; // center of right panel (270-1080)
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

    public void scrollToCategoryOption(String option) {
        logger.info("Scrolling to category option: " + option);
        for (int i = 0; i < 10; i++) {
            List<WebElement> elements = driver.findElements(AppiumBy.accessibilityId(option));
            if (!elements.isEmpty()) {
                return;
            }
            scrollRightCategoryPanel();
        }
        throw new NoSuchElementException(option);
    }

    public void clickCategoryOption(String category) {

        logger.info("Attempting to click category" + category);

        driver.findElement(
                AppiumBy.accessibilityId(category))
                .click();
    }

    public void clickFirstAvailableItem() {
        logger.info("Attempting to click the first available item...");
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        WebElement firstItem = wait.until(ExpectedConditions.visibilityOfElementLocated(
                AppiumBy.xpath("(//android.widget.ImageView[@package='com.flipkart.android'])[1]")));
        firstItem.click();
        logger.info("Clicked the first available item");
    }

    public void clickBottomActionBar() {
        logger.info("Attempting to click bottom action bar...");
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        WebElement actionBar = wait.until(ExpectedConditions.visibilityOfElementLocated(
                AppiumBy.xpath("//android.view.ViewGroup[@bounds='[0,2213][1080,2364]']")));
        actionBar.click();
        logger.info("Clicked bottom action bar");
    }

    public void clickCartButton() {
        logger.info("Attempting to click Cart button...");
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        WebElement cartBtn = wait.until(ExpectedConditions.visibilityOfElementLocated(
                AppiumBy.xpath("//android.widget.TextView[@text='Cart']")));
        cartBtn.click();
        logger.info("Clicked Cart button");
    }

    public boolean isAddressDisplayed(String expectedAddress) {
        logger.info("Validating delivery address: " + expectedAddress);
        try {
            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(25));
            WebElement addressEl = wait.until(ExpectedConditions.visibilityOfElementLocated(
                    AppiumBy.xpath("//android.widget.TextView[@text=\"" + expectedAddress + "\"]")));
            return addressEl.isDisplayed();
        } catch (Exception e) {
            logger.warn("Expected address not found: " + e.getMessage());
            return false;
        }
    }

    public void clickBuyNowButton() {
        logger.info("Attempting to click Buy at button...");
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        WebElement buyBtn = wait.until(ExpectedConditions.elementToBeClickable(
                AppiumBy.xpath("//android.view.ViewGroup[contains(@content-desc, 'B, u, y')]")));
        buyBtn.click();
        logger.info("Clicked Buy at button");
    }

    public void selectSize(String size) {
        logger.info("Attempting to select size: " + size);
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        WebElement sizeBtn = wait.until(ExpectedConditions.elementToBeClickable(
                AppiumBy.xpath("//android.view.ViewGroup[starts-with(@content-desc, '" + size + ",')]")));
        sizeBtn.click();
        logger.info("Selected size: " + size);
    }

    public void clickContinueButton() {
        logger.info("Attempting to click Continue button...");
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        WebElement continueBtn = wait.until(ExpectedConditions.elementToBeClickable(
                AppiumBy.accessibilityId("Continue")));
        continueBtn.click();
        logger.info("Clicked Continue button");
    }

}
