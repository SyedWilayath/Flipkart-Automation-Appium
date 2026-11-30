package pages;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.pagefactory.AppiumFieldDecorator;
import utils.WaitUtils;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class MovieDetailsPage {
    private AndroidDriver driver;

    @FindBy(id = "com.imdb.mobile:id/rate_button")
    private WebElement rateButton;

    // Multiple possible rating element IDs to try
    private static final By[] RATING_LOCATORS = {
        AppiumBy.id("com.imdb.mobile:id/rating_value"),
        AppiumBy.id("com.imdb.mobile:id/imdb_rating"),
        AppiumBy.xpath("//android.widget.TextView[@resource-id='com.imdb.mobile:id/rating_value']"),
        AppiumBy.xpath("//android.widget.TextView[@resource-id='com.imdb.mobile:id/imdb_rating']"),
        AppiumBy.xpath("//*[@content-desc and contains(@content-desc, 'IMDb rating')]"),
        AppiumBy.xpath("//android.widget.TextView[contains(@text, 'IMDb') and contains(@text, '.')]"),
    };

    public MovieDetailsPage(AndroidDriver driver) {
        this.driver = driver;
        PageFactory.initElements(new AppiumFieldDecorator(driver), this);
    }

    public void clickRateButton() {
        WaitUtils.waitForClickable(driver, rateButton).click();
    }

    /**
     * Waits for the movie details page to load, then scrolls until the rating element is visible,
     * then returns its text.
     */
    public String getRating() {
        // First, wait for the page to be loaded - look for a known element
        waitForPageLoad();

        // Try each locator until one works
        for (By locator : RATING_LOCATORS) {
            String rating = tryFindRating(locator);
            if (rating != null && !rating.trim().isEmpty()) {
                System.out.println("Found rating with locator: " + locator + " -> " + rating);
                return rating;
            }
        }

        // If none worked, do a more aggressive scroll and search
        System.out.println("Standard locators failed, trying aggressive scroll and search...");
        return aggressiveRatingSearch();
    }

    /**
     * Waits for the movie details page to load by looking for common elements.
     */
    private void waitForPageLoad() {
        By[] pageLoadIndicators = {
            AppiumBy.id("com.imdb.mobile:id/rate_button"),
            AppiumBy.id("com.imdb.mobile:id/title_text"),
            AppiumBy.xpath("//android.widget.TextView[@resource-id='com.imdb.mobile:id/title_text']"),
            AppiumBy.xpath("//*[@content-desc='More options']"),
        };

        for (By indicator : pageLoadIndicators) {
            try {
                new WebDriverWait(driver, Duration.ofSeconds(10))
                    .until(ExpectedConditions.visibilityOfElementLocated(indicator));
                System.out.println("Page loaded, found indicator: " + indicator);
                return;
            } catch (Exception ignored) {
            }
        }
        // If no indicator found, just wait a bit and continue
        try { Thread.sleep(2000); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
    }

    /**
     * Tries to find rating with a specific locator, with scrolling.
     */
    private String tryFindRating(By locator) {
        // Scroll and search for up to 8 attempts
        for (int i = 0; i < 8; i++) {
            try {
                List<WebElement> elements = driver.findElements(locator);
                for (WebElement el : elements) {
                    if (el.isDisplayed()) {
                        String text = el.getText().trim();
                        if (!text.isEmpty()) {
                            return text;
                        }
                    }
                }
            } catch (Exception ignored) {
            }

            // Scroll down
            if (!scrollDown()) {
                break; // Can't scroll further
            }
            try { Thread.sleep(400); } catch (InterruptedException ignored) { Thread.currentThread().interrupt(); }
        }
        return null;
    }

    /**
     * Aggressive search: scroll to top, then scroll down slowly looking for any rating-like text.
     */
    private String aggressiveRatingSearch() {
        // First scroll to top
        for (int i = 0; i < 5; i++) {
            if (!scrollUp()) break;
            try { Thread.sleep(300); } catch (InterruptedException ignored) { Thread.currentThread().interrupt(); }
        }

        // Now scroll down slowly and check all TextViews for rating pattern
        for (int scrollAttempt = 0; scrollAttempt < 15; scrollAttempt++) {
            try {
                List<WebElement> allTextViews = driver.findElements(AppiumBy.className("android.widget.TextView"));
                for (WebElement tv : allTextViews) {
                    try {
                        if (tv.isDisplayed()) {
                            String text = tv.getText().trim();
                            // Look for rating pattern like "8.6" or "IMDb: 8.6" or "8.6/10"
                            if (text.matches(".*\\d+\\.\\d.*") && text.length() < 20) {
                                System.out.println("Found potential rating text: " + text);
                                return text;
                            }
                        }
                    } catch (Exception ignored) {
                    }
                }
            } catch (Exception ignored) {
            }

            if (!scrollDown()) {
                break;
            }
            try { Thread.sleep(400); } catch (InterruptedException ignored) { Thread.currentThread().interrupt(); }
        }

        throw new RuntimeException("Could not find rating element on movie details page after exhaustive search");
    }

    /**
     * Scrolls down. Returns true if scroll succeeded.
     */
    private boolean scrollDown() {
        try {
            Object result = driver.findElement(AppiumBy.androidUIAutomator(
                "new UiScrollable(new UiSelector().scrollable(true)).scrollForward()"
            ));
            if (result instanceof Boolean && !(Boolean) result) {
                return false;
            }
            return true;
        } catch (Exception e) {
            try {
                Map<String, Object> args = new HashMap<>();
                args.put("left", 100);
                args.put("top", 500);
                args.put("width", 800);
                args.put("height", 1000);
                args.put("direction", "down");
                args.put("percent", 0.5);
                driver.executeScript("mobile: scrollGesture", args);
                return true;
            } catch (Exception ex) {
                return false;
            }
        }
    }

    /**
     * Scrolls up. Returns true if scroll succeeded.
     */
    private boolean scrollUp() {
        try {
            Object result = driver.findElement(AppiumBy.androidUIAutomator(
                "new UiScrollable(new UiSelector().scrollable(true)).scrollBackward()"
            ));
            if (result instanceof Boolean && !(Boolean) result) {
                return false;
            }
            return true;
        } catch (Exception e) {
            try {
                Map<String, Object> args = new HashMap<>();
                args.put("left", 100);
                args.put("top", 500);
                args.put("width", 800);
                args.put("height", 1000);
                args.put("direction", "up");
                args.put("percent", 0.5);
                driver.executeScript("mobile: scrollGesture", args);
                return true;
            } catch (Exception ex) {
                return false;
            }
        }
    }
}
