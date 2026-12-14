package com.agenticautomation.steps;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.WaitForSelectorState;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

public final class EditProductSteps {
    private final ScenarioWorld world;
    private final DashboardStepSupport support;

    public EditProductSteps(ScenarioWorld world) {
        this.world = world;
        this.support = new DashboardStepSupport(world);
    }

    @When("I change its stock to {string}")
    public void changeStock(String stock) {
        support.dialog().getByLabel("Stock *").fill(stock);
    }

    @Then("I see an update confirmation toast")
    public void seeUpdateToast() {
        world.page.getByText("updated.", new Page.GetByTextOptions().setExact(false))
                .waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE));
    }
}
