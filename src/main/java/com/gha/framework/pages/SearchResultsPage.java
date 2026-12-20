package com.gha.framework.pages;

import com.gha.framework.config.ConfigReader;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class SearchResultsPage extends BasePage {

    public static final String URL_REGEX = ".*/(search/hotels|booking/select_room).*";

    // ---------- Locators ----------
    private By viewRoomDetailsButton = By.xpath("//span[normalize-space()='VIEW ROOM DETAILS']/ancestor::*[self::button or self::a][1]");
    private By hotelName = By.xpath("//span[normalize-space()='" + ConfigReader.get("destination") + "']");
    private By hotelPrice = By.xpath("(//h5[starts-with(normalize-space(),'AED')])[1]");
    private By stayDates = By.xpath("//span[normalize-space()='Dates']/following-sibling::span[1]");
    private By roomGuests = By.xpath("//span[starts-with(normalize-space(),'ROOM 1')]");

    private String hotelPriceText;   // saved in selectFirstHotel(), e.g. "AED 1,250"

    public SearchResultsPage(WebDriver driver) {
        super(driver);
        waitForUrl(URL_REGEX);
    }

    // ---------- Actions ----------

    public HotelDetailsPage selectFirstHotel() {
        waitVisible(viewRoomDetailsButton);
        hotelPriceText = waitVisible(hotelPrice).getText().trim();   // read before leaving this page
        clickAndSwitchToNewTab(viewRoomDetailsButton);
        return new HotelDetailsPage(driver);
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

    // The price shown for the first hotel, e.g. 1250.0. Available after selectFirstHotel().
    public double getHotelPrice() {
        return readAmount(hotelPriceText);
    }
}
