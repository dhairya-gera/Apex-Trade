package menu;

import java.sql.SQLException;
import java.util.Scanner;

import exception.InsufficientFundsException;
import exception.UserNotFoundException;
import model.User;
import service.OrderService;
import service.PortfolioService;
import service.StockService;
import service.TradeService;
import service.UserService;
import thread.MatchingEngine;

public class UserMenu extends AbstractMenu {
    private User currentUser;
    private final UserService userService;
    private final StockService stockService;
    private final OrderService orderService;
    private final TradeService tradeService;
    private final PortfolioService portfolioService;
    private final MatchingEngine matchingEngine;

    public UserMenu(Scanner scanner, User currentUser, UserService userService,
            StockService stockService, OrderService orderService,
            TradeService tradeService, PortfolioService portfolioService,
            MatchingEngine matchingEngine) {
        super(scanner, "TRADER DASHBOARD | " + currentUser.getFullName()
                        + " (" + currentUser.getUsername() + ")",
                new String[] {
                        "View Account Balance",
                        "Add Virtual Cash Funds",
                        "Explore Stock Market",
                        "Trade & Order Desk",
                        "My Portfolio & Trades",
                        "Logout"
                });

        this.currentUser = currentUser;
        this.userService = userService;
        this.stockService = stockService;
        this.orderService = orderService;
        this.tradeService = tradeService;
        this.portfolioService = portfolioService;
        this.matchingEngine = matchingEngine;
    }

    @Override
    protected boolean handleChoice(int choice) {
        switch (choice) {
            case 1:
                showBalance();
                break;
            case 2:
                addFunds();
                break;
            case 3:
                new StockMenu(scanner, stockService, matchingEngine).run();
                break;
            case 4:
                new OrderMenu(scanner, currentUser, orderService, stockService).run();
                break;
            case 5:
                new PortfolioMenu(scanner, currentUser, portfolioService, tradeService).run();
                break;
            case 6:
                System.out.println("  [+] Logged out from " + currentUser.getUsername() + ".");
                return false;
            default:
                System.out.println("  [!] Invalid choice. Enter 1 to 6.");
        }

        return true;
    }

    private void showBalance() {
        try {
            refreshUser();
            System.out.println("\n  Trader Name  : " + currentUser.getFullName());
            System.out.println("  Username     : " + currentUser.getUsername());
            System.out.printf("  Cash Balance : INR %,.2f%n", currentUser.getBalance());
        } catch (UserNotFoundException e) {
            System.out.println("  [!] Error: " + e.getMessage());
        }
    }

    private void addFunds() {
        double amount = readDoublePrompt("Enter virtual funds to deposit (INR): ");
        if (amount <= 0) {
            return;
        }

        try {
            userService.addFunds(currentUser.getUserId(), amount);
            refreshUser();
            System.out.println("  [+] Deposit successful!");
            System.out.printf("  [+] Updated Cash Balance: INR %,.2f%n",
                    currentUser.getBalance());
        } catch (UserNotFoundException | InsufficientFundsException | SQLException e) {
            System.out.println("  [!] Deposit Error: " + e.getMessage());
        }
    }

    private void refreshUser() throws UserNotFoundException {
        currentUser = userService.refreshUser(currentUser.getUserId());
    }
}
