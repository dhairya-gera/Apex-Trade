package model;

import util.Constants;

public class Order implements Displayable {
    private int orderId;
    private int userId;
    private int stockId;
    private String orderType;
    private double price;
    private int quantity;
    private int filledQuantity;
    private String status;
    private String createdAt;
    private String stockSymbol;

    public Order() {
    }

    public Order(int orderId, int userId, int stockId, String orderType,
            double price, int quantity, int filledQuantity, String status, String createdAt) {
        this.orderId = orderId;
        this.userId = userId;
        this.stockId = stockId;
        this.orderType = orderType;
        this.price = price;
        this.quantity = quantity;
        this.filledQuantity = filledQuantity;
        this.status = status;
        this.createdAt = createdAt;
    }

    public Order(int userId, int stockId, String orderType, double price, int quantity) {
        this.userId = userId;
        this.stockId = stockId;
        this.orderType = orderType;
        this.price = price;
        this.quantity = quantity;
        this.status = Constants.STATUS_OPEN;
    }

    public int getOrderId() { return orderId; }
    public void setOrderId(int orderId) { this.orderId = orderId; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public int getStockId() { return stockId; }
    public void setStockId(int stockId) { this.stockId = stockId; }

    public String getOrderType() { return orderType; }
    public void setOrderType(String orderType) { this.orderType = orderType; }

    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }

    public int getFilledQuantity() { return filledQuantity; }
    public void setFilledQuantity(int filledQuantity) { this.filledQuantity = filledQuantity; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }

    public String getStockSymbol() { return stockSymbol; }
    public void setStockSymbol(String stockSymbol) { this.stockSymbol = stockSymbol; }

    public int getRemainingQuantity() {
        return quantity - filledQuantity;
    }

    public String getStatusAfterFill(int fillQuantity) {
        return fillQuantity == getRemainingQuantity() ? Constants.STATUS_FILLED : Constants.STATUS_PARTIAL;
    }

    public void applyFill(int fillQuantity) {
        status = getStatusAfterFill(fillQuantity);
        filledQuantity += fillQuantity;
    }

    @Override
    public String getDisplayHeader() {
        return String.format("%-8s %-8s %-6s %12s %8s %8s %-10s %-20s",
                "Order ID", "Stock", "Type", "Price", "Qty", "Filled", "Status", "Placed At");
    }

    @Override
    public String getDisplayRow() {
        String symbol = stockSymbol == null ? String.valueOf(stockId) : stockSymbol;
        String placedAt = createdAt == null ? "N/A" : createdAt;

        return String.format("%-8d %-8s %-6s %12.2f %8d %8d %-10s %-20s",
                orderId, symbol, orderType, price, quantity, filledQuantity, status, placedAt);
    }

    @Override
    public String toString() {
        return "Order #" + orderId + " [" + orderType + " " + quantity
                + " @ " + price + ", Status=" + status + "]";
    }
}
