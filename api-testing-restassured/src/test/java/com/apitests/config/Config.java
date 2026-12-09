package com.apitests.config;

public final class Config {

    private static final String DEFAULT_BASE_URL = "https://jsonplaceholder.typicode.com";
    private static final long DEFAULT_MAX_RESPONSE_TIME_MS = 10_000L;   // 10 seconds

    private Config() {
    }

    public static String baseUrl() {
        return read("baseUrl", "BASE_URL", DEFAULT_BASE_URL);
    }

    public static long maxResponseTimeMs() {
        return Long.parseLong(read("maxResponseTimeMs", "MAX_RESPONSE_TIME_MS",
                String.valueOf(DEFAULT_MAX_RESPONSE_TIME_MS)));
    }

    private static String read(String propertyName, String envName, String defaultValue) {
        String value = System.getProperty(propertyName);
        if (value == null || value.isBlank()) {
            value = System.getenv(envName);
        }
        if (value == null || value.isBlank()) {
            value = defaultValue;
        }
        return value.trim();
    }
}