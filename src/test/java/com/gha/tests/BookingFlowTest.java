package com.gha.tests;

import com.gha.framework.config.ConfigReader;
import com.gha.framework.pages.HomePage;
import com.gha.framework.pages.HotelDetailsPage;
import com.gha.framework.pages.PaymentPage;
import com.gha.framework.pages.SearchResultsPage;
import com.gha.framework.pages.SignInModal;
import org.testng.Assert;
import org.testng.annotations.Test;
import org.testng.asserts.SoftAssert;

import java.time.temporal.ChronoUnit;

public class BookingFlowTest extends BaseTest {

    @Test(groups = "login", description = "Positive: a signed-in user reaches the payment page and the booking summary matches the search")
    public void userCanReachPaymentPageWithMatchingSummary() {
        SoftAssert soft = new SoftAssert();

        // 1. Search. Keep the home page object, because later pages are compared with it
        HomePage home = fillSearchForm();
        SearchResultsPage results = home.clickSearch();
        String hotelName = results.getHotelName();   // read before this page is left

        // 2. Hotel details: open the fees panel and read the prices that the payment page must repeat
        HotelDetailsPage details = results.selectFirstHotel();
        details.showFirstRoomRates();
        details.openFeesAndConditions();
        double subTotal = details.getSubTotal();
        double taxes = details.getTaxesAndFees();
        double grandTotal = details.getGrandTotal();
        details.backToRates();

        // 3. Select the rate and sign in (all private values come from environment variables or -D options)
        SignInModal signInModal = details.selectRoomRate();
        String email = ConfigReader.getSecret("login.email");
        PaymentPage payment = signInModal.signIn(email, ConfigReader.getSecret("login.password"));

        // 4. Payment page: confirm we arrived, then check the summary and guest details. Card details are never entered.
        Assert.assertTrue(payment.isLoaded(), "Expected the payment URL but was: " + driver.getCurrentUrl());

        int expectedNights = (int) ChronoUnit.DAYS.between(home.getCheckIn(), home.getCheckOut());

        checkEquals(soft, "Hotel name", payment.getHotelName().toLowerCase(), hotelName.trim().toLowerCase());
        checkEquals(soft, "Check-in date", payment.getCheckInDate(), home.getCheckIn());
        checkEquals(soft, "Check-out date", payment.getCheckOutDate(), home.getCheckOut());
        checkEquals(soft, "Number of nights", payment.getNights(), expectedNights);
        checkEquals(soft, "Number of adults", payment.getAdults(), home.getAdults());
        checkAmount(soft, "Sub total", payment.getSubTotal(), subTotal);
        checkAmount(soft, "Taxes & fees", payment.getTaxes(), taxes);
        checkAmount(soft, "Grand total", payment.getGrandTotal(), grandTotal);
        checkAmount(soft, "Grand total = sub total + taxes", payment.getGrandTotal(), payment.getSubTotal() + payment.getTaxes());

        checkEquals(soft, "Guest name", payment.getGuestName().toLowerCase(), ConfigReader.getSecret("guest.name").toLowerCase());
        checkEquals(soft, "Guest email", payment.getGuestEmail().toLowerCase(), email.toLowerCase());
        checkEquals(soft, "Member number", payment.getMemberNumber(), ConfigReader.getSecret("guest.member.number"));

        soft.assertAll();
    }
}
