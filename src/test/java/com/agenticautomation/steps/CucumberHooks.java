package com.agenticautomation.steps;

import com.agenticautomation.config.FrameworkConfig;
import com.microsoft.playwright.BrowserType;
import com.microsoft.playwright.Playwright;
import io.cucumber.java.After;
import io.cucumber.java.Before;

public final class CucumberHooks {
    private final ScenarioWorld world;

    public CucumberHooks(ScenarioWorld world) {
        this.world = world;
    }

    @Before
    void startBrowser() {
        world.config = FrameworkConfig.load();
        world.playwright = Playwright.create();

        try {
            BrowserType browserType = switch (world.config.browserName()) {
                case "chromium" -> world.playwright.chromium();
                case "firefox" -> world.playwright.firefox();
                case "webkit" -> world.playwright.webkit();
                default -> throw new IllegalArgumentException(
                        "Unsupported browser '" + world.config.browserName()
                                + "'. Choose chromium, firefox, or webkit."
                );
            };
            world.browser = browserType.launch(
                    new BrowserType.LaunchOptions().setHeadless(world.config.headless())
            );
            world.page = world.browser.newPage();
            world.page.setDefaultTimeout(10_000);
        } catch (RuntimeException exception) {
            world.close();
            throw exception;
        }
    }

    @After
    void closeBrowser() {
        world.close();
    }
}
