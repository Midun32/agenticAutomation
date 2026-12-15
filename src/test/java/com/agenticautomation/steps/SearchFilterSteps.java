package com.agenticautomation.steps;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.options.SelectOption;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public final class SearchFilterSteps {
    private final ScenarioWorld world;

    public SearchFilterSteps(ScenarioWorld world) {
        this.world = world;
    }

    @When("I search for {string}")
    public void searchFor(String query) {
        world.page.getByTestId("crud-search").fill(query);
    }

    @Then("the table shows the {int} matching Kitchen products")
    public void tableShowsMatchingKitchenProducts(int expectedCount) {
        Locator rows = world.page.getByTestId("crud-row");
        assertEquals(expectedCount, rows.count());
        for (int index = 0; index < expectedCount; index++) {
            assertTrue(rows.nth(index).getByTestId("crud-cell-sku").innerText().startsWith("KIT-"));
        }
    }

    @When("I clear the search")
    public void clearSearch() {
        world.page.getByTestId("crud-search").clear();
    }

    @When("I filter the category to {string}")
    public void filterCategory(String category) {
        world.page.getByTestId("crud-filter-category").selectOption(new SelectOption().setLabel(category));
    }

    @Then("the table shows the {int} {word} products")
    public void tableShowsCategoryProducts(int expectedCount, String category) {
        Locator rows = world.page.getByTestId("crud-row");
        assertEquals(expectedCount, rows.count());
        for (int index = 0; index < expectedCount; index++) {
            assertEquals(category, rows.nth(index).getByTestId("crud-cell-category").innerText().trim());
        }
    }
}
