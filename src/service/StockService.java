package service;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.TreeMap;

import database.StockDAO;
import exception.StockNotFoundException;
import model.Stock;

public class StockService {
    private StockDAO stockDAO;

    public StockService(StockDAO stockDAO) {
        this.stockDAO = stockDAO;
    }

    public ArrayList<Stock> getAllStocks() {
        return stockDAO.findAll();
    }

    public Stock getStockBySymbol(String symbol) throws StockNotFoundException {
        return stockDAO.findBySymbol(symbol);
    }

    public Stock getStockById(int stockId) throws StockNotFoundException {
        return stockDAO.findById(stockId);
    }

    public TreeMap<String, ArrayList<Stock>> getStocksBySector() {
        TreeMap<String, ArrayList<Stock>> sectors = new TreeMap<>();

        for (Stock stock : stockDAO.findAll()) {
            String sector = stock.getSector();

            if (!sectors.containsKey(sector)) {
                sectors.put(sector, new ArrayList<Stock>());
            }

            sectors.get(sector).add(stock);
        }

        return sectors;
    }

    public LinkedHashSet<String> getUniqueSectors() {
        LinkedHashSet<String> sectors = new LinkedHashSet<>();

        for (Stock stock : stockDAO.findAll()) {
            sectors.add(stock.getSector());
        }

        return sectors;
    }

    public String formatStockSummary(Stock stock) {
        return String.format(
                "Stock Symbol : %s%n"
                        + "Company Name : %s%n"
                        + "Current Price: INR %.2f%n"
                        + "Prev Close   : INR %.2f%n"
                        + "Change       : %+.2f%%%n"
                        + "Sector       : %s",
                stock.getSymbol(),
                stock.getCompanyName(),
                stock.getCurrentPrice(),
                stock.getPreviousClose(),
                stock.getChangePercent(),
                stock.getSector());
    }
}