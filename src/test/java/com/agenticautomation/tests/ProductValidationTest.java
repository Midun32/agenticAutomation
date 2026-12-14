package com.agenticautomation.tests;

import com.agenticautomation.core.BaseTest;
import com.microsoft.playwright.Locator;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ProductValidationTest extends BaseTest {
    private static final String DASHBOARD_URL = "https://www.qapractice.com/practice-crud-dashboard";

    @Test
    void validatesRequiredFieldsAndFieldRules() {
        String dashboardUrl = config.baseUrl().isBlank() ? DASHBOARD_URL : config.baseUrl();
        page.navigate(dashboardUrl);

        page.getByTestId("crud-add").click();
        Locator dialog = page.locator("[role='dialog']").first();
        Locator name = page.getByTestId("crud-name");
        Locator sku = page.getByTestId("crud-sku");
        Locator price = page.getByTestId("crud-price");
        Locator stock = page.getByTestId("crud-stock");
        Locator releaseDate = page.getByTestId("crud-release-date");

        page.getByTestId("crud-save").click();

        assertTrue(dialog.getByText("Name is required.", new Locator.GetByTextOptions().setExact(true)).isVisible());
        assertTrue(dialog.getByText("SKU is required.", new Locator.GetByTextOptions().setExact(true)).isVisible());
        assertTrue(dialog.getByText("Choose a category.", new Locator.GetByTextOptions().setExact(true)).isVisible());
        assertTrue(dialog.getByText("Price is required.", new Locator.GetByTextOptions().setExact(true)).isVisible());
        assertTrue(dialog.getByText("Stock is required.", new Locator.GetByTextOptions().setExact(true)).isVisible());
        assertTrue(dialog.getByText("Release date is required.", new Locator.GetByTextOptions().setExact(true)).isVisible());

        Object nameHasFocus = name.evaluate("element => element === document.activeElement");
        assertEquals(Boolean.TRUE, nameHasFocus);
        assertEquals("20", page.getByTestId("crud-stat-total").innerText().trim());

        sku.fill("AB-12");
        assertTrue(dialog.getByTestId("crud-sku-error")
                .filter(new Locator.FilterOptions().setHasText("SKU must look like ABC-1234."))
                .isVisible());

        sku.fill("ELC-1001");
        assertTrue(dialog.getByTestId("crud-sku-error")
                .filter(new Locator.FilterOptions().setHasText("SKU ELC-1001 is already used by Wireless Mouse."))
                .isVisible());

        price.fill("abc");
        assertTrue(dialog.getByTestId("crud-price-error")
                .filter(new Locator.FilterOptions().setHasText("Price must be a number."))
                .isVisible());

        price.fill("0");
        assertTrue(dialog.getByTestId("crud-price-error")
                .filter(new Locator.FilterOptions().setHasText("Price must be greater than 0."))
                .isVisible());

        price.fill("12.345");
        assertTrue(dialog.getByTestId("crud-price-error")
                .filter(new Locator.FilterOptions().setHasText("Price can have at most 2 decimal places."))
                .isVisible());

        price.fill("10001");
        assertTrue(dialog.getByTestId("crud-price-error")
                .filter(new Locator.FilterOptions().setHasText("Price can't exceed 10,000."))
                .isVisible());

        stock.fill("2.5");
        assertTrue(dialog.getByTestId("crud-stock-error")
                .filter(new Locator.FilterOptions().setHasText("Stock must be a whole number."))
                .isVisible());

        stock.fill("-1");
        assertTrue(dialog.getByTestId("crud-stock-error")
                .filter(new Locator.FilterOptions().setHasText("Stock can't be negative."))
                .isVisible());

        releaseDate.fill("2019-12-31");
        assertTrue(dialog.getByTestId("crud-release-date-error")
                .filter(new Locator.FilterOptions().setHasText("Release date can't be before 2020-01-01."))
                .isVisible());
    }
}
