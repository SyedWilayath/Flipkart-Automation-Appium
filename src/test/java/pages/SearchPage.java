package pages;

import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.pagefactory.AppiumFieldDecorator;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;
import utils.WaitUtils;

import java.util.List;

public class SearchPage {
    private AndroidDriver driver;

    @FindBy(id = "com.flipkart.android:id/product_list")
    private WebElement productListContainer;

    @FindBy(xpath = "//androidx.recyclerview.widget.RecyclerView[@resource-id='com.flipkart.android:id/product_list']//android.view.ViewGroup[@clickable='true']")
    private List<WebElement> productCards;

    @FindBy(id = "com.flipkart.android:id/search_input")
    private WebElement searchInput;

    @FindBy(id = "com.flipkart.android:id/search_button")
    private WebElement searchButton;

    @FindBy(id = "com.flipkart.android:id/filter_button")
    private WebElement filterButton;

    @FindBy(id = "com.flipkart.android:id/et_min_price")
    private WebElement minPriceInput;

    @FindBy(id = "com.flipkart.android:id/et_max_price")
    private WebElement maxPriceInput;

    @FindBy(id = "com.flipkart.android:id/btn_apply_filter")
    private WebElement applyFilterButton;

    @FindBy(xpath = "//android.widget.CheckBox[contains(@text, 'Apple') or contains(@text, 'Samsung') or contains(@text, 'OnePlus') or contains(@text, 'Xiaomi')]")
    private List<WebElement> brandCheckboxes;

    @FindBy(xpath = "//android.widget.RadioButton[contains(@text, '★')]")
    private List<WebElement> ratingOptions;

    public SearchPage(AndroidDriver driver) {
        this.driver = driver;
        PageFactory.initElements(new AppiumFieldDecorator(driver), this);
    }

    public void enterSearchQuery(String query) {
        WaitUtils.waitForVisibility(driver, searchInput).sendKeys(query);
    }

    public void clickSearch() {
        WaitUtils.waitForClickable(driver, searchButton).click();
    }

    public void openFilter() {
        WaitUtils.waitForClickable(driver, filterButton).click();
    }

    public void applyPriceFilter(String minPrice, String maxPrice) {
        WaitUtils.waitForVisibility(driver, minPriceInput).sendKeys(minPrice);
        WaitUtils.waitForVisibility(driver, maxPriceInput).sendKeys(maxPrice);
        WaitUtils.waitForClickable(driver, applyFilterButton).click();
    }

    public void selectBrand(String brandName) {
        for (WebElement checkbox : brandCheckboxes) {
            if (checkbox.getText().contains(brandName)) {
                WaitUtils.waitForClickable(driver, checkbox).click();
                break;
            }
        }
    }

    public void selectRating(String ratingText) {
        for (WebElement radio : ratingOptions) {
            if (radio.getText().contains(ratingText)) {
                WaitUtils.waitForClickable(driver, radio).click();
                break;
            }
        }
    }

    public int getProductCount() {
        return productCards.size();
    }

    public String getFirstProductPrice() {
        if (!productCards.isEmpty()) {
            try {
                WebElement firstCard = productCards.get(0);
                WebElement priceElement = firstCard.findElement(By.id("com.flipkart.android:id/product_price"));
                return priceElement.getText();
            } catch (Exception e) {
                return "Price not found";
            }
        }
        return "";
    }

    public String getFirstProductName() {
        if (!productCards.isEmpty()) {
            try {
                WebElement firstCard = productCards.get(0);
                WebElement nameElement = firstCard.findElement(By.id("com.flipkart.android:id/product_name"));
                return nameElement.getText();
            } catch (Exception e) {
                return "Name not found";
            }
        }
        return "";
    }
}