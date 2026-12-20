package com.gha.tests;

import com.gha.framework.pages.HomePage;
import com.gha.framework.pages.SearchResultsPage;
import org.testng.annotations.Test;
import org.testng.asserts.SoftAssert;

import java.time.temporal.ChronoUnit;

public class SearchTest extends BaseTest {

    private static final String EXPECTED_DESTINATION_ERROR = "Please enter a city, country, brand or hotel to start searching.";

    @Test(description = "Positive: the results page shows the hotel, dates, nights and guests that were searched")
    public void searchResultsMatchSearchCriteria() {
        SoftAssert soft = new SoftAssert();

        HomePage home = fillSearchForm();
        SearchResultsPage results = home.clickSearch();

        int expectedNights = (int) ChronoUnit.DAYS.between(home.getCheckIn(), home.getCheckOut());

        checkEquals(soft, "Hotel name", results.getHotelName().toLowerCase(), home.getDestination().trim().toLowerCase());
        checkEquals(soft, "Check-in date", results.getCheckInDate(), home.getCheckIn());
        checkEquals(soft, "Check-out date", results.getCheckOutDate(), home.getCheckOut());
        checkEquals(soft, "Number of nights", results.getNights(), expectedNights);
        checkEquals(soft, "Number of adults", results.getAdults(), home.getAdults());

        soft.assertAll();
    }

    @Test(description = "Negative: searching with no destination shows a validation message and does not open a results page")
    public void searchWithoutDestinationDoesNotOpenResults() {
        SoftAssert soft = new SoftAssert();

        HomePage home = new HomePage(driver);
        home.open();
        checkEquals(soft, "Destination box starts empty", home.getDestinationText().trim().isEmpty(), true);

        home.tryClickSearch();

        checkEquals(soft, "Validation message", home.getDestinationErrorText(), EXPECTED_DESTINATION_ERROR);
        checkEquals(soft, "Results page opened after search with no destination", home.isResultsPageOpen(5), false);
        checkEquals(soft, "Current URL is a results URL", driver.getCurrentUrl().matches(SearchResultsPage.URL_REGEX), false);

        soft.assertAll();
    }
}
