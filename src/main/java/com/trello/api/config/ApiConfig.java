package com.trello.api.config;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public final class ApiConfig {

    private static final String PROPERTIES_FILE = "api-config.properties";
    private static final Properties PROPS = new Properties();

    static {
        try (InputStream in = Thread.currentThread()
                .getContextClassLoader()
                .getResourceAsStream(PROPERTIES_FILE)) {

            if (in == null) {
                throw new IllegalStateException("Could not find " + PROPERTIES_FILE + " on classpath");
            }
            PROPS.load(in);
        } catch (IOException e) {
            throw new IllegalStateException("Failed to load " + PROPERTIES_FILE, e);
        }
    }

    private ApiConfig() {}

    private static String getRequiredProperty(String key) {
        String value = PROPS.getProperty(key);
        if (value == null || value.isBlank()) {
            throw new IllegalStateException(
                    "Required property '" + key + "' is missing or empty in " + PROPERTIES_FILE);
        }
        return value.trim();
    }

    public static String getBaseUrl() {
        return getRequiredProperty("baseUrl");
    }

    public static String getApiKey() {
        return getRequiredProperty("apiKey");
    }

    public static String getApiToken() {
        return getRequiredProperty("apiToken");
    }

    public static String getWebhookUrl() {
        return getRequiredProperty("webhook.callback.baseUrl");
    }

    public static String getUpdatedWebhookUrl() {
        return getRequiredProperty("webhook.callback.updated.webhookUrl");
    }
}