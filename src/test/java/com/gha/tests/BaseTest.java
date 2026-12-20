package com.gha.tests;

import com.gha.framework.config.ConfigReader;
import com.gha.framework.driver.DriverFactory;
import com.gha.framework.pages.HomePage;
import com.gha.framework.utils.ScreenshotUtil;
import org.openqa.selenium.WebDriver;
import org.testng.ITestResult;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.asserts.SoftAssert;

import java.util.Objects;

public class BaseTest {

    protected WebDriver driver;

    @BeforeMethod(alwaysRun = true)
    public void setUp() {
        driver = DriverFactory.createDriver();
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown(ITestResult result) {
        if (driver != null) {
            if (result.getStatus() == ITestResult.FAILURE) {
                ScreenshotUtil.capture(driver, result.getName());
            }
            driver.quit();
        }
    }

    // Opens the home page and fills destination, dates and adults from config. Does not click Search.
    protected HomePage fillSearchForm() {
        HomePage home = new HomePage(driver);
        home.open();
        home.enterDestination(ConfigReader.get("destination"));
        home.selectDates(ConfigReader.getInt("checkin.days.ahead"), ConfigReader.getInt("stay.nights"));
        home.setAdults(ConfigReader.getInt("adults"));
        return home;
    }

    // ---------- Checks: print one PASS/FAIL line and record it in the soft assert ----------

    protected void checkEquals(SoftAssert soft, String name, Object actual, Object expected) {
        boolean passed = Objects.equals(actual, expected);
        printResult(name, expected, actual, passed);
        soft.assertEquals(actual, expected, name);
    }

    // For money values: equal if they differ by 0.01 or less
    protected void checkAmount(SoftAssert soft, String name, double actual, double expected) {
        boolean passed = Math.abs(actual - expected) <= 0.01;
        printResult(name, expected, actual, passed);
        soft.assertTrue(passed, name + " - expected " + expected + " but found " + actual);
    }

    // For money values that may be rounded: equal if they differ by no more than the given tolerance
    protected void checkAmountWithin(SoftAssert soft, String name, double actual, double expected, double tolerance) {
        boolean passed = Math.abs(actual - expected) <= tolerance;
        printResult(name, expected, actual, passed);
        soft.assertTrue(passed, name + " - expected " + expected + " (+/- " + tolerance + ") but found " + actual);
    }

    private void printResult(String name, Object expected, Object actual, boolean passed) {
        String result = passed ? "PASS" : "FAIL";
        System.out.println(result + " | " + name + " | expected: " + expected + " | actual: " + actual);
    }
}
