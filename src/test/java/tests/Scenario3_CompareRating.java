package tests;

import com.aventstack.extentreports.Status;

import org.apache.logging.log4j.Logger;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.testng.Assert;
import org.testng.annotations.Test;

import base.BaseTest;
import driver.DriverFactory;
import pages.HomePage;
import pages.MovieDetailsPage;
import pages.TopChartsPage;
import utils.LoggerUtils;

import io.appium.java_client.AppiumBy;

import java.time.Duration;
import java.util.List;
import java.util.function.Function;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class Scenario3_CompareRating extends BaseTest {
    private static final Logger logger = LoggerUtils.getLogger(Scenario3_CompareRating.class);

    @Test(description = "Validate single movie fetch by rank using new single-rank method and search")
    public void verifySingleRankFetch() {
        var driver = DriverFactory.getDriver();
        HomePage home = new HomePage(driver);
        home.openTopCharts();
        test.log(Status.INFO, "Navigated to Top Charts");

        TopChartsPage topCharts = new TopChartsPage(driver);

        // Test fetching just rank 1
        test.log(Status.INFO, "Fetching only rank 1 using single-rank method...");
        String name3 = topCharts.getMovieNameAtRankSingle(1);
        String rating3 = topCharts.getMovieRatingAtRankSingle(1);

        String logMsg3 = String.format("Rank 1: %s | Rating: %s", name3, rating3);
        test.log(Status.INFO, logMsg3);
        logger.info(logMsg3);
        System.out.println(logMsg3);

        Assert.assertNotNull(name3, "Movie name at rank 1 should not be null");
        Assert.assertFalse(name3.isEmpty(), "Movie name at rank 1 should not be empty");

        // Click on search button using the provided selector
        test.log(Status.INFO, "Clicking on search button...");
        WebElement searchButton = driver.findElement(AppiumBy.id("com.imdb.mobile:id/navigation_search_browse"));
        searchButton.click();
        test.log(Status.INFO, "Search button clicked");

        // Wait for search screen to open and get a fresh reference to search input field
        // Use lambda that re-finds element on each attempt to avoid StaleElementReferenceException
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));
        WebElement searchBox = wait.until(d -> {
            try {
                WebElement element = d.findElement(AppiumBy.id("com.imdb.mobile:id/search_src_text"));
                if (element.isDisplayed() && element.isEnabled()) {
                    return element;
                }
            } catch (Exception ignored) {
                // Element not found or stale, retry
            }
            return null;
        });

        // Enter the movie name in the search box with retry for stale element
        test.log(Status.INFO, "Entering movie name in search box: " + name3);
        boolean entered = false;
        int maxRetries = 3;
        for (int attempt = 1; attempt <= maxRetries && !entered; attempt++) {
            try {
                searchBox.click();
                // Clear the field - send empty string or just overwrite
                searchBox.sendKeys(name3);
                entered = true;
            } catch (org.openqa.selenium.StaleElementReferenceException e) {
                test.log(Status.WARNING, "Stale element on attempt " + attempt + ", re-finding element...");
                // Re-find the element
                searchBox = driver.findElement(AppiumBy.id("com.imdb.mobile:id/search_src_text"));
                if (attempt == maxRetries) {
                    throw e;
                }
            }
        }
        test.log(Status.INFO, "Movie name entered in search box");

        // Wait a moment for search suggestions to appear
        try {
            Thread.sleep(2000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        // Filter by "Movies" using UiSelector
        test.log(Status.INFO, "Filtering search results by Movies...");
        WebElement moviesFilter = wait.until(ExpectedConditions.elementToBeClickable(
            AppiumBy.androidUIAutomator("new UiSelector().text(\"Movies\")")
        ));
        moviesFilter.click();
        test.log(Status.INFO, "Movies filter clicked");

        // Wait for filtered results to load
        try {
            Thread.sleep(2000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        // Click on the movie result matching our fetched name.
        // This is more reliable than a fixed index (instance(13)) because an ad
        // can sometimes shift the element positions. We scan the holders and pick
        // the one whose suggestion text contains the movie name we captured earlier.
        test.log(Status.INFO, "Finding movie result by name: " + name3);
        final String movieName = name3; // effectively final so we can use it in the lambda
        WebElement firstMovieResult = wait.until(d -> {
            List<WebElement> holders = d.findElements(AppiumBy.xpath(
                "//android.widget.LinearLayout[@resource-id='com.imdb.mobile:id/holder']"));
            for (WebElement holder : holders) {
                try {
                    // Ad holders have no 'suggestion' text child, so they get skipped
                    WebElement suggestionText = holder.findElement(AppiumBy.id("com.imdb.mobile:id/suggestion"));
                    if (suggestionText.getText().contains(movieName)) {
                        return holder;
                    }
                } catch (Exception ignored) {
                    // No suggestion text element -> likely an ad row, keep scanning
                }
            }
            return null; // nothing matched yet, keep polling until timeout
        });
        Assert.assertNotNull(firstMovieResult, "No movie result found matching: " + name3);

        // Verify the text matches our expected movie before clicking
        String foundText = firstMovieResult.findElement(AppiumBy.id("com.imdb.mobile:id/suggestion")).getText();
        Assert.assertTrue(foundText.contains(name3), "Result should contain movie name: " + name3);
        test.log(Status.INFO, "Clicking matching result: " + foundText);
        firstMovieResult.click();

        // Wait for movie details page to load
        try {
            Thread.sleep(3000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        // Use the MovieDetailsPage object to fetch the rating reliably
        MovieDetailsPage detailsPage = new MovieDetailsPage(driver);
        String detailRatingRaw = detailsPage.getRating();
        test.log(Status.INFO, "Rating from details page: " + detailRatingRaw);

        // Extract the decimal rating (e.g. "8.6") from the text
        Pattern ratingPattern = Pattern.compile("\\d+\\.\\d");
        Matcher detailMatcher = ratingPattern.matcher(detailRatingRaw);
        String detailRating = detailMatcher.find() ? detailMatcher.group() : null;
        Assert.assertNotNull(detailRating, "Could not extract a decimal rating from the details page rating");

        // Normalize the Top Charts rating the same way for a fair comparison
        Matcher topMatcher = ratingPattern.matcher(rating3 == null ? "" : rating3);
        String topRatingNormalized = topMatcher.find() ? topMatcher.group() : rating3;

        // Validate the details page rating matches the Top Charts rating we captured earlier
        // Allow small tolerance (0.1) due to rounding differences or rating updates
        test.log(Status.INFO, String.format("Details page rating: %s | Top Charts rating: %s", detailRating, topRatingNormalized));
        double detailVal = Double.parseDouble(detailRating);
        double topVal = Double.parseDouble(topRatingNormalized);
        Assert.assertTrue(Math.abs(detailVal - topVal) <= 0.1,
            String.format("Movie details page rating (%s) should match Top Charts rating (%s) within 0.1 tolerance", detailRating, topRatingNormalized));

        test.pass("Single rank fetch, search, filter by Movies, click result, and rating validation passed");
    }
}