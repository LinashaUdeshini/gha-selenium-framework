package com.gha.tests;

import com.gha.framework.pages.HomePage;
import com.gha.framework.pages.HotelDetailsPage;
import com.gha.framework.pages.SearchResultsPage;
import org.testng.annotations.Test;
import org.testng.asserts.SoftAssert;

public class PricingTest extends BaseTest {

    @Test(description = "Positive: the hotel details page price, taxes and grand total are consistent with the results page")
    public void roomRatePricesAndTaxesAreConsistent() {
        SoftAssert soft = new SoftAssert();

        HomePage home = fillSearchForm();
        SearchResultsPage results = home.clickSearch();
        HotelDetailsPage details = results.selectFirstHotel();
        details.showFirstRoomRates();
        details.openFeesAndConditions();

        double resultsPrice = results.getHotelPrice();
        double subTotal = details.getSubTotal();
        double taxesAndFees = details.getTaxesAndFees();
        double taxBreakdown = details.getServiceCharge() + details.getVat() + details.getMunicipalityFee();
        double grandTotal = details.getGrandTotal();

        checkAmountWithin(soft, "Price per night = results page price (results page is rounded)", details.getPricePerNight(), resultsPrice, 1.0);
        checkAmountWithin(soft, "Sub total for one night = results page price (results page is rounded)", subTotal, resultsPrice, 1.0);
        checkAmount(soft, "Taxes & fees = service charge + VAT + municipality fee", taxesAndFees, taxBreakdown);
        checkAmount(soft, "Grand total = sub total + taxes & fees", grandTotal, subTotal + taxesAndFees);

        soft.assertAll();
    }
}
