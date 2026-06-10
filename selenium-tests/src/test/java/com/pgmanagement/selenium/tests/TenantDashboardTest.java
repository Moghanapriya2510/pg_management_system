package com.pgmanagement.selenium.tests;

import com.pgmanagement.selenium.BaseTest;
import com.pgmanagement.selenium.config.TestConfig;
import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.testng.Assert;
import org.testng.annotations.Test;

/**
 * Tenant dashboard scenarios, all performed as the assigned resident
 * {@code priya@demo.com}. Each step is synchronized with an explicit
 * {@link org.openqa.selenium.support.ui.WebDriverWait} (no implicit wait).
 */
public class TenantDashboardTest extends BaseTest {

    private static final String TENANT_EMAIL = "priya@demo.com";
    private static final String TENANT_PASSWORD = "demo123";

    // Realistic content
    private static final String COMPLAINT_TITLE = "Wash basin pipe is leaking";
    private static final String COMPLAINT_DESC =
            "Water has been leaking from the wash basin pipe in my bathroom since yesterday. "
          + "Please send a plumber to fix it.";
    private static final String MAINT_TITLE = "Ceiling fan making noise";
    private static final String MAINT_ISSUE =
            "The ceiling fan in my room wobbles and makes a loud noise while running. "
          + "Please get it inspected.";
    private static final String POST_TITLE = "Sunday morning yoga";
    private static final String POST_BODY =
            "Is anyone interested in a group yoga session on the terrace on Sunday mornings? "
          + "Let us stay fit together.";

    // ── Scenario 1: Raise a complaint ───────────────────────────────────────
    @Test(description = "Tenant (Priya): raise a complaint")
    public void tenantRaiseComplaint() {
        loginAsPriya();
        clickAndWaitUrl(navItem("Raise Complaint"), "/tenant/complaints");
        wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//h1[contains(normalize-space(.), 'My Complaints')]")));

        click(By.xpath("//button[contains(normalize-space(.), 'Raise Complaint') "
                + "or contains(normalize-space(.), 'Raise First Complaint')]"));
        By modalTitle = By.xpath("//span[contains(@class,'modal-title')][contains(., 'Raise a Complaint')]");
        wait.until(ExpectedConditions.visibilityOfElementLocated(modalTitle));

        type(By.cssSelector("input[placeholder='e.g. Water leakage in bathroom']"), COMPLAINT_TITLE);
        type(By.cssSelector("textarea[placeholder='Describe the issue in detail...']"), COMPLAINT_DESC);
        capture("tenant-complaint-form");
        click(By.xpath("//div[contains(@class,'modal-footer')]//button[contains(@class,'btn-primary')]"));

        wait.until(ExpectedConditions.invisibilityOfElementLocated(modalTitle));
        wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//*[normalize-space(text())='" + COMPLAINT_TITLE + "']")));
        capture("tenant-complaint-created");
        Assert.assertTrue(driver.getPageSource().contains(COMPLAINT_TITLE), "Complaint should be listed.");
        System.out.println("[complaint] created: " + COMPLAINT_TITLE);
    }

    // ── Scenario 2: Request maintenance ─────────────────────────────────────
    @Test(description = "Tenant (Priya): submit a maintenance request")
    public void tenantRequestMaintenance() {
        loginAsPriya();
        clickAndWaitUrl(navItem("Maintenance"), "/tenant/maintenance");
        wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//h1[contains(normalize-space(.), 'Maintenance Requests')]")));

        click(By.xpath("//button[contains(normalize-space(.), 'New Request')]"));
        By modalTitle = By.xpath("//span[contains(@class,'modal-title')][contains(., 'New Maintenance Request')]");
        wait.until(ExpectedConditions.visibilityOfElementLocated(modalTitle));

        type(By.cssSelector("input[placeholder='e.g. Broken ceiling fan']"), MAINT_TITLE);
        type(By.cssSelector("textarea[placeholder='Please describe the problem in detail...']"), MAINT_ISSUE);
        capture("tenant-maintenance-form");
        click(By.xpath("//div[contains(@class,'modal-footer')]//button[contains(@class,'btn-primary')]"));

        wait.until(ExpectedConditions.invisibilityOfElementLocated(modalTitle));
        wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//*[normalize-space(text())='" + MAINT_TITLE + "']")));
        capture("tenant-maintenance-created");
        Assert.assertTrue(driver.getPageSource().contains(MAINT_TITLE), "Maintenance request should be listed.");
        System.out.println("[maintenance] created: " + MAINT_TITLE);
    }

    // ── Scenario 3: Create a community post ─────────────────────────────────
    @Test(description = "Tenant (Priya): create a community post")
    public void tenantCommunityPost() {
        loginAsPriya();
        clickAndWaitUrl(navItem("Community"), "/tenant/community");
        wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//h1[contains(normalize-space(.), 'Community Board')]")));

        click(By.xpath("//button[contains(normalize-space(.), 'New Post')]"));
        By modalTitle = By.xpath("//span[contains(@class,'modal-title')][contains(., 'New Post')]");
        wait.until(ExpectedConditions.visibilityOfElementLocated(modalTitle));

        type(By.cssSelector("input[placeholder=\"What's this about?\"]"), POST_TITLE);
        type(By.cssSelector("textarea[placeholder='Share details, ask questions, organize events...']"), POST_BODY);
        capture("tenant-community-form");
        click(By.xpath("//div[contains(@class,'modal-footer')]//button[contains(@class,'btn-primary')]"));

        wait.until(ExpectedConditions.invisibilityOfElementLocated(modalTitle));
        wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//*[normalize-space(text())='" + POST_TITLE + "']")));
        capture("tenant-community-created");
        Assert.assertTrue(driver.getPageSource().contains(POST_TITLE), "Community post should be listed.");
        System.out.println("[community] post created: " + POST_TITLE);
    }

    // ─────────────────────────────────────────────────────────────────────
    private void loginAsPriya() {
        driver.get(TestConfig.BASE_URL + "/login");
        type(By.cssSelector("input[name='email']"), TENANT_EMAIL);
        type(By.cssSelector("input[name='password']"), TENANT_PASSWORD);
        click(By.cssSelector("button[type='submit']"));
        acceptAlertIfPresent(2);
        wait.until(ExpectedConditions.urlContains("/tenant/dashboard"));
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector(".sidebar-nav")));
        System.out.println("[login] logged in as " + TENANT_EMAIL);
    }
}
