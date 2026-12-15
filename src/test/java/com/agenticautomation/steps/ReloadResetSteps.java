package com.agenticautomation.steps;

import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import static org.junit.jupiter.api.Assertions.assertEquals;

public final class ReloadResetSteps {
    private final ScenarioWorld world;
    private final DashboardStepSupport support;

    public ReloadResetSteps(ScenarioWorld world) {
        this.world = world;
        this.support = new DashboardStepSupport(world);
    }

    @When("I delete the product with SKU {string}")
    public void deleteProduct(String sku) {
        support.deleteProduct(sku);
    }

    @When("I reload the page")
    public void reloadPage() {
        world.page.reload();
        world.page.getByTestId("crud-stat-total").waitFor();
    }

    @Then("the product with SKU {string} is in the table")
    public void productIsInTable(String sku) {
        assertEquals(1, support.rowForSku(sku).count());
    }
}
