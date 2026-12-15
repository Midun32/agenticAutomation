package com.agenticautomation.steps;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.options.AriaRole;
import com.microsoft.playwright.options.SelectOption;

import java.util.Map;

final class DashboardStepSupport {
    static final String TEST_PRODUCT_NAME = "Automation Sample Product";
    static final String TEST_PRODUCT_SKU = "AUT-9001";

    private final ScenarioWorld world;

    DashboardStepSupport(ScenarioWorld world) {
        this.world = world;
    }

    Locator dialog() {
        return world.page.locator("[role='dialog']").first();
    }

    Locator saveButton() {
        return dialog().getByRole(AriaRole.BUTTON, new Locator.GetByRoleOptions().setName("Save product"));
    }

    Locator rowForSku(String sku) {
        return world.page.getByTestId("crud-row").filter(new Locator.FilterOptions().setHasText(sku));
    }

    void fillForm(Map<String, String> fields) {
        Locator form = dialog();
        form.getByLabel("Name *").fill(fields.get("Name"));
        form.getByLabel("SKU *").fill(fields.get("SKU"));
        form.getByLabel("Category *").selectOption(new SelectOption().setLabel(fields.get("Category")));
        form.getByLabel("Price (USD) *").fill(fields.get("Price"));
        form.getByLabel("Stock *").fill(fields.get("Stock"));
        form.getByLabel("Release date *").fill(fields.get("Release date"));
    }

    void fillAndBlur(String label, String value) {
        Locator field = dialog().getByLabel(label);
        field.fill(value);
        field.evaluate("element => element.blur()");
    }

    void editProduct(String sku) {
        Locator row = rowForSku(sku);
        world.originalProductName = row.getByTestId("crud-cell-name").innerText().trim();
        row.getByRole(AriaRole.BUTTON, new Locator.GetByRoleOptions().setName("Edit")).click();
    }

    void deleteProduct(String sku) {
        rowForSku(sku).getByRole(AriaRole.BUTTON, new Locator.GetByRoleOptions().setName("Delete")).click();
        deleteDialog().getByRole(AriaRole.BUTTON, new Locator.GetByRoleOptions().setName("Delete")).click();
    }

    private Locator deleteDialog() {
        return world.page.locator("[role='dialog']").filter(
                new Locator.FilterOptions().setHasText("Delete product?")
        );
    }
}
