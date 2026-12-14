package com.agenticautomation.steps;

import com.microsoft.playwright.Locator;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public final class ProductValidationSteps {
    private final ScenarioWorld world;
    private final DashboardStepSupport support;

    public ProductValidationSteps(ScenarioWorld world) {
        this.world = world;
        this.support = new DashboardStepSupport(world);
    }

    @When("I save the form with all fields empty")
    public void saveEmptyForm() {
        support.saveButton().click();
    }

    @Then("each required field shows its validation message")
    public void requiredFieldsShowValidation() {
        String[] messages = {
                "Name is required.", "SKU is required.", "Choose a category.",
                "Price is required.", "Stock is required.", "Release date is required."
        };
        for (String message : messages) {
            assertTrue(support.dialog().getByText(message, new Locator.GetByTextOptions().setExact(true)).isVisible(),
                    "Missing validation message: " + message);
        }
    }

    @Then("focus moves to the Name field")
    public void focusMovesToName() {
        Object focused = support.dialog().getByLabel("Name *")
                .evaluate("element => element === document.activeElement");
        assertEquals(Boolean.TRUE, focused, "Expected focus to move to the Name field");
    }

    @Then("no product is created")
    public void noProductIsCreated() {
        assertEquals("20", world.page.getByTestId("crud-stat-total").innerText().trim());
    }

    @When("I enter SKU {string}")
    public void enterSku(String sku) {
        support.fillAndBlur("SKU *", sku);
    }

    @When("I enter the existing SKU {string}")
    public void enterExistingSku(String sku) {
        support.fillAndBlur("SKU *", sku);
    }

    @When("I enter price {string}")
    public void enterPrice(String price) {
        support.fillAndBlur("Price (USD) *", price);
    }

    @When("I enter stock {string}")
    public void enterStock(String stock) {
        support.fillAndBlur("Stock *", stock);
    }

    @When("I enter release date {string}")
    public void enterReleaseDate(String date) {
        support.fillAndBlur("Release date *", date);
    }

    @Then("I see the validation message {string}")
    public void seeValidationMessage(String message) {
        assertTrue(support.dialog().getByText(message, new Locator.GetByTextOptions().setExact(true)).isVisible(),
                "Expected validation message: " + message);
    }
}
