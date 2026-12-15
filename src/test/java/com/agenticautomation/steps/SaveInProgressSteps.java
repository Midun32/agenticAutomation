package com.agenticautomation.steps;

import com.microsoft.playwright.Locator;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

public final class SaveInProgressSteps {
    private final ScenarioWorld world;
    private final DashboardStepSupport support;

    public SaveInProgressSteps(ScenarioWorld world) {
        this.world = world;
        this.support = new DashboardStepSupport(world);
    }

    @When("I fill in a valid new product")
    public void fillInValidProduct() {
        world.createdProductName = DashboardStepSupport.TEST_PRODUCT_NAME;
        support.fillForm(Map.of(
                "Name", DashboardStepSupport.TEST_PRODUCT_NAME,
                "SKU", DashboardStepSupport.TEST_PRODUCT_SKU,
                "Category", "Office",
                "Price", "12.50",
                "Stock", "10",
                "Release date", "2025-01-15"
        ));
    }

    @When("I submit the product")
    public void submitProduct() {
        support.saveButton().click();
    }

    @Then("the save button shows {string}")
    public void saveButtonShows(String text) {
        Locator button = support.saveButton();
        button.getByText(text, new Locator.GetByTextOptions().setExact(true)).waitFor();
        assertEquals(text, button.innerText().trim());
    }

    @Then("the save button is disabled")
    public void saveButtonIsDisabled() {
        assertFalse(support.saveButton().isEnabled());
    }

    @When("the save completes")
    public void saveCompletes() {
        support.dialog().waitFor(new Locator.WaitForOptions()
                .setState(com.microsoft.playwright.options.WaitForSelectorState.HIDDEN));
    }

    @Then("exactly one copy of the new product appears in the table")
    public void exactlyOneNewProduct() {
        assertEquals(1, world.page.getByTestId("crud-row")
                .filter(new Locator.FilterOptions().setHasText(DashboardStepSupport.TEST_PRODUCT_SKU)).count());
    }
}
