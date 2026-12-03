package tests;

import base.BaseTest;
import driver.DriverFactory;
import pages.HomePage;
import org.testng.Assert;
import org.testng.annotations.Test;
import com.aventstack.extentreports.Status;

public class Scenario1_FlipkartBooks extends BaseTest {

    @Test(description = "Verify Flipkart navigation to Self Help category via Categories tab")
    public void verifyNavigationToSelfHelpCategory() {
        var driver = DriverFactory.getDriver();
        HomePage home = new HomePage(driver);

        // 1. Verify home screen is loaded
        Assert.assertTrue(home.isHomeScreenLoaded(), "Flipkart home screen did not load");
        super.test.log(Status.INFO, "Verified Flipkart home screen is loaded");

        // 2. Click on Categories tab using android uiautomator
        home.clickCategoriesTab();
        super.test.log(Status.INFO, "Clicked on Categories tab using android uiautomator selector");

        // 3. Click on Books & Media tab
        home.clickCategory("Books & Media");
        super.test.log(Status.INFO, "Clicked on Books & Media tab");

        // 4. Click on Self Help category
        home.clickCategoryOption("Self Help");
        super.test.log(Status.INFO, "Clicked on Self Help category");

        // 5. Click on the first available item
        home.clickFirstAvailableItem();
        super.test.log(Status.INFO, "Clicked on the first available item");

        // 6. Click on the bottom action bar
        home.clickBottomActionBar();
        super.test.log(Status.INFO, "Clicked on the bottom action bar");

        // 7. Click on the Cart button
        home.clickCartButton();
        super.test.log(Status.INFO, "Clicked on the Cart button");

        // 8. Validate delivery address
        String expectedAddress = "Hyderabad, Telangana";
        Assert.assertTrue(home.isAddressDisplayed(expectedAddress), "Delivery address did not match");
        super.test.log(Status.INFO, "Validated delivery address: " + expectedAddress);

        super.test.log(Status.PASS, "Flipkart navigation to Self Help category completed successfully");
    }
}