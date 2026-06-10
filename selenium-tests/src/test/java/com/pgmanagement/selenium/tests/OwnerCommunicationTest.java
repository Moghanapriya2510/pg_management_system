package com.pgmanagement.selenium.tests;

import com.pgmanagement.selenium.BaseTest;
import com.pgmanagement.selenium.config.TestConfig;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.testng.Assert;
import org.testng.annotations.Test;

/**
 * Owner communication flows (each step driven by an explicit {@code WebDriverWait}):
 *   A. Post an Announcement (a party invite).
 *   B. Create a Community (forum) post.
 */
public class OwnerCommunicationTest extends BaseTest {

    // Realistic content
    private static final String ANN_TITLE = "Diwali Celebration Party";
    private static final String ANN_MESSAGE =
            "Dear residents, we are hosting a Diwali party in the common hall this Saturday at 7 PM. "
          + "Join us for snacks, music and fun. All are welcome.";
    private static final String POST_TITLE = "Weekend Cricket Match";
    private static final String POST_BODY =
            "Planning a friendly cricket match this Sunday at 8 AM in the nearby ground. "
          + "Reply here if you would like to join.";

    @Test(description = "Owner: post announcement and create a community post")
    public void ownerAnnouncementAndCommunity() {
        loginAsOwner();
        createAnnouncement(ANN_TITLE, ANN_MESSAGE);
        createCommunityPost(POST_TITLE, POST_BODY);
    }

    // ─────────────────────────────────────────────────────────────────────
    private void loginAsOwner() {
        driver.get(TestConfig.BASE_URL + "/login");
        click(By.xpath("//button[contains(@class,'demo-btn')][contains(normalize-space(.), 'Owner Demo')]"));
        acceptAlertIfPresent(2);
        wait.until(ExpectedConditions.urlContains("/owner/dashboard"));
        wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//h1[contains(normalize-space(.), 'Dashboard Overview')]")));
        System.out.println("[login] owner on dashboard");
    }

    // ── A. Announcement ───────────────────────────────────────────────────
    private void createAnnouncement(String title, String message) {
        clickAndWaitUrl(navItem("Announcements"), "/owner/announcements");
        wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//h1[contains(normalize-space(.), 'Announcements')]")));

        click(By.xpath("//button[contains(normalize-space(.), 'New Announcement') "
                + "or contains(normalize-space(.), 'Create Announcement')]"));
        By modalTitle = By.xpath("//span[contains(@class,'modal-title')][contains(., 'New Announcement')]");
        wait.until(ExpectedConditions.visibilityOfElementLocated(modalTitle));

        type(By.cssSelector("input[placeholder='e.g. Water supply disruption']"), title);
        type(By.cssSelector("textarea[placeholder='Write your announcement here...']"), message);
        capture("comm-A1-announcement-form");
        click(By.xpath("//div[contains(@class,'modal-footer')]//button[contains(@class,'btn-primary')]"));

        wait.until(ExpectedConditions.invisibilityOfElementLocated(modalTitle));
        wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//*[normalize-space(text())='" + title + "']")));
        capture("comm-A2-announcement-created");
        Assert.assertTrue(driver.getPageSource().contains(title), "Announcement '" + title + "' should be listed.");
        System.out.println("[stepA] announcement posted: " + title);
    }

    // ── B. Community post ───────────────────────────────────────────────────
    private void createCommunityPost(String title, String body) {
        clickAndWaitUrl(navItem("Community"), "/owner/community");
        wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//h1[contains(normalize-space(.), 'Community Board')]")));

        click(By.xpath("//button[contains(normalize-space(.), 'New Post')]"));
        By modalTitle = By.xpath("//span[contains(@class,'modal-title')][contains(., 'Create Forum Post')]");
        wait.until(ExpectedConditions.visibilityOfElementLocated(modalTitle));

        By pgSelect = By.xpath("//div[contains(@class,'modal-body')]//select");
        WebElement select = wait.until(ExpectedConditions.visibilityOfElementLocated(pgSelect));
        wait.until(d -> new Select(select).getOptions().size() > 0);
        new Select(select).selectByIndex(0);

        type(By.cssSelector("input[placeholder=\"What's this about?\"]"), title);
        type(By.cssSelector("textarea[placeholder='Share details, ask questions, plan events...']"), body);
        capture("comm-B1-community-form");
        click(By.xpath("//div[contains(@class,'modal-footer')]//button[contains(@class,'btn-primary')]"));

        wait.until(ExpectedConditions.invisibilityOfElementLocated(modalTitle));
        wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//*[normalize-space(text())='" + title + "']")));
        capture("comm-B2-community-created");
        Assert.assertTrue(driver.getPageSource().contains(title), "Community post '" + title + "' should be listed.");
        System.out.println("[stepB] community post created: " + title);
    }
}
