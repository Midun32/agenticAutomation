package com.agenticautomation.steps;

import io.cucumber.datatable.DataTable;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

public final class CreateProductSteps {
    private final ScenarioWorld world;
    private final DashboardStepSupport support;

    public CreateProductSteps(ScenarioWorld world) {
        this.world = world;
        this.support = new DashboardStepSupport(world);
    }

    @When("I add a product with these details:")
    public void addProductWithDetails(DataTable table) {
        Map<String, String> details = table.asMap(String.class, String.class);
        world.page.getByTestId("crud-add").click();
        support.fillForm(details);
        world.createdProductName = details.get("Name");
    }

    @Then("the first product row has SKU {string}")
    public void firstProductRowHasSku(String sku) {
        assertEquals(sku, world.page.getByTestId("crud-row").first()
                .getByTestId("crud-cell-sku").innerText().trim());
    }
}
