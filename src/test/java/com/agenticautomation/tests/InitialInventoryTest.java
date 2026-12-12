package com.agenticautomation.tests;

import com.agenticautomation.core.BaseTest;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class InitialInventoryTest extends BaseTest {
    private static final String DASHBOARD_URL = "https://www.qapractice.com/practice-crud-dashboard";

    @Test
    void showsInitialInventoryAndSummary() {
        String dashboardUrl = config.baseUrl().isBlank() ? DASHBOARD_URL : config.baseUrl();
        page.navigate(dashboardUrl);

        assertEquals("20", page.getByTestId("crud-stat-total").innerText().trim());
        assertEquals("16", page.getByTestId("crud-stat-active").innerText().trim());
        assertEquals("7", page.getByTestId("crud-stat-low-stock").innerText().trim());
        assertEquals("$36,356.15", page.getByTestId("crud-stat-value").innerText().trim());
        assertEquals("Showing 20 of 20 products", page.getByTestId("crud-count").innerText().trim());
    }
}
