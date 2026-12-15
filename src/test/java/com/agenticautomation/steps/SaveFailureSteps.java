package com.agenticautomation.steps;

import com.microsoft.playwright.Locator;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public final class SaveFailureSteps {
    private final ScenarioWorld world;
    private final DashboardStepSupport support;

    public SaveFailureSteps(ScenarioWorld world) {
        this.world = world;
        this.support = new DashboardStepSupport(world);
    }

    @When("I enable {string}")
    public void enableSetting(String setting) {
        assertEquals("Fail the next save", setting);
        Locator checkbox = world.page.getByTestId("crud-simulate-error");
        if (!checkbox.isChecked()) {
            checkbox.check();
        }
    }

    @Then("an HTTP 500 error is shown inside the dialog")
    public void http500Shown() {
        assertTrue(support.dialog().getByText("HTTP 500", new Locator.GetByTextOptions().setExact(false)).isVisible());
    }

    @Then("the product dialog remains open with my changes")
    public void dialogRemainsWithChanges() {
        assertTrue(support.dialog().isVisible());
        assertEquals("25.00", support.dialog().getByLabel("Price (USD) *").inputValue());
    }

    @Then("{string} is turned off")
    public void settingIsOff(String setting) {
        assertEquals("Fail the next save", setting);
        assertFalse(world.page.getByTestId("crud-simulate-error").isChecked());
    }

    @When("I save the product again")
    public void saveProductAgain() {
        support.saveButton().click();
    }
}
