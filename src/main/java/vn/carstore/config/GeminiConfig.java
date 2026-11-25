package vn.carstore.config;

import java.io.InputStream;
import java.util.Properties;

public final class GeminiConfig {
    private static final Properties VALUES = new Properties();

    static {
        try (InputStream input = GeminiConfig.class.getClassLoader()
                .getResourceAsStream("gemini.properties")) {
            if (input != null) VALUES.load(input);
        } catch (Exception ignored) {
        }
    }

    private GeminiConfig() {
    }

    public static String apiKey() {
        return value("GEMINI_API_KEY", "gemini.api.key");
    }

    public static String model() {
        String configured = value("GEMINI_MODEL", "gemini.model");
        return configured.isBlank() ? "auto" : configured;
    }

    public static boolean configured() {
        return !apiKey().isBlank();
    }

    private static String value(String environmentName, String propertyName) {
        String environment = System.getenv(environmentName);
        return environment != null && !environment.isBlank()
                ? environment.trim()
                : VALUES.getProperty(propertyName, "").trim();
    }
}
