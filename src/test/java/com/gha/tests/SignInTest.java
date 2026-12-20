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

// The site checks email and password together and shows one generic error in the same popup
public class SignInTest extends BaseTest {

    // A deliberately wrong dummy value. It is not a real password.
    private static final String WRONG_PASSWORD = "Wrong-Password-1!";
    private static final String EXPECTED_ERROR = "wrong username or password";

    // Makes ONE failed attempt. Never put it in a loop: repeated attempts can lock the account or trigger bot protection.
    @Test(groups = "login", description = "Negative: a wrong password shows an error in the popup and does not reach the payment page")
    public void wrongPasswordIsRejectedAndPaymentPageIsNotReached() {
        SoftAssert soft = new SoftAssert();

        SignInModal signIn = openSignInPopup();
        signIn.attemptSignIn(ConfigReader.getSecret("login.email"), WRONG_PASSWORD);

        String errorText = signIn.getErrorMessageText();
        checkEquals(soft, "Error message says 'Wrong username or password'", errorText.toLowerCase().contains(EXPECTED_ERROR), true);
        checkEquals(soft, "Popup still showing the password field", signIn.isPasswordStepDisplayed(), true);
        checkEquals(soft, "Payment page opened", PaymentPage.isPaymentUrl(driver.getCurrentUrl()), false);

        soft.assertAll();
    }

    // Search, open the first hotel, show its rates, select a rate, and return the Sign In popup
    private SignInModal openSignInPopup() {
        HomePage home = fillSearchForm();
        SearchResultsPage results = home.clickSearch();
        HotelDetailsPage details = results.selectFirstHotel();
        details.showFirstRoomRates();
        SignInModal signIn = details.selectRoomRate();
        Assert.assertTrue(signIn.isDisplayed(), "The Sign In popup should open after selecting a rate");
        return signIn;
    }
}
