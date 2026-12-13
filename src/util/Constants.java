package util;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.Properties;

public class Constants {

    public static final String DB_URL;
    public static final String DB_USER;
    public static final String DB_PASSWORD;
    public static final String DB_DRIVER = "com.mysql.cj.jdbc.Driver";

    static {
        Properties props = loadPropertiesFile("db.properties");
        DB_URL = resolveSetting(props, "db.url", "DB_URL", "jdbc:mysql://localhost:3306/apex_trade");
        DB_USER = resolveSetting(props, "db.user", "DB_USER", "root");
        DB_PASSWORD = resolveSetting(props, "db.password", "DB_PASSWORD", "root");
    }

    private static Properties loadPropertiesFile(String fileName) {
        Properties props = new Properties();
        File propFile = new File(fileName);
        if (!propFile.exists()) {
            return props;
        }

        FileInputStream fis = null;
        try {
            fis = new FileInputStream(propFile);
            props.load(fis);
        } catch (IOException e) {
            // Fall back to environment variables or defaults if file cannot be read
        } finally {
            if (fis != null) {
                try {
                    fis.close();
                } catch (IOException e) {
                }
            }
        }
        return props;
    }

    private static String resolveSetting(Properties props, String propKey, String envKey, String fallback) {
        String value = props.getProperty(propKey);
        if (value != null && !value.trim().isEmpty()) {
            return value.trim();
        }
        value = System.getenv(envKey);
        if (value != null && !value.trim().isEmpty()) {
            return value.trim();
        }
        return fallback;
    }

    public static final double DEFAULT_BALANCE = 100000.00;
    public static final int ORDER_QUEUE_CAPACITY = 50;
    public static final int PRICE_UPDATE_INTERVAL_MS = 5000;
    public static final int ORDER_BOOK_DISPLAY_COUNT = 5;

    public static final String ORDER_TYPE_BUY = "BUY";
    public static final String ORDER_TYPE_SELL = "SELL";
    public static final String STATUS_OPEN = "OPEN";
    public static final String STATUS_PARTIAL = "PARTIAL";
    public static final String STATUS_FILLED = "FILLED";
    public static final String STATUS_CANCELLED = "CANCELLED";

    public static final Object TRADE_LOCK = new Object();

    private Constants() {
    }
}
