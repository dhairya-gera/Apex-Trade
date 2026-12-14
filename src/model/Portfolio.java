package model;

public class Portfolio implements Displayable {
    private int portfolioId;
    private int userId;
    private int stockId;
    private int quantity;
    private double avgBuyPrice;

    private String stockSymbol;
    private String companyName;
    private double currentPrice;

    public Portfolio() {
    }

    public Portfolio(int portfolioId, int userId, int stockId,
            int quantity, double avgBuyPrice) {
        this.portfolioId = portfolioId;
        this.userId = userId;
        this.stockId = stockId;
        this.quantity = quantity;
        this.avgBuyPrice = avgBuyPrice;
    }

    public int getPortfolioId() { return portfolioId; }
    public void setPortfolioId(int portfolioId) { this.portfolioId = portfolioId; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public int getStockId() { return stockId; }
    public void setStockId(int stockId) { this.stockId = stockId; }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }

    public double getAvgBuyPrice() { return avgBuyPrice; }
    public void setAvgBuyPrice(double avgBuyPrice) { this.avgBuyPrice = avgBuyPrice; }

    public String getStockSymbol() { return stockSymbol; }
    public void setStockSymbol(String stockSymbol) { this.stockSymbol = stockSymbol; }

    public String getCompanyName() { return companyName; }
    public void setCompanyName(String companyName) { this.companyName = companyName; }

    public double getCurrentPrice() { return currentPrice; }
    public void setCurrentPrice(double currentPrice) { this.currentPrice = currentPrice; }

    public double getInvestedValue() {
        return avgBuyPrice * quantity;
    }

    public double getCurrentValue() {
        return currentPrice * quantity;
    }

    public double getProfitLoss() {
        return getCurrentValue() - getInvestedValue();
    }

    public double getProfitLossPercent() {
        double invested = getInvestedValue();
        return invested > 0 ? getProfitLoss() / invested * 100 : 0;
    }

    @Override
    public String getDisplayHeader() {
        return String.format("%-8s %-22s %8s %12s %12s %14s %14s %10s",
                "Symbol", "Company", "Qty", "Avg Buy", "Current",
                "Invested", "Current Val", "P&L %");
    }

    @Override
    public String getDisplayRow() {
        String symbol = stockSymbol == null ? String.valueOf(stockId) : stockSymbol;
        String company = companyName == null ? "N/A" : companyName;

        return String.format("%-8s %-22s %8d %12.2f %12.2f %,14.2f %,14.2f %+9.2f%%",
                symbol, company, quantity, avgBuyPrice, currentPrice,
                getInvestedValue(), getCurrentValue(), getProfitLossPercent());
    }

    @Override
    public String toString() {
        return "Portfolio[Stock=" + stockSymbol
                + ", Qty=" + quantity
                + ", Avg=" + avgBuyPrice + "]";
    }
}