package com.pgmanagement.selenium.config;

import org.openqa.selenium.UnexpectedAlertBehaviour;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;

import java.util.HashMap;
import java.util.Map;

/**
 * Builds a Chrome {@link WebDriver}. Selenium 4's bundled "Selenium Manager"
 * auto-downloads a matching ChromeDriver, so there is no driver path to set.
 */
public final class DriverFactory {

    private DriverFactory() { }

    public static WebDriver createDriver() {
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--start-maximized");
        options.addArguments("--remote-allow-origins=*");
        options.addArguments("--disable-notifications");

        // Stop Chrome's password manager AND the "Change your password" data-breach
        // warning bubble that pops up after logging in with the weak demo password.
        options.addArguments("--disable-features=PasswordManagerOnboarding,"
                + "AutofillServerCommunication,PasswordLeakDetection");
        Map<String, Object> prefs = new HashMap<>();
        prefs.put("credentials_enable_service", false);
        prefs.put("profile.password_manager_enabled", false);
        prefs.put("profile.password_manager_leak_detection", false);
        options.setExperimentalOption("prefs", prefs);

        // Any native JS alert()/confirm() the app fires is auto-accepted (= clicks OK).
        options.setUnhandledPromptBehaviour(UnexpectedAlertBehaviour.ACCEPT);

        if (TestConfig.HEADLESS) {
            options.addArguments("--headless=new");
            options.addArguments("--window-size=1920,1080");
            options.addArguments("--disable-gpu");
        }
        return new ChromeDriver(options);
    }
}
