package com.agenticautomation.steps;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.WaitForSelectorState;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

public final class SharedDashboardSteps {
    private static final String DASHBOARD_URL = "https://www.qapractice.com/practice-crud-dashboard";

    private final ScenarioWorld world;
    private final DashboardStepSupport support;

    public SharedDashboardSteps(ScenarioWorld world) {
        this.world = world;
        this.support = new DashboardStepSupport(world);
    }

    @Given("I open the CRUD dashboard")
    public void openDashboard() {
        String baseUrl = world.config.baseUrl().isBlank() ? DASHBOARD_URL : world.config.baseUrl();
        world.page.navigate(baseUrl);
        world.page.getByTestId("crud-stat-total").waitFor();
    }

    @Then("the summary shows {int} products")
    public void summaryShowsProducts(int expected) {
        assertEquals(Integer.toString(expected), world.page.getByTestId("crud-stat-total").innerText().trim());
    }

    @Then("the summary shows {int} active products")
    public void summaryShowsActiveProducts(int expected) {
        assertEquals(Integer.toString(expected), world.page.getByTestId("crud-stat-active").innerText().trim());
    }

    @Then("the summary shows {int} products with low stock")
    public void summaryShowsLowStockProducts(int expected) {
        assertEquals(Integer.toString(expected), world.page.getByTestId("crud-stat-low-stock").innerText().trim());
    }

    @Then("the inventory value is {string}")
    public void inventoryValueIs(String expected) {
        assertEquals(expected, world.page.getByTestId("crud-stat-value").innerText().trim());
    }

    @Then("the table shows {string}")
    public void tableShows(String expected) {
        assertEquals(expected, world.page.getByTestId("crud-count").innerText().trim());
    }

    @When("I open the add product dialog")
    public void openAddProductDialog() {
        world.page.getByTestId("crud-add").click();
    }

    @When("I save the product")
    public void saveProduct() {
        support.saveButton().click();
    }

    @Then("the product dialog closes")
    public void productDialogCloses() {
        Locator dialog = support.dialog();
        dialog.waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.HIDDEN));
        assertFalse(dialog.isVisible(), "Expected the product dialog to close");
    }

    @When("I edit the product with SKU {string}")
    public void editProductWithSku(String sku) {
        support.editProduct(sku);
    }

    @When("I change its price to {string}")
    public void changePrice(String price) {
        support.dialog().getByLabel("Price (USD) *").fill(price);
    }

    @Then("the product with SKU {string} shows price {string}")
    public void productShowsPrice(String sku, String expectedPrice) {
        assertEquals(expectedPrice, support.rowForSku(sku).getByTestId("crud-cell-price").innerText().trim());
    }

    @Then("I see the toast {string}")
    public void seeToast(String message) {
        world.page.getByText(message, new Page.GetByTextOptions().setExact(true))
                .waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE));
    }
}
