package com.pgmanagement.selenium.config;

import java.time.Duration;

/**
 * Run-time configuration. Every value can be overridden from the command line:
 * <pre>mvn test -DbaseUrl=http://localhost:4200 -Dheadless=true</pre>
 */
public final class TestConfig {

    private TestConfig() { }

    public static final String BASE_URL =
            System.getProperty("baseUrl", "http://localhost:4200").replaceAll("/+$", "");

    public static final boolean HEADLESS =
            Boolean.parseBoolean(System.getProperty("headless", "false"));

    public static final Duration EXPLICIT_WAIT =
            Duration.ofSeconds(Long.parseLong(System.getProperty("waitSeconds", "20")));
}
