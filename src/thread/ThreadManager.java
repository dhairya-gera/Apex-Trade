package thread;

import java.util.Timer;
import util.Constants;

public class ThreadManager {
    private final PriceFluctuationThread priceUpdates;
    private final MatchingEngine matchingEngine;
    private Timer priceTimer;

    public ThreadManager(MatchingEngine matchingEngine,
            PriceFluctuationThread priceUpdates) {
        this.matchingEngine = matchingEngine;
        this.priceUpdates = priceUpdates;
    }

    public void startAll() {
        MarketState.openMarket();
        matchingEngine.matchExisting();
        priceTimer = new Timer("Market price updates");
        priceTimer.schedule(priceUpdates, Constants.PRICE_UPDATE_INTERVAL_MS,
                Constants.PRICE_UPDATE_INTERVAL_MS);
        System.out.println("[MARKET] Order matching and price updates are active.");
    }

    public void shutdownAll() {
        if (priceTimer != null) {
            priceTimer.cancel();
        }
        if (MarketState.isOpen()) {
            MarketState.closeMarket();
        }
    }
}
