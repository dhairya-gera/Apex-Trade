package util;

import model.Order;

public class SellOrderComparator {
    public int compare(Order first, Order second) {
        int byPrice = Double.compare(first.getPrice(), second.getPrice());
        if (byPrice != 0) {
            return byPrice;
        }
        return compareByTime(first, second);
    }

    static int compareByTime(Order first, Order second) {
        if (first.getCreatedAt() != null && second.getCreatedAt() != null) {
            int byTime = first.getCreatedAt().compareTo(second.getCreatedAt());
            if (byTime != 0) {
                return byTime;
            }
        }
        return Integer.compare(first.getOrderId(), second.getOrderId());
    }
}
