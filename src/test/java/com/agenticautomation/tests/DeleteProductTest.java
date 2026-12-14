package com.agenticautomation.tests;

import com.agenticautomation.core.BaseTest;
import com.microsoft.playwright.Locator;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class DeleteProductTest extends BaseTest {
    private static final String DASHBOARD_URL = "https://www.qapractice.com/practice-crud-dashboard";

    @Test
    void cancelsAndConfirmsProductDeletion() {
        String dashboardUrl = config.baseUrl().isBlank() ? DASHBOARD_URL : config.baseUrl();
        page.navigate(dashboardUrl);

        page.getByTestId("crud-delete-104").click();
        page.getByTestId("crud-cancel-delete").click();

        assertEquals(1, rowForSku("ELC-1004").count());
        assertEquals("20", page.getByTestId("crud-stat-total").innerText().trim());
        assertEquals("Showing 20 of 20 products", page.getByTestId("crud-count").innerText().trim());

        page.getByTestId("crud-delete-104").click();
        page.getByTestId("crud-confirm-delete").click();

        assertEquals(0, rowForSku("ELC-1004").count());
        assertEquals("19", page.getByTestId("crud-stat-total").innerText().trim());
        assertEquals("6", page.getByTestId("crud-stat-low-stock").innerText().trim());
        assertEquals("Showing 19 of 19 products", page.getByTestId("crud-count").innerText().trim());
    }

    private Locator rowForSku(String sku) {
        return page.getByTestId("crud-row").filter(new Locator.FilterOptions().setHasText(sku));
    }
}
