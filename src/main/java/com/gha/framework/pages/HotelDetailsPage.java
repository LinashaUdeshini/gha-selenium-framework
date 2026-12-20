package com.gha.framework.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class HotelDetailsPage extends BasePage {

    // ---------- Locators ----------
    private By showRatesButton = By.xpath("(//button[contains(@class,'tid-showRatesBtn')])[1]");
    private By selectRateButton = By.xpath("(//button[contains(@class,'tid-selectBtn')])[1]");
    private By pricePerNight = By.xpath("(//div[contains(@class,'justify-between') and contains(@class,'pt-4') and contains(@class,'pb-1')]/span[starts-with(normalize-space(),'AED')])[1]");

    // Fees and conditions panel
    private By viewFeesLink = By.xpath("(//span[normalize-space()='View Total Stay Fees And Rate Conditions'])[1]");
    private By subTotal = By.xpath("(//span[contains(@class,'text-10-i') and starts-with(normalize-space(),'AED')])[1]");
    private By taxesAndFees = By.xpath("//span[normalize-space()='Applicable taxes & fees']/following-sibling::span[1]");
    private By serviceCharge = By.xpath("//span[contains(normalize-space(),'Service Charge')]/following-sibling::span[1]");
    private By vat = By.xpath("//span[contains(normalize-space(),'VAT')]/following-sibling::span[1]");
    private By municipalityFee = By.xpath("//span[contains(normalize-space(),'Municipality Fee')]/following-sibling::span[1]");
    private By grandTotal = By.xpath("//span[normalize-space()='grand total']/following-sibling::h5[1]");
    private By backToRatesButton = By.xpath("//button[contains(@class,'tid-backToRates')]");

    public HotelDetailsPage(WebDriver driver) {
        super(driver);
    }

    // ---------- Actions ----------

    public void showFirstRoomRates() {
        click(showRatesButton);
    }

    public void openFeesAndConditions() {
        click(viewFeesLink);
    }

    public void backToRates() {
        click(backToRatesButton);
    }

    public SignInModal selectRoomRate() {
        click(selectRateButton);
        return new SignInModal(driver);   // the Sign In popup opens next
    }

    // ---------- Readers (the fee rows are inside the panel, so call openFeesAndConditions() first) ----------

    // "AED 3,200/night" -> 3200.0
    public double getPricePerNight() {
        String text = waitVisible(pricePerNight).getText().split("/")[0];
        return readAmount(text);
    }

    public double getSubTotal() {
        return readAmount(waitVisible(subTotal).getText());
    }

    public double getTaxesAndFees() {
        return readAmount(waitVisible(taxesAndFees).getText());
    }

    public double getServiceCharge() {
        return readAmount(waitVisible(serviceCharge).getText());
    }

    public double getVat() {
        return readAmount(waitVisible(vat).getText());
    }

    public double getMunicipalityFee() {
        return readAmount(waitVisible(municipalityFee).getText());
    }

    public double getGrandTotal() {
        return readAmount(waitVisible(grandTotal).getText());
    }
}
