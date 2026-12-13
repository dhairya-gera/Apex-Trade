package util;

public class Constants {

    public static final String DB_URL = "jdbc:mysql://localhost:3306/apex_trade";
    public static final String DB_USER = "root";
    public static final String DB_PASSWORD = "root";

    public static final double DEFAULT_BALANCE = 100000.00;
    public static final int PRICE_UPDATE_INTERVAL_MS = 5000;
    public static final int ORDER_BOOK_DISPLAY_COUNT = 5;

    public static final String ORDER_TYPE_BUY = "BUY";
    public static final String ORDER_TYPE_SELL = "SELL";
    public static final String STATUS_OPEN = "OPEN";
    public static final String STATUS_PARTIAL = "PARTIAL";
    public static final String STATUS_FILLED = "FILLED";
    public static final String STATUS_CANCELLED = "CANCELLED";

    public static final String TRADE_LOG_FILE = "data/trade_log.txt";
    public static final String TRADE_SER_FILE = "data/trades.ser";

    private Constants() {
    }
}
