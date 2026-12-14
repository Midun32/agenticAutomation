package com.agenticautomation.tests;

import com.agenticautomation.core.BaseTest;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.WaitForSelectorState;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CreateProductTest extends BaseTest {
    private static final String DASHBOARD_URL = "https://www.qapractice.com/practice-crud-dashboard";

    @Test
    void createsAProductAndUpdatesTheDashboard() {
        String dashboardUrl = config.baseUrl().isBlank() ? DASHBOARD_URL : config.baseUrl();
        page.navigate(dashboardUrl);

        page.getByTestId("crud-add").click();
        page.getByTestId("crud-name").fill("Desk Organizer Tray");
        page.getByTestId("crud-sku").fill("OFF-2006");
        page.getByTestId("crud-category").selectOption("Office");
        page.getByTestId("crud-price").fill("15.50");
        page.getByTestId("crud-stock").fill("40");
        page.getByTestId("crud-release-date").fill("2025-03-01");

        page.getByTestId("crud-save").click();

        Locator dialog = page.locator("[role='dialog']").first();
        dialog.waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.HIDDEN));

        page.getByText("Product \"Desk Organizer Tray\" added.",
                        new Page.GetByTextOptions().setExact(true))
                .waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE));

        assertEquals("Showing 21 of 21 products", page.getByTestId("crud-count").innerText().trim());
        assertEquals("21", page.getByTestId("crud-stat-total").innerText().trim());
        assertEquals("$36,976.15", page.getByTestId("crud-stat-value").innerText().trim());

        Locator firstRow = page.getByTestId("crud-row").first();
        assertEquals("Desk Organizer Tray", firstRow.getByTestId("crud-cell-name").innerText().trim());
        assertEquals("OFF-2006", firstRow.getByTestId("crud-cell-sku").innerText().trim());
    }
}
