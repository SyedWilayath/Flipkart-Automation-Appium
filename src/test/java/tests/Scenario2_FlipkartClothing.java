package tests;

import base.BaseTest;
import driver.DriverFactory;
import pages.HomePage;
import org.testng.Assert;
import org.testng.annotations.Test;
import com.aventstack.extentreports.Status;

public class Scenario2_FlipkartClothing extends BaseTest {

    @Test(description = "Verify Flipkart navigation to Clothing category via Categories tab")
    public void verifyNavigationToClothingCategory() {
        var driver = DriverFactory.getDriver();
        HomePage home = new HomePage(driver);

        // 1. Verify home screen is loaded
        Assert.assertTrue(home.isHomeScreenLoaded(), "Flipkart home screen did not load");
        super.test.log(Status.INFO, "Verified Flipkart home screen is loaded");

        // 2. Click on Categories tab using android uiautomator
        home.clickCategoriesTab();
        super.test.log(Status.INFO, "Clicked on Categories tab using android uiautomator selector");

        // 3. Click on Fashion tab
        home.clickCategory("Fashion");
        super.test.log(Status.INFO, "Clicked on Fashion tab");

        // 4. Scroll to and click on Kurta Sets category
        home.scrollToCategoryOption("Kurta Sets");
        home.clickCategoryOption("Kurta Sets");
        super.test.log(Status.INFO, "Click Kurta Sets category");

        // 5. Click on the first available item
        home.clickFirstAvailableItem();
        super.test.log(Status.INFO, "Clicked on the first available item");

        // 6. Click on Buy at button
        home.clickBuyNowButton();
        super.test.log(Status.INFO, "Clicked on Buy at button");

        // 7. Select size S
        home.selectSize("S");
        super.test.log(Status.INFO, "Selected size S");

        // 8. Click Continue button
        home.clickContinueButton();
        super.test.log(Status.INFO, "Clicked Continue button");

        // 9. Validate delivery address
        String expectedAddress = "Hyderabad, Telangana";
        Assert.assertTrue(home.isAddressDisplayed(expectedAddress), "Delivery address did not match");
        super.test.log(Status.INFO, "Validated delivery address: " + expectedAddress);

        super.test.log(Status.PASS, "Flipkart navigation to Self Help category completed successfully");
    }
}