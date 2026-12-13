package thread;

public class MarketState {
    private static boolean marketOpen = false;

    public static boolean isOpen() {
        return marketOpen;
    }

    public static void openMarket() {
        marketOpen = true;
        System.out.println("[MARKET] Market trading session OPENED.");
    }

    public static void closeMarket() {
        marketOpen = false;
        System.out.println("[MARKET] Market trading session CLOSED.");
    }

    private MarketState() {
    }
}
