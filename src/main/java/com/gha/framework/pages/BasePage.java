package com.gha.framework.pages;

import com.gha.framework.config.ConfigReader;
import org.openqa.selenium.By;
import org.openqa.selenium.ElementClickInterceptedException;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

// Helpers shared by all page classes
public class BasePage {

    protected WebDriver driver;
    protected WebDriverWait wait;
    protected int waitSeconds;

    private DateTimeFormatter dateFormat = DateTimeFormatter.ofPattern("d MMM yyyy", Locale.ENGLISH);

    public BasePage(WebDriver driver) {
        this.driver = driver;
        this.waitSeconds = ConfigReader.getInt("explicit.wait.seconds");
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(waitSeconds));
    }

    // ---------- Waits and actions ----------

    protected WebElement waitVisible(By locator) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    protected void click(By locator) {
        WebElement element = wait.until(ExpectedConditions.elementToBeClickable(locator));
        try {
            element.click();
        } catch (ElementClickInterceptedException e) {
            // Something covers the element, so click it with JavaScript instead
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", element);
        }
    }

    protected void type(By locator, String text) {
        WebElement element = waitVisible(locator);
        element.click();
        element.clear();
        element.sendKeys(text);
    }

    // True if the element becomes visible within the given seconds, otherwise false (no error)
    protected boolean isVisible(By locator, int seconds) {
        try {
            new WebDriverWait(driver, Duration.ofSeconds(seconds))
                    .until(ExpectedConditions.visibilityOfElementLocated(locator));
            return true;
        } catch (TimeoutException e) {
            return false;
        }
    }

    protected void clickIfPresent(By locator, int seconds) {
        if (isVisible(locator, seconds)) {
            click(locator);
        }
    }

    protected void waitForUrl(String regex) {
        wait.until(ExpectedConditions.urlMatches(regex));
    }

    // Some pages contain several matching elements and only one is visible. Returns the visible one.
    protected WebElement findFirstVisible(By locator) {
        for (int i = 0; i < waitSeconds; i++) {
            for (WebElement element : driver.findElements(locator)) {
                if (element.isDisplayed()) {
                    return element;
                }
            }
            pause(1000);
        }
        throw new RuntimeException("No visible element found for: " + locator);
    }

    // Clicks, and if a new tab opens, switches to it
    protected void clickAndSwitchToNewTab(By locator) {
        Set<String> oldTabs = driver.getWindowHandles();
        click(locator);
        try {
            new WebDriverWait(driver, Duration.ofSeconds(4))
                    .until(ExpectedConditions.numberOfWindowsToBe(oldTabs.size() + 1));
            for (String tab : driver.getWindowHandles()) {
                if (!oldTabs.contains(tab)) {
                    driver.switchTo().window(tab);
                }
            }
        } catch (TimeoutException e) {
            // No new tab opened, so we stay in the same tab
        }
    }

    protected void pause(int milliseconds) {
        try {
            Thread.sleep(milliseconds);
        } catch (InterruptedException e) {
            System.out.println("Pause was interrupted");
        }
    }

    // ---------- Reading text from the page (used by several pages) ----------

    // "Sat, 02 Jan - Sun, 03 Jan 2027" -> {"02 Jan", "03 Jan 2027"}
    private String[] splitStayDates(String datesText) {
        String[] parts = datesText.trim().split("\\s+[-\u2013]\\s+");
        String start = parts[0].substring(parts[0].indexOf(',') + 1).trim();
        String end = parts[1].substring(parts[1].indexOf(',') + 1).trim();
        return new String[] {start, end};
    }

    protected LocalDate readCheckOutDate(String datesText) {
        String end = splitStayDates(datesText)[1];
        return LocalDate.parse(end, dateFormat);
    }

    // The check-in text may have no year, so the check-out year is used
    protected LocalDate readCheckInDate(String datesText) {
        LocalDate checkOut = readCheckOutDate(datesText);
        String start = splitStayDates(datesText)[0];
        if (!start.matches(".*\\d{4}$")) {
            start = start + " " + checkOut.getYear();
        }
        LocalDate checkIn = LocalDate.parse(start, dateFormat);
        if (checkIn.isAfter(checkOut)) {
            checkIn = checkIn.minusYears(1);   // e.g. check-in 30 Dec 2026, check-out 02 Jan 2027
        }
        return checkIn;
    }

    // "ROOM 1: 2 ADULTS" -> 2
    protected int readAdults(String roomText) {
        Matcher matcher = Pattern.compile("(\\d+)\\s*ADULT", Pattern.CASE_INSENSITIVE).matcher(roomText);
        if (matcher.find()) {
            return Integer.parseInt(matcher.group(1));
        }
        throw new RuntimeException("Adults count not found in: " + roomText);
    }

    // "- AED 1,320.00" -> 1320.0
    protected double readAmount(String text) {
        return Double.parseDouble(text.replaceAll("[^0-9.]", ""));
    }
}
