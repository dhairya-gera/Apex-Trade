package service;

import java.util.ArrayList;

import database.PortfolioDAO;
import database.StockDAO;
import model.Portfolio;

public class PortfolioService {
    private PortfolioDAO portfolioDAO;
    private StockDAO stockDAO;

    public PortfolioService(PortfolioDAO portfolioDAO, StockDAO stockDAO) {
        this.portfolioDAO = portfolioDAO;
        this.stockDAO = stockDAO;
    }

    public ArrayList<Portfolio> getUserPortfolio(int userId) {
        return portfolioDAO.findByUser(userId);
    }

    public double getTotalPortfolioValue(int userId) {
        return getTotal(userId, true);
    }

    public double getTotalInvestedValue(int userId) {
        return getTotal(userId, false);
    }

    public double getTotalProfitLoss(int userId) {
        return getTotalPortfolioValue(userId) - getTotalInvestedValue(userId);
    }

    private double getTotal(int userId, boolean currentValue) {
        ArrayList<Portfolio> holdings = portfolioDAO.findByUser(userId);
        double total = 0;

        for (Portfolio holding : holdings) {
            total += currentValue
                    ? holding.getCurrentValue()
                    : holding.getInvestedValue();
        }

        return total;
    }
}