package com.agenticautomation.steps;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.options.AriaRole;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import static org.junit.jupiter.api.Assertions.assertEquals;

public final class DeleteProductSteps {
    private final ScenarioWorld world;
    private final DashboardStepSupport support;

    public DeleteProductSteps(ScenarioWorld world) {
        this.world = world;
        this.support = new DashboardStepSupport(world);
    }

    @When("I choose to delete the product with SKU {string}")
    public void chooseDeleteProduct(String sku) {
        world.pendingDeleteSku = sku;
    }

    @When("I cancel the delete confirmation")
    public void cancelDeleteConfirmation() {
        support.rowForSku(world.pendingDeleteSku)
                .getByRole(AriaRole.BUTTON, new Locator.GetByRoleOptions().setName("Delete")).click();
        deleteDialog().getByRole(AriaRole.BUTTON, new Locator.GetByRoleOptions().setName("Cancel")).click();
    }

    @When("I confirm the delete")
    public void confirmDelete() {
        support.deleteProduct(world.pendingDeleteSku);
    }

    @Then("the product with SKU {string} remains in the table")
    public void productRemains(String sku) {
        assertEquals(1, support.rowForSku(sku).count());
    }

    @Then("the summary still shows {int} products")
    public void summaryStillShowsProducts(int expected) {
        assertEquals(Integer.toString(expected), world.page.getByTestId("crud-stat-total").innerText().trim());
    }

    @Then("the product with SKU {string} is not in the table")
    public void productIsNotInTable(String sku) {
        assertEquals(0, support.rowForSku(sku).count());
    }

    private Locator deleteDialog() {
        return world.page.locator("[role='dialog']").filter(
                new Locator.FilterOptions().setHasText("Delete product?")
        );
    }
}
