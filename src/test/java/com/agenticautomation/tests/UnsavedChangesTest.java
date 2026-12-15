package com.agenticautomation.tests;

import com.agenticautomation.core.BaseTest;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.options.WaitForSelectorState;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class UnsavedChangesTest extends BaseTest {
    private static final String DASHBOARD_URL = "https://www.qapractice.com/practice-crud-dashboard";
    private static final String ORIGINAL_NAME = "Wireless Mouse";
    private static final String UNSAVED_NAME = "Wireless Mice device";

    @Test
    void keepsEditingOrDiscardsUnsavedChanges() {
        String dashboardUrl = config.baseUrl().isBlank() ? DASHBOARD_URL : config.baseUrl();
        page.navigate(dashboardUrl);

        page.getByTestId("crud-edit-101").click();
        Locator dialog = page.locator("[role='dialog']").first();
        Locator name = page.getByTestId("crud-name");
        name.fill(UNSAVED_NAME);

        page.getByTestId("crud-cancel").click();
        assertEquals("Discard your unsaved changes?",
                dialog.getByText("Discard your unsaved changes?", new Locator.GetByTextOptions().setExact(true))
                        .innerText().trim());

        page.getByTestId("crud-discard-keep").click();
        assertEquals(UNSAVED_NAME, name.inputValue(), "Keep editing should preserve the unsaved value");

        page.getByTestId("crud-cancel").click();
        assertEquals("Discard your unsaved changes?",
                dialog.getByText("Discard your unsaved changes?", new Locator.GetByTextOptions().setExact(true))
                        .innerText().trim());
        page.getByTestId("crud-discard-confirm").click();

        dialog.waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.HIDDEN));
        Locator wirelessMouse = page.getByTestId("crud-row")
                .filter(new Locator.FilterOptions().setHasText("ELC-1001"));
        assertEquals(ORIGINAL_NAME, wirelessMouse.getByTestId("crud-cell-name").innerText().trim());
    }
}
