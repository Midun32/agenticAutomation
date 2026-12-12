package com.agenticautomation.steps;

import io.cucumber.java.en.Then;

import static org.junit.jupiter.api.Assertions.assertEquals;

public final class InitialInventorySteps {
    private final ScenarioWorld world;

    public InitialInventorySteps(ScenarioWorld world) {
        this.world = world;
    }

    @Then("the initial dashboard shows {int} total products")
    public void initialTotalProducts(int expected) {
        assertEquals(Integer.toString(expected), world.page.getByTestId("crud-stat-total").innerText().trim());
    }

    @Then("the initial dashboard shows {int} active products")
    public void initialActiveProducts(int expected) {
        assertEquals(Integer.toString(expected), world.page.getByTestId("crud-stat-active").innerText().trim());
    }

    @Then("the initial dashboard shows {int} low-stock products")
    public void initialLowStockProducts(int expected) {
        assertEquals(Integer.toString(expected), world.page.getByTestId("crud-stat-low-stock").innerText().trim());
    }

    @Then("the initial dashboard inventory value is {string}")
    public void initialInventoryValue(String expected) {
        assertEquals(expected, world.page.getByTestId("crud-stat-value").innerText().trim());
    }

    @Then("the initial dashboard product count reads {string}")
    public void initialProductCount(String expected) {
        assertEquals(expected, world.page.getByTestId("crud-count").innerText().trim());
    }
}
