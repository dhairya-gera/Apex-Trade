package menu;

import java.util.ArrayList;
import java.util.Scanner;

import exception.InsufficientFundsException;
import exception.InsufficientSharesException;
import exception.InvalidOrderException;
import exception.StockNotFoundException;
import exception.UserNotFoundException;
import model.Order;
import model.User;
import service.OrderService;
import service.StockService;
import util.InputValidator;

public class OrderMenu extends AbstractMenu {
    private User currentUser;
    private OrderService orderService;
    private StockService stockService;

    public OrderMenu(Scanner scanner, User currentUser, OrderService orderService,
            StockService stockService) {
        super(scanner, "TRADE & ORDER DESK",
                new String[] { "Place Limit BUY Order", "Place Limit SELL Order",
                        "View My Order History", "Back to Dashboard" });

        this.currentUser = currentUser;
        this.orderService = orderService;
        this.stockService = stockService;
    }

    @Override
    protected boolean handleChoice(int choice) {
        switch (choice) {
            case 1:
                placeOrder(true);
                break;
            case 2:
                placeOrder(false);
                break;
            case 3:
                viewOrders();
                break;
            case 4:
                return false;
            default:
                System.out.println("  [!] Invalid choice. Enter 1 to 4.");
        }
        return true;
    }

    private void placeOrder(boolean isBuy) {
        String type = isBuy ? "BUY" : "SELL";
        System.out.println("\n--- [Place Limit " + type + " Order] ---");

        String symbol = readPrompt(isBuy
                ? "Stock Symbol (e.g., APEX, NOVA, ZENT): "
                : "Stock Symbol to Sell: ");

        if (!InputValidator.isValidStockSymbol(symbol)) {
            System.out.println("  [!] Invalid or unknown stock symbol.");
            return;
        }

        double price = readDoublePrompt("Enter Limit " + type + " Price per share (INR): ");
        if (price <= 0) return;

        int quantity = readIntPrompt("Enter Quantity of shares" + (isBuy ? ":" : " to sell:"));
        if (quantity <= 0) return;

        try {
            Order order = isBuy
                    ? orderService.placeBuyOrder(currentUser.getUserId(), symbol, price, quantity)
                    : orderService.placeSellOrder(currentUser.getUserId(), symbol, price, quantity);

            System.out.println("  [+] Limit " + type + " Order successfully placed!");
            System.out.println("  [+] Order ID: #" + order.getOrderId() + " | "
                    + symbol.toUpperCase() + " x " + quantity
                    + " @ INR " + String.format("%.2f", price));

            if (isBuy) {
                System.out.println("  [+] Cash reserved at placement: INR "
                        + String.format("%,.2f", price * quantity));
            } else {
                System.out.println("  [+] Shares reserved at placement.");
            }
        } catch (InvalidOrderException | UserNotFoundException | StockNotFoundException e) {
            showOrderError(e);
        } catch (InsufficientFundsException | InsufficientSharesException e) {
            showOrderError(e);
        }
    }

    private void showOrderError(Exception e) {
        System.out.println("  [!] Order Rejected: " + e.getMessage());
    }

    private void viewOrders() {
        ArrayList<Order> orders = orderService.getUserOrders(currentUser.getUserId());

        System.out.println("\n--- [My Order History] ---");
        if (orders.isEmpty()) {
            System.out.println("  You haven't placed any orders yet.");
            return;
        }

        System.out.println(orders.get(0).getDisplayHeader());
        System.out.println("-----------------------------------------------------------------------------------------");

        for (Order order : orders) {
            System.out.println(order.getDisplayRow());
        }

        System.out.println("-----------------------------------------------------------------------------------------");
        System.out.println("  Total Orders Placed: " + orders.size());
    }
}
