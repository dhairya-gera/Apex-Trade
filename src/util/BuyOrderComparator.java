package util;

import model.Order;

public class BuyOrderComparator {
    public int compare(Order first, Order second) {
        int byPrice = Double.compare(second.getPrice(), first.getPrice());
        if (byPrice != 0) {
            return byPrice;
        }
        return SellOrderComparator.compareByTime(first, second);
    }
}
