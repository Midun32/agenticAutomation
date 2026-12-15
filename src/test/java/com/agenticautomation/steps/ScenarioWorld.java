package com.agenticautomation.steps;

import com.agenticautomation.config.FrameworkConfig;
import com.microsoft.playwright.Browser;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;

public final class ScenarioWorld {
    FrameworkConfig config;
    Playwright playwright;
    Browser browser;
    Page page;
    String pendingDeleteSku;
    String originalProductName;
    String createdProductName;

    public ScenarioWorld() {
    }

    void close() {
        if (playwright != null) {
            playwright.close();
            playwright = null;
            browser = null;
            page = null;
        }
    }
}
