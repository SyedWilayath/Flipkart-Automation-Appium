package pages;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.pagefactory.AppiumFieldDecorator;
import org.openqa.selenium.By;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.Rectangle;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;
import utils.WaitUtils;

import java.util.HashMap;
import java.util.Map;

public class HomePage {
    private AndroidDriver driver;

    @FindBy(id = "com.imdb.mobile:id/home_search_button")
    private WebElement searchButton;

    @FindBy(xpath = "//android.widget.FrameLayout[@content-desc='Profile'] | //*[@content-desc='Profile']")
    private WebElement profileTab;

    @FindBy(xpath = "//android.widget.TextView[@resource-id='com.imdb.mobile:id/header' and @text='Top 10 on IMDb this week'] | //*[@text='Top 10 on IMDb this week']")
    private WebElement top10ThisWeekHeader;

    @FindBy(xpath = "//*[@content-desc='See all Top 10 on IMDb this week']")
    private WebElement seeAllTop10Button;

    public HomePage(AndroidDriver driver) {
        this.driver = driver;
        PageFactory.initElements(new AppiumFieldDecorator(driver), this);
    }

    public void openProfile() {
        try {
            WaitUtils.waitForClickable(driver, profileTab).click();
        } catch (Exception e) {
            driver.findElement(AppiumBy.accessibilityId("Profile")).click();
        }
    }

    public void openSearch() {
        WaitUtils.waitForClickable(driver, searchButton).click();
    }

    public void openTopCharts() {
        openTop10ThisWeek();
    }

    public void openTop10ThisWeek() {
        By seeAllButtonXpath = AppiumBy.xpath(
            "//*[@content-desc='See all Top 10 on IMDb this week']");

        // 1) Bring the "See all" button onto the screen with a scroll-down loop.
        //    UiScrollable alone can silently fail when the element is far off-screen,
        //    so we scroll incrementally until the button is actually visible.
        boolean visible = false;
        for (int i = 0; i < 10; i++) {
            try {
                if (driver.findElements(seeAllButtonXpath).size() > 0
                    && driver.findElement(seeAllButtonXpath).isDisplayed()) {
                    visible = true;
                    break;
                }
            } catch (Exception ignored) { }

            if (visible) {
                break;
            }

            // Not visible – scroll down to bring the button into view
            try {
                driver.findElement(AppiumBy.androidUIAutomator(
                    "new UiScrollable(new UiSelector().scrollable(true)).scrollForward(0.3)"
                ));
            } catch (Exception ignored) {
                try {
                    driver.executeScript("mobile: scrollGesture", Map.of(
                        "left", 50, "top", 600, "width", 500, "height", 1000,
                        "direction", "down", "percent", 0.5
                    ));
                } catch (Exception breakOnFail) {
                    break; // nothing left to scroll
                }
            }
            try { Thread.sleep(500); } catch (InterruptedException ignored) { Thread.currentThread().interrupt(); }
        }

        // 2) Now wait for visibility with a fresh lookup
        WaitUtils.waitForVisibility(driver, seeAllTop10Button);

        // 3) If the button is tucked behind the bottom navigation bar, scroll it up into a safe zone
        liftButtonOutOfNavBar();

        // 3) Tap at the exact center of the button (fresh rect) to avoid overlapping elements
        tapAtElementCenter(seeAllTop10Button);
    }

    /**
     * Scrolls the list a little so the "See all" button is no longer sitting
     * behind the bottom navigation bar (where the Profile tab lives).
     * This prevents the center tap from falling through to Profile.
     */
    private void liftButtonOutOfNavBar() {
        int screenH = getScreenHeight();
        // Treat the bottom ~18% of the screen as the navigation-bar danger zone
        int dangerZoneY = (int) (screenH * 0.82);

        int guard = 0;
        while (guard++ < 10) {
            Rectangle rect = seeAllTop10Button.getRect();
            int centerY = rect.getY() + rect.getHeight() / 2;
            if (centerY < dangerZoneY) {
                break; // button is clear of the nav bar
            }

            // Scroll forward (content moves up) by a third of a page to lift the button
            boolean scrolled = false;
            try {
                driver.findElement(AppiumBy.androidUIAutomator(
                    "new UiScrollable(new UiSelector().scrollable(true)).scrollForward(0.3)"
                ));
                scrolled = true;
            } catch (Exception e) {
                try {
                    driver.executeScript("mobile: scrollGesture", Map.of(
                        "left", 50, "top", 600, "width", 500, "height", 1000,
                        "direction", "down", "percent", 0.5
                    ));
                    scrolled = true;
                } catch (Exception ignored) {
                }
            }

            if (!scrolled) {
                break; // nothing left to scroll
            }

            // Small settle so the new position is stable
            try {
                Thread.sleep(300);
            } catch (InterruptedException ignored) {
                Thread.currentThread().interrupt();
            }
        }
    }

    /**
     * Taps at the exact center of the element using mobile: clickGesture,
     * which bypasses overlapping sibling elements.
     */
    private void tapAtElementCenter(WebElement element) {
        Rectangle rect = element.getRect();
        int centerX = rect.getX() + rect.getWidth() / 2;
        int centerY = rect.getY() + rect.getHeight() / 2;

        Map<String, Object> params = new HashMap<>();
        params.put("x", centerX);
        params.put("y", centerY);
        driver.executeScript("mobile: clickGesture", params);
    }

    /**
     * Best-effort screen height; falls back to a typical 1080x2400 device.
     */
    private int getScreenHeight() {
        try {
            var size = driver.executeScript("mobile: viewportRect");
            if (size instanceof java.util.Map) {
                var h = ((java.util.Map<?, ?>) size).get("height");
                if (h instanceof Number) {
                    return ((Number) h).intValue();
                }
            }
        } catch (Exception ignored) {
        }
        return 2400;
    }
}