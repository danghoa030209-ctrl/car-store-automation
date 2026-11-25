package vn.carstore.config;

import java.io.InputStream;
import java.util.Properties;

public final class PaymentConfig {
    private static final Properties PROPERTIES = new Properties();

    static {
        try (InputStream input = PaymentConfig.class.getClassLoader()
                .getResourceAsStream("payment.properties")) {
            if (input != null) PROPERTIES.load(input);
        } catch (Exception ignored) {
            // The payment page will show a configuration warning.
        }
    }

    private PaymentConfig() {}

    public static String bankCode() {
        return PROPERTIES.getProperty("bank.code", "").trim();
    }

    public static String accountNumber() {
        return PROPERTIES.getProperty("bank.account.number", "").trim();
    }

    public static String accountName() {
        return PROPERTIES.getProperty("bank.account.name", "").trim();
    }

    public static boolean qrConfigured() {
        return !bankCode().isBlank() && !accountNumber().isBlank() && !accountName().isBlank();
    }
}
