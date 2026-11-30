package pages;

import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.pagefactory.AppiumFieldDecorator;
import utils.WaitUtils;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;

public class SearchPage {
    private AndroidDriver driver;

    @FindBy(id = "com.imdb.mobile:id/search_src_text")
    private WebElement searchInput;

    @FindBy(id = "com.imdb.mobile:id/search_result_list")
    private WebElement resultsList;

    public SearchPage(AndroidDriver driver) {
        this.driver = driver;
        PageFactory.initElements(new AppiumFieldDecorator(driver), this);
    }

    public void searchMovie(String movieName) {
        WaitUtils.waitForClickable(driver, searchInput).clear();
        WaitUtils.waitForClickable(driver, searchInput).sendKeys(movieName);
        // Assume the keyboard hides automatically and results load
    }

    public void searchMovie(String movieName, String year) {
        searchMovie(movieName + " " + year);
    }

    // Placeholder for selecting first result; actual locator depends on UI
    public void selectFirstResult() {
        // Assuming each result is a LinearLayout inside the results list
        WebElement firstResult = resultsList.findElements(By.className("android.widget.LinearLayout")).get(0);
        WaitUtils.waitForClickable(driver, firstResult).click();
    }
}
