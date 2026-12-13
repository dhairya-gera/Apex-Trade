package model;

import java.io.Serializable;

public class Trade implements Displayable, Serializable {
    private static final long serialVersionUID = 2L;

    private int tradeId;
    private int buyOrderId;
    private int sellOrderId;
    private int stockId;
    private int buyerId;
    private int sellerId;
    private double price;
    private int quantity;
    private String executedAt;

    private String stockSymbol;
    private String buyerName;
    private String sellerName;

    public Trade() {
    }

    public Trade(int tradeId, int buyOrderId, int sellOrderId, int stockId,
            int buyerId, int sellerId, double price, int quantity, String executedAt) {
        this.tradeId = tradeId;
        this.buyOrderId = buyOrderId;
        this.sellOrderId = sellOrderId;
        this.stockId = stockId;
        this.buyerId = buyerId;
        this.sellerId = sellerId;
        this.price = price;
        this.quantity = quantity;
        this.executedAt = executedAt;
    }

    public Trade(int buyOrderId, int sellOrderId, int stockId,
            int buyerId, int sellerId, double price, int quantity) {
        this(0, buyOrderId, sellOrderId, stockId, buyerId, sellerId,
                price, quantity, null);
    }

    public int getTradeId() { return tradeId; }
    public void setTradeId(int tradeId) { this.tradeId = tradeId; }

    public int getBuyOrderId() { return buyOrderId; }
    public int getSellOrderId() { return sellOrderId; }
    public int getStockId() { return stockId; }
    public int getBuyerId() { return buyerId; }
    public int getSellerId() { return sellerId; }
    public double getPrice() { return price; }
    public int getQuantity() { return quantity; }

    public String getExecutedAt() { return executedAt; }
    public void setExecutedAt(String executedAt) { this.executedAt = executedAt; }

    public String getStockSymbol() { return stockSymbol; }
    public void setStockSymbol(String stockSymbol) { this.stockSymbol = stockSymbol; }

    public String getBuyerName() { return buyerName; }
    public void setBuyerName(String buyerName) { this.buyerName = buyerName; }

    public String getSellerName() { return sellerName; }
    public void setSellerName(String sellerName) { this.sellerName = sellerName; }

    public double getTotalValue() {
        return price * quantity;
    }

    @Override
    public String getDisplayHeader() {
        return String.format("%-8s %-8s %-14s %-14s %12s %8s %16s %-20s",
                "Trade ID", "Stock", "Buyer", "Seller", "Exec Price",
                "Qty", "Total Value", "Execution Time");
    }

    @Override
    public String getDisplayRow() {
        String symbol = stockSymbol == null ? String.valueOf(stockId) : stockSymbol;
        String buyer = buyerName == null ? "User #" + buyerId : buyerName;
        String seller = sellerName == null ? "User #" + sellerId : sellerName;
        String time = executedAt == null ? "N/A" : executedAt;

        return String.format("%-8d %-8s %-14s %-14s %12.2f %8d %,16.2f %-20s",
                tradeId, symbol, buyer, seller, price, quantity, getTotalValue(), time);
    }

    public String toLogString() {
        String symbol = stockSymbol == null ? String.valueOf(stockId) : stockSymbol;

        return "TRADE #" + tradeId
                + " | Symbol: " + symbol
                + " | Price: " + String.format("%.2f", price)
                + " | Qty: " + quantity
                + " | Buyer ID: " + buyerId
                + " | Seller ID: " + sellerId
                + " | Time: " + executedAt;
    }

    @Override
    public String toString() {
        return toLogString();
    }
}