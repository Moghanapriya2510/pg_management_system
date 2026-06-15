package com.pgmanagement.selenium;

import com.pgmanagement.selenium.config.DriverFactory;
import com.pgmanagement.selenium.config.TestConfig;
import org.openqa.selenium.By;
import org.openqa.selenium.ElementClickInterceptedException;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.NoAlertPresentException;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.ITestResult;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Shared browser lifecycle + small helper toolkit (clicks, typing, scrolling,
 * screenshots) used by the test classes.
 */
public abstract class BaseTest {

    private static final Path SCREENSHOT_DIR = Paths.get("target", "screenshots");

    protected WebDriver driver;
    protected WebDriverWait wait;

    @BeforeMethod(alwaysRun = true)
    public void setUp() {
        driver = DriverFactory.createDriver();
        wait = new WebDriverWait(driver, TestConfig.EXPLICIT_WAIT);
        System.out.println("[setup] baseUrl=" + TestConfig.BASE_URL + " headless=" + TestConfig.HEADLESS);
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown(ITestResult result) {
        capture(result.getMethod().getMethodName() + (result.isSuccess() ? "-PASS" : "-FAIL"));
        if (driver != null) {
            driver.quit();
        }
    }

    // ── Interactions ────────────────────────────────────────────────────

    /** Types into a field after clearing it. */
    protected void type(By locator, String text) {
        WebElement el = wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
        el.clear();
        el.sendKeys(text);
    }

    /** Clicks an element, falling back to a JavaScript click if needed. */
    protected void click(By locator) {
        try {
            WebElement el = wait.until(ExpectedConditions.elementToBeClickable(locator));
            ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block:'center'});", el);
            el.click();
        } catch (StaleElementReferenceException | ElementClickInterceptedException e) {
            WebElement el = driver.findElement(locator);
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", el);
        }
    }

    /**
     * Clicks {@code locator} and waits for the URL to contain {@code urlFragment},
     * retrying (escalating to a JS click) because the Angular sidebar re-renders
     * its badge counts asynchronously and can detach a freshly-clicked element.
     */
    protected void clickAndWaitUrl(By locator, String urlFragment) {
        for (int i = 1; i <= 4; i++) {
            boolean forceJs = i > 1;
            try {
                WebElement el = wait.until(ExpectedConditions.elementToBeClickable(locator));
                ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block:'center'});", el);
                if (forceJs) {
                    ((JavascriptExecutor) driver).executeScript("arguments[0].click();", el);
                } else {
                    el.click();
                }
            } catch (StaleElementReferenceException | ElementClickInterceptedException ignored) {
                // re-locate on next iteration
            }
            try {
                new WebDriverWait(driver, Duration.ofSeconds(5))
                        .until(ExpectedConditions.urlContains(urlFragment));
                return;
            } catch (TimeoutException te) {
                System.out.println("[nav] url not yet '" + urlFragment + "' after attempt " + i + " — retrying");
            }
        }
        wait.until(ExpectedConditions.urlContains(urlFragment)); // final, throws with context
    }

    /** XPath for a left-nav item by its visible label. */
    protected By navItem(String label) {
        return By.xpath("//a[contains(@class,'nav-item')][contains(normalize-space(.), '" + label + "')]");
    }

    /**
     * Logs in by typing credentials on the /login page and submitting.
     * (The old one-click "demo login" buttons were removed for production.)
     */
    protected void loginWith(String email, String password) {
        driver.get(TestConfig.BASE_URL + "/login");
        type(By.cssSelector("input[name='email']"), email);
        type(By.cssSelector("input[name='password']"), password);
        click(By.xpath("//button[@type='submit']"));
        acceptAlertIfPresent(2);
    }

    /**
     * Clicks OK on a native browser alert/confirm if one appears within
     * {@code seconds}. Safe to call when no dialog shows up — it just returns.
     * (Note: the driver is also configured to auto-accept any unexpected dialog.)
     */
    protected void acceptAlertIfPresent(long seconds) {
        try {
            new WebDriverWait(driver, Duration.ofSeconds(seconds))
                    .until(ExpectedConditions.alertIsPresent()).accept();
            System.out.println("[alert] dialog accepted (clicked OK)");
        } catch (TimeoutException | NoAlertPresentException ignored) {
            // No dialog appeared — nothing to do.
        }
    }

    // ── Scrolling ───────────────────────────────────────────────────────

    protected void scrollToBottom() {
        ((JavascriptExecutor) driver).executeScript(
                "const el=document.querySelector('.page-content');"
                        + "if(el){el.scrollTo(0, el.scrollHeight);}"
                        + "window.scrollTo(0, document.body.scrollHeight);");
        pause(800);
    }

    protected void scrollToTop() {
        ((JavascriptExecutor) driver).executeScript(
                "const el=document.querySelector('.page-content');"
                        + "if(el){el.scrollTo(0,0);}"
                        + "window.scrollTo(0,0);");
        pause(400);
    }

    protected void pause(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    // ── Screenshots ─────────────────────────────────────────────────────

    protected void capture(String name) {
        if (!(driver instanceof TakesScreenshot)) {
            return;
        }
        try {
            Files.createDirectories(SCREENSHOT_DIR);
            String stamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("HHmmss"));
            String safe = name.replaceAll("[^a-zA-Z0-9-_]", "_");
            Path target = SCREENSHOT_DIR.resolve(safe + "-" + stamp + ".png");
            Files.write(target, ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES));
            System.out.println("[screenshot] " + target.toAbsolutePath());
        } catch (IOException e) {
            System.out.println("[screenshot] failed: " + e.getMessage());
        }
    }
}
