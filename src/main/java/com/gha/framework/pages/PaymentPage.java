package com.gha.framework.pages;

import com.gha.framework.config.ConfigReader;
import org.openqa.selenium.By;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

// Final page of the flow. Tests read the booking summary and guest details. Card details are never entered.
public class PaymentPage extends BasePage {

    private static final String PAYMENT_URL_REGEX = "(?i).*/booking/your_details.*";

    // ---------- Locators ----------
    private By hotelName = By.xpath("//span[normalize-space()='" + ConfigReader.get("destination") + "']");
    private By stayDates = By.xpath("//span[normalize-space()='Dates']/following-sibling::span[1]");
    private By roomGuests = By.xpath("//span[starts-with(normalize-space(),'ROOM 1')]");
    private By subTotal = By.xpath("(//span[normalize-space()='subtotal']/following-sibling::span[1])[2]");
    private By taxes = By.xpath("(//span[normalize-space()='Applicable taxes & fees']/following-sibling::span[1])[2]");
    private By grandTotal = By.xpath("(//span[normalize-space()='grand total']/following-sibling::*[self::h4 or self::h5][1])[2]");

    // Guest information card
    private By guestName = By.xpath("//span[normalize-space()='guest information']/following-sibling::span[1]");
    private By guestMembership = By.xpath("//span[normalize-space()='guest information']/following-sibling::span[2]");
    private By guestEmail = By.xpath("//span[normalize-space()='guest information']/following-sibling::span[3]");

    public PaymentPage(WebDriver driver) {
        super(driver);
    }

    // ---------- Arrival ----------

    public static boolean isPaymentUrl(String url) {
        return url != null && url.matches(PAYMENT_URL_REGEX);
    }

    public boolean isLoaded() {
        try {
            wait.until(ExpectedConditions.urlMatches(PAYMENT_URL_REGEX));
            return true;
        } catch (TimeoutException e) {
            return false;
        }
    }

    // ---------- Readers ----------

    public String getHotelName() {
        return waitVisible(hotelName).getText().trim();
    }

    public LocalDate getCheckInDate() {
        return readCheckInDate(waitVisible(stayDates).getText());
    }

    public LocalDate getCheckOutDate() {
        return readCheckOutDate(waitVisible(stayDates).getText());
    }

    public int getNights() {
        return (int) ChronoUnit.DAYS.between(getCheckInDate(), getCheckOutDate());
    }

    public int getAdults() {
        return readAdults(waitVisible(roomGuests).getText());
    }

    public double getSubTotal() {
        return readAmount(waitVisible(subTotal).getText());
    }

    public double getTaxes() {
        return readAmount(waitVisible(taxes).getText());
    }

    public double getGrandTotal() {
        return readAmount(waitVisible(grandTotal).getText());
    }

    public String getGuestName() {
        return waitVisible(guestName).getText().trim();
    }

    public String getGuestEmail() {
        return waitVisible(guestEmail).getText().trim();
    }

    // The membership line looks like "SILVER member - 1234567890". Returns the number after the dash.
    public String getMemberNumber() {
        String text = waitVisible(guestMembership).getText().trim();
        return text.substring(text.lastIndexOf("-") + 1).trim();
    }
}
