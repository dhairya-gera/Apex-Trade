package thread;

import java.util.LinkedList;
import model.Order;

public class OrderQueue {
    private final LinkedList<Order> orders = new LinkedList<>();

    public void addOrder(Order order) {
        orders.addLast(order);
    }

    public boolean isEmpty() {
        return orders.isEmpty();
    }

    public Order nextOrder() {
        return orders.removeFirst();
    }
}
