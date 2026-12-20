package com.gha.framework.pages;

import com.gha.framework.config.ConfigReader;
import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebDriverException;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chromium.HasCdp;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.time.LocalDate;
import java.time.format.TextStyle;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class HomePage extends BasePage {

    // ---------- Locators ----------
    private By destinationInput = By.xpath("//input[@placeholder='Where to go next?' and contains(@class,'tid-inputSearch')]");
    private By destinationError = By.xpath("//*[contains(text(),'start searching')]");
    private By guestPicker = By.xpath("(//button | //*[@role='button'])[contains(@aria-label,'uest') or contains(@aria-label,'dult') or contains(@aria-label,'oom')][1]");
    private By addAdultButton = By.xpath("(//button[contains(@aria-label,'dult') and (contains(@aria-label,'dd') or contains(@aria-label,'ncrease'))])[1]");
    private By searchButton = By.cssSelector("button.tid-SearchBtn[aria-label='search']");

    // Calendar
    private By checkInDateField = By.xpath("//input[contains(@class,'tid-startingDate')]");
    private By calendarGrid = By.xpath("//div[contains(@class,'nice-dates-grid')]");
    private By calendarMonthLabel = By.xpath("//span[contains(@class,'nice-dates-navigation_current')]");
    private By nextMonthButton = By.xpath("//a[contains(@class,'nice-dates-navigation_next')]");
    private By datesDoneButton = By.xpath("(//button[contains(.,'Done') or contains(.,'DONE') or contains(.,'Apply') or contains(.,'APPLY') or contains(.,'Confirm') or contains(.,'CONFIRM')])[1]");

    // Values saved while the test runs, so later pages can be compared with them
    private String destination;
    private LocalDate checkIn;
    private LocalDate checkOut;
    private int adults;

    public HomePage(WebDriver driver) {
        super(driver);
    }

    // ---------- Actions ----------

    // Gives the site permission to use the location before it asks (Chrome and Edge only)
    public void allowLocationAccess() {
        if (driver instanceof HasCdp) {
            String origin = ConfigReader.get("base.url");
            if (origin.endsWith("/")) {
                origin = origin.substring(0, origin.length() - 1);
            }
            Map<String, Object> parameters = new HashMap<>();
            parameters.put("origin", origin);
            parameters.put("permissions", Arrays.asList("geolocation"));
            ((HasCdp) driver).executeCdpCommand("Browser.grantPermissions", parameters);
        }
    }

    public void open() {
        allowLocationAccess();
        driver.get(ConfigReader.get("base.url"));
    }

    public void enterDestination(String destinationText) {
        type(destinationInput, destinationText);
        By suggestion = By.xpath("//button[@type='button' and contains(@class,'tid-acItem') and @value='" + destinationText + "']");
        if (isVisible(suggestion, 5)) {
            click(suggestion);
        } else {
            waitVisible(destinationInput).sendKeys(Keys.ENTER);
        }
    }

    // Check-in is today + daysAhead, check-out is check-in + nights
    public void selectDates(int daysAhead, int nights) {
        checkIn = LocalDate.now().plusDays(daysAhead);
        checkOut = checkIn.plusDays(nights);

        click(checkInDateField);
        waitVisible(calendarGrid);
        pickDay(checkIn);
        pickDay(checkOut);
        clickIfPresent(datesDoneButton, 2);
    }

    // The picker normally starts with 2 adults, so it is only used when the page shows something else
    public void setAdults(int numberOfAdults) {
        adults = numberOfAdults;
        By alreadySet = By.xpath("//*[contains(normalize-space(.),'" + adults + " Adult') or contains(normalize-space(.),'" + adults + " adult')][not(*)]");
        if (isVisible(alreadySet, 2)) {
            return;
        }
        click(guestPicker);
        for (int i = 1; i < adults; i++) {
            click(addAdultButton);
        }
    }

    public SearchResultsPage clickSearch() {
        destination = waitVisible(destinationInput).getAttribute("value");   // read before leaving this page
        WebElement button = findFirstVisible(searchButton);
        wait.until(ExpectedConditions.elementToBeClickable(button));
        button.click();
        return new SearchResultsPage(driver);
    }

    // For the negative test: a blocked click is a valid result, so errors are ignored
    public void tryClickSearch() {
        WebElement button = findFirstVisible(searchButton);
        try {
            button.click();
        } catch (WebDriverException e) {
            System.out.println("The Search click was blocked: " + e.getMessage());
        }
    }

    // ---------- Readers ----------

    public boolean isResultsPageOpen(int seconds) {
        try {
            new WebDriverWait(driver, Duration.ofSeconds(seconds))
                    .until(ExpectedConditions.urlMatches(SearchResultsPage.URL_REGEX));
            return true;
        } catch (TimeoutException e) {
            return false;
        }
    }

    public String getDestinationText() {
        String value = waitVisible(destinationInput).getAttribute("value");
        if (value == null) {
            return "";
        }
        return value;
    }

    // The message shown under the destination box, or "" if none appears within 5 seconds
    public String getDestinationErrorText() {
        if (isVisible(destinationError, 5)) {
            return driver.findElement(destinationError).getText().trim();
        }
        return "";
    }

    public String getDestination() {
        return destination;
    }

    public LocalDate getCheckIn() {
        return checkIn;
    }

    public LocalDate getCheckOut() {
        return checkOut;
    }

    public int getAdults() {
        return adults;
    }

    // ---------- Calendar helpers ----------

    private void pickDay(LocalDate date) {
        String targetMonth = date.getMonth().getDisplayName(TextStyle.FULL, Locale.ENGLISH).toLowerCase();

        // Click "next" until the calendar shows the target month
        for (int i = 0; i < 13; i++) {
            String shownMonth = waitVisible(calendarMonthLabel).getText();
            if (shownMonth.toLowerCase().contains(targetMonth)) {
                break;
            }
            click(nextMonthButton);
            wait.until(ExpectedConditions.not(ExpectedConditions.textToBe(calendarMonthLabel, shownMonth)));
        }
        click(dayCell(date.getDayOfMonth()));
    }

    // A selectable day of the shown month: not greyed out ("-outside") and not in the past ("-disabled")
    private By dayCell(int day) {
        return By.xpath("//span[contains(@class,'nice-dates-day') and not(contains(@class,'-outside')) and not(contains(@class,'-disabled'))]"
                + "[span[contains(@class,'nice-dates-day_date') and normalize-space()='" + day + "']]");
    }
}
