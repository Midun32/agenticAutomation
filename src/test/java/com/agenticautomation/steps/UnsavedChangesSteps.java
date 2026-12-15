package com.agenticautomation.steps;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.options.AriaRole;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public final class UnsavedChangesSteps {
    private final ScenarioWorld world;
    private final DashboardStepSupport support;

    public UnsavedChangesSteps(ScenarioWorld world) {
        this.world = world;
        this.support = new DashboardStepSupport(world);
    }

    @When("I change its name without saving")
    public void changeNameWithoutSaving() {
        support.dialog().getByLabel("Name *").fill(world.originalProductName + " changed");
    }

    @When("I cancel the edit")
    public void cancelEdit() {
        support.dialog().getByRole(AriaRole.BUTTON, new Locator.GetByRoleOptions().setName("Cancel")).click();
    }

    @Then("I see the prompt {string}")
    public void seePrompt(String prompt) {
        assertTrue(support.dialog().getByText(prompt, new Locator.GetByTextOptions().setExact(true)).isVisible());
    }

    @When("I choose to keep editing")
    public void keepEditing() {
        support.dialog().getByRole(AriaRole.BUTTON, new Locator.GetByRoleOptions().setName("Keep editing")).click();
    }

    @Then("the product dialog remains open with my change")
    public void dialogRemainsWithChange() {
        assertTrue(support.dialog().isVisible());
        assertEquals(world.originalProductName + " changed", support.dialog().getByLabel("Name *").inputValue());
    }

    @When("I cancel the edit again")
    public void cancelEditAgain() {
        cancelEdit();
    }

    @When("I discard my changes")
    public void discardChanges() {
        support.dialog().getByRole(AriaRole.BUTTON,
                new Locator.GetByRoleOptions().setName("Discard").setExact(true)).click();
    }

    @Then("the product with SKU {string} still has its original name")
    public void productHasOriginalName(String sku) {
        assertEquals(world.originalProductName,
                support.rowForSku(sku).getByTestId("crud-cell-name").innerText().trim());
    }
}
