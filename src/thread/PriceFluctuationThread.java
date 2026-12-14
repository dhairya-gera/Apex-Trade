package thread;

import java.util.TimerTask;

import database.StockDAO;
import model.Stock;

public class PriceFluctuationThread extends TimerTask {
    private final StockDAO stockDAO;

    public PriceFluctuationThread(StockDAO stockDAO) {
        this.stockDAO = stockDAO;
    }

    @Override
    public void run() {
        for (Stock stock : stockDAO.findAll()) {
            double change = Math.random() * 3.0 - 1.5;

            if (Math.abs(change) < 0.25) {
                change = change >= 0 ? 0.35 : -0.35;
            }

            stockDAO.adjustPrice(stock.getStockId(), 1 + change / 100);
        }
    }
}
