package model;

import java.util.ArrayList;

import util.BuyOrderComparator;
import util.SellOrderComparator;

public class OrderBook {
    private final int stockId;
    private final ArrayList<Order> buyOrders = new ArrayList<>();
    private final ArrayList<Order> sellOrders = new ArrayList<>();
    private final BuyOrderComparator buyPriority = new BuyOrderComparator();
    private final SellOrderComparator sellPriority = new SellOrderComparator();

    public OrderBook(int stockId) {
        this.stockId = stockId;
    }

    public int getStockId() {
        return stockId;
    }

    public void addBuyOrder(Order order) {
        int index = 0;
        while (index < buyOrders.size() && buyPriority.compare(order, buyOrders.get(index)) >= 0) {
            index++;
        }
        buyOrders.add(index, order);
    }

    public void addSellOrder(Order order) {
        int index = 0;
        while (index < sellOrders.size() && sellPriority.compare(order, sellOrders.get(index)) >= 0) {
            index++;
        }
        sellOrders.add(index, order);
    }

    public Order peekBestBuy() {
        return buyOrders.isEmpty() ? null : buyOrders.get(0);
    }

    public Order peekBestSell() {
        return sellOrders.isEmpty() ? null : sellOrders.get(0);
    }

    public Order pollBestBuy() {
        return buyOrders.isEmpty() ? null : buyOrders.remove(0);
    }

    public Order pollBestSell() {
        return sellOrders.isEmpty() ? null : sellOrders.remove(0);
    }

    public int getBuyQueueSize() {
        return buyOrders.size();
    }

    public int getSellQueueSize() {
        return sellOrders.size();
    }

    public ArrayList<Order> getTopBuyOrders(int count) {
        return getTopOrders(buyOrders, count);
    }

    public ArrayList<Order> getTopSellOrders(int count) {
        return getTopOrders(sellOrders, count);
    }

    private ArrayList<Order> getTopOrders(ArrayList<Order> sortedOrders, int count) {
        ArrayList<Order> orders = new ArrayList<>();
        int limit = Math.min(count, sortedOrders.size());

        for (int i = 0; i < limit; i++) {
            orders.add(sortedOrders.get(i));
        }

        return orders;
    }
}
