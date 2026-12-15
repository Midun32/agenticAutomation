package com.agenticautomation.tests;

import com.agenticautomation.core.BaseTest;
import com.microsoft.playwright.Locator;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SearchFilterTest extends BaseTest {
    private static final String DASHBOARD_URL = "https://www.qapractice.com/practice-crud-dashboard";

    @Test
    void searchesBySkuAndFiltersByCategory() {
        String dashboardUrl = config.baseUrl().isBlank() ? DASHBOARD_URL : config.baseUrl();
        page.navigate(dashboardUrl);

        page.getByTestId("crud-search").fill("kit-300");
        assertEquals("Showing 5 of 20 products", page.getByTestId("crud-count").innerText().trim());
        assertRowSkus("KIT-3001", "KIT-3002", "KIT-3003", "KIT-3004", "KIT-3005");

        page.getByTestId("crud-search").clear();
        page.getByTestId("crud-filter-category").selectOption("Outdoor");
        assertEquals("Showing 5 of 20 products", page.getByTestId("crud-count").innerText().trim());
        assertRowCategories("Outdoor");
        assertRowSkus("OUT-4001", "OUT-4002", "OUT-4003", "OUT-4004", "OUT-4005");
    }

    private void assertRowSkus(String... expectedSkus) {
        Locator rows = page.getByTestId("crud-row");
        assertEquals(expectedSkus.length, rows.count());
        for (int index = 0; index < expectedSkus.length; index++) {
            assertEquals(expectedSkus[index],
                    rows.nth(index).getByTestId("crud-cell-sku").innerText().trim());
        }
    }

    private void assertRowCategories(String expectedCategory) {
        Locator rows = page.getByTestId("crud-row");
        assertEquals(5, rows.count());
        for (int index = 0; index < rows.count(); index++) {
            assertEquals(expectedCategory,
                    rows.nth(index).getByTestId("crud-cell-category").innerText().trim());
        }
    }
}
