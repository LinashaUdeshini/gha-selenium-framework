package com.gha.framework.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

// The Sign In popup that opens after a room rate is selected
public class SignInModal extends BasePage {

    private String dialog = "//div[@role='dialog']";

    // ---------- Locators ----------
    private By emailInput = By.xpath(dialog + "//input[contains(@class,'tid-inputUserName')]");
    private By passwordInput = By.xpath(dialog + "//input[contains(@class,'tid-inputUserPass')]");
    private By continueButton = By.xpath(dialog + "//button[contains(@class,'tid-signInButton')]");
    private By captchaChallenge = By.xpath("//iframe[contains(@src,'recaptcha') and contains(@src,'bframe')]");
    // The site shows: "Wrong username or password. Please try to reset password" (the last words are a link)
    private By errorMessage = By.xpath(dialog + "//span[contains(@class,'text-danger')][.//a[contains(@href,'forgot_password')]]");

    public SignInModal(WebDriver driver) {
        super(driver);
    }

    // ---------- Actions ----------

    // True if the popup is showing. Does not fail when it is missing.
    public boolean isDisplayed() {
        return isVisible(emailInput, 5);
    }

    public void enterEmail(String email) {
        type(emailInput, email);
    }

    public void clickContinue() {
        click(continueButton);
    }

    public void enterPassword(String password) {
        type(passwordInput, password);
    }

    public void clickSignIn() {
        click(continueButton);   // the same button is used for Continue and Sign In
    }

    // Runs the whole sign-in and stays on the popup, so a test can read an error message
    public void attemptSignIn(String email, String password) {
        enterEmail(email);
        clickContinue();
        enterPassword(password);
        clickSignIn();
        waitForManualCaptcha();
    }

    // Positive path: sign in, then the payment page opens
    public PaymentPage signIn(String email, String password) {
        if (isDisplayed()) {
            attemptSignIn(email, password);
        }
        return new PaymentPage(driver);
    }

    // If a CAPTCHA appears, a person must solve it in the browser. The test never bypasses it.
    public void waitForManualCaptcha() {
        if (isVisible(captchaChallenge, 5)) {
            System.out.println(">>> CAPTCHA shown. Solve it in the browser window now.");
            new WebDriverWait(driver, Duration.ofMinutes(2))
                    .until(ExpectedConditions.invisibilityOfElementLocated(captchaChallenge));
        }
    }

    // ---------- Readers ----------

    // The error text shown in the popup, or "" if none appears within 8 seconds
    public String getErrorMessageText() {
        if (isVisible(errorMessage, 8)) {
            return driver.findElement(errorMessage).getText().trim();
        }
        return "";
    }

    // True while the password box is still showing
    public boolean isPasswordStepDisplayed() {
        return isVisible(passwordInput, 2);
    }
}
