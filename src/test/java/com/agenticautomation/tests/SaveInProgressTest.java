package com.agenticautomation.tests;

import com.agenticautomation.core.BaseTest;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.options.WaitForSelectorState;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

class SaveInProgressTest extends BaseTest {
    private static final String DASHBOARD_URL = "https://www.qapractice.com/practice-crud-dashboard";
    private static final String PRODUCT_NAME = "Computer Chair support";
    private static final String PRODUCT_SKU = "EFG-0091";

    @Test
    void preventsDuplicateSubmissionWhileProductIsSaving() {
        String dashboardUrl = config.baseUrl().isBlank() ? DASHBOARD_URL : config.baseUrl();
        page.navigate(dashboardUrl);

        page.getByTestId("crud-add").click();
        page.getByTestId("crud-name").fill(PRODUCT_NAME);
        page.getByTestId("crud-sku").fill(PRODUCT_SKU);
        page.getByTestId("crud-category").selectOption("Electronics");
        page.getByTestId("crud-price").fill("55.14");
        page.getByTestId("crud-stock").fill("20");
        page.getByTestId("crud-release-date").fill("2026-12-31");

        Locator saveButton = page.getByTestId("crud-save");
        saveButton.click();

        assertEquals("Saving…", saveButton.innerText().trim());
        assertFalse(saveButton.isEnabled(), "Save should be disabled while the request is in progress");

        page.locator("[role='dialog']").first().waitFor(
                new Locator.WaitForOptions().setState(WaitForSelectorState.HIDDEN)
        );

        Locator matchingRows = page.getByTestId("crud-row")
                .filter(new Locator.FilterOptions().setHasText(PRODUCT_SKU));
        assertEquals(1, matchingRows.count(), "The submitted product should appear exactly once");
        assertEquals(PRODUCT_NAME, matchingRows.first().getByTestId("crud-cell-name").innerText().trim());
    }
}
