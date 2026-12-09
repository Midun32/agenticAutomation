package com.agenticautomation.core;

import com.agenticautomation.config.FrameworkConfig;
import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserType;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;

public abstract class BaseTest {
    protected FrameworkConfig config;
    protected Page page;

    private Playwright playwright;
    private Browser browser;

    @BeforeEach
    void setUp() {
        config = FrameworkConfig.load();
        playwright = Playwright.create();

        try {
            BrowserType browserType = switch (config.browserName()) {
                case "chromium" -> playwright.chromium();
                case "firefox" -> playwright.firefox();
                case "webkit" -> playwright.webkit();
                default -> throw new IllegalArgumentException(
                        "Unsupported browser '" + config.browserName()
                                + "'. Choose chromium, firefox, or webkit."
                );
            };

            browser = browserType.launch(
                    new BrowserType.LaunchOptions().setHeadless(config.headless())
            );
            page = browser.newPage();
        } catch (RuntimeException exception) {
            playwright.close();
            throw exception;
        }
    }

    @AfterEach
    void tearDown() {
        if (playwright != null) {
            playwright.close();
        }
    }
}
