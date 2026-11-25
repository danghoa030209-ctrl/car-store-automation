package vn.carstore.config;

import java.io.InputStream;
import java.util.Properties;

public final class FacebookConfig {
    private static final Properties VALUES = new Properties();
    static {
        try (InputStream input = FacebookConfig.class.getClassLoader().getResourceAsStream("facebook.properties")) {
            if (input != null) VALUES.load(input);
        } catch (Exception ignored) { }
    }
    private FacebookConfig() { }
    public static String appId() { return value("FACEBOOK_APP_ID", "facebook.app.id"); }
    public static String appSecret() { return value("FACEBOOK_APP_SECRET", "facebook.app.secret"); }
    public static String redirectUri() { return value("FACEBOOK_REDIRECT_URI", "facebook.redirect.uri"); }
    public static boolean configured() { return !appId().isBlank() && !appSecret().isBlank() && !redirectUri().isBlank(); }
    private static String value(String environmentName, String propertyName) {
        String environment = System.getenv(environmentName);
        return environment != null && !environment.isBlank() ? environment.trim() : VALUES.getProperty(propertyName, "").trim();
    }
}
