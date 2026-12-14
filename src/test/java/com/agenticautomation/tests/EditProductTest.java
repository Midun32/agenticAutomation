package com.agenticautomation.tests;

import com.agenticautomation.core.BaseTest;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.options.WaitForSelectorState;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class EditProductTest extends BaseTest {
    private static final String DASHBOARD_URL = "https://www.qapractice.com/practice-crud-dashboard";

    @Test
    void editsProductWithoutSkuConflictAndRecalculatesInventory() {
        String dashboardUrl = config.baseUrl().isBlank() ? DASHBOARD_URL : config.baseUrl();
        page.navigate(dashboardUrl);

        page.getByTestId("crud-edit-101").click();
        Locator dialog = page.locator("[role='dialog']").first();
        assertEquals("ELC-1001", page.getByTestId("crud-sku").inputValue());

        page.getByTestId("crud-price").fill("19.99");
        page.getByTestId("crud-save").click();
        dialog.waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.HIDDEN));

        Locator wirelessMouse = rowForSku("ELC-1001");
        assertEquals("$19.99", wirelessMouse.getByTestId("crud-cell-price").innerText().trim());

        page.getByTestId("crud-edit-112").click();
        dialog = page.locator("[role='dialog']").first();
        page.getByTestId("crud-stock").fill("30");
        page.getByTestId("crud-save").click();
        dialog.waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.HIDDEN));

        assertEquals("6", page.getByTestId("crud-stat-low-stock").innerText().trim());
        assertEquals("$37,239.80", page.getByTestId("crud-stat-value").innerText().trim());

        Locator skillet = rowForSku("KIT-3002");
        assertEquals("30", skillet.getByTestId("crud-cell-stock").innerText().replace("Low", "").trim());
    }

    private Locator rowForSku(String sku) {
        return page.getByTestId("crud-row").filter(new Locator.FilterOptions().setHasText(sku));
    }
}
