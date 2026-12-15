package com.agenticautomation.tests;

import com.agenticautomation.core.BaseTest;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.options.WaitForSelectorState;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SaveFailureTest extends BaseTest {
    private static final String DASHBOARD_URL = "https://www.qapractice.com/practice-crud-dashboard";

    @Test
    void retriesSaveAfterSimulatedServerError() {
        String dashboardUrl = config.baseUrl().isBlank() ? DASHBOARD_URL : config.baseUrl();
        page.navigate(dashboardUrl);

        Locator failNextSave = page.getByTestId("crud-simulate-error");
        failNextSave.check();

        page.getByTestId("crud-edit-101").click();
        Locator dialog = page.locator("[role='dialog']").first();
        Locator price = page.getByTestId("crud-price");
        price.fill("25.00");

        Locator saveButton = page.getByTestId("crud-save");
        saveButton.click();

        Locator serverError = dialog.getByText(
                "HTTP 500",
                new Locator.GetByTextOptions().setExact(false)
        );
        serverError.waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE));

        assertTrue(dialog.isVisible(), "The edit dialog should remain open after the failed save");
        assertEquals("25.00", price.inputValue(), "The unsaved price should remain in the form");
        assertFalse(failNextSave.isChecked(), "The fail-next-save setting should turn itself off");

        saveButton.click();
        dialog.waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.HIDDEN));

        Locator wirelessMouse = page.getByTestId("crud-row")
                .filter(new Locator.FilterOptions().setHasText("ELC-1001"));
        assertEquals("$25.00", wirelessMouse.getByTestId("crud-cell-price").innerText().trim());
    }
}
