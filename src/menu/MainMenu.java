package menu;

import java.util.Scanner;

import exception.DuplicateUserException;
import exception.UserNotFoundException;
import model.User;
import service.OrderService;
import service.PortfolioService;
import service.StockService;
import service.TradeService;
import service.UserService;
import thread.MatchingEngine;
import util.InputValidator;

public class MainMenu extends AbstractMenu {

    private UserService userService;
    private StockService stockService;
    private OrderService orderService;
    private TradeService tradeService;
    private PortfolioService portfolioService;
    private MatchingEngine matchingEngine;

    public MainMenu(Scanner scanner, UserService userService, StockService stockService,
            OrderService orderService, TradeService tradeService,
            PortfolioService portfolioService, MatchingEngine matchingEngine) {
        super(scanner, "APEX TRADE - Paper Stock Exchange",
                new String[] { "Register New Account", "User Login", "Exit" });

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
                register();
                break;
            case 2:
                login();
                break;
            case 3:
                System.out.println("\n  Shutting down Apex Trade. Have a profitable day!");
                return false;
            default:
                System.out.println("  [!] Invalid choice. Select 1 to 3.");
        }
        return true;
    }

    private void register() {
        System.out.println("\n--- [Account Registration] ---");

        String username = readPrompt("Desired Username (min 3 chars): ");
        if (!InputValidator.isValidUsername(username)) {
            System.out.println("  [!] Username must be between 3 and 50 characters.");
            return;
        }

        String password = readPrompt("Password (min 3 chars): ");
        if (!InputValidator.isValidPassword(password)) {
            System.out.println("  [!] Password must be at least 3 characters.");
            return;
        }

        String fullName = readPrompt("Full Legal Name: ");
        if (!InputValidator.isNonEmptyString(fullName)) {
            System.out.println("  [!] Full Name cannot be empty.");
            return;
        }

        try {
            User user = userService.register(username, password, fullName);
            System.out.println("  [+] Registration successful! Welcome, " + user.getFullName() + ".");
            System.out.printf("  [+] Starting virtual cash credited: INR %,.2f%n", user.getBalance());
        } catch (DuplicateUserException e) {
            System.out.println("  [!] Registration Failed: " + e.getMessage());
        }
    }

    private void login() {
        System.out.println("\n--- [Trader Login] ---");
        String username = readPrompt("Username: ");
        String password = readPrompt("Password: ");

        try {
            User user = userService.login(username, password);
            System.out.println("  [+] Authentication successful. Welcome back, "
                    + user.getFullName() + "!");

            new UserMenu(scanner, user, userService, stockService,
                    orderService, tradeService, portfolioService, matchingEngine).run();
        } catch (UserNotFoundException e) {
            System.out.println("  [!] Login Failed: " + e.getMessage());
        }
    }
}