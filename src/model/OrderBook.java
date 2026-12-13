package model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.PriorityQueue;
import util.BuyOrderComparator;
import util.SellOrderComparator;

public class OrderBook {
    private int stockId;
    private PriorityQueue<Order> buyQueue;
    private PriorityQueue<Order> sellQueue;

    public OrderBook(int stockId) {
        this.stockId = stockId;
        this.buyQueue = new PriorityQueue<Order>(11, new BuyOrderComparator());
        this.sellQueue = new PriorityQueue<Order>(11, new SellOrderComparator());
    }

    public int getStockId() {
        return this.stockId;
    }

    public synchronized void addBuyOrder(Order order) {
        this.buyQueue.add(order);
    }

    public synchronized void addSellOrder(Order order) {
        this.sellQueue.add(order);
    }

    public synchronized Order peekBestBuy() {
        return this.buyQueue.peek();
    }

    public synchronized Order peekBestSell() {
        return this.sellQueue.peek();
    }

    public synchronized Order pollBestBuy() {
        return this.buyQueue.poll();
    }

    public synchronized Order pollBestSell() {
        return this.sellQueue.poll();
    }

    public synchronized int getBuyQueueSize() {
        return this.buyQueue.size();
    }

    public synchronized int getSellQueueSize() {
        return this.sellQueue.size();
    }

    public synchronized ArrayList<Order> getTopBuyOrders(int count) {
        return getTopOrders(this.buyQueue, new BuyOrderComparator(), count);
    }

    public synchronized ArrayList<Order> getTopSellOrders(int count) {
        return getTopOrders(this.sellQueue, new SellOrderComparator(), count);
    }

    private ArrayList<Order> getTopOrders(PriorityQueue<Order> queue, Comparator<Order> comparator, int count) {
        ArrayList<Order> sorted = new ArrayList<Order>(queue);
        Collections.sort(sorted, comparator);

        ArrayList<Order> result = new ArrayList<Order>();
        for (int i = 0; i < sorted.size() && i < count; i++) {
            result.add(sorted.get(i));
        }
        return result;
    }
}
