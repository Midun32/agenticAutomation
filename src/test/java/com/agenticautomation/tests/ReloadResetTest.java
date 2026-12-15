package com.agenticautomation.tests;

import com.agenticautomation.core.BaseTest;
import com.microsoft.playwright.Locator;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ReloadResetTest extends BaseTest {
    private static final String DASHBOARD_URL = "https://www.qapractice.com/practice-crud-dashboard";

    @Test
    void restoresDefaultInventoryAfterPageReload() {
        String dashboardUrl = config.baseUrl().isBlank() ? DASHBOARD_URL : config.baseUrl();
        page.navigate(dashboardUrl);

        page.getByTestId("crud-delete-101").click();
        page.getByTestId("crud-confirm-delete").click();

        assertEquals(0, rowForSku("ELC-1001").count(), "Product should be deleted before reloading");

        page.reload();

        assertEquals("20", page.getByTestId("crud-stat-total").innerText().trim());
        assertEquals("16", page.getByTestId("crud-stat-active").innerText().trim());
        assertEquals("7", page.getByTestId("crud-stat-low-stock").innerText().trim());
        assertEquals("$36,356.15", page.getByTestId("crud-stat-value").innerText().trim());
        assertEquals(1, rowForSku("ELC-1001").count(), "Reload should restore the seeded product");
    }

    private Locator rowForSku(String sku) {
        return page.getByTestId("crud-row").filter(new Locator.FilterOptions().setHasText(sku));
    }
}
