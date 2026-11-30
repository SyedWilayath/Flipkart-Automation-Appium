package tests;

import com.aventstack.extentreports.Status;

import base.BaseTest;
import driver.DriverFactory;
import pages.HomePage;
import pages.TopChartsPage;
import utils.LoggerUtils;

import org.apache.logging.log4j.Logger;
import org.testng.Assert;
import org.testng.annotations.Test;

public class Scenario2_VerifyTop10Movie extends BaseTest {
    private static final Logger logger = LoggerUtils.getLogger(Scenario2_VerifyTop10Movie.class);

//    @Test(description = "Validate all 10 movies in IMDb Top 10 this week")
//    public void verifyTop10Movie() {
//        var driver = DriverFactory.getDriver();
//        HomePage home = new HomePage(driver);
//        home.openTopCharts();
//        test.log(Status.INFO, "Navigated to Top Charts");
//
//        TopChartsPage topCharts = new TopChartsPage(driver);
//
//        // Now fetch all 10 movies
//        test.log(Status.INFO, "Fetching all Top 10 movies...");
//        for (int rank = 1; rank <= 10; rank++) {
//            String name = topCharts.getMovieNameAtRank(rank);
//            String rating = topCharts.getMovieRatingAtRank(rank);
//
//            String logMsg = String.format("Rank %d: %s | Rating: %s", rank, name, rating);
//            test.log(Status.INFO, logMsg);
//            logger.info(logMsg);
//            System.out.println(logMsg);
//
//            Assert.assertNotNull(name, "Movie name at rank " + rank + " should not be null");
//            Assert.assertFalse(name.isEmpty(), "Movie name at rank " + rank + " should not be empty");
//        }
//
//        test.pass("Top 10 movie validation passed - all 10 movies fetched and logged");
//    }

    @Test(description = "Validate single movie fetch by rank using new single-rank method")
    public void verifySingleRankFetch() {
        var driver = DriverFactory.getDriver();
        HomePage home = new HomePage(driver);
        home.openTopCharts();
        test.log(Status.INFO, "Navigated to Top Charts");

        TopChartsPage topCharts = new TopChartsPage(driver);

        // Test fetching just rank 10
        test.log(Status.INFO, "Fetching only rank 10 using single-rank method...");
        String name3 = topCharts.getMovieNameAtRankSingle(10);
        String rating3 = topCharts.getMovieRatingAtRankSingle(10);

        String logMsg3 = String.format("Rank 10: %s | Rating: %s", name3, rating3);
        test.log(Status.INFO, logMsg3);
        logger.info(logMsg3);
        System.out.println(logMsg3);

        Assert.assertNotNull(name3, "Movie name at rank 10 should not be null");
        Assert.assertFalse(name3.isEmpty(), "Movie name at rank 10 should not be empty");

        test.pass("Single rank fetch validation passed");
    }
}