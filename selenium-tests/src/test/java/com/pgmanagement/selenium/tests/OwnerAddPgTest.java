package com.pgmanagement.selenium.tests;

import com.pgmanagement.selenium.BaseTest;
import com.pgmanagement.selenium.config.TestConfig;
import org.openqa.selenium.By;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.time.Duration;

/**
 * Owner flow:
 *   1. Click the "Owner Demo" one-click login.
 *   2. Land on the Owner dashboard.
 *   3. Scroll the dashboard top -> bottom -> back to top.
 *   4. Open the "My PGs" section.
 *   5. Click "Add New PG", fill realistic data, and save (skipping the
 *      auto-opened room-setup step).
 *   6. Verify the new PG appears in the list.
 */
public class OwnerAddPgTest extends BaseTest {

    // Realistic property details
    private static final String PG_NAME = "Lakeview Residency PG";
    private static final String PG_ADDRESS = "24, 2nd Cross, 100 Feet Road, Indiranagar";
    private static final String PG_CITY = "Bengaluru";
    private static final String PG_LOCALITY = "Indiranagar";
    private static final String PG_PHONE = "9845061234";
    private static final String PG_ROOMS = "5";
    private static final String PG_AMENITIES = "WiFi, AC, Hot Water, Laundry, Power Backup";
    private static final String PG_RULES = "No smoking indoors. Visitors allowed till 9 PM. Silence after 10 PM.";

    @Test(description = "Owner: demo login, browse dashboard, add a new PG")
    public void ownerAddNewPg() {

        // ── STEP 1: Open login and click the "Owner Demo" button ──────────
        driver.get(TestConfig.BASE_URL + "/login");
        capture("01-login-page");
        click(By.xpath("//button[contains(@class,'demo-btn')][contains(normalize-space(.), 'Owner Demo')]"));
        acceptAlertIfPresent(2);
        System.out.println("[step1] clicked 'Owner Demo'");

        // ── STEP 2: Land on the Owner dashboard ───────────────────────────
        wait.until(ExpectedConditions.urlContains("/owner/dashboard"));
        wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//h1[contains(normalize-space(.), 'Dashboard Overview')]")));
        System.out.println("[step2] on dashboard: " + driver.getCurrentUrl());
        capture("02-dashboard-top");

        // ── STEP 3: Scroll the dashboard down to the bottom, then back up ──
        scrollToBottom();
        capture("03-dashboard-bottom");
        scrollToTop();
        System.out.println("[step3] scrolled dashboard top -> bottom -> top");

        // ── STEP 4: Go to the "My PGs" section ────────────────────────────
        clickAndWaitUrl(navItem("My PGs"), "/owner/pgs");
        wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//h1[contains(normalize-space(.), 'My PG Properties')]")));
        System.out.println("[step4] on My PGs page");
        capture("04-my-pgs");

        // ── STEP 5a: Open the "Add New PG" modal ──────────────────────────
        click(By.xpath("//button[contains(normalize-space(.), 'Add New PG') "
                + "or contains(normalize-space(.), 'Add First PG')]"));
        By modalTitle = By.xpath("//span[contains(@class,'modal-title')][contains(., 'Add New PG')]");
        wait.until(ExpectedConditions.visibilityOfElementLocated(modalTitle));
        System.out.println("[step5] Add New PG modal opened");
        capture("05-add-pg-modal");

        // ── STEP 5b: Fill realistic data (inputs matched by placeholder) ──
        type(By.cssSelector("input[placeholder='e.g. Sunrise Boys PG']"), PG_NAME);
        type(By.cssSelector("textarea[placeholder='Full address']"), PG_ADDRESS);
        type(By.cssSelector("input[placeholder='e.g. Bengaluru']"), PG_CITY);
        type(By.cssSelector("input[placeholder='e.g. Koramangala, HSR Layout']"), PG_LOCALITY);
        type(By.cssSelector("input[placeholder='Contact number']"), PG_PHONE);
        type(By.cssSelector("input[placeholder='e.g. 20']"), PG_ROOMS);
        type(By.cssSelector("input[placeholder='WiFi, AC, Meals, Laundry...']"), PG_AMENITIES);
        type(By.cssSelector("textarea[placeholder='No smoking, visitors allowed till 9pm...']"), PG_RULES);
        System.out.println("[step5] filled details for: " + PG_NAME);
        capture("06-form-filled");

        // ── STEP 5c: Click "Add PG" to save ───────────────────────────────
        click(By.xpath("//div[contains(@class,'modal-footer')]//button[contains(@class,'btn-primary')]"));
        System.out.println("[step5] clicked Add PG (save)");

        // ── STEP 5d: A "Set up rooms" modal auto-opens — skip it ──────────
        By skipBtn = By.xpath("//button[contains(normalize-space(.), 'Skip for now')]");
        try {
            new WebDriverWait(driver, Duration.ofSeconds(10))
                    .until(ExpectedConditions.elementToBeClickable(skipBtn)).click();
            System.out.println("[step5] room-setup modal skipped");
        } catch (TimeoutException ignored) {
            System.out.println("[step5] no room-setup modal appeared (continuing)");
        }

        // ── STEP 6: Verify the new PG now shows in the list ───────────────
        WebElement newPgCard = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//*[normalize-space(text())='" + PG_NAME + "']")));
        capture("07-pg-added");
        Assert.assertTrue(newPgCard.isDisplayed(),
                "Newly created PG '" + PG_NAME + "' should be visible in the list.");
        System.out.println("[step6] verified new PG is listed: " + PG_NAME);
    }
}
