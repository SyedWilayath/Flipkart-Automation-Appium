package tests;

import base.BaseTest;
import com.aventstack.extentreports.Status;
import driver.DriverFactory;
import org.apache.logging.log4j.Logger;
import org.testng.Assert;
import org.testng.annotations.Test;
import pages.HomePage;
import pages.SignInPage;
import utils.LoggerUtils;

public class Scenario1_SignInToIMDb extends BaseTest {
    private static final Logger logger = LoggerUtils.getLogger(Scenario1_SignInToIMDb.class);

    @Test(description = "Verify Facebook Login is unavailable")
    public void verifyFacebookLoginUnavailable() {
        var driver = DriverFactory.getDriver();
        HomePage home = new HomePage(driver);
        home.openProfile();
        test.log(Status.INFO, "Opened Profile");

        SignInPage signIn = new SignInPage(driver);
        signIn.clickSignInSignUp();
        test.log(Status.INFO, "Clicked 'Sign in / Sign up'");

        signIn.clickSignInExistingAccount();
        test.log(Status.INFO, "Clicked 'Sign in to an existing account'");

        // 1. Verify Page Loaded
        Assert.assertTrue(signIn.isPageLoaded(), "Sign in page did not load successfully");
        test.log(Status.PASS, "Sign in page loaded successfully");

        // 2. Verify Page Header
        String pageHeader = signIn.getPageHeader();
        test.log(Status.INFO, "Page header: " + pageHeader);
        Assert.assertNotNull(pageHeader, "Page header should not be null");
        Assert.assertFalse(pageHeader.isEmpty(), "Page header should not be empty");
        test.log(Status.PASS, "Page header verified: " + pageHeader);

        // 3. Verify Links displayed
        int linksCount = signIn.getSignInLinks().size();
        test.log(Status.INFO, "Number of sign-in options displayed: " + linksCount);
        Assert.assertTrue(linksCount > 0, "No sign-in links displayed on page");

        // 4. Validate non-presence of 'Sign in with Facebook' button
        boolean isFacebookPresent = signIn.isFacebookSignInPresent();
        test.log(Status.INFO, "Is Facebook sign-in option present: " + isFacebookPresent);
        Assert.assertFalse(isFacebookPresent,
                "Sign in with Facebook button should NOT be present (Facebook login is unavailable)");
        test.pass("Verified that 'Sign in with Facebook' option is not present (unavailable) on the page");
    }
}
