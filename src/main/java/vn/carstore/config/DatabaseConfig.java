package vn.carstore.config;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public final class DatabaseConfig {
    private static final Properties CONFIG = loadConfig();

    private DatabaseConfig() {
    }

    private static Properties loadConfig() {
        Properties properties = new Properties();
        String configFile = System.getProperty("carstore.db.config");
        try (InputStream input = configFile == null
                ? DatabaseConfig.class.getClassLoader().getResourceAsStream("db.properties")
                : Files.newInputStream(Path.of(configFile))) {
            if (input != null) {
                properties.load(input);
            }
            Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver");
            return properties;
        } catch (IOException | ClassNotFoundException e) {
            throw new ExceptionInInitializerError(e);
        }
    }

    public static Connection getConnection() throws SQLException {
        String url = setting("CAR_STORE_DB_URL", "db.url");
        String user = setting("CAR_STORE_DB_USERNAME", "db.username");
        String password = setting("CAR_STORE_DB_PASSWORD", "db.password");
        if (url == null || user == null || password == null) {
            throw new SQLException("Thiếu cấu hình SQL Server cho Car Store.");
        }
        return DriverManager.getConnection(url, user, password);
    }

    private static String setting(String environmentKey, String propertyKey) {
        return System.getenv().getOrDefault(environmentKey, CONFIG.getProperty(propertyKey));
    }
}
