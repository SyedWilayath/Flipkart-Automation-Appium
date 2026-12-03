package tests;

import base.BaseTest;
import com.aventstack.extentreports.Status;
import driver.DriverFactory;
import org.testng.Assert;
import org.testng.annotations.Test;
import pages.AccountPage;
import pages.HomePage;

public class Scenario3_FlipkartAddAddress extends BaseTest {

    @Test(description = "Verify adding a new saved address in Flipkart Account")
    public void verifyAddNewAddress() {
        var driver = DriverFactory.getDriver();
        HomePage home = new HomePage(driver);
        AccountPage accountPage = new AccountPage(driver);

        // 1. Verify home screen is loaded
        Assert.assertTrue(home.isHomeScreenLoaded(), "Flipkart home screen did not load");
        super.test.log(Status.INFO, "Verified Flipkart home screen is loaded");

        // 2. Click Account tab
        accountPage.clickAccountTab();
        super.test.log(Status.INFO, "Clicked Account tab");

        // 3. Scroll down and click Saved addresses
        accountPage.clickSavedAddresses();
        super.test.log(Status.INFO, "Clicked Saved addresses");

        // 4. Click Add New
        accountPage.clickAddNew();
        super.test.log(Status.INFO, "Clicked Add New");

        // 5. Handle 'Only this time' location permission popup if present
        accountPage.clickOnlyThisTimeIfPresent();

        // 6. Click 'Away from my location'
        accountPage.clickAwayFromMyLocation();
        super.test.log(Status.INFO, "Clicked Away from my location");

        // 7. Type Hyderabad and select dropdown option
        accountPage.searchAndSelectLocation("Hyderabad");
        super.test.log(Status.INFO, "Selected Hyderabad from location dropdown");

        // 8. Click 'Add address Details'
        accountPage.clickAddAddressDetails();
        super.test.log(Status.INFO, "Clicked Add address Details");

        // 9. Enter flat no, name, phone, select Home, and Save address
        String flatNo = "1234";
        String name = "TEST USER";
        String phone = "9393978995";
        accountPage.fillAddressDetailsAndSave(flatNo, name, phone);
        super.test.log(Status.INFO, "Saved new address");

        // 10. Validate saved name, address, and contact
        Assert.assertTrue(accountPage.isSavedAddressDisplayed(name, flatNo, phone),
                "Saved address details (name, address, or phone) did not match");
        super.test.log(Status.PASS, "New address added, saved, and validated successfully");
    }
}
