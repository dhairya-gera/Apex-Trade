package database;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;
import util.Constants;

public class DatabaseConnection {
    private static final Properties SETTINGS = loadSettings();

    public static Connection getConnection() throws SQLException {
        String url = setting("db.url", "APEXTRADE_DB_URL", Constants.DB_URL);
        String user = setting("db.user", "APEXTRADE_DB_USER", Constants.DB_USER);
        String password = setting("db.password", "APEXTRADE_DB_PASSWORD", Constants.DB_PASSWORD);
        return DriverManager.getConnection(url, user, password);
    }

    private static Properties loadSettings() {
        Properties settings = new Properties();
        Path file = Paths.get("db.properties");
        if (Files.isRegularFile(file)) {
            try (InputStream input = Files.newInputStream(file)) {
                settings.load(input);
            } catch (IOException e) {
                System.err.println("[DB] Could not read db.properties: " + e.getMessage());
            }
        }
        return settings;
    }

    private static String setting(String property, String environment, String fallback) {
        String value = System.getProperty(property);
        if (value != null) {
            return value;
        }
        value = System.getenv(environment);
        if (value != null) {
            return value;
        }
        return SETTINGS.getProperty(property, fallback);
    }

    private DatabaseConnection() {
    }
}
