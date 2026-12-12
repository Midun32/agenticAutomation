package com.agenticautomation.config;

import java.util.Locale;

public record FrameworkConfig(String browserName, boolean headless, String baseUrl) {
    public static FrameworkConfig load() {
        return new FrameworkConfig(
                setting("browser", "BROWSER", "chromium").toLowerCase(Locale.ROOT),
                booleanSetting("headless", "HEADLESS", "false"),
                setting("baseUrl", "BASE_URL", "")
        );
    }

    private static boolean booleanSetting(String propertyName, String environmentName, String defaultValue) {
        String value = setting(propertyName, environmentName, defaultValue);
        if ("true".equalsIgnoreCase(value)) {
            return true;
        }
        if ("false".equalsIgnoreCase(value)) {
            return false;
        }

        throw new IllegalArgumentException(
                "Invalid value for " + propertyName + "/" + environmentName
                        + ": '" + value + "'. Choose true or false."
        );
    }

    private static String setting(String propertyName, String environmentName, String defaultValue) {
        String propertyValue = System.getProperty(propertyName);
        if (propertyValue != null && !propertyValue.isBlank()) {
            return propertyValue;
        }

        String environmentValue = System.getenv(environmentName);
        if (environmentValue != null && !environmentValue.isBlank()) {
            return environmentValue;
        }

        return defaultValue;
    }
}
