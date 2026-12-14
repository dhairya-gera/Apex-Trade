package thread;

import java.util.HashMap;

import model.Order;
import model.OrderBook;
import service.TradeService;
import util.Constants;

public class MatchingEngine {
    private final OrderQueue orderQueue;
    private final TradeService tradeService;
    private final HashMap<Integer, OrderBook> orderBooks = new HashMap<>();

    public MatchingEngine(OrderQueue orderQueue, TradeService tradeService) {
        this.orderQueue = orderQueue;
        this.tradeService = tradeService;
    }

    public OrderBook getOrderBook(int stockId) {
        if (!orderBooks.containsKey(stockId)) {
            orderBooks.put(stockId, new OrderBook(stockId));
        }
        return orderBooks.get(stockId);
    }

    public void addToOrderBook(Order order) {
        OrderBook book = getOrderBook(order.getStockId());

        if (Constants.ORDER_TYPE_BUY.equals(order.getOrderType())) {
            book.addBuyOrder(order);
        } else {
            book.addSellOrder(order);
        }
    }

    public void submitOrder(Order order) {
        orderQueue.addOrder(order);
        processPendingOrders();
    }

    private void processPendingOrders() {
        while (!orderQueue.isEmpty()) {
            Order order = orderQueue.nextOrder();
            addToOrderBook(order);
            matchOrdersForStock(order.getStockId());
        }
    }

    public void matchOrdersForStock(int stockId) {
        OrderBook book = getOrderBook(stockId);

        while (true) {
            Order buy = book.peekBestBuy();
            Order sell = book.peekBestSell();

            if (buy == null || sell == null || buy.getPrice() < sell.getPrice()) {
                return;
            }

            int tradeQuantity = Math.min(
                    buy.getRemainingQuantity(), sell.getRemainingQuantity());
            double tradePrice = sell.getPrice();

            if (!tradeService.executeTrade(buy, sell, tradeQuantity, tradePrice)) {
                return;
            }

            if (buy.getRemainingQuantity() == 0) {
                book.pollBestBuy();
            }
            if (sell.getRemainingQuantity() == 0) {
                book.pollBestSell();
            }
        }
    }

    public void matchExisting() {
        for (int stockId : orderBooks.keySet()) {
            matchOrdersForStock(stockId);
        }
    }
}
