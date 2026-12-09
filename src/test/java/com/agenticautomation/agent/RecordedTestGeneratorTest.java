package com.agenticautomation.agent;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RecordedTestGeneratorTest {
    @Test
    void translatesRecordedLocatorsAndActionsToJava() {
        String recording = """
                import { test } from '@playwright/test';
                test('recorded scenario', async ({ page }) => {
                  await page.goto('https://example.com');
                  await page.getByRole('textbox', { name: 'Email' }).fill('person@example.com');
                  await page.getByRole('button', { name: 'Continue', exact: true }).click();
                });
                """;

        String generated = RecordedTestGenerator.generate(
                recording,
                "RecordedScenarioTest",
                "com.agenticautomation.tests"
        );

        assertTrue(generated.contains("page.navigate(\"https://example.com\");"));
        assertTrue(generated.contains("page.getByRole(AriaRole.valueOf(\"TEXTBOX\"), "
                + "new Page.GetByRoleOptions().setName(\"Email\")).fill(\"person@example.com\");"));
        assertTrue(generated.contains(".setName(\"Continue\").setExact(true)).click();"));
    }

    @Test
    void rejectsActionsThatCannotBeTranslated() {
        String recording = """
                test('unsupported', async ({ page }) => {
                  await page.screenshot({ path: 'result.png' });
                });
                """;

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> RecordedTestGenerator.generate(recording, "UnsupportedTest", "")
        );

        assertTrue(exception.getMessage().contains("Unsupported recorded Playwright syntax"));
    }
}
