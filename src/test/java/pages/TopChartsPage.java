package pages;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.pagefactory.AppiumFieldDecorator;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.PageFactory;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class TopChartsPage {
    private AndroidDriver driver;

    // XPath to find only the title elements (primaryText) within the RecyclerView
    private final By titleItems = AppiumBy.xpath(
        "//androidx.recyclerview.widget.RecyclerView[@resource-id='com.imdb.mobile:id/list']//android.widget.TextView[@resource-id='com.imdb.mobile:id/primaryText']"
    );

    // XPath to find all rating elements
    private final By ratingItems = AppiumBy.xpath(
        "//androidx.recyclerview.widget.RecyclerView[@resource-id='com.imdb.mobile:id/list']//android.widget.TextView[@resource-id='com.imdb.mobile:id/imdb_rating']"
    );

    // Cache for movie data - key is the rank parsed from the text
    private final Map<Integer, MovieData> movieCache = new HashMap<>();
    private boolean fullyLoaded = false;

    // Pattern to extract rank from text like "1. The Hunger Games"
    private static final Pattern RANK_PATTERN = Pattern.compile("^(\\d+)\\.");

    public TopChartsPage(AndroidDriver driver) {
        this.driver = driver;
        PageFactory.initElements(new AppiumFieldDecorator(driver), this);
    }

    /**
     * Parses the rank from the full text (e.g., "1. The Hunger Games" -> 1)
     */
    private int parseRank(String text) {
        Matcher matcher = RANK_PATTERN.matcher(text.trim());
        if (matcher.find()) {
            return Integer.parseInt(matcher.group(1));
        }
        return -1;
    }

    /**
     * Extracts the movie name from the full text (e.g., "1. The Hunger Games" -> "The Hunger Games")
     */
    private String extractName(String text) {
        int dotIndex = text.indexOf(". ");
        if (dotIndex >= 0 && dotIndex + 2 < text.length()) {
            return text.substring(dotIndex + 2);
        }
        return text;
    }

    /**
     * Processes all currently visible titles and ratings, updating the cache.
     * Returns the maximum rank seen in this pass.
     */
    private int processVisibleItems() {
        List<WebElement> visibleTitles = driver.findElements(titleItems);
        List<WebElement> visibleRatings = driver.findElements(ratingItems);

        int maxRankThisPass = 0;

        for (int i = 0; i < visibleTitles.size(); i++) {
            WebElement titleElement = visibleTitles.get(i);
            String fullText = titleElement.getText();

            int rank = parseRank(fullText);
            if (rank == -1) {
                continue;
            }

            if (rank > maxRankThisPass) {
                maxRankThisPass = rank;
            }

            if (!movieCache.containsKey(rank)) {
                String name = extractName(fullText);

                String rating = "";
                if (i < visibleRatings.size()) {
                    rating = visibleRatings.get(i).getText();
                }

                movieCache.put(rank, new MovieData(rank, name, rating));
                System.out.println("Cached: Rank " + rank + ": " + name + " | Rating: " + rating);
            }
        }

        return maxRankThisPass;
    }

    /**
     * Scrolls the RecyclerView UP to reach the top. Returns true if scroll succeeded.
     */
    private boolean scrollUp() {
        // Strategy 1: UIAutomator scroll backward
        try {
            Object result = driver.findElement(AppiumBy.androidUIAutomator(
                "new UiScrollable(new UiSelector().resourceId(\"com.imdb.mobile:id/list\")).scrollBackward()"
            ));
            if (result instanceof Boolean && !(Boolean) result) {
                return false; // Already at top
            }
            return true;
        } catch (Exception e) {
            // Try next strategy
        }

        // Strategy 2: Scroll gesture up
        try {
            driver.executeScript("mobile: scrollGesture", Map.of(
                "left", 100, "top", 500, "width", 800, "height", 1000,
                "direction", "up", "percent", 0.5
            ));
            return true;
        } catch (Exception e) {
        }

        return false;
    }

    /**
     * Scrolls the RecyclerView DOWN. Returns true if scroll succeeded, false if at end.
     */
    private boolean scrollDown() {
        // Strategy 1: UIAutomator scroll (most reliable for RecyclerView)
        try {
            Object result = driver.findElement(AppiumBy.androidUIAutomator(
                "new UiScrollable(new UiSelector().resourceId(\"com.imdb.mobile:id/list\")).scrollForward()"
            ));
            if (result instanceof Boolean && !(Boolean) result) {
                return false; // End of list
            }
            return true;
        } catch (Exception e) {
            // Try next strategy
        }

        // Strategy 2: Small scroll gesture
        try {
            driver.executeScript("mobile: scrollGesture", Map.of(
                "left", 100, "top", 500, "width", 800, "height", 1000,
                "direction", "down", "percent", 0.5
            ));
            return true;
        } catch (Exception e) {
        }

        // Strategy 3: Larger scroll gesture
        try {
            driver.executeScript("mobile: scrollGesture", Map.of(
                "left", 100, "top", 300, "width", 800, "height", 1200,
                "direction", "down", "percent", 0.7
            ));
            return true;
        } catch (Exception e) {
        }

        // Strategy 4: Swipe using coordinates
        try {
            driver.executeScript("mobile: swipeGesture", Map.of(
                "left", 540, "top", 1500, "width", 100, "height", 100,
                "direction", "up", "percent", 0.8
            ));
            return true;
        } catch (Exception e) {
        }

        return false;
    }

    /**
     * Loads all movies by first scrolling to top, then scrolling to the end of the list.
     * This is called lazily on first access.
     */
    private void loadAllMovies() {
        if (fullyLoaded) {
            return;
        }

        // First, scroll UP to make sure we're at the top of the list
        System.out.println("Scrolling to top of list...");
        for (int i = 0; i < 10; i++) {
            boolean scrolledUp = scrollUp();
            try {
                Thread.sleep(300);
            } catch (InterruptedException ignored) {
                Thread.currentThread().interrupt();
            }
            if (!scrolledUp) {
                System.out.println("Reached top of list");
                break;
            }
        }

        // Now process initial visible items at top
        int maxRankSeen = processVisibleItems();
        System.out.println("Initial load - max rank: " + maxRankSeen + ", cached: " + movieCache.size());

        // Then scroll DOWN through the entire list
        int noNewItemsCount = 0;

        while (true) {
            // Scroll down
            boolean scrolled = scrollDown();
            if (!scrolled) {
                System.out.println("Reached end of list. Max rank loaded: " + maxRankSeen + ", total cached: " + movieCache.size());
                fullyLoaded = true;
                return;
            }

            // Small wait for new items to render
            try {
                Thread.sleep(500);
            } catch (InterruptedException ignored) {
                Thread.currentThread().interrupt();
            }

            // Process newly visible items
            int newMaxRank = processVisibleItems();

            // Check if we made progress
            if (newMaxRank <= maxRankSeen) {
                noNewItemsCount++;
                if (noNewItemsCount >= 5) {
                    System.out.println("No new items after multiple scrolls. Max rank loaded: " + maxRankSeen + ", total cached: " + movieCache.size());
                    fullyLoaded = true;
                    return;
                }
            } else {
                noNewItemsCount = 0;
                maxRankSeen = newMaxRank;
            }
        }
    }

    /**
     * Ensures all movies are loaded, then gets the movie name at the given 1-based position.
     */
    public String getMovieNameAtRank(int rank) {
        loadAllMovies();
        MovieData data = movieCache.get(rank);
        return data != null ? data.name : null;
    }

    /**
     * Ensures all movies are loaded, then gets the rating for the movie at the given 1-based position.
     */
    public String getMovieRatingAtRank(int rank) {
        loadAllMovies();
        MovieData data = movieCache.get(rank);
        return data != null ? data.rating : null;
    }

    /**
     * Ensures all movies are loaded, then returns both name and rating for a given position.
     */
    public MovieData getMovieDataAtRank(int rank) {
        loadAllMovies();
        return movieCache.get(rank);
    }

    /**
     * Fetches only the movie at the specified rank without loading the entire list.
     * Scrolls until the requested rank is found, then returns it.
     * More efficient when you only need one specific rank.
     */
    public MovieData getMovieDataAtRankSingle(int rank) {
        // If already cached, return immediately
        if (movieCache.containsKey(rank)) {
            return movieCache.get(rank);
        }

        // If we've already fully loaded, just return from cache
        if (fullyLoaded) {
            return movieCache.get(rank);
        }

        // Need to search for this specific rank
        // First, scroll to top to start from the beginning
        System.out.println("Searching for rank " + rank + "...");
        for (int i = 0; i < 10; i++) {
            boolean scrolledUp = scrollUp();
            try {
                Thread.sleep(300);
            } catch (InterruptedException ignored) {
                Thread.currentThread().interrupt();
            }
            if (!scrolledUp) {
                System.out.println("Reached top of list");
                break;
            }
        }

        // Check if it's in the initial visible items
        int maxRankSeen = processVisibleItems();
        if (movieCache.containsKey(rank)) {
            System.out.println("Found rank " + rank + " in initial load");
            return movieCache.get(rank);
        }

        // If the requested rank is higher than what we've seen, scroll down until we find it
        int noNewItemsCount = 0;
        while (maxRankSeen < rank && noNewItemsCount < 5) {
            boolean scrolled = scrollDown();
            if (!scrolled) {
                System.out.println("Reached end of list, rank " + rank + " not found");
                fullyLoaded = true;
                return null;
            }

            try {
                Thread.sleep(500);
            } catch (InterruptedException ignored) {
                Thread.currentThread().interrupt();
            }

            int newMaxRank = processVisibleItems();

            if (movieCache.containsKey(rank)) {
                System.out.println("Found rank " + rank + " while scrolling");
                return movieCache.get(rank);
            }

            if (newMaxRank <= maxRankSeen) {
                noNewItemsCount++;
            } else {
                noNewItemsCount = 0;
                maxRankSeen = newMaxRank;
            }
        }

        // Not found
        System.out.println("Rank " + rank + " not found. Max rank loaded: " + maxRankSeen);
        return movieCache.get(rank);
    }

    /**
     * Convenience method to get just the movie name for a single rank.
     */
    public String getMovieNameAtRankSingle(int rank) {
        MovieData data = getMovieDataAtRankSingle(rank);
        return data != null ? data.name : null;
    }

    /**
     * Convenience method to get just the rating for a single rank.
     */
    public String getMovieRatingAtRankSingle(int rank) {
        MovieData data = getMovieDataAtRankSingle(rank);
        return data != null ? data.rating : null;
    }

    /**
     * Simple data class to hold movie info.
     */
    public static class MovieData {
        public final int rank;
        public final String name;
        public final String rating;

        public MovieData(int rank, String name, String rating) {
            this.rank = rank;
            this.name = name;
            this.rating = rating;
        }

        @Override
        public String toString() {
            return "Rank " + rank + ": " + name + " | Rating: " + rating;
        }
    }
}